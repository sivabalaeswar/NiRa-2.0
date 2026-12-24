package com.nira.app.security;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Stores provider credentials encrypted with an AES-256-GCM key held by Android Keystore.
 *
 * Only ciphertext and the GCM IV are written to app-private preferences. The key is
 * non-exportable and is never persisted in the app's files or returned by this class.
 * This class intentionally does not log credential material.
 */
public final class ProviderSecretStore {
    private static final String PREFERENCES = "nira_provider_secrets";
    private static final String KEY_ALIAS = "nira_provider_secret_key_v1";
    private static final String CIPHERTEXT = "api_key_ciphertext";
    private static final String IV = "api_key_iv";
    private static final int GCM_TAG_BITS = 128;

    private final SharedPreferences preferences;

    public ProviderSecretStore(Context context) {
        Context appContext = context.getApplicationContext();
        preferences = appContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    /** Encrypts and stores a non-empty provider API key. */
    public synchronized void saveApiKey(String apiKey)
            throws GeneralSecurityException, IOException {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("API key must not be empty");
        }

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
        byte[] encrypted = cipher.doFinal(apiKey.trim().getBytes(StandardCharsets.UTF_8));

        boolean saved = preferences.edit()
                .putString(IV, Base64.encodeToString(cipher.getIV(), Base64.NO_WRAP))
                .putString(CIPHERTEXT, Base64.encodeToString(encrypted, Base64.NO_WRAP))
                .commit();
        if (!saved) {
            throw new IOException("Unable to persist encrypted provider credential");
        }
    }

    /** Returns the decrypted key, or null when no key has been saved. */
    public synchronized String readApiKey() throws GeneralSecurityException {
        String encodedIv = preferences.getString(IV, null);
        String encodedCiphertext = preferences.getString(CIPHERTEXT, null);
        if (encodedIv == null || encodedCiphertext == null) return null;

        byte[] iv = Base64.decode(encodedIv, Base64.NO_WRAP);
        byte[] ciphertext = Base64.decode(encodedCiphertext, Base64.NO_WRAP);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), new GCMParameterSpec(GCM_TAG_BITS, iv));
        return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
    }

    /** Removes the encrypted credential and its IV from app-private preferences. */
    public synchronized void clearApiKey() throws GeneralSecurityException, IOException {
        if (!preferences.edit().remove(CIPHERTEXT).remove(IV).commit()) {
            throw new IOException("Unable to clear provider credential");
        }
    }

    public synchronized boolean hasApiKey() {
        return preferences.contains(CIPHERTEXT) && preferences.contains(IV);
    }

    private SecretKey getOrCreateKey() throws GeneralSecurityException {
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        try {
            keyStore.load(null);
            Key existing = keyStore.getKey(KEY_ALIAS, null);
            if (existing instanceof SecretKey) return (SecretKey) existing;

            KeyGenerator generator = KeyGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .setRandomizedEncryptionRequired(true)
                    .build());
            return generator.generateKey();
        } catch (IOException e) {
            throw new GeneralSecurityException("Unable to access Android Keystore", e);
        } catch (Exception e) {
            if (e instanceof GeneralSecurityException) throw (GeneralSecurityException) e;
            throw new GeneralSecurityException("Unable to access Android Keystore", e);
        }
    }
}

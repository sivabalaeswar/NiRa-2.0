# Provider credential storage

NiRa stores the provider API key using `ProviderSecretStore` in the Android app module.

## Storage design

- Generate a non-exportable AES-256 key in Android Keystore.
- Encrypt the API key with AES/GCM/NoPadding and a fresh randomized IV for each save.
- Store only Base64-encoded ciphertext and IV in app-private SharedPreferences.
- Keep the key out of source code, provider configuration preferences, logs and UI after save.
- The app manifest disables Android backup; encrypted preferences must not be restored without the matching Keystore key.
- Removing the saved key removes the ciphertext and IV. The Keystore key may remain, but contains no user credential.

## Current UI

The NiRa home screen opens a dedicated provider settings screen. It validates the endpoint and model using the existing OpenAI-compatible URL rules, stores endpoint/model as non-secret preferences, and saves the API key through Android Keystore encryption.

## Security and verification limits

- The credential store has not yet been exercised on the Motorola Edge 60 Pro or another physical Android device.
- Android Keystore availability, device lock state, OS upgrade behavior and key invalidation need device testing.
- No API request is made by the settings screen. The provider adapter is still not wired to the chat composer.
- A blank API-key field keeps an existing key; the explicit remove action clears it.
- Do not log, display, export or include API keys in bug reports. The user should enter the key directly into NiRa on-device, never into ChatGPT chat.

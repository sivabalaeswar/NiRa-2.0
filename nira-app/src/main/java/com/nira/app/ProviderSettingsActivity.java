package com.nira.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.nira.app.provider.OpenAiCompatibleConfig;
import com.nira.app.security.ProviderSecretStore;

/** NiRa-owned screen for configuring an OpenAI-compatible provider. */
public final class ProviderSettingsActivity extends Activity {
    private static final String SETTINGS = "nira_provider_settings";
    private EditText endpoint;
    private EditText model;
    private EditText apiKey;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(22), dp(24), dp(22), dp(24));
        content.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("Provider settings");
        title.setTextColor(Color.rgb(28, 34, 48));
        title.setTextSize(24);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        content.addView(title);

        TextView note = new TextView(this);
        note.setText("Connect an OpenAI-compatible endpoint. Your API key is encrypted with Android Keystore and is never shown again after saving.");
        note.setTextColor(Color.rgb(112, 121, 139));
        note.setTextSize(14);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, -2);
        noteParams.topMargin = dp(8);
        content.addView(note, noteParams);

        endpoint = field("Chat completions endpoint URL");
        model = field("Model name");
        apiKey = field("API key (leave blank to keep saved key)");
        apiKey.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        android.content.SharedPreferences prefs = getSharedPreferences(SETTINGS, MODE_PRIVATE);
        endpoint.setText(prefs.getString("endpoint", "https://api.openai.com/v1/chat/completions"));
        model.setText(prefs.getString("model", ""));

        Button save = new Button(this);
        save.setText("Save securely");
        save.setAllCaps(false);
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(-1, dp(52));
        saveParams.topMargin = dp(20);
        content.addView(save, saveParams);
        save.setOnClickListener(v -> saveSettings());

        Button clear = new Button(this);
        clear.setText("Remove saved API key");
        clear.setAllCaps(false);
        content.addView(clear, new LinearLayout.LayoutParams(-1, dp(48)));
        clear.setOnClickListener(v -> clearKey());

        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        setContentView(scroll);
    }

    private EditText field(String hint) {
        TextView label = new TextView(this);
        label.setText(hint);
        label.setTextColor(Color.rgb(45, 53, 70));
        label.setTextSize(14);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(-1, -2);
        labelParams.topMargin = dp(18);
        ((LinearLayout) ((ScrollView) getWindow().getDecorView().findViewById(android.R.id.content)).getChildAt(0)).addView(label, labelParams);

        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setTextSize(15);
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        ((LinearLayout) ((ScrollView) getWindow().getDecorView().findViewById(android.R.id.content)).getChildAt(0)).addView(input,
                new LinearLayout.LayoutParams(-1, dp(50)));
        input.setHint(hint);
        return input;
    }

    private void saveSettings() {
        String url = endpoint.getText().toString().trim();
        String modelName = model.getText().toString().trim();
        String secret = apiKey.getText().toString();
        String error = new OpenAiCompatibleConfig(url, modelName, "validation-only", 60000).validate();
        if (error != null) {
            endpoint.setError(error);
            return;
        }
        try {
            ProviderSecretStore secrets = new ProviderSecretStore(this);
            if (!secret.trim().isEmpty()) secrets.saveApiKey(secret);
            else if (!secrets.hasApiKey()) {
                apiKey.setError("Enter an API key");
                return;
            }
            getSharedPreferences(SETTINGS, MODE_PRIVATE).edit()
                    .putString("endpoint", url)
                    .putString("model", modelName)
                    .apply();
            apiKey.setText("");
            Toast.makeText(this, "Provider settings saved securely", Toast.LENGTH_LONG).show();
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Could not save provider settings. Check device security storage.", Toast.LENGTH_LONG).show();
        }
    }

    private void clearKey() {
        try {
            new ProviderSecretStore(this).clearApiKey();
            Toast.makeText(this, "Saved API key removed", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Could not remove saved API key", Toast.LENGTH_LONG).show();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}

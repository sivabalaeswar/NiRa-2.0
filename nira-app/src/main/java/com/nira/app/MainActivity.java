package com.nira.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ai.nira.core.conversation.CancellationSignal;
import ai.nira.core.conversation.ChatResult;
import ai.nira.core.conversation.ChatTurn;
import ai.nira.core.conversation.ConversationCancelledException;
import ai.nira.core.conversation.ConversationEngine;
import ai.nira.core.conversation.ProviderException;
import ai.nira.core.conversation.StreamListener;
import ai.nira.core.identity.NiRaIdentity;
import com.nira.app.provider.OpenAiCompatibleConfig;
import com.nira.app.provider.OpenAiCompatibleProvider;
import com.nira.app.security.ProviderSecretStore;
import com.nira.app.memory.LocalMemoryStore;

/** Independent NiRa chat UI connected to NiRa's provider-neutral conversation engine. */
public final class MainActivity extends Activity {
    private static final int INK = Color.rgb(28, 34, 48);
    private static final int MUTED = Color.rgb(112, 121, 139);
    private static final int ACCENT = Color.rgb(75, 103, 210);
    private static final int SURFACE = Color.rgb(245, 247, 252);
    private static final String SETTINGS = "nira_provider_settings";
    private static final String SYSTEM_PROMPT =
            "You are NiRa, a private personal AI assistant controlled by the user. " +
            "Communicate naturally in Tamil, Tanglish, or English according to the user's message. " +
            "Be clear, practical, respectful, and honest about uncertainty. " +
            "Never claim to perform actions you have not performed. " +
            "Ask for explicit confirmation before any consequential external action. " +
            "Do not claim access to device data, files, sensors, or services unless a connected tool provides it.";

    private final List<ChatTurn> history = new ArrayList<>();
    private LocalMemoryStore memoryStore;
    private final ConversationEngine engine = new ConversationEngine();
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private LinearLayout messages;
    private ScrollView messageScroll;
    private EditText composer;
    private Button sendButton;
    private CancellationSignal activeCancellation;
    private boolean requestRunning;
    private boolean activityDestroyed;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        memoryStore = new LocalMemoryStore(this);
        setContentView(buildScreen());
        restoreHistory();
    }

    @Override protected void onDestroy() {
        activityDestroyed = true;
        CancellationSignal signal = activeCancellation;
        if (signal != null) signal.cancel();
        worker.shutdownNow();
        super.onDestroy();
    }

    private View buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(22), dp(18), dp(22), dp(16));

        TextView mark = new TextView(this);
        mark.setText("N");
        mark.setTextColor(Color.WHITE);
        mark.setTextSize(18);
        mark.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        mark.setGravity(Gravity.CENTER);
        GradientDrawable markBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{ACCENT, Color.rgb(111, 83, 190)});
        markBg.setCornerRadius(dp(15));
        mark.setBackground(markBg);
        header.addView(mark, new LinearLayout.LayoutParams(dp(44), dp(44)));

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(dp(12), 0, 0, 0);
        TextView name = text(NiRaIdentity.defaultProfile().getDisplayName(), 20, INK, true);
        TextView status = text("PRIVATE AI ASSISTANT", 10, MUTED, true);
        status.setLetterSpacing(0.12f);
        titles.addView(name);
        titles.addView(status);
        header.addView(titles, new LinearLayout.LayoutParams(0, -2, 1));

        Button memory = new Button(this);
        memory.setText("Memory");
        memory.setAllCaps(false);
        memory.setTextSize(11);
        header.addView(memory, new LinearLayout.LayoutParams(-2, dp(44)));
        memory.setOnClickListener(v -> startActivity(new Intent(this, MemoryActivity.class)));

        Button settings = new Button(this);
        settings.setText("Settings");
        settings.setAllCaps(false);
        settings.setTextSize(11);
        header.addView(settings, new LinearLayout.LayoutParams(-2, dp(44)));
        settings.setOnClickListener(v -> startActivity(new Intent(this, ProviderSettingsActivity.class)));
        root.addView(header);

        View line = new View(this);
        line.setBackgroundColor(Color.rgb(235, 238, 244));
        root.addView(line, new LinearLayout.LayoutParams(-1, dp(1)));

        messageScroll = new ScrollView(this);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(dp(20), dp(24), dp(20), dp(20));

        messages.addView(text("Vanakkam!", 28, INK, true));
        TextView intro = text("I'm NiRa. Your space, your assistant, your rules.", 15, MUTED, false);
        LinearLayout.LayoutParams introParams = new LinearLayout.LayoutParams(-1, -2);
        introParams.topMargin = dp(8);
        messages.addView(intro, introParams);

        TextView note = text("Set up your AI provider in Settings, then send a message to start chatting.", 14, INK, false);
        note.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable noteBg = new GradientDrawable();
        noteBg.setColor(SURFACE);
        noteBg.setCornerRadius(dp(16));
        note.setBackground(noteBg);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, -2);
        noteParams.topMargin = dp(24);
        messages.addView(note, noteParams);
        messageScroll.addView(messages, new ScrollView.LayoutParams(-1, -2));
        root.addView(messageScroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout inputArea = new LinearLayout(this);
        inputArea.setGravity(Gravity.CENTER_VERTICAL);
        inputArea.setPadding(dp(14), dp(12), dp(14), dp(14));
        inputArea.setBackgroundColor(Color.WHITE);

        composer = new EditText(this);
        composer.setSingleLine(true);
        composer.setTextSize(15);
        composer.setTextColor(INK);
        composer.setHintTextColor(MUTED);
        composer.setHint("Message NiRa...");
        composer.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(SURFACE);
        inputBg.setCornerRadius(dp(24));
        composer.setBackground(inputBg);
        inputArea.addView(composer, new LinearLayout.LayoutParams(0, dp(50), 1));

        sendButton = new Button(this);
        sendButton.setText("Send");
        sendButton.setTextColor(Color.WHITE);
        sendButton.setAllCaps(false);
        sendButton.setTextSize(14);
        sendButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        LinearLayout.LayoutParams sendParams = new LinearLayout.LayoutParams(dp(76), dp(50));
        sendParams.leftMargin = dp(8);
        inputArea.addView(sendButton, sendParams);
        sendButton.setOnClickListener(v -> sendOrCancel());
        root.addView(inputArea);
        return root;
    }

    private void sendOrCancel() {
        if (requestRunning) {
            CancellationSignal signal = activeCancellation;
            if (signal != null) signal.cancel();
            sendButton.setEnabled(false);
            sendButton.setText("Stopping");
            return;
        }
        String message = composer.getText().toString().trim();
        if (message.isEmpty()) return;

        OpenAiCompatibleConfig config;
        try {
            android.content.SharedPreferences prefs = getSharedPreferences(SETTINGS, MODE_PRIVATE);
            String endpoint = prefs.getString("endpoint", "https://api.openai.com/v1/chat/completions");
            String model = prefs.getString("model", "");
            String key = new ProviderSecretStore(this).readApiKey();
            if (model.trim().isEmpty() || key == null || key.trim().isEmpty()) {
                Toast.makeText(this, "Open Settings and save your provider model and API key first.", Toast.LENGTH_LONG).show();
                return;
            }
            config = new OpenAiCompatibleConfig(endpoint, model, key, 60000);
            String invalid = config.validate();
            if (invalid != null) {
                Toast.makeText(this, invalid, Toast.LENGTH_LONG).show();
                return;
            }
        } catch (Exception e) {
            Toast.makeText(this, "Could not read the saved provider configuration.", Toast.LENGTH_LONG).show();
            return;
        }

        composer.setText("");
        hideKeyboard();
        addBubble(message, true);
        TextView responseView = addBubble("NiRa is thinking…", false);
        history.add(new ChatTurn(ChatTurn.Role.USER, message));
        memoryStore.saveTurn(ChatTurn.Role.USER, message);
        boolean memorySaved = memoryStore.saveExplicitMemory(message);
        if (memorySaved) {
            Toast.makeText(this, "Saved to NiRa memory on this device", Toast.LENGTH_SHORT).show();
        }
        trimHistory();
        final String activeSystemPrompt = SYSTEM_PROMPT + memoryStore.buildMemoryContext()
                + (memorySaved ? "\\nThe latest user message explicitly requested saving a fact. Confirm that it is saved locally." : "");

        CancellationSignal cancellation = new CancellationSignal();
        activeCancellation = cancellation;
        requestRunning = true;
        sendButton.setText("Stop");
        composer.setEnabled(false);

        worker.execute(() -> {
            try {
                OpenAiCompatibleProvider provider = new OpenAiCompatibleProvider(config);
                ChatResult result = engine.respond(activeSystemPrompt, historySnapshotWithoutCurrentUser(),
                        message, provider, delta -> runOnUiThread(() -> {
                            if (!activityDestroyed && !cancellation.isCancelled()) {
                                responseView.setText(delta);
                                scrollToBottom();
                            }
                        }), cancellation);
                runOnUiThread(() -> {
                    if (activityDestroyed) return;
                    responseView.setText(result.getContent());
                    history.add(new ChatTurn(ChatTurn.Role.ASSISTANT, result.getContent()));
                    memoryStore.saveTurn(ChatTurn.Role.ASSISTANT, result.getContent());
                    trimHistory();
                    finishRequest(cancellation);
                    scrollToBottom();
                });
            } catch (ConversationCancelledException e) {
                runOnUiThread(() -> {
                    if (activityDestroyed) return;
                    responseView.setText("Response cancelled.");
                    finishRequest(cancellation);
                });
            } catch (ProviderException e) {
                runOnUiThread(() -> {
                    if (activityDestroyed) return;
                    responseView.setText("I couldn't get a response: " + e.getMessage());
                    finishRequest(cancellation);
                });
            } catch (RuntimeException e) {
                runOnUiThread(() -> {
                    if (activityDestroyed) return;
                    responseView.setText("Something went wrong while preparing the request.");
                    finishRequest(cancellation);
                });
            }
        });
    }

    private void restoreHistory() {
        history.clear();
        history.addAll(memoryStore.loadRecentTurns(20));
        for (ChatTurn turn : history) {
            addBubble(turn.getContent(), turn.getRole() == ChatTurn.Role.USER);
        }
    }

    private synchronized List<ChatTurn> historySnapshotWithoutCurrentUser() {
        List<ChatTurn> copy = new ArrayList<>(history);
        if (!copy.isEmpty() && copy.get(copy.size() - 1).getRole() == ChatTurn.Role.USER) {
            copy.remove(copy.size() - 1);
        }
        return copy;
    }

    private void finishRequest(CancellationSignal signal) {
        if (activeCancellation != signal) return;
        activeCancellation = null;
        requestRunning = false;
        composer.setEnabled(true);
        sendButton.setEnabled(true);
        sendButton.setText("Send");
    }

    private TextView addBubble(String value, boolean user) {
        TextView bubble = text(value, 15, user ? Color.WHITE : INK, false);
        bubble.setPadding(dp(15), dp(11), dp(15), dp(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(user ? ACCENT : SURFACE);
        bg.setCornerRadius(dp(17));
        bubble.setBackground(bg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                user ? -2 : -1, -2);
        params.gravity = user ? Gravity.END : Gravity.START;
        params.topMargin = dp(12);
        messages.addView(bubble, params);
        scrollToBottom();
        return bubble;
    }

    private void trimHistory() {
        while (history.size() > 20) history.remove(0);
    }

    private void scrollToBottom() {
        if (messageScroll != null) messageScroll.post(() -> messageScroll.fullScroll(View.FOCUS_DOWN));
    }

    private void hideKeyboard() {
        ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(composer.getWindowToken(), 0);
    }

    private TextView text(String value, float size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}

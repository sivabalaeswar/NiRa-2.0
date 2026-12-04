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
import android.view.WindowInsets;
import android.os.Build;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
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
import com.nira.app.character.CharacterAnimator;
import com.nira.app.character.CharacterSpec;
import com.nira.app.character.FilamentAvatarView;

/** Independent NiRa chat UI connected to NiRa's provider-neutral conversation engine. */
public final class MainActivity extends Activity {
    private static final int INK = Color.rgb(245, 241, 255);
    private static final int MUTED = Color.rgb(183, 171, 207);
    private static final int ACCENT = Color.rgb(164, 76, 242);
    private static final int SURFACE = Color.rgb(38, 27, 54);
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
    private FilamentAvatarView characterView;
    private PopupWindow sidebar;
    private CancellationSignal activeCancellation;
    private boolean requestRunning;
    private boolean activityDestroyed;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(14, 10, 23));
        getWindow().setNavigationBarColor(Color.rgb(14, 10, 23));
        getWindow().getDecorView().setSystemUiVisibility(0);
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
        root.setBackgroundColor(Color.rgb(14, 10, 23));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(14), dp(10), dp(14), dp(10));

        TextView menu = text("☰", 24, INK, true);
        menu.setGravity(Gravity.CENTER);
        header.addView(menu, new LinearLayout.LayoutParams(dp(44), dp(44)));
        menu.setOnClickListener(v -> showSidebar(menu));

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(dp(8), 0, 0, 0);
        titles.addView(text("NiRa ♡", 22, Color.rgb(232, 193, 255), true));
        titles.addView(text("YOUR PERSONAL AI COMPANION", 9, MUTED, true));
        header.addView(titles, new LinearLayout.LayoutParams(0, -2, 1));

        TextView settings = text("⚙", 22, INK, true);
        settings.setGravity(Gravity.CENTER);
        header.addView(settings, new LinearLayout.LayoutParams(dp(44), dp(44)));
        settings.setOnClickListener(v -> startActivity(new Intent(this, ProviderSettingsActivity.class)));
        root.addView(header);

        View line = new View(this);
        line.setBackgroundColor(Color.rgb(58, 39, 76));
        root.addView(line, new LinearLayout.LayoutParams(-1, dp(1)));

        LinearLayout hero = new LinearLayout(this);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        hero.setPadding(dp(10), dp(8), dp(12), dp(8));
        GradientDrawable heroBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(45, 23, 66), Color.rgb(25, 17, 40)});
        heroBg.setCornerRadius(dp(22));
        hero.setBackground(heroBg);
        LinearLayout.LayoutParams heroParams = new LinearLayout.LayoutParams(-1, dp(226));
        heroParams.setMargins(dp(12), dp(12), dp(12), dp(8));

        characterView = new FilamentAvatarView(this);
        characterView.setOutfit(CharacterSpec.Outfit.CASUAL);
        hero.addView(characterView, new LinearLayout.LayoutParams(dp(130), dp(218)));

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(dp(8), 0, 0, 0);
        info.addView(text("Vanakkam! ♡", 21, Color.WHITE, true));
        TextView intro = text("I'm NiRa.\nYour space, your assistant, your rules.", 13, MUTED, false);
        intro.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams introParams = new LinearLayout.LayoutParams(-1, -2);
        introParams.topMargin = dp(8);
        info.addView(intro, introParams);
        TextView ready = text("●  READY TO TALK", 10, Color.rgb(205, 143, 255), true);
        LinearLayout.LayoutParams readyParams = new LinearLayout.LayoutParams(-1, -2);
        readyParams.topMargin = dp(12);
        info.addView(ready, readyParams);
        hero.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(hero, heroParams);

        LinearLayout modes = new LinearLayout(this);
        modes.setGravity(Gravity.CENTER);
        modes.setPadding(dp(10), dp(2), dp(10), dp(8));
        String[] modeNames = {"Traditional", "Casual", "Modern", "Intimacy"};
        for (int i = 0; i < modeNames.length; i++) {
            final int index = i;
            TextView chip = text(modeNames[i], 10, Color.rgb(230, 212, 248), true);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(5), dp(9), dp(5), dp(9));
            GradientDrawable chipBg = new GradientDrawable();
            chipBg.setColor(Color.rgb(37, 25, 52));
            chipBg.setCornerRadius(dp(16));
            chipBg.setStroke(dp(1), Color.rgb(104, 62, 135));
            chip.setBackground(chipBg);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, dp(36), 1);
            cp.setMargins(dp(2), 0, dp(2), 0);
            modes.addView(chip, cp);
            chip.setOnClickListener(v -> {
                characterView.setOutfit(CharacterSpec.Outfit.fromIndex(index));
                Toast.makeText(this, modeNames[index] + " look selected", Toast.LENGTH_SHORT).show();
            });
        }
        root.addView(modes);

        messageScroll = new ScrollView(this);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(dp(18), dp(8), dp(18), dp(18));
        TextView note = text("I'm NiRa. Set up your AI provider in Settings, then send a message to start chatting.", 13, INK, false);
        note.setPadding(dp(15), dp(13), dp(15), dp(13));
        GradientDrawable noteBg = new GradientDrawable();
        noteBg.setColor(SURFACE);
        noteBg.setCornerRadius(dp(17));
        note.setBackground(noteBg);
        messages.addView(note);
        messageScroll.addView(messages, new ScrollView.LayoutParams(-1, -2));
        root.addView(messageScroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout inputArea = new LinearLayout(this);
        inputArea.setGravity(Gravity.CENTER_VERTICAL);
        inputArea.setPadding(dp(12), dp(10), dp(12), dp(10));
        inputArea.setMinimumHeight(dp(76));
        inputArea.setBackgroundColor(Color.rgb(18, 12, 29));

        composer = new EditText(this);
        composer.setSingleLine(true);
        composer.setTextSize(15);
        composer.setTextColor(INK);
        composer.setHintTextColor(MUTED);
        composer.setHint("Message NiRa...");
        composer.setPadding(dp(16), dp(11), dp(16), dp(11));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(Color.rgb(38, 27, 54));
        inputBg.setCornerRadius(dp(24));
        inputBg.setStroke(dp(1), Color.rgb(91, 59, 117));
        composer.setBackground(inputBg);
        composer.setMinHeight(dp(54));
        composer.setGravity(Gravity.CENTER_VERTICAL);
        inputArea.addView(composer, new LinearLayout.LayoutParams(0, dp(56), 1));

        sendButton = new Button(this);
        sendButton.setText("➤");
        sendButton.setTextColor(Color.WHITE);
        sendButton.setAllCaps(false);
        sendButton.setTextSize(18);
        sendButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        LinearLayout.LayoutParams sendParams = new LinearLayout.LayoutParams(dp(60), dp(56));
        sendParams.leftMargin = dp(8);
        inputArea.addView(sendButton, sendParams);
        sendButton.setOnClickListener(v -> sendOrCancel());
        root.addView(inputArea);

        // Android 15 enforces edge-to-edge for target SDK 35. Keep the header
        // below the status bar and the composer above the navigation bar.
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int topInset;
            int bottomInset;
            boolean imeVisible = false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                topInset = insets.getInsets(WindowInsets.Type.statusBars()).top;
                imeVisible = insets.isVisible(WindowInsets.Type.ime());
                bottomInset = imeVisible ? 0 : insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
            } else {
                topInset = insets.getSystemWindowInsetTop();
                bottomInset = insets.getSystemWindowInsetBottom();
            }
            view.setPadding(0, topInset, 0, 0);
            inputArea.setPadding(dp(12), dp(10), dp(12), dp(10) + (imeVisible ? 0 : bottomInset));
            return insets;
        });
        root.setFocusableInTouchMode(true);
        root.requestFocus();
        return root;
    }

    private void showSidebar(View anchor) {
        if (sidebar != null && sidebar.isShowing()) { sidebar.dismiss(); return; }
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(18), dp(18), dp(18), dp(18));
        panel.setBackgroundColor(Color.rgb(31, 20, 45));
        panel.addView(text("NiRa ♡", 22, Color.rgb(232, 193, 255), true));
        panel.addView(text("YOUR PRIVATE COMPANION", 9, MUTED, true));
        addMenuItem(panel, "Ask", () -> composer.requestFocus());
        addMenuItem(panel, "Tools", () -> Toast.makeText(this, "Tools module is coming next.", Toast.LENGTH_SHORT).show());
        addMenuItem(panel, "Memory", () -> startActivity(new Intent(this, MemoryActivity.class)));
        addMenuItem(panel, "Modules", () -> Toast.makeText(this, "Modules will be added one by one.", Toast.LENGTH_SHORT).show());
        addMenuItem(panel, "Settings", () -> startActivity(new Intent(this, ProviderSettingsActivity.class)));
        sidebar = new PopupWindow(panel, dp(260), -1, true);
        sidebar.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        sidebar.setOutsideTouchable(true);
        sidebar.setElevation(dp(16));
        sidebar.showAtLocation(getWindow().getDecorView(), Gravity.LEFT | Gravity.TOP, 0, dp(24));
    }

    private void addMenuItem(LinearLayout panel, String label, Runnable action) {
        TextView item = text("›   " + label, 16, INK, true);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(dp(8), dp(12), dp(8), dp(12));
        panel.addView(item, new LinearLayout.LayoutParams(-1, dp(48)));
        item.setOnClickListener(v -> {
            if (sidebar != null) sidebar.dismiss();
            action.run();
        });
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
                + (memorySaved ? "\nThe latest user message explicitly requested saving a fact. Confirm that it is saved locally." : "");

        CancellationSignal cancellation = new CancellationSignal();
        activeCancellation = cancellation;
        requestRunning = true;
        if (characterView != null) characterView.setActivity(CharacterAnimator.Activity.THINKING);
        sendButton.setText("Stop");
        composer.setEnabled(false);

        worker.execute(() -> {
            try {
                OpenAiCompatibleProvider provider = new OpenAiCompatibleProvider(config);
                ChatResult result = engine.respond(activeSystemPrompt, historySnapshotWithoutCurrentUser(),
                        message, provider, delta -> runOnUiThread(() -> {
                            if (!activityDestroyed && !cancellation.isCancelled()) {
                                responseView.setText(delta);
                                if (characterView != null) characterView.setActivity(CharacterAnimator.Activity.SPEAKING);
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
        if (characterView != null) characterView.setActivity(CharacterAnimator.Activity.IDLE);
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

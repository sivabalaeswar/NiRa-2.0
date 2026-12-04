package com.nira.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import ai.nira.core.identity.NiRaIdentity;

/**
 * First independent NiRa UI shell.
 *
 * This screen is intentionally a native Android implementation, not a copy of the
 * upstream Your Friend screens. Chat/provider wiring will be added behind NiRa-owned
 * core contracts in later steps.
 */
public final class MainActivity extends Activity {
    private static final int INK = Color.rgb(28, 34, 48);
    private static final int MUTED = Color.rgb(112, 121, 139);
    private static final int ACCENT = Color.rgb(75, 103, 210);
    private static final int SURFACE = Color.rgb(245, 247, 252);
    private LinearLayout messages;
    private EditText composer;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        setContentView(buildScreen());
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
        GradientDrawable markBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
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

        Button settings = new Button(this);
        settings.setText("Settings");
        settings.setAllCaps(false);
        settings.setTextSize(12);
        header.addView(settings, new LinearLayout.LayoutParams(-2, dp(44)));
        settings.setOnClickListener(v -> startActivity(new Intent(this, ProviderSettingsActivity.class)));
        root.addView(header);

        View line = new View(this);
        line.setBackgroundColor(Color.rgb(235, 238, 244));
        root.addView(line, new LinearLayout.LayoutParams(-1, dp(1)));

        ScrollView scroll = new ScrollView(this);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(dp(20), dp(24), dp(20), dp(20));

        TextView welcome = text("Vanakkam!", 28, INK, true);
        messages.addView(welcome);
        TextView intro = text("I'm NiRa. Your space, your assistant, your rules.", 15, MUTED, false);
        LinearLayout.LayoutParams introParams = new LinearLayout.LayoutParams(-1, -2);
        introParams.topMargin = dp(8);
        messages.addView(intro, introParams);

        TextView note = text("Set up your AI provider from Settings. Chat connection is the next step.", 14, INK, false);
        note.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable noteBg = new GradientDrawable();
        noteBg.setColor(SURFACE);
        noteBg.setCornerRadius(dp(16));
        note.setBackground(noteBg);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, -2);
        noteParams.topMargin = dp(24);
        messages.addView(note, noteParams);
        scroll.addView(messages, new ScrollView.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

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

        Button send = new Button(this);
        send.setText("Send");
        send.setTextColor(Color.WHITE);
        send.setAllCaps(false);
        send.setTextSize(14);
        send.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        LinearLayout.LayoutParams sendParams = new LinearLayout.LayoutParams(dp(76), dp(50));
        sendParams.leftMargin = dp(8);
        inputArea.addView(send, sendParams);
        send.setOnClickListener(v -> appendDraft());
        root.addView(inputArea);
        return root;
    }

    private void appendDraft() {
        String value = composer.getText().toString().trim();
        if (value.isEmpty()) return;
        TextView bubble = text(value, 15, Color.WHITE, false);
        bubble.setPadding(dp(15), dp(11), dp(15), dp(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ACCENT);
        bg.setCornerRadius(dp(17));
        bubble.setBackground(bg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                -2, -2, 0);
        params.gravity = Gravity.END;
        params.topMargin = dp(12);
        messages.addView(bubble, params);
        composer.setText("");
        ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(composer.getWindowToken(), 0);
        // No model request is sent yet: provider/engine wiring is deliberately pending.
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

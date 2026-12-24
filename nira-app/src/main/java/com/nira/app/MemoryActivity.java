package com.nira.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.nira.app.memory.LocalMemoryStore;

import java.util.List;

/** Lets the user inspect and delete locally saved NiRa memories. */
public final class MemoryActivity extends Activity {
    private LocalMemoryStore store;
    private LinearLayout list;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        store = new LocalMemoryStore(this);
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(22), dp(20), dp(20));
        root.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("NiRa memory");
        title.setTextSize(24);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setTextColor(Color.rgb(28, 34, 48));
        root.addView(title);

        TextView note = new TextView(this);
        note.setText("Only facts you explicitly ask NiRa to remember are saved here. Stored on this device.");
        note.setTextSize(14);
        note.setTextColor(Color.rgb(112, 121, 139));
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, -2);
        noteParams.topMargin = dp(8);
        root.addView(note, noteParams);

        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(-1, 0, 1);
        scrollParams.topMargin = dp(18);
        root.addView(scroll, scrollParams);

        Button close = new Button(this);
        close.setText("Back to NiRa");
        close.setAllCaps(false);
        root.addView(close, new LinearLayout.LayoutParams(-1, dp(48)));
        close.setOnClickListener(v -> finish());
        setContentView(root);
        refresh();
    }

    private void refresh() {
        list.removeAllViews();
        List<String> memories = store.loadMemories();
        if (memories.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No saved memories yet.");
            empty.setTextSize(15);
            empty.setTextColor(Color.rgb(112, 121, 139));
            list.addView(empty);
            return;
        }
        for (String memory : memories) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.setBackgroundColor(Color.rgb(245, 247, 252));
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
            cardParams.bottomMargin = dp(10);
            list.addView(card, cardParams);

            TextView content = new TextView(this);
            content.setText(memory);
            content.setTextSize(15);
            content.setTextColor(Color.rgb(28, 34, 48));
            card.addView(content);

            Button delete = new Button(this);
            delete.setText("Delete memory");
            delete.setAllCaps(false);
            LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(-2, dp(44));
            deleteParams.gravity = Gravity.END;
            deleteParams.topMargin = dp(6);
            card.addView(delete, deleteParams);
            delete.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("Delete this memory?")
                    .setMessage("NiRa will no longer use this saved fact.")
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                    .setPositiveButton("Delete", (dialog, which) -> {
                        store.deleteMemory(memory);
                        refresh();
                    }).show());
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}

package com.nira.app.memory;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ai.nira.core.conversation.ChatTurn;

/** Private on-device SQLite storage for chat history and user-approved memories. */
public final class LocalMemoryStore extends SQLiteOpenHelper {
    private static final String DB_NAME = "nira_private_memory.db";
    private static final int DB_VERSION = 1;

    public LocalMemoryStore(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
        setWriteAheadLoggingEnabled(true);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE conversation_turns (id INTEGER PRIMARY KEY AUTOINCREMENT, role TEXT NOT NULL, content TEXT NOT NULL, created_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE memories (id INTEGER PRIMARY KEY AUTOINCREMENT, content TEXT NOT NULL UNIQUE, created_at INTEGER NOT NULL)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Future schema changes must use explicit, non-destructive migrations.
    }

    public synchronized void saveTurn(ChatTurn.Role role, String content) {
        if (role == null || content == null || content.trim().isEmpty()) return;
        ContentValues values = new ContentValues();
        values.put("role", role.name());
        values.put("content", content);
        values.put("created_at", System.currentTimeMillis());
        getWritableDatabase().insert("conversation_turns", null, values);
    }

    public synchronized List<ChatTurn> loadRecentTurns(int limit) {
        List<ChatTurn> result = new ArrayList<>();
        Cursor cursor = getReadableDatabase().query("conversation_turns",
                new String[]{"role", "content"}, null, null, null, null,
                "id DESC", String.valueOf(Math.max(1, Math.min(limit, 100))));
        try {
            while (cursor.moveToNext()) {
                try {
                    ChatTurn.Role role = ChatTurn.Role.valueOf(cursor.getString(0));
                    result.add(new ChatTurn(role, cursor.getString(1)));
                } catch (IllegalArgumentException ignored) {
                    // Skip records from an unknown future role rather than failing startup.
                }
            }
        } finally {
            cursor.close();
        }
        Collections.reverse(result);
        return result;
    }

    public synchronized boolean saveExplicitMemory(String userMessage) {
        String fact = ExplicitMemoryParser.extract(userMessage);
        if (fact == null) return false;
        ContentValues values = new ContentValues();
        values.put("content", fact);
        values.put("created_at", System.currentTimeMillis());
        long id = getWritableDatabase().insertWithOnConflict(
                "memories", null, values, SQLiteDatabase.CONFLICT_IGNORE);
        return id != -1;
    }

    public synchronized List<String> loadMemories() {
        List<String> result = new ArrayList<>();
        Cursor cursor = getReadableDatabase().query("memories",
                new String[]{"content"}, null, null, null, null, "id DESC", "100");
        try {
            while (cursor.moveToNext()) result.add(cursor.getString(0));
        } finally {
            cursor.close();
        }
        return result;
    }

    public synchronized boolean deleteMemory(String content) {
        return getWritableDatabase().delete("memories", "content = ?", new String[]{content}) > 0;
    }

    public synchronized String buildMemoryContext() {
        List<String> memories = loadMemories();
        if (memories.isEmpty()) return "";
        StringBuilder context = new StringBuilder();
        context.append("\\n\\nUser-approved saved memories (private local device storage):");
        for (String memory : memories) context.append("\\n- ").append(memory);
        context.append("\\nUse these as context when relevant. Do not claim a new fact was saved unless the app confirms it.");
        return context.toString();
    }
}

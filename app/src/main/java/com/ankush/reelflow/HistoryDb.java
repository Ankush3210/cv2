package com.ankush.reelflow;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;

public class HistoryDb extends SQLiteOpenHelper {
    public HistoryDb(Context c) { super(c, "reelflow.db", null, 1); }
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE recent (uri TEXT PRIMARY KEY, title TEXT NOT NULL, played_at INTEGER NOT NULL, position_ms INTEGER NOT NULL DEFAULT 0)");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { }
    public void save(String uri, String title, long position) {
        ContentValues v = new ContentValues();
        v.put("uri", uri); v.put("title", title); v.put("played_at", System.currentTimeMillis()); v.put("position_ms", position);
        getWritableDatabase().insertWithOnConflict("recent", null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }
    public long position(String uri) {
        try (android.database.Cursor c = getReadableDatabase().rawQuery("SELECT position_ms FROM recent WHERE uri=?", new String[]{uri})) {
            return c.moveToFirst() ? c.getLong(0) : 0L;
        }
    }
}

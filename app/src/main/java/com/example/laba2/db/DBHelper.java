package com.example.laba2.db;

import android.content.Context;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteDatabase;
import android.content.ContentValues;
import android.database.Cursor;
import android.util.Log;

import com.example.laba2.Task;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {
    private static final String TAG = "DBHelper";
    private static final String DB_NAME = "tasks_db";
    private static final int DB_VERSION = 1;

    public static final String TABLE = "tasks";
    public static final String COL_ID = "_id";
    public static final String COL_TITLE = "title";
    public static final String COL_DESC = "description";
    public static final String COL_DONE = "done";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + "(" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_TITLE + " TEXT NOT NULL, " +
                    COL_DESC + " TEXT, " +
                    COL_DONE + " INTEGER DEFAULT 0" +
                    ");";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    public long addTask(String title, String desc) throws Exception {
        SQLiteDatabase db = this.getWritableDatabase();
        long id = -1;
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE, title);
        cv.put(COL_DESC, desc);
        try {
            id = db.insertOrThrow(TABLE, null, cv);
        } catch (Exception e) {
            Log.e(TAG, "addTask error", e);
            throw e;
        } finally {
            // db.close();
        }
        return id;
    }


    public List<Task> getAllTasks() {
        List<Task> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.query(TABLE, null, null, null, null, null, COL_ID + " DESC");
            if (c != null && c.moveToFirst()) {
                do {
                    long id = c.getLong(c.getColumnIndexOrThrow(COL_ID));
                    String title = c.getString(c.getColumnIndexOrThrow(COL_TITLE));
                    String desc = c.getString(c.getColumnIndexOrThrow(COL_DESC));
                    int done = c.getInt(c.getColumnIndexOrThrow(COL_DONE));
                    list.add(new Task(id, title, desc, done == 1));
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "getAllTasks error", e);
        } finally {
            if (c != null) c.close();
        }
        return list;
    }


    public boolean updateTaskStatus(long id, boolean done) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_DONE, done ? 1 : 0);
        int rows = 0;
        try {
            rows = db.update(TABLE, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
        } catch (Exception e) {
            Log.e(TAG, "updateTaskStatus error", e);
        }
        return rows > 0;
    }

    public boolean deleteTask(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = 0;
        try {
            rows = db.delete(TABLE, COL_ID + "=?", new String[]{String.valueOf(id)});
        } catch (Exception e) {
            Log.e(TAG, "deleteTask error", e);
        }
        return rows > 0;
    }
}

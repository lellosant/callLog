package com.lellosant.registrochiamate;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.provider.CallLog;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "CallLogDB";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_CALLS = "calls";
    private static final String KEY_ID = "id";
    private static final String KEY_NUMBER = "number";
    private static final String KEY_NAME = "name";
    private static final String KEY_TYPE = "type";
    private static final String KEY_DATE = "date";
    private static final String KEY_DURATION = "duration";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_CALLS + "("
                + KEY_ID + " INTEGER PRIMARY KEY," // We use the CallLog.Calls._ID as primary key to avoid duplicates
                + KEY_NUMBER + " TEXT,"
                + KEY_NAME + " TEXT,"
                + KEY_TYPE + " INTEGER,"
                + KEY_DATE + " INTEGER,"
                + KEY_DURATION + " INTEGER"
                + ")";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CALLS);
        onCreate(db);
    }

    public void insertOrUpdateCall(int id, String number, String name, int type, long date, int duration) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_ID, id);
        values.put(KEY_NUMBER, number);
        values.put(KEY_NAME, name);
        values.put(KEY_TYPE, type);
        values.put(KEY_DATE, date);
        values.put(KEY_DURATION, duration);

        db.insertWithOnConflict(TABLE_CALLS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public List<CallRecord> getAllCalls() {
        List<CallRecord> callList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_CALLS + " ORDER BY " + KEY_DATE + " DESC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                CallRecord call = new CallRecord(
                        cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_NUMBER)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAME)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(KEY_TYPE)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(KEY_DATE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(KEY_DURATION))
                );
                callList.add(call);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return callList;
    }

    public static void syncCallLogs(Context context) {
        try {
            if (context.checkSelfPermission(android.Manifest.permission.READ_CALL_LOG) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                return;
            }

            DatabaseHelper dbHelper = new DatabaseHelper(context);
            
            String[] projection = {
                    CallLog.Calls._ID,
                    CallLog.Calls.NUMBER,
                    CallLog.Calls.CACHED_NAME,
                    CallLog.Calls.TYPE,
                    CallLog.Calls.DATE,
                    CallLog.Calls.DURATION
            };

            Cursor cursor = context.getContentResolver().query(
                    CallLog.Calls.CONTENT_URI,
                    projection,
                    null,
                    null,
                    CallLog.Calls.DATE + " DESC" // Get newest first
            );

            if (cursor != null) {
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(CallLog.Calls._ID));
                    String number = cursor.getString(cursor.getColumnIndexOrThrow(CallLog.Calls.NUMBER));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME));
                    int type = cursor.getInt(cursor.getColumnIndexOrThrow(CallLog.Calls.TYPE));
                    long date = cursor.getLong(cursor.getColumnIndexOrThrow(CallLog.Calls.DATE));
                    int duration = cursor.getInt(cursor.getColumnIndexOrThrow(CallLog.Calls.DURATION));

                    dbHelper.insertOrUpdateCall(id, number, name, type, date, duration);
                }
                cursor.close();
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error syncing call logs", e);
        }
    }
}

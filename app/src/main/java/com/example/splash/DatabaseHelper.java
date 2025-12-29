package com.example.splash;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "UserDB.db";
    private static final int DATABASE_VERSION = 21;  // زد الرقم ده لو عايز تمسح الداتابيز القديمة

    // Users table
    public static final String TABLE_USERS = "users";
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_EMAIL = "email";
    public static final String COL_PHONE = "phone";
    public static final String COL_PASSWORD = "password";
    public static final String COL_ROLE = "role";

    // Properties table
    public static final String TABLE_PROPERTIES = "properties";
    public static final String COL_PROP_ID = "prop_id";
    public static final String COL_TITLE = "title";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_PRICE = "price";
    public static final String COL_LOCATION = "location";
    public static final String COL_GOVERNORATE = "governorate";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Users table
        String createUsers = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT, " +
                COL_EMAIL + " TEXT UNIQUE, " +
                COL_PHONE + " TEXT, " +
                COL_PASSWORD + " TEXT, " +
                COL_ROLE + " TEXT DEFAULT 'user')";
        db.execSQL(createUsers);

        // Default boss account
        db.execSQL("INSERT INTO " + TABLE_USERS +
                "(" + COL_NAME + "," + COL_EMAIL + "," + COL_PHONE + "," + COL_PASSWORD + "," + COL_ROLE + ") VALUES " +
                "('Admin Boss','boss@admin.com','0000000000','1234','boss')");

        // Properties table
        String createProperties = "CREATE TABLE " + TABLE_PROPERTIES + " (" +
                COL_PROP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE + " TEXT, " +
                COL_DESCRIPTION + " TEXT, " +
                COL_PRICE + " TEXT, " +
                COL_LOCATION + " TEXT, " +
                COL_GOVERNORATE + " TEXT)";
        db.execSQL(createProperties);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROPERTIES);
        onCreate(db);
    }

    // Add property
    public long addProperty(String title, String description, String price, String location, String governorate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_PRICE, price);
        values.put(COL_LOCATION, location);
        values.put(COL_GOVERNORATE, governorate);
        long id = db.insert(TABLE_PROPERTIES, null, values);
        db.close();
        return id;
    }

    // Update property
    public boolean updateProperty(long id, String title, String description, String price, String location, String governorate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_PRICE, price);
        values.put(COL_LOCATION, location);
        values.put(COL_GOVERNORATE, governorate);
        int rows = db.update(TABLE_PROPERTIES, values, COL_PROP_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    // Delete property
    public boolean deleteProperty(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_PROPERTIES, COL_PROP_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    // Get all properties
    public Cursor getAllProperties() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_PROPERTIES, null, null, null, null, null, null);
    }
}
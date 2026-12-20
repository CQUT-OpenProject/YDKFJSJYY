package com.example.campusdirectory;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite database helper for Chapter 17 (User Information Management):
 * demonstrates SQLiteOpenHelper creation (onCreate / onUpgrade) and CRUD operations
 * (insert, query, update, delete) plus login authentication.
 *
 * Note: Storing plaintext passwords is for classroom demonstration of Chapter 17.4 only.
 * Production applications should store salted password hashes instead.
 */
final class UserStore extends SQLiteOpenHelper {
    static final String DB_NAME = "users.db";
    static final int DB_VERSION = 1;
    static final String TABLE = "users";

    private static final String[] COLUMNS = {
            "_id", "username", "password", "role", "phone", "email", "created_at"
    };

    UserStore(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL UNIQUE, "
                + "password TEXT NOT NULL, "
                + "role TEXT NOT NULL, "
                + "phone TEXT NOT NULL DEFAULT '', "
                + "email TEXT NOT NULL DEFAULT '', "
                + "created_at INTEGER NOT NULL)");

        long now = System.currentTimeMillis();
        insertInternal(db, "demo", "123456", "学生", "010-5550-0001", "demo@campus.edu", now);
        insertInternal(db, "teacher", "123456", "教师", "010-5550-0002", "teacher@campus.edu", now + 1);
        insertInternal(db, "admin", "123456", "管理员", "010-5550-0000", "admin@campus.edu", now + 2);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 initial schema; add ALTER TABLE migrations here when DB_VERSION increases.
    }

    long insert(String username, String password, String role, String phone, String email) {
        return insertInternal(getWritableDatabase(),
                username, password, role, phone, email, System.currentTimeMillis());
    }

    private static long insertInternal(SQLiteDatabase db, String username, String password,
                                       String role, String phone, String email, long createdAt) {
        ContentValues values = toValues(username, password, role, phone, email);
        values.put("created_at", createdAt);
        return db.insert(TABLE, null, values);
    }

    List<UserAccount> query(String keyword, String roleFilter) {
        List<String> clauses = new ArrayList<>();
        List<String> args = new ArrayList<>();

        String trimmed = keyword == null ? "" : keyword.trim();
        if (!trimmed.isEmpty()) {
            String like = "%" + trimmed + "%";
            clauses.add("(username LIKE ? OR role LIKE ? OR phone LIKE ? OR email LIKE ?)");
            args.add(like);
            args.add(like);
            args.add(like);
            args.add(like);
        }
        if (roleFilter != null && !roleFilter.isEmpty()) {
            clauses.add("role = ?");
            args.add(roleFilter);
        }

        String selection = clauses.isEmpty() ? null : String.join(" AND ", clauses);
        String[] selectionArgs = args.isEmpty() ? null : args.toArray(new String[0]);

        List<UserAccount> users = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(
                TABLE, COLUMNS, selection, selectionArgs, null, null, "_id DESC")) {
            while (cursor.moveToNext()) {
                users.add(readUser(cursor));
            }
        }
        return users;
    }

    UserAccount findById(long id) {
        try (Cursor cursor = getReadableDatabase().query(
                TABLE, COLUMNS, "_id = ?", new String[]{Long.toString(id)},
                null, null, null)) {
            return cursor.moveToFirst() ? readUser(cursor) : null;
        }
    }

    boolean existsByUsername(String username, long excludeId) {
        try (Cursor cursor = getReadableDatabase().query(
                TABLE, new String[]{"_id"}, "username = ? AND _id != ?",
                new String[]{username, Long.toString(excludeId)},
                null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    UserAccount authenticate(String username, String password) {
        try (Cursor cursor = getReadableDatabase().query(
                TABLE, COLUMNS, "username = ? AND password = ?",
                new String[]{username, password}, null, null, null)) {
            return cursor.moveToFirst() ? readUser(cursor) : null;
        }
    }

    boolean update(long id, String username, String password, String role, String phone, String email) {
        ContentValues values = toValues(username, password, role, phone, email);
        return getWritableDatabase().update(
                TABLE, values, "_id = ?", new String[]{Long.toString(id)}) == 1;
    }

    boolean delete(long id) {
        return getWritableDatabase().delete(
                TABLE, "_id = ?", new String[]{Long.toString(id)}) == 1;
    }

    int count() {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + TABLE, null)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    private static ContentValues toValues(String username, String password,
                                          String role, String phone, String email) {
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("password", password);
        values.put("role", role);
        values.put("phone", phone == null ? "" : phone);
        values.put("email", email == null ? "" : email);
        return values;
    }

    private static UserAccount readUser(Cursor cursor) {
        return new UserAccount(
                cursor.getLong(0),
                cursor.getString(1),
                cursor.getString(2),
                cursor.getString(3),
                cursor.getString(4),
                cursor.getString(5),
                cursor.getLong(6)
        );
    }
}

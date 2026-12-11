package com.example.campusdirectory;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

final class ContactStore extends SQLiteOpenHelper {
    private static final String TABLE = "contacts";
    private static final String[] COLUMNS = {"_id", "name", "phone", "group_code", "homepage"};

    ContactStore(Context context) {
        super(context, "campus_directory.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL("CREATE TABLE contacts ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, phone TEXT NOT NULL, "
                + "group_code TEXT NOT NULL, homepage TEXT NOT NULL)");
        insert(database, "许言", "010-5550-0101", ContactGroup.CLASSMATES, "");
        insert(database, "林禾", "010-5550-0102", ContactGroup.COMMITTEE, "");
        insert(database, "陈知行", "010-5550-0103", ContactGroup.LECTURERS, "https://example.org/");
        insert(database, "周晴", "010-5550-0104", ContactGroup.ADVISORS, "");
        insert(database, "教务值班室", "010-5550-0105", ContactGroup.ACADEMICS, "");
        insert(database, "图书馆服务台", "010-5550-0106", ContactGroup.LIBRARY, "https://example.org/");
        insert(database, "校医务室", "010-5550-0107", ContactGroup.CLINIC, "");
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
        throw new IllegalStateException("Missing contacts migration: " + oldVersion + " to " + newVersion);
    }

    List<Contact> list(ContactGroup group) {
        List<Contact> contacts = new ArrayList<>();
        String selection = group == null ? null : "group_code = ?";
        String[] args = group == null ? null : new String[]{group.name()};
        try (Cursor cursor = getReadableDatabase().query(TABLE, COLUMNS, selection, args,
                null, null, "_id DESC")) {
            while (cursor.moveToNext()) {
                contacts.add(readContact(cursor));
            }
        }
        return contacts;
    }

    private static Contact readContact(Cursor cursor) {
        return new Contact(cursor.getLong(0), cursor.getString(1), cursor.getString(2),
                ContactGroup.valueOf(cursor.getString(3)), cursor.getString(4));
    }

    Contact find(long id) {
        try (Cursor cursor = getReadableDatabase().query(TABLE, COLUMNS, "_id = ?",
                new String[]{Long.toString(id)}, null, null, null)) {
            return cursor.moveToFirst() ? readContact(cursor) : null;
        }
    }

    void add(String name, String phone, ContactGroup group, String homepage) {
        insert(getWritableDatabase(), name, phone, group, homepage);
    }

    boolean update(long id, String name, String phone, ContactGroup group, String homepage) {
        return getWritableDatabase().update(TABLE, values(name, phone, group, homepage),
                "_id = ?", new String[]{Long.toString(id)}) == 1;
    }

    void delete(long id) {
        getWritableDatabase().delete(TABLE, "_id = ?", new String[]{Long.toString(id)});
    }

    private static void insert(SQLiteDatabase database, String name, String phone,
                               ContactGroup group, String homepage) {
        database.insertOrThrow(TABLE, null, values(name, phone, group, homepage));
    }

    private static ContentValues values(String name, String phone, ContactGroup group, String homepage) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("phone", phone);
        values.put("group_code", group.name());
        values.put("homepage", homepage);
        return values;
    }
}

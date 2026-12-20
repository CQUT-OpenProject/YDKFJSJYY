package com.example.campusdirectory;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SharedPreferences helper for password-free login (remember password & auto login)
 * and one-time memo seeding flag.
 *
 * Note: Storing plaintext passwords in SharedPreferences is for classroom demonstration
 * of Chapter 16.2 only. Production applications should use tokens or encrypted storage.
 */
final class LoginPrefs {
    private static final String PREF_NAME = "login_prefs";
    private static final String KEY_REMEMBER = "remember_password";
    private static final String KEY_AUTO_LOGIN = "auto_login";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_ROLE = "role";
    private static final String KEY_MEMO_SEEDED = "memo_seeded";

    private final SharedPreferences prefs;

    LoginPrefs(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    boolean isRememberPassword() {
        return prefs.getBoolean(KEY_REMEMBER, false);
    }

    boolean isAutoLogin() {
        return prefs.getBoolean(KEY_AUTO_LOGIN, false);
    }

    String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    String getPassword() {
        return prefs.getString(KEY_PASSWORD, "");
    }

    String getRole() {
        return prefs.getString(KEY_ROLE, "");
    }

    void saveCredentials(String username, String password, String role, boolean autoLogin) {
        prefs.edit()
                .putBoolean(KEY_REMEMBER, true)
                .putBoolean(KEY_AUTO_LOGIN, autoLogin)
                .putString(KEY_USERNAME, username)
                .putString(KEY_PASSWORD, password)
                .putString(KEY_ROLE, role)
                .apply();
    }

    void clearCredentials() {
        prefs.edit()
                .putBoolean(KEY_REMEMBER, false)
                .putBoolean(KEY_AUTO_LOGIN, false)
                .remove(KEY_USERNAME)
                .remove(KEY_PASSWORD)
                .remove(KEY_ROLE)
                .apply();
    }

    void disableAutoLogin() {
        prefs.edit().putBoolean(KEY_AUTO_LOGIN, false).apply();
    }

    boolean isMemoSeeded() {
        return prefs.getBoolean(KEY_MEMO_SEEDED, false);
    }

    void markMemoSeeded() {
        prefs.edit().putBoolean(KEY_MEMO_SEEDED, true).apply();
    }
}

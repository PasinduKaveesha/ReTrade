package lk.jiat.v1.retradeadmin.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME =
            "ReTradeAdminSession";
    private static final String KEY_IS_LOGGED_IN =
            "isLoggedIn";
    private static final String KEY_ADMIN_EMAIL =
            "adminEmail";

    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(
                PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void saveSession(String email) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_ADMIN_EMAIL, email);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(
                KEY_IS_LOGGED_IN, false);
    }

    public String getAdminEmail() {
        return prefs.getString(KEY_ADMIN_EMAIL, "");
    }

    public void clearSession() {
        editor.clear();
        editor.apply();
    }
}
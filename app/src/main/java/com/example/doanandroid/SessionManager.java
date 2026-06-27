package com.example.doanandroid;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "ElectroMarketSession";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_FULLNAME = "fullname";
    
    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void createLoginSession(String username, String fullname) {
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_FULLNAME, fullname);
        editor.commit();
    }

    public String getUsername() {
        return pref.getString(KEY_USERNAME, "guest"); // default to guest if not found
    }

    public String getFullname() {
        return pref.getString(KEY_FULLNAME, "Khách");
    }

    public void logoutUser() {
        editor.clear();
        editor.commit();
    }
}

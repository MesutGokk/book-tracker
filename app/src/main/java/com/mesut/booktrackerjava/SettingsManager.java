package com.mesut.booktrackerjava;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Manages persistent user preferences using SharedPreferences.
 * Stores the "Show only unread" filter state.
 */
public class SettingsManager {

    private static final String PREFS_NAME = "book_tracker_prefs";
    private static final String KEY_SHOW_ONLY_UNREAD = "show_only_unread";

    private final SharedPreferences sharedPreferences;

    /**
     * Initializes the SettingsManager.
     *
     * @param context Application or Activity context.
     */
    public SettingsManager(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Retrieves whether only unread books should be shown.
     *
     * @return true if only unread books should be displayed, false otherwise.
     */
    public boolean isShowOnlyUnread() {
        return sharedPreferences.getBoolean(KEY_SHOW_ONLY_UNREAD, false);
    }

    /**
     * Saves the "Show only unread" filter preference.
     *
     * @param showOnlyUnread true to show only unread books.
     */
    public void setShowOnlyUnread(boolean showOnlyUnread) {
        sharedPreferences.edit().putBoolean(KEY_SHOW_ONLY_UNREAD, showOnlyUnread).apply();
    }
}

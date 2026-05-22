package com.kitaabghar.utils

import android.content.Context
import android.content.SharedPreferences

class SharedPreferenceHelper(context: Context) {
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences("KitaabGhar", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_PROFILE_PICTURE = "user_profile_picture"
    }

    fun setLoggedIn(userId: Int, name: String, email: String) {
        sharedPreferences.edit().apply {
            putInt(KEY_USER_ID, userId)
            putString(KEY_USER_NAME, name)
            putString(KEY_USER_EMAIL, email)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }

    fun isLoggedIn(): Boolean {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun getUserId(): Int {
        return sharedPreferences.getInt(KEY_USER_ID, -1)
    }

    fun getUserName(): String? {
        return sharedPreferences.getString(KEY_USER_NAME, null)
    }

    fun getUserEmail(): String? {
        return sharedPreferences.getString(KEY_USER_EMAIL, null)
    }

    fun setUserName(newName: String) {
        sharedPreferences.edit().apply {
            putString(KEY_USER_NAME, newName)
            apply()
        }
    }

    fun setUserProfilePicture(picturePath: String?) {
        sharedPreferences.edit().apply {
            if (picturePath != null) {
                putString(KEY_USER_PROFILE_PICTURE, picturePath)
            } else {
                remove(KEY_USER_PROFILE_PICTURE)
            }
            apply()
        }
    }

    fun getUserProfilePicture(): String? {
        return sharedPreferences.getString(KEY_USER_PROFILE_PICTURE, null)
    }

    fun logout() {
        sharedPreferences.edit().apply {
            clear()
            apply()
        }
    }
}

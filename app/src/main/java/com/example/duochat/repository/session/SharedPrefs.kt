package com.example.duochat.repository.session

import android.content.SharedPreferences
import com.example.duochat.repository.SessionRepository
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit

@Singleton
class SharedPrefs @Inject constructor(
    private val sharedPrefs: SharedPreferences
): SessionRepository {
    override fun getUid(): String? = sharedPrefs.getString(KEY_UID, null)

    override fun saveUid(uid: String) {
        sharedPrefs.edit {
            putString(KEY_UID, uid)
        }
    }

    override fun hasUid(): Boolean = sharedPrefs.contains(KEY_UID)

    override fun clearUid() {
        sharedPrefs.edit {
            remove(KEY_UID)
        }
    }

    private companion object {
        const val KEY_UID = "user_uid"
    }
}
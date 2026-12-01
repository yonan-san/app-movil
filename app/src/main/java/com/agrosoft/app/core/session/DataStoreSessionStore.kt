package com.agrosoft.app.core.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.agrosoft.app.core.network.AgrosoftJson
import kotlinx.coroutines.flow.first

private val Context.sessionDataStore by preferencesDataStore(name = "session")

/** Guarda la sesión en DataStore con el token cifrado. */
class DataStoreSessionStore(context: Context, private val cipher: TokenCipher) : SessionStore {

    private val dataStore = context.applicationContext.sessionDataStore

    override suspend fun read(): StoredSession? {
        val prefs = dataStore.data.first()
        val encrypted = prefs[TOKEN] ?: return null
        val userJson = prefs[USER] ?: return null
        val token = cipher.decrypt(encrypted) ?: return null
        val user = runCatching { AgrosoftJson.decodeFromString<SessionUser>(userJson) }.getOrNull() ?: return null
        return StoredSession(token, user)
    }

    override suspend fun save(session: StoredSession) {
        dataStore.edit {
            it[TOKEN] = cipher.encrypt(session.token)
            it[USER] = AgrosoftJson.encodeToString(SessionUser.serializer(), session.user)
        }
    }

    override suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    private companion object {
        val TOKEN = stringPreferencesKey("token_encrypted")
        val USER = stringPreferencesKey("user")
    }
}

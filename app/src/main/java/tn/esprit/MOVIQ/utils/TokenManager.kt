package tn.esprit.MOVIQ.utils

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class TokenManager(private val context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val mutex = Mutex()

    companion object {
        private const val ACCESS_TOKEN_KEY = "access_token"
        private const val REFRESH_TOKEN_KEY = "refresh_token"
        private const val TOKEN_EXPIRY_KEY = "token_expiry"
        private const val USER_ID_KEY = "user_id"
    }

    suspend fun saveTokens(accessToken: String, refreshToken: String, expiresIn: Long? = null) {
        mutex.withLock {
            sharedPreferences.edit().apply {
                putString(ACCESS_TOKEN_KEY, accessToken)
                putString(REFRESH_TOKEN_KEY, refreshToken)
                expiresIn?.let { 
                    putLong(TOKEN_EXPIRY_KEY, System.currentTimeMillis() + it * 1000)
                }
                apply()
            }
        }
    }

    suspend fun getAccessToken(): String? = mutex.withLock {
        sharedPreferences.getString(ACCESS_TOKEN_KEY, null)
    }

    suspend fun getRefreshToken(): String? = mutex.withLock {
        sharedPreferences.getString(REFRESH_TOKEN_KEY, null)
    }

    suspend fun clearTokens() = mutex.withLock {
        println("🗑️ TokenManager: Clearing all tokens from EncryptedSharedPreferences")
        sharedPreferences.edit().clear().apply()
        println("✅ TokenManager: Tokens cleared successfully")
    }

    suspend fun isTokenExpired(): Boolean = mutex.withLock {
        val expiryTime = sharedPreferences.getLong(TOKEN_EXPIRY_KEY, 0)
        System.currentTimeMillis() >= expiryTime
    }
    
    // Force a check if tokens exist
    suspend fun hasTokens(): Boolean = mutex.withLock {
        val accessToken = sharedPreferences.getString(ACCESS_TOKEN_KEY, null)
        val hasTokens = !accessToken.isNullOrEmpty()
        println("🔍 TokenManager: hasTokens = $hasTokens")
        hasTokens
    }
    
    suspend fun saveUserId(userId: String) = mutex.withLock {
        sharedPreferences.edit().apply {
            putString(USER_ID_KEY, userId)
            apply()
        }
    }
    
    suspend fun getUserId(): String? = mutex.withLock {
        sharedPreferences.getString(USER_ID_KEY, null)
    }
}

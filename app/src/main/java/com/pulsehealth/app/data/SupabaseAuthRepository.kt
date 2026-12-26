package com.pulsehealth.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class SupabaseAuthRepository(
    private val context: Context,
    private val supabaseUrl: String = DEFAULT_SUPABASE_URL,
    private val supabaseKey: String = DEFAULT_SUPABASE_KEY,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val repositoryScope: CoroutineScope = CoroutineScope(SupervisorJob() + ioDispatcher)
) : AuthRepository {

    private val prefs: SharedPreferences by lazy {
        createSecurePreferences(context)
    }

    private val supabaseClient: SupabaseClient? by lazy {
        if (supabaseUrl.isNotBlank() && supabaseKey.isNotBlank() && supabaseUrl != DEFAULT_SUPABASE_URL) {
            try {
                createSupabaseClient(
                    supabaseUrl = supabaseUrl,
                    supabaseKey = supabaseKey
                ) {
                    install(Auth)
                    install(Postgrest)
                }
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
    }

    val client: SupabaseClient? get() = supabaseClient

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _currentUser = MutableStateFlow<AuthUser?>(null)
    override val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    init {
        repositoryScope.launch {
            loadInitialSession()
        }
    }

    private suspend fun loadInitialSession() = withContext(ioDispatcher) {
        val mode = prefs.getString(KEY_AUTH_MODE, null)
        when (mode) {
            MODE_GUEST -> {
                val guestId = prefs.getString(KEY_USER_ID, null) ?: ("guest_" + UUID.randomUUID().toString().take(8))
                val guestUser = AuthUser(id = guestId, email = null, displayName = "Guest User", isAnonymous = true)
                _currentUser.value = guestUser
                _authState.value = AuthState.Guest
            }
            MODE_AUTHENTICATED -> {
                val userId = prefs.getString(KEY_USER_ID, null)
                val userEmail = prefs.getString(KEY_USER_EMAIL, null)
                val userName = prefs.getString(KEY_USER_NAME, null)
                if (userId != null && userEmail != null) {
                    val user = AuthUser(
                        id = userId,
                        email = userEmail,
                        displayName = userName?.takeIf { it.isNotBlank() } ?: userEmail.substringBefore("@"),
                        isAnonymous = false
                    )
                    _currentUser.value = user
                    _authState.value = AuthState.Authenticated(user)
                } else {
                    _currentUser.value = null
                    _authState.value = AuthState.Unauthenticated
                }
            }
            else -> {
                _currentUser.value = null
                _authState.value = AuthState.Unauthenticated
            }
        }
    }

    private fun validateCredentials(email: String, password: String): String? {
        val trimmedEmail = email.trim()
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            return "Please enter a valid email address."
        }
        if (password.length < 6) {
            return "Password must be at least 6 characters."
        }
        return null
    }

    private fun handleSuccessfulAuth(
        email: String,
        remoteUserId: String? = null,
        displayName: String? = null
    ): AuthResult.Success {
        val trimmedEmail = email.trim()
        val resolvedName = displayName?.trim()?.takeIf { it.isNotBlank() }
            ?: prefs.getString(KEY_USER_NAME, null)?.takeIf { it.isNotBlank() }
            ?: trimmedEmail.substringBefore("@")
        val userId = remoteUserId ?: UUID.nameUUIDFromBytes(trimmedEmail.toByteArray()).toString()
        val user = AuthUser(
            id = userId,
            email = trimmedEmail,
            displayName = resolvedName,
            isAnonymous = false
        )
        persistSession(MODE_AUTHENTICATED, user)
        _currentUser.value = user
        _authState.value = AuthState.Authenticated(user)
        return AuthResult.Success(user)
    }

    override suspend fun signInWithEmail(email: String, password: String): AuthResult = withContext(ioDispatcher) {
        val validationError = validateCredentials(email, password)
        if (validationError != null) return@withContext AuthResult.Error(validationError)

        val trimmedEmail = email.trim()
        val client = supabaseClient
        if (client != null) {
            try {
                client.auth.signInWith(Email) {
                    this.email = trimmedEmail
                    this.password = password
                }
                val remoteUser = client.auth.currentUserOrNull()
                handleSuccessfulAuth(trimmedEmail, remoteUser?.id)
            } catch (e: Exception) {
                AuthResult.Error(sanitizeAuthError(e, "Authentication failed. Please verify your credentials."), e)
            }
        } else {
            handleSuccessfulAuth(trimmedEmail)
        }
    }

    override suspend fun signUpWithEmail(email: String, password: String): AuthResult =
        signUpWithEmail(email, password, null)

    override suspend fun signUpWithEmail(
        email: String,
        password: String,
        displayName: String?
    ): AuthResult = withContext(ioDispatcher) {
        val validationError = validateCredentials(email, password)
        if (validationError != null) return@withContext AuthResult.Error(validationError)

        val trimmedEmail = email.trim()
        val client = supabaseClient
        if (client != null) {
            try {
                client.auth.signUpWith(Email) {
                    this.email = trimmedEmail
                    this.password = password
                }
                val remoteUser = client.auth.currentUserOrNull()
                handleSuccessfulAuth(trimmedEmail, remoteUser?.id, displayName)
            } catch (e: Exception) {
                AuthResult.Error(sanitizeAuthError(e, "Registration failed. Please check your details."), e)
            }
        } else {
            handleSuccessfulAuth(trimmedEmail, displayName = displayName)
        }
    }

    override suspend fun signInAsGuest(): AuthResult = withContext(ioDispatcher) {
        val existingId = prefs.getString(KEY_USER_ID, null)
        val guestId = if (!existingId.isNullOrBlank() && existingId.startsWith("guest_")) {
            existingId
        } else {
            "guest_" + UUID.randomUUID().toString().take(8)
        }
        val guestUser = AuthUser(
            id = guestId,
            email = null,
            displayName = "Guest User",
            isAnonymous = true
        )
        persistSession(MODE_GUEST, guestUser)
        _currentUser.value = guestUser
        _authState.value = AuthState.Guest
        AuthResult.Success(guestUser)
    }

    override suspend fun signOut(): Result<Unit> = withContext(ioDispatcher) {
        try {
            supabaseClient?.auth?.signOut()
        } catch (_: Exception) {
            // Offline sign-out should always succeed locally
        }
        clearSession()
        _currentUser.value = null
        _authState.value = AuthState.Unauthenticated
        Result.success(Unit)
    }

    override suspend fun refreshSession(): AuthResult = withContext(ioDispatcher) {
        val client = supabaseClient
        if (client != null && _authState.value is AuthState.Authenticated) {
            try {
                client.auth.refreshCurrentSession()
                val user = _currentUser.value ?: return@withContext AuthResult.Error("No active user session to refresh.")
                AuthResult.Success(user)
            } catch (e: Exception) {
                AuthResult.Error(sanitizeAuthError(e, "Failed to refresh session."), e)
            }
        } else {
            val user = _currentUser.value
            if (user != null) {
                AuthResult.Success(user)
            } else {
                AuthResult.Error("No active session.")
            }
        }
    }

    override suspend fun sendPasswordResetOtp(email: String): AuthResult = withContext(ioDispatcher) {
        val trimmed = email.trim()
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
            return@withContext AuthResult.Error("Please enter a valid email address.")
        }
        val client = supabaseClient
        if (client != null) {
            try {
                client.auth.resetPasswordForEmail(trimmed)
                AuthResult.Success(AuthUser(id = "reset_pending", email = trimmed, displayName = trimmed.substringBefore("@"), isAnonymous = false))
            } catch (e: Exception) {
                AuthResult.Error(sanitizeAuthError(e, "Unable to send verification code. Please check your address."), e)
            }
        } else {
            AuthResult.Success(AuthUser(id = "mock_reset", email = trimmed, displayName = trimmed.substringBefore("@"), isAnonymous = false))
        }
    }

    override suspend fun verifyPasswordResetOtp(email: String, token: String): AuthResult = withContext(ioDispatcher) {
        val trimmedEmail = email.trim()
        val trimmedToken = token.trim()
        if (trimmedToken.length < 4) {
            return@withContext AuthResult.Error("Please enter the complete verification code.")
        }
        val client = supabaseClient
        if (client != null) {
            try {
                client.auth.verifyEmailOtp(
                    type = io.github.jan.supabase.auth.OtpType.Email.RECOVERY,
                    email = trimmedEmail,
                    token = trimmedToken
                )
                val remoteUser = client.auth.currentUserOrNull()
                handleSuccessfulAuth(trimmedEmail, remoteUser?.id)
            } catch (e: Exception) {
                AuthResult.Error(sanitizeAuthError(e, "Invalid or expired verification code. Please try again."), e)
            }
        } else {
            handleSuccessfulAuth(trimmedEmail)
        }
    }

    override suspend fun updatePassword(newPassword: String): AuthResult = withContext(ioDispatcher) {
        if (newPassword.length < 6) {
            return@withContext AuthResult.Error("Password must be at least 6 characters.")
        }
        val client = supabaseClient
        if (client != null) {
            try {
                client.auth.updateUser {
                    password = newPassword
                }
                val remoteUser = client.auth.currentUserOrNull()
                val currentEmail = remoteUser?.email ?: _currentUser.value?.email ?: "user@pulsehealth.app"
                handleSuccessfulAuth(currentEmail, remoteUser?.id)
            } catch (e: Exception) {
                AuthResult.Error(sanitizeAuthError(e, "Failed to update password. Please try again."), e)
            }
        } else {
            val user = _currentUser.value ?: AuthUser(id = "user_recovered", email = "recovered@pulsehealth.app", displayName = "Recovered", isAnonymous = false)
            AuthResult.Success(user)
        }
    }

    override suspend fun deleteAccount(): Result<Unit> = withContext(ioDispatcher) {
        val client = supabaseClient
        val user = _currentUser.value
        if (client != null && user != null && !user.isAnonymous) {
            runCatching {
                client.from(com.pulsehealth.app.data.sync.SupabaseSyncRepository.TABLE_HYDRATION).delete {
                    filter {
                        eq("user_id", user.id)
                    }
                }
            }
            runCatching {
                client.auth.signOut()
            }
        }
        clearSession()
        _currentUser.value = null
        _authState.value = AuthState.Unauthenticated
        Result.success(Unit)
    }

    private fun persistSession(mode: String, user: AuthUser) {
        prefs.edit()
            .putString(KEY_AUTH_MODE, mode)
            .putString(KEY_USER_ID, user.id)
            .putString(KEY_USER_EMAIL, user.email)
            .putString(KEY_USER_NAME, user.displayName)
            .apply()
    }

    private fun clearSession() {
        prefs.edit()
            .remove(KEY_AUTH_MODE)
            .remove(KEY_USER_ID)
            .remove(KEY_USER_EMAIL)
            .remove(KEY_USER_NAME)
            .apply()
    }

    companion object {
        const val DEFAULT_SUPABASE_URL = "https://example.supabase.co"
        const val DEFAULT_SUPABASE_KEY = "placeholder-anon-key"

        private const val PREFS_FILE = "pulse_secure_auth_prefs"
        private const val KEY_AUTH_MODE = "auth_mode"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_NAME = "user_name"

        const val MODE_GUEST = "GUEST"
        const val MODE_AUTHENTICATED = "AUTHENTICATED"

        fun sanitizeAuthError(e: Throwable?, fallback: String = "Authentication failed. Please check your credentials."): String {
            if (e == null) return fallback
            val msg = e.message ?: return fallback
            val lower = msg.lowercase(java.util.Locale.ROOT)

            return when {
                lower.contains("invalid_credentials") || lower.contains("invalid login credentials") ->
                    "Invalid email or password. Please verify your credentials and try again."
                lower.contains("user_already_exists") || lower.contains("user already registered") || lower.contains("already exists") ->
                    "An account with this email address already exists. Please sign in instead."
                lower.contains("email not confirmed") || lower.contains("unconfirmed") ->
                    "Please verify your email address before signing in."
                lower.contains("password should be at least") || lower.contains("weak_password") ->
                    "Password must be at least 6 characters long."
                lower.contains("rate limit") || lower.contains("too many requests") || lower.contains("429") || lower.contains("over_email_send_rate_limit") ->
                    "Too many attempts. Please wait a few moments and try again."
                lower.contains("network") || lower.contains("unable to resolve host") || lower.contains("connectexception") || lower.contains("timeout") || lower.contains("failed to connect") ->
                    "Network error. Please check your internet connection."
                lower.contains("signup is disabled") ->
                    "Sign-ups are currently disabled."
                // Critical safeguard: prevent leaking internal URLs, headers, or API keys
                lower.contains("apikey") || lower.contains("bearer") || lower.contains("header") || lower.contains("http") || lower.contains("url:") ->
                    fallback
                msg.length > 80 ->
                    fallback
                else ->
                    msg.substringBefore("\n").substringBefore("URL:").trim().ifEmpty { fallback }
            }
        }

        private fun createSecurePreferences(context: Context): SharedPreferences {
            return try {
                val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
                EncryptedSharedPreferences.create(
                    PREFS_FILE,
                    masterKeyAlias,
                    context,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                )
            } catch (_: Exception) {
                // Fallback for Robolectric or environments where Android Keystore provider is unavailable
                context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)
            }
        }
    }
}

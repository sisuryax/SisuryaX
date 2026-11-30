package com.sisuryax.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.database.FirebaseDatabase
import com.sisuryax.data.AuthResult
import com.sisuryax.data.FirebaseAuthRepository
import com.sisuryax.data.RemoteConfig
import com.sisuryax.data.SessionGuard
import com.sisuryax.data.UserProfileData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class LoginUiState(
    val email: String = "",
    val emailError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val generalError: String? = null,
    val isSuccess: Boolean = false,
    val userProfile: UserProfileData? = null,
    val showKickedDialog: Boolean = false,
    val licenseBlocked: Boolean = false,
    val telegramUser: String = "",
    val maintenance: Boolean = false,
    val maintenanceMessage: String = "",
    val maintenanceImage: String = "",
    val maintenanceTitle: String = "",
    val maintenanceDescription: String = "",
    val maintenanceButtonEnabled: Boolean = false,
    val maintenanceButtonName: String = "",
    val maintenanceButtonUrl: String = "",
    val newDeviceNotice: Boolean = false
)

class LoginViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = FirebaseAuthRepository()

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        RemoteConfig.start(getApplication()) {
            _uiState.update {
                it.copy(
                    telegramUser = RemoteConfig.telegramUser,
                    maintenance = RemoteConfig.maintenanceEnabled,
                    maintenanceMessage = RemoteConfig.maintenanceDescription,
                    maintenanceImage = RemoteConfig.maintenanceMedia,
                    maintenanceTitle = RemoteConfig.maintenanceTitle,
                    maintenanceDescription = RemoteConfig.maintenanceDescription,
                    maintenanceButtonEnabled = RemoteConfig.maintenanceButtonEnabled,
                    maintenanceButtonName = RemoteConfig.maintenanceButtonName,
                    maintenanceButtonUrl = RemoteConfig.maintenanceButtonUrl
                )
            }
        }

        // Auto-detect logged in user if already signed in
        val existingUser = repository.getCurrentUserProfile()
        if (existingUser != null) {
            viewModelScope.launch {
                if (!isLicensed(existingUser.uid)) {
                    repository.signOut()
                    _uiState.value = LoginUiState(
                        generalError = "Akun ini belum aktif. Beli license untuk mengaktifkan akses.",
                        licenseBlocked = true,
                        telegramUser = RemoteConfig.telegramUser
                    )
                    return@launch
                }
                _uiState.update {
                    it.copy(
                        isSuccess = true,
                        userProfile = existingUser
                    )
                }
                // Klaim sesi saat app dibuka: perangkat lain yang login dengan akun
                // yang sama akan otomatis ter-logout.
                SessionGuard.claim(getApplication(), existingUser.uid)
                SessionGuard.watch(getApplication(), existingUser.uid) { handleKicked() }
            }
        }
    }

    fun onEmailChanged(newEmail: String) {
        _uiState.update {
            it.copy(
                email = newEmail,
                emailError = null,
                generalError = null
            )
        }
    }

    fun onPasswordChanged(newPassword: String) {
        _uiState.update {
            it.copy(
                password = newPassword,
                passwordError = null,
                generalError = null
            )
        }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun login() {
        if (RemoteConfig.maintenanceEnabled) {
            _uiState.update {
                it.copy(
                    telegramUser = RemoteConfig.telegramUser,
                    maintenance = true,
                    maintenanceMessage = RemoteConfig.maintenanceDescription
                )
            }
            return
        }

        val currentState = _uiState.value
        val email = currentState.email.trim()
        val password = currentState.password

        var hasError = false
        var emailErr: String? = null
        var passErr: String? = null

        if (email.isEmpty()) {
            emailErr = "Email admin wajib diisi"
            hasError = true
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailErr = "Format email tidak valid"
            hasError = true
        }

        if (password.isEmpty()) {
            passErr = "Kata sandi wajib diisi"
            hasError = true
        } else if (password.length < 6) {
            passErr = "Kata sandi minimal 6 karakter"
            hasError = true
        }

        if (hasError) {
            _uiState.update { it.copy(emailError = emailErr, passwordError = passErr) }
            return
        }

        _uiState.update { it.copy(isLoading = true, generalError = null) }

        viewModelScope.launch {
            when (val result = repository.signInWithEmail(email, password)) {
                is AuthResult.Success -> {
                    if (!isLicensed(result.uid)) {
                        repository.signOut()
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isSuccess = false,
                                userProfile = null,
                                licenseBlocked = true
                            )
                        }
                        return@launch
                    }

                    // Catat riwayat login secara aman dan non-blocking
                    viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        try {
                            com.sisuryax.data.LoginHistoryRepository().recordLoginHistory(result.uid)
                        } catch (_: Exception) {}
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = true,
                            userProfile = UserProfileData(
                                uid = result.uid,
                                email = result.email,
                                createdAt = result.createdAt
                            ),
                            generalError = null
                        )
                    }

                    SessionGuard.claim(getApplication(), result.uid)
                    SessionGuard.watch(getApplication(), result.uid) { handleKicked() }
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        if (SessionGuard.isNewDevice(getApplication())) {
                            _uiState.update { it.copy(newDeviceNotice = true) }
                        }
                    }, 1500L)
                }
                is AuthResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = result.message
                        )
                    }
                }
            }
        }
    }

    private suspend fun isLicensed(uid: String): Boolean {
        return try {
            FirebaseDatabase.getInstance("https://sisuryax-1f9cd-default-rtdb.firebaseio.com")
                .getReference("licenses").child(uid).child("status")
                .get().await().getValue(String::class.java)
                ?.equals("active", ignoreCase = true) == true
        } catch (_: Exception) {
            false
        }
    }

    fun signOut() {
        val uid = _uiState.value.userProfile?.uid
        if (!uid.isNullOrBlank()) {
            SessionGuard.release(getApplication(), uid)
        }
        SessionGuard.stop()
        repository.signOut()
        _uiState.value = LoginUiState()
    }

    /** Akun yang sama login di perangkat lain -> sesi ini dihentikan. */
    private fun handleKicked() {
        SessionGuard.stop()
        _uiState.update { it.copy(showKickedDialog = true) }
    }

    /** Dipanggil saat user menekan tombol Keluar pada dialog sesi berakhir. */
    fun confirmKicked() {
        val uid = _uiState.value.userProfile?.uid
        if (!uid.isNullOrBlank()) {
            SessionGuard.release(getApplication(), uid)
        }
        SessionGuard.stop()
        repository.signOut()
        _uiState.value = LoginUiState(
            generalError = "Sesi berakhir: akun ini dipakai login di perangkat lain."
        )
    }

    fun dismissLicenseBlocked() {
        _uiState.update { it.copy(licenseBlocked = false) }
    }

    fun dismissNewDeviceNotice() {
        _uiState.update { it.copy(newDeviceNotice = false) }
    }

    override fun onCleared() {
        SessionGuard.stop()
        super.onCleared()
    }
}

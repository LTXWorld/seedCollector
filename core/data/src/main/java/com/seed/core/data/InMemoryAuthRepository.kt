package com.seed.core.data

import com.seed.core.contract.AuthRepository
import com.seed.core.model.UserSession
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryAuthRepository : AuthRepository {
    private val _session = MutableStateFlow<UserSession?>(null)
    override val session: StateFlow<UserSession?> = _session.asStateFlow()

    override suspend fun login(account: String, password: String): Result<UserSession> {
        delay(350)
        if (account.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("账号和密码不能为空"))
        }

        val now = System.currentTimeMillis()
        val next = UserSession(
            userId = account.trim().lowercase(),
            userName = account.trim(),
            token = "token_${now}",
            expiresAt = now + 7 * 24 * 60 * 60 * 1000L,
        )
        _session.value = next
        return Result.success(next)
    }

    override suspend fun logout() {
        _session.value = null
    }

    override suspend fun canEnterOffline(): Boolean {
        val current = _session.value ?: return false
        return current.expiresAt > System.currentTimeMillis()
    }
}

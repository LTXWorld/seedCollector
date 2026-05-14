package com.seed.core.contract

import com.seed.core.model.UserSession
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val session: StateFlow<UserSession?>

    suspend fun login(account: String, password: String): Result<UserSession>

    suspend fun logout()

    suspend fun canEnterOffline(): Boolean
}

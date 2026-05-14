package com.seed.core.model

data class UserSession(
    val userId: String,
    val userName: String,
    val token: String,
    val expiresAt: Long,
)

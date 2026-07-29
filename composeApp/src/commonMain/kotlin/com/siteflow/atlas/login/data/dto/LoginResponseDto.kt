package com.siteflow.atlas.login.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Success response:
// { "success": true, "data": { "accessToken": "...", "refreshToken": "...", "role": "...", "userId": "..." } }
//
// Error response:
// { "success": false, "errorCode": "AUTH_INVALID_CREDENTIALS", "error": "Invalid username or password",
//   "requestId": "...", "timestamp": "..." }
@Serializable
data class LoginResponseDto(
    val success: Boolean,
    val data: AuthDataDto? = null,
    val error: String? = null,           // human-readable message
    val errorCode: String? = null,       // machine-readable code e.g. AUTH_INVALID_CREDENTIALS
    val requestId: String? = null,
    val timestamp: String = "",
)

@Serializable
data class AuthDataDto(
    @SerialName("accessToken")  val accessToken: String,
    @SerialName("refreshToken") val refreshToken: String,
    @SerialName("role")         val role: UserRole,
    @SerialName("userId")       val userId: String,
)

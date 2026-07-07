package com.siteflow.atlas.profile.data.dto

import com.siteflow.atlas.profile.domain.model.UserProfile
import kotlinx.serialization.Serializable

/** `GET /api/v1/auth/me` envelope + payload. */
@Serializable
data class AuthMeResponseDto(
    val success: Boolean = false,
    val data: UserProfileDto? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class UserProfileDto(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "",
    val business: BusinessDto? = null,
    val reportsTo: ReportsToDto? = null,
)

@Serializable
data class BusinessDto(
    val id: String = "",
    val code: String = "",
    val name: String = "",
)

@Serializable
data class ReportsToDto(
    val id: String = "",
    val name: String = "",
    val role: String = "",
)

fun UserProfileDto.toDomain(): UserProfile = UserProfile(
    id = id,
    name = name,
    email = email,
    role = role,
    businessName = business?.name.orEmpty(),
    businessCode = business?.code.orEmpty(),
    reportsToId = reportsTo?.id,
    reportsToName = reportsTo?.name,
    reportsToRole = reportsTo?.role,
)

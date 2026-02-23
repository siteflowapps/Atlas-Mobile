package com.siteflow.cdo.core.data.networking.util

import com.siteflow.cdo.login.data.dto.UserRole
import kotlinx.serialization.json.*
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.text.get

object JwtUtils {

    @OptIn(ExperimentalEncodingApi::class)
    fun extractRole(token: String): UserRole? {
        return try {
            val payload = token.split(".")[1]

            // Fix padding (VERY IMPORTANT)
            val padded = payload.padEnd(payload.length + (4 - payload.length % 4) % 4, '=')

            val decodedBytes = Base64.UrlSafe.decode(padded)
            val jsonString = decodedBytes.decodeToString()

            val json = Json.parseToJsonElement(jsonString).jsonObject
            val role = json["role"]?.jsonPrimitive?.content

            role?.let(UserRole::valueOf)

        } catch (e: Exception) {
            null
        }
    }
}

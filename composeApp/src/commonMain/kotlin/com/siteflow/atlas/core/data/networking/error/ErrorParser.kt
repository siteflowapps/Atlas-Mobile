package com.siteflow.atlas.core.data.networking.error

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Deserializes an API `error` field that may arrive as either:
 *   - a plain string  → ErrorDto(message = "…")
 *   - an object       → ErrorDto(code = …, message = "…")
 *   - null            → null
 *
 * Apply with @Serializable(with = ErrorDtoSerializer::class) on the field.
 */
@OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
object ErrorDtoSerializer : KSerializer<ErrorDto?> {

    override val descriptor = PrimitiveSerialDescriptor("ErrorDto?", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: ErrorDto?) {
        if (value == null) encoder.encodeNull()
        else encoder.encodeString(value.message ?: "")
    }

    override fun deserialize(decoder: Decoder): ErrorDto? {
        val jsonDecoder = decoder as? JsonDecoder ?: return null
        return when (val el = jsonDecoder.decodeJsonElement()) {
            is JsonNull      -> null
            is JsonPrimitive -> if (el.isString) ErrorDto(message = el.content) else null
            is JsonObject    -> ErrorDto(
                code    = el["code"]?.jsonPrimitive?.intOrNull,
                message = el["message"]?.jsonPrimitive?.contentOrNull
                    ?: el["error"]?.jsonPrimitive?.contentOrNull,
            )
            else -> null
        }
    }
}

fun ErrorDto.toApiError(fallbackCode: Int = -1): ApiError {
    val resolvedCode = this.code ?: fallbackCode
    val resolvedMessage = this.message?.takeIf { it.isNotBlank() } ?: "Unknown error"
    return ApiError(resolvedCode, resolvedMessage)
}


@Serializable
data class ErrorDto(
    val code: Int? = null,
    val message: String? = null,
)




private val json = Json {
    ignoreUnknownKeys = true
}

/**
 * Tolerant API error parser.
 *
 * Supports:
 * - "Plain string error"
 * - { "message": "error" }
 * - { "error": "error" }
 * - { "error": { "code": 400, "message": "error" } }
 * - RFC7807: { "title": "...", "detail": "...", "status": 400 }
 * - Empty / malformed responses
 */
fun parseApiError(
    rawBody: String,
    httpStatus: Int
): ApiError {

    if (rawBody.isBlank()) {
        return ApiError(
            code = httpStatus,
            message = "Request failed ($httpStatus)"
        )
    }

    return runCatching {

        val element = json.parseToJsonElement(rawBody)

        // Case 1: plain string response
        if (element is JsonPrimitive && element.isString) {
            return ApiError(httpStatus, element.content)
        }

        val root = element.jsonObject

        // Case 2: { "error": "message" }
        root["error"]?.let { error ->
            if (error is JsonPrimitive && error.isString) {
                return ApiError(httpStatus, error.content)
            }

            // Case 3: { "error": { "code":..., "message":... } }
            if (error is JsonObject) {
                val code = error["code"]?.jsonPrimitive?.intOrNull ?: httpStatus
                val message =
                    error["message"]?.jsonPrimitive?.contentOrNull
                        ?: "Request failed ($code)"
                return ApiError(code, message)
            }
        }

        // Case 4: Atlas API — { "errorCode": "AUTH_INVALID_CREDENTIALS", "error": "..." }
        // (error field already handled above; errorCode as standalone fallback)
        root["errorCode"]?.jsonPrimitive?.contentOrNull?.let { errorCode ->
            val message = root["error"]?.jsonPrimitive?.contentOrNull ?: errorCode
            return ApiError(httpStatus, message)
        }

        // Case 5: { "message": "error" }
        root["message"]?.jsonPrimitive?.contentOrNull?.let { message ->
            return ApiError(httpStatus, message)
        }

        // Case 5: RFC 7807 (problem+json)
        if ("title" in root || "detail" in root) {
            val status = root["status"]?.jsonPrimitive?.intOrNull ?: httpStatus
            val message =
                root["detail"]?.jsonPrimitive?.contentOrNull
                    ?: root["title"]?.jsonPrimitive?.contentOrNull
                    ?: "Request failed ($status)"
            return ApiError(status, message)
        }

        ApiError(
            code = httpStatus,
            message = "Request failed ($httpStatus)"
        )

    }.getOrElse {
        ApiError(
            code = httpStatus,
            message = "Request failed ($httpStatus)"
        )
    }
}




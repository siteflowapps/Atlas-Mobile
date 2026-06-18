package com.siteflow.atlas.login.data.dto

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

@Serializable(with = UserRoleSerializer::class)
enum class UserRole {
    @SerialName("MARKETING_EXECUTIVE") MARKETING_EXECUTIVE,
    @SerialName("BRAND_MANAGER")       BRAND_MANAGER,
    @SerialName("CATEGORY_LEAD")       CATEGORY_LEAD,
    @SerialName("PO_CREATION")         PO_CREATION,
    @SerialName("FINANCE")             FINANCE,
    @SerialName("PROCUREMENT")         PROCUREMENT,
    @SerialName("VENDOR")              VENDOR,

    /** Any role not supported in the mobile app (e.g. CMO, CFO, SYSTEM_ADMIN). */
    UNKNOWN,
}

object UserRoleSerializer : KSerializer<UserRole> {

    override val descriptor = PrimitiveSerialDescriptor("UserRole", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: UserRole) {
        encoder.encodeString(value.name)
    }

    override fun deserialize(decoder: Decoder): UserRole {
        val raw = decoder.decodeString()
        return UserRole.entries.firstOrNull { it.name == raw } ?: UserRole.UNKNOWN
    }
}

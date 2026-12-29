//
//FlexibaleDateService.kt
//TichuStats
//
//Created by Leon on 28.12.2026
//

package com.Drakynem.Tichu.Services

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset

object FlexibleInstantSerializer : KSerializer<Instant> {
    override val descriptor =
        PrimitiveSerialDescriptor("FlexibleInstant", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): Instant {
        val str = decoder.decodeString()
        return runCatching { OffsetDateTime.parse(str).toInstant() }   // with Z or offset
            .recoverCatching { LocalDateTime.parse(str).toInstant(ZoneOffset.UTC) }   // no zone = UTC
            .recoverCatching { LocalDate.parse(str).atStartOfDay().toInstant(ZoneOffset.UTC) }   // date only
            .getOrThrow()
    }

    override fun serialize(encoder: Encoder, value: Instant) =
        encoder.encodeString(value.toString())
}

@OptIn(ExperimentalSerializationApi::class)
val flexibleJson = Json {
    namingStrategy = JsonNamingStrategy.SnakeCase
    ignoreUnknownKeys = true
    coerceInputValues = true
}
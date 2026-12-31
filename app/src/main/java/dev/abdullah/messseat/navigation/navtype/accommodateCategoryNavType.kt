package dev.abdullah.messseat.navigation.navtype


import android.net.Uri
import android.os.Bundle
import androidx.navigation.NavType
import dev.abdullah.messseat.features.tenant.home.components.AccommodateCategory
import kotlinx.serialization.json.Json

val accommodateCategoryNavType =
    object : NavType<AccommodateCategory?>(
        isNullableAllowed = true
    ) {

        override fun get(
            bundle: Bundle,
            key: String
        ): AccommodateCategory? {
            return bundle.getString(key)?.let {
                Json.decodeFromString<AccommodateCategory?>(it)
            }
        }

        override fun parseValue(value: String): AccommodateCategory? {
            return Json.decodeFromString(
                Uri.decode(value)
            )
        }

        override fun serializeAsValue(
            value: AccommodateCategory?
        ): String {
            return Uri.encode(
                Json.encodeToString<AccommodateCategory?>(value)
            )
        }

        override fun put(
            bundle: Bundle,
            key: String,
            value: AccommodateCategory?
        ) {
            bundle.putString(
                key,
                Json.encodeToString<AccommodateCategory?>(value)
            )
        }
    }
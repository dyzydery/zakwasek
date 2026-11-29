package es.dudek.zakwasek.data

import kotlinx.serialization.json.Json

val AppJson = Json {
    ignoreUnknownKeys = true
    prettyPrint = true
    explicitNulls = true
    encodeDefaults = true
}

package dev.veroanggra.jancukapp.a2ui

import kotlinx.serialization.json.Json

val A2UiJson = Json {
    ignoreUnknownKeys = true
    classDiscriminator = "component"
}

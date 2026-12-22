package com.onlysex.app

import java.io.File

actual fun readContentJsonText(): String {
    val paths = listOf(
        "src/commonMain/composeResources/files/content.json",
        "shared/src/commonMain/composeResources/files/content.json"
    )
    val file = paths.map { File(it) }.firstOrNull { it.exists() }
        ?: error("content.json not found from ${File(".").absolutePath}")
    return file.readText(Charsets.UTF_8)
}

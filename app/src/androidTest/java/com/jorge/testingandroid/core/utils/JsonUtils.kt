package com.jorge.testingandroid.core.utils

import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.serialization.json.internal.readJson

object JsonUtils {
     fun readJson(fileName: String): String {
        val context = InstrumentationRegistry.getInstrumentation().context
        return context.assets.open(fileName).bufferedReader().use { it.readText() }
    }
}

fun String.asAsset():String = JsonUtils.readJson(this)
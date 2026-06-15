package com.benefitsfinder.app.ui.util

import android.content.Context

object AssetLicenses {
    const val SOURCE_SANS_3 = "licenses/source_sans_3.txt"

    fun read(context: Context, assetPath: String): String {
        return context.assets.open(assetPath).bufferedReader().use { it.readText() }
    }
}

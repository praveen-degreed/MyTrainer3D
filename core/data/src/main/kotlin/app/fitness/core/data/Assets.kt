package app.fitness.core.data

import android.content.Context

internal fun Context.readAsset(name: String) = assets.open(name).use { it.readBytes() }.decodeToString()

package net.frcp.app.picker

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.put
import net.frcp.app.logic.Freshness

data class Settings(
    val showName: Boolean = true,
    val showIcon: Boolean = true,
    val showCounter: Boolean = true,
    val jingles: Boolean = true,
    val legacyJingles: Boolean = true,
    val uiSounds: Boolean = true,
    val drawOnLoad: Boolean = false,
    val newRoundOnVisit: Boolean = false,
    val fresh: Boolean = true,
    val freshN: Int = FRESH_MOST,
    val showRemaining: Boolean = true,
    val autoReset: Boolean = false,
    val autoToggle: Boolean = false,
    val poolTiles: Boolean = true,
    val tilesARow: Int = TILES_DEFAULT,
    val compactCivs: Boolean = false,
) {
    val freshness get() = Freshness(fresh, freshN)

    fun toJson(): String = buildJsonObject {
        put("v", 1)
        put("showName", showName)
        put("showIcon", showIcon)
        put("showCounter", showCounter)
        put("jingles", jingles)
        put("legacyJingles", legacyJingles)
        put("uiSounds", uiSounds)
        put("drawOnLoad", drawOnLoad)
        put("newRoundOnVisit", newRoundOnVisit)
        put("fresh", fresh)
        put("freshN", freshN)
        put("showRemaining", showRemaining)
        put("autoReset", autoReset)
        put("autoToggle", autoToggle)
        put("poolTiles", poolTiles)
        put("tilesARow", tilesARow)
        put("compactCivs", compactCivs)
    }.toString()

    companion object {
        const val FRESH_MOST = 1000
        const val TILES_FEWEST = 3
        const val TILES_MOST = 8
        const val TILES_DEFAULT = 5

        fun parse(raw: String?): Settings {
            val d = Settings()
            val data = raw?.let { runCatching { Json.parseToJsonElement(it) }.getOrNull() } as? JsonObject ?: return d
            fun bool(key: String, default: Boolean) = primitive(data[key])?.booleanOrNull ?: default
            return Settings(
                showName = bool("showName", d.showName),
                showIcon = bool("showIcon", d.showIcon),
                showCounter = bool("showCounter", d.showCounter),
                jingles = bool("jingles", d.jingles),
                legacyJingles = bool("legacyJingles", d.legacyJingles),
                uiSounds = bool("uiSounds", d.uiSounds),
                drawOnLoad = bool("drawOnLoad", d.drawOnLoad),
                newRoundOnVisit = bool("newRoundOnVisit", d.newRoundOnVisit),
                fresh = bool("fresh", d.fresh),
                freshN = freshNOf(primitive(data["freshN"])?.doubleOrNull) ?: d.freshN,
                showRemaining = bool("showRemaining", d.showRemaining),
                autoReset = bool("autoReset", d.autoReset),
                autoToggle = bool("autoToggle", d.autoToggle),
                poolTiles = bool("poolTiles", d.poolTiles),
                tilesARow = tilesOf(primitive(data["tilesARow"])?.doubleOrNull) ?: d.tilesARow,
                compactCivs = bool("compactCivs", d.compactCivs),
            )
        }

        private fun primitive(e: JsonElement?) = (e as? JsonPrimitive)?.takeIf { !it.isString }

        private fun freshNOf(n: Double?): Int? = when {
            n == null -> null
            n % 1.0 != 0.0 || n < 1 -> 1
            else -> n.coerceAtMost(FRESH_MOST.toDouble()).toInt()
        }

        private fun tilesOf(n: Double?) =
            n?.takeIf { it % 1.0 == 0.0 }?.coerceIn(TILES_FEWEST.toDouble(), TILES_MOST.toDouble())?.toInt()
    }
}

package net.frcp.app.logic

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.text.Collator
import java.util.Locale
import kotlin.math.abs

const val LOG_CAP = 256
const val B64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"
const val LINK_VERSION = "1"

class Civ(
    val id: Int,
    val name: String,
    val dlc: String,
    val edition: String,
    val legacy: Boolean,
    val file: String,
    val techTree: String,
)

data class Draw(val id: Int, val k: Int, val n: Int)

data class PickerState(var edition: String, val off: MutableSet<Int>, var log: MutableList<MutableList<Draw>>) {
    fun deepCopy() = PickerState(edition, off.toMutableSet(), log.mapTo(mutableListOf()) { it.toMutableList() })
}

data class Freshness(val fresh: Boolean, val freshN: Int)

data class SharedLink(val edition: String, val enabled: List<Boolean>, val draws: List<Int>)

data class Preset(val edition: String, val off: Set<Int>, val draws: List<Int>, val history: List<Int>)

class Logic(data: GameData) {
    val editions: List<String> = data.editions.map { it.id }
    val editionInfo: Map<String, Edition> = data.editions.associateBy { it.id }
    val dlcs: Map<String, Dlc> = data.dlcs
    val civs: List<Civ> = data.civs.sortedBy { it.id }.mapIndexed { i, c ->
        require(c.id == i) { "Civ IDs must run from 0 with no gaps or repeats" }
        val edition = dlcs.getValue(c.dlc).edition
        val legacy = editionInfo.getValue(edition).legacyJingles
        Civ(c.id, c.name, c.dlc, edition, legacy, c.name.lowercase(Locale.ROOT), c.techTree ?: c.name)
    }
    val displayOrder: List<Civ> = civs.sortedWith(compareBy(Collator.getInstance(Locale.ENGLISH)) { it.name })

    fun inEdition(civ: Civ, ed: String) = editionInfo.getValue(civ.edition).year <= editionInfo.getValue(ed).year
    fun editionTotal(ed: String) = civs.count { inEdition(it, ed) }

    fun emptyState() = PickerState(editions[0], mutableSetOf(), mutableListOf(mutableListOf()))

    fun applyEdition(s: PickerState) {
        for (c in civs) if (!inEdition(c, s.edition)) s.off += c.id
    }

    fun parseState(raw: String?): PickerState? {
        val data = jsonObject(raw) ?: return null
        val edition = (data["edition"] as? JsonPrimitive)?.takeIf { it.isString && it.content in editions }?.content
            ?: return null
        val off = (data["disabled"] as? JsonArray)?.mapNotNullTo(mutableSetOf()) { civId(it) } ?: mutableSetOf()
        return PickerState(edition, off, keptRounds(roundsOf(data["log"]))).also(::applyEdition)
    }

    private fun roundsOf(log: JsonElement?): List<MutableList<Draw>> =
        (log as? JsonArray).orEmpty().filterIsInstance<JsonArray>().map { it.mapNotNullTo(mutableListOf(), ::drawOf) }

    private fun drawOf(e: JsonElement): Draw? {
        if (e !is JsonArray) return null
        val id = civId(e.getOrNull(0)) ?: return null
        val k = e.getOrNull(1).integer() ?: return null
        val n = e.getOrNull(2).integer() ?: return null
        return Draw(id, k, n)
    }

    fun serialiseState(s: PickerState): String = buildJsonObject {
        put("v", 1)
        put("edition", s.edition)
        putJsonArray("disabled") { s.off.sorted().forEach { add(it) } }
        putJsonArray("log") {
            for (r in s.log) addJsonArray { for (d in r) addJsonArray { add(d.id); add(d.k); add(d.n) } }
        }
    }.toString()

    fun hasContent(s: PickerState) = s.edition != editions[0] || s.off.isNotEmpty() || s.log.any { it.isNotEmpty() }

    fun isOn(s: PickerState, id: Int) = id !in s.off
    fun poolIds(s: PickerState) = civs.filter { isOn(s, it.id) }.map { it.id }
    fun dlcIds(s: PickerState, dlc: String) = civs.filter { it.dlc == dlc && inEdition(it, s.edition) }.map { it.id }
    fun dlcOn(s: PickerState, dlc: String) = dlcIds(s, dlc).any { isOn(s, it) }
    fun round(s: PickerState) = s.log.last()
    fun drawnIds(s: PickerState) = round(s).map { it.id }
    fun drawnCount(s: PickerState) = drawnIds(s).count { isOn(s, it) }
    fun remainingIds(s: PickerState): List<Int> {
        val drawn = drawnIds(s).toSet()
        return poolIds(s).filter { it !in drawn }
    }

    fun closeRound(s: PickerState) {
        if (round(s).isNotEmpty()) s.log.add(mutableListOf())
    }

    fun trimLog(s: PickerState) {
        var total = s.log.sumOf { it.size }
        while (total > LOG_CAP && s.log.size > 1) {
            val oldest = s.log[0]
            if (oldest.isNotEmpty()) {
                oldest.removeAt(0)
                total--
            }
            if (oldest.isEmpty()) s.log.removeAt(0)
        }
    }

    fun freshMax(poolSize: Int) = maxOf(1, poolSize / 2)
    fun freshLimit(poolSize: Int, freshN: Int) = minOf(freshN, freshMax(poolSize))

    fun recentCivs(s: PickerState, n: Int): List<Int> {
        val out = mutableListOf<Int>()
        val seen = HashSet<Int>()
        for (r in s.log.indices.reversed()) {
            val entries = s.log[r]
            for (i in entries.indices.reversed()) {
                if (out.size >= n) return out
                if (seen.add(entries[i].id)) out += entries[i].id
            }
        }
        return out
    }

    fun drawCandidates(s: PickerState, f: Freshness): List<Int> {
        val pool = poolIds(s)
        val left = remainingIds(s).ifEmpty { pool }
        if (!f.fresh || pool.size < 2) return left
        val recent = recentCivs(s, freshLimit(pool.size, f.freshN))
        for (n in recent.size downTo 1) {
            val skip = recent.subList(0, n).toSet()
            val fresh = left.filter { it !in skip }
            if (fresh.isNotEmpty()) return fresh
        }
        return left
    }

    fun recordDraw(s: PickerState, id: Int) {
        if (remainingIds(s).isEmpty()) closeRound(s)
        round(s).add(Draw(id, drawnCount(s) + 1, poolIds(s).size))
        trimLog(s)
    }

    fun shareCode(s: PickerState, withDraws: Boolean): String {
        val code = StringBuilder(LINK_VERSION).append(B64[editions.indexOf(s.edition)])
        for (ch in 0 until (civs.size + 5) / 6) {
            var v = 0
            for (b in 0 until 6) {
                val id = ch * 6 + b
                if (id >= civs.size || isOn(s, id)) v = v or (1 shl b)
            }
            code.append(B64[v])
        }
        val draws = drawnIds(s).filter { isOn(s, it) }
        if (withDraws && draws.isNotEmpty()) code.append('.').append(draws.joinToString("") { B64[it].toString() })
        return code.toString()
    }

    fun parseShare(text: String): SharedLink? {
        val code = decodeUriComponent(text.trim().substringAfter('#').removePrefix("p=")) ?: return null
        val m = LINK.matchEntire(code) ?: return null
        val edition = editions.getOrNull(B64.indexOf(m.groupValues[1])) ?: return null
        val enabled = civs.map { c -> inEdition(c, edition) && bitOn(m.groupValues[2], c.id) }
        val draws = m.groupValues[3].map { B64.indexOf(it) }
        val valid = draws.all { it < civs.size && enabled[it] } && draws.toSet().size == draws.size
        return if (valid) SharedLink(edition, enabled, draws) else null
    }

    fun applyLink(s: PickerState, link: SharedLink) {
        s.edition = link.edition
        s.off.clear()
        for (c in civs) if (!link.enabled[c.id]) s.off += c.id
        applyEdition(s)
        closeRound(s)
        if (link.draws.isNotEmpty()) {
            val n = poolIds(s).size
            s.log[s.log.lastIndex] = link.draws.mapIndexedTo(mutableListOf()) { i, id -> Draw(id, i + 1, n) }
        }
        trimLog(s)
    }

    fun presetText(s: PickerState, fresh: Boolean): String {
        fun names(ids: List<Int>) = ids.map { civs[it].name }
        val lines = mutableListOf("CivStates:")
        civs.mapTo(lines) { "${it.name} ${if (isOn(s, it.id)) 1 else 0}" }
        lines += "DrawnCivs:"
        lines += names(drawnIds(s).filter { isOn(s, it) })
        lines += listOf("EditionState:", s.edition)
        if (fresh) {
            lines += "ContfreshCivArray:"
            lines += names(recentCivs(s, freshMax(poolIds(s).size)).reversed())
        }
        return lines.joinToString("") { "$it\r\n" }
    }

    fun parsePreset(text: String): Preset? {
        val sections = presetSections(text) ?: return null
        val ids = civs.associate { it.name to it.id }
        fun named(key: String) = sections[key].orEmpty().mapNotNull { ids[it] }
        val off = sections["states"].orEmpty().mapNotNullTo(mutableSetOf()) { offId(it, ids) }
        val edition = sections["edition"].orEmpty().lastOrNull { it in editions } ?: editions[0]
        return Preset(edition, off, named("draws"), named("history"))
    }

    fun applyPreset(s: PickerState, preset: Preset) {
        s.edition = preset.edition
        s.off.clear()
        s.off += preset.off
        applyEdition(s)
        val n = poolIds(s).size
        val draws = preset.draws.filterIndexed { i, id -> isOn(s, id) && preset.draws.indexOf(id) == i }
        val earlier = preset.history.filterIndexed { i, id -> id !in draws && preset.history.lastIndexOf(id) == i }
        s.log = mutableListOf(draws.mapIndexedTo(mutableListOf()) { i, id -> Draw(id, i + 1, n) })
        if (earlier.isNotEmpty()) s.log.add(0, earlier.mapTo(mutableListOf()) { Draw(it, 0, 0) })
    }

    private fun civId(e: JsonElement?): Int? = e.integer()?.takeIf { it in civs.indices }

    private companion object {

        val LINK = Regex("1([A-Za-z0-9_-])([A-Za-z0-9_-]+)(?:\\.([A-Za-z0-9_-]+))?")
        val LINE_END = Regex("\r?\n")
        val SPACES = Regex("\\s+")
        val LEADING_INT = Regex("^[+-]?(\\d+)")
        val PRESET_SECTIONS = mapOf(
            "CivStates:" to "states",
            "DrawnCivs:" to "draws",
            "EditionState:" to "edition",
            "ContfreshCivArray:" to "history",
        )

        fun jsonObject(raw: String?) =
            raw?.let { runCatching { Json.parseToJsonElement(it) }.getOrNull() } as? JsonObject

        fun keptRounds(log: List<MutableList<Draw>>): MutableList<MutableList<Draw>> {
            val kept = log.filterIndexedTo(mutableListOf()) { i, r -> r.isNotEmpty() || i == log.lastIndex }
            if (kept.isEmpty()) kept += mutableListOf<Draw>()
            val seen = HashSet<Int>()
            kept[kept.lastIndex] = kept.last().filterTo(mutableListOf()) { seen.add(it.id) }
            return kept
        }

        fun bitOn(bits: String, id: Int) =
            id / 6 >= bits.length || ((B64.indexOf(bits[id / 6]) shr (id % 6)) and 1) == 1

        fun presetSections(text: String): Map<String, List<String>>? {
            val sections = mutableMapOf<String, MutableList<String>>()
            var section: MutableList<String>? = null
            for (line in text.split(LINE_END).map { it.trim() }.takeWhile { it.isNotEmpty() }) {
                val header = PRESET_SECTIONS[line]
                if (header != null) section = sections.getOrPut(header) { mutableListOf() } else section?.add(line)
            }
            return sections.takeIf { it.isNotEmpty() }
        }

        fun offId(line: String, ids: Map<String, Int>): Int? {
            val parts = line.split(SPACES)
            return ids[parts[0]]?.takeIf { isZero(parts.getOrNull(1)) }
        }

        fun isZero(text: String?) = text?.let { LEADING_INT.find(it) }?.groupValues?.get(1)?.all { it == '0' } == true

        fun JsonElement?.integer(): Int? {
            val p = this as? JsonPrimitive ?: return null
            if (p.isString) return null
            val d = p.doubleOrNull ?: return null
            return if (d % 1.0 == 0.0 && abs(d) <= Int.MAX_VALUE) d.toInt() else null
        }

        fun decodeUriComponent(s: String): String? {
            val out = StringBuilder()
            var i = 0
            while (i < s.length) {
                if (s[i] != '%') {
                    out.append(s[i++])
                    continue
                }
                val bytes = ByteArrayOutputStream()
                i = percentBytes(s, i, bytes) ?: return null
                out.append(utf8(bytes.toByteArray()) ?: return null)
            }
            return out.toString()
        }

        fun percentBytes(s: String, start: Int, bytes: ByteArrayOutputStream): Int? {
            var i = start
            while (i < s.length && s[i] == '%') {
                bytes.write(hexByte(s, i) ?: return null)
                i += 3
            }
            return i
        }

        fun hexByte(s: String, i: Int): Int? {
            if (i + 2 >= s.length) return null
            val hi = Character.digit(s[i + 1], 16)
            val lo = Character.digit(s[i + 2], 16)
            return if (hi < 0 || lo < 0) null else hi * 16 + lo
        }

        fun utf8(bytes: ByteArray): String? {
            val decoder = Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
            return runCatching { decoder.decode(ByteBuffer.wrap(bytes)).toString() }.getOrNull()
        }
    }
}

class Picker(private val rng: MersenneTwister?) {
    private var aheadFrom: List<Int> = emptyList()
    private var aheadId: Int? = null

    fun next(from: List<Int>): Int? {
        val rng = rng
        val id = if (from.isEmpty() || rng == null) null else choose(from, rng)
        aheadFrom = from
        aheadId = id
        return id
    }

    private fun choose(from: List<Int>, rng: MersenneTwister): Int {
        val before = aheadFrom.toSet()
        val joined = from.filter { it !in before }
        val dropped = from.size - joined.size < aheadFrom.size
        val id = aheadId
        return when {
            id == null || (joined.isNotEmpty() && dropped) -> from[rng.int(0, from.lastIndex)]
            joined.isNotEmpty() && rng.int(0, from.lastIndex) >= aheadFrom.size -> joined[rng.int(0, joined.lastIndex)]
            joined.isEmpty() && id !in from -> from[rng.int(0, from.lastIndex)]
            else -> id
        }
    }
}

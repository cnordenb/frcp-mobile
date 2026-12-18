package net.frcp.app.device

import android.content.ContentResolver
import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream

class ReadFile(val name: String?, val text: String?) {
    fun shownName() = name ?: "That file"
}

interface PresetFiles {
    suspend fun write(uri: Uri, text: String): Boolean

    suspend fun read(uri: Uri, max: Int): ReadFile
}

class DocumentFiles(private val resolver: ContentResolver) : PresetFiles {
    override suspend fun write(uri: Uri, text: String) = withContext(Dispatchers.IO) {
        runCatching {
            val truncating = runCatching { resolver.openOutputStream(uri, "wt") }.getOrNull()
            val out = truncating ?: resolver.openOutputStream(uri, "w")
            checkNotNull(out).use { it.write(text.toByteArray()) }
        }.isSuccess
    }

    override suspend fun read(uri: Uri, max: Int) = withContext(Dispatchers.IO) {
        ReadFile(runCatching { displayName(uri) }.getOrNull(), runCatching { text(uri, max) }.getOrNull())
    }

    private fun displayName(uri: Uri) =
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use(::firstString)

    private fun text(uri: Uri, max: Int) = resolver.openInputStream(uri)?.use { readText(it, max) }
}

private fun firstString(c: Cursor) = if (c.moveToFirst()) c.getString(0) else null

private fun readText(input: InputStream, max: Int): String? {
    val out = ByteArrayOutputStream()
    val chunk = ByteArray(8192)
    generateSequence { input.read(chunk).takeIf { it >= 0 } }
        .takeWhile { out.size() <= max }
        .forEach { out.write(chunk, 0, it) }
    return textWithin(out, max)
}

private fun textWithin(out: ByteArrayOutputStream, max: Int) =
    if (out.size() > max) null else out.toByteArray().toString(Charsets.UTF_8)

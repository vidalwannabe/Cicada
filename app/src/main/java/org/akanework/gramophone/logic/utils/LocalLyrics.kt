package org.akanework.gramophone.logic.utils

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.DocumentsContract
import android.util.Log
import org.akanework.gramophone.logic.utils.MediaStoreUtils.Lyric
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream

internal object LocalLyrics {
    const val FOLDER = "lyrics_folder"
    const val STORAGE_PROVIDER = "com.android.externalstorage.documents"
    private const val MAX_BYTES = 1024 * 1024

    fun load(context: Context, music: File, folder: String?, trim: Boolean): MutableList<Lyric>? {
        val parent = music.parentFile ?: return null
        val tree = folder?.let(Uri::parse)
        val documents by lazy { tree?.let { findDocuments(context, it, parent, music.nameWithoutExtension) } }
        return load(music, trim) { extension ->
            documents?.get(extension)?.let { context.contentResolver.openInputStream(it) }
        }
    }

    internal fun load(
        music: File,
        trim: Boolean,
        fallback: (String) -> InputStream? = { null }
    ): MutableList<Lyric>? {
        val parent = music.parentFile ?: return null
        val stem = music.nameWithoutExtension
        val variants by lazy {
            parent.listFiles { _, name ->
                name.startsWith("$stem.", ignoreCase = true) &&
                    name.substringBeforeLast('.').equals(stem, ignoreCase = true)
            }.orEmpty()
        }
        for (extension in listOf("ttml", "lrc")) {
            try {
                val direct = File(parent, "$stem.$extension")
                val local = try {
                    val file = if (direct.isFile) direct else variants.firstOrNull {
                        it.extension.equals(extension, ignoreCase = true) && it.isFile
                    }
                    file?.inputStream()
                } catch (_: IOException) {
                    null
                } catch (_: SecurityException) {
                    null
                }
                val stream = local ?: fallback(extension) ?: continue
                val text = stream.use { readText(it) }
                if (text.isBlank()) continue
                val lines = if (extension == "ttml") TtmlLyrics.parse(text, trim)
                    else LrcUtils.parseLrcString(text, trim)
                if (lines.any { it.content.isNotBlank() }) return lines
            } catch (failure: Exception) {
                Log.w("LocalLyrics", "Cannot read $extension lyrics: ${failure.javaClass.simpleName}")
            }
        }
        return null
    }

    private fun readText(input: InputStream): String {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val count = input.read(buffer)
            if (count == -1) break
            require(output.size() + count <= MAX_BYTES)
            output.write(buffer, 0, count)
        }
        val bytes = output.toByteArray()
        val utf16 = bytes.size >= 2 && (
            (bytes[0] == 0xff.toByte() && bytes[1] == 0xfe.toByte()) ||
                (bytes[0] == 0xfe.toByte() && bytes[1] == 0xff.toByte())
            )
        return bytes.toString(if (utf16) Charsets.UTF_16 else Charsets.UTF_8).removePrefix("\uFEFF")
    }

    // The system's local storage picker grants a tree, not access to arbitrary files.
    private fun findDocuments(context: Context, tree: Uri, parent: File, stem: String): Map<String, Uri> {
        if (tree.authority != STORAGE_PROVIDER) return emptyMap()
        val root = DocumentsContract.getTreeDocumentId(tree)
        val volume = root.substringBefore(':')
        val mount = if (volume == "primary") Environment.getExternalStorageDirectory()
            else File("/storage", volume)
        val directory = File(mount, root.substringAfter(':')).canonicalFile
        val path = parent.canonicalFile
        if (!path.startsWith(directory)) return emptyMap()
        val id = "$volume:${path.relativeTo(mount.canonicalFile).path}"
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, id)
        val columns = arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_DOCUMENT_ID)
        val matches = mutableMapOf<String, Uri>()
        context.contentResolver.query(children, columns, null, null, null)?.use { cursor ->
            while (cursor.moveToNext()) {
                val name = cursor.getString(0) ?: continue
                val ext = name.substringAfterLast('.').lowercase()
                if ((ext == "ttml" || ext == "lrc") && name.equals("$stem.$ext", true)) {
                    matches[ext] = DocumentsContract.buildDocumentUriUsingTree(tree, cursor.getString(1))
                }
            }
        }
        return matches
    }
}

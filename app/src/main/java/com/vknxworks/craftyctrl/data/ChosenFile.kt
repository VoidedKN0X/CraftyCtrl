package com.vknxworks.craftyctrl.data

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns

/**
 * The file chosen in Android's file page for something that wasn't written in the end. That page makes a new, empty file,
 * but an existing one can be picked there too: then it's still whole, and deleting it would lose it.
 */
internal object ChosenFile {
    /** Only a file that is known to be empty, by its [size] and by what it gives ([firstByte], -1 at the end), may go. */
    fun mayDelete(size: Long?, firstByte: Int?): Boolean = size == 0L && firstByte == -1

    /** Deletes the file at [uri] when it's empty. Call it only when nothing was written, off the main thread. */
    fun deleteIfEmpty(resolver: ContentResolver, uri: Uri) {
        if (isEmpty(resolver, uri)) runCatching { DocumentsContract.deleteDocument(resolver, uri) }
    }

    /** False also when it can't be told. Off the main thread. */
    fun isEmpty(resolver: ContentResolver, uri: Uri): Boolean = runCatching {
        val size = resolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { if (it.moveToFirst() && !it.isNull(0)) it.getLong(0) else null }
        mayDelete(size, resolver.openInputStream(uri)?.use { it.read() })
    }.getOrDefault(false)
}

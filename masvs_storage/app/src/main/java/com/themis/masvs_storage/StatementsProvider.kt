package com.themis.masvs_storage

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import java.io.File
import java.io.FileNotFoundException

/**
 * Meant to share account statements from `files/`, but resolves the requested
 * path against the whole app data directory and is exported without any permission.
 */
class StatementsProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        val context = context ?: throw FileNotFoundException("No context")
        val relativePath = uri.path.orEmpty().removePrefix("/")
        val file = File(context.dataDir, relativePath)
        if (!file.isFile) throw FileNotFoundException(uri.toString())

        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    }

    override fun getType(uri: Uri): String = "application/octet-stream"

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor? {
        val context = context ?: return null
        val directory = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            File(context.dataDir, uri.path.orEmpty().removePrefix("/"))
        } else {
            TODO("VERSION.SDK_INT < N")
        }
        val children = directory.listFiles() ?: return null

        val cursor = MatrixCursor(arrayOf(OpenableColumns.DISPLAY_NAME, "is_directory"))
        children.forEach { child ->
            cursor.addRow(arrayOf<Any>(child.name, if (child.isDirectory) 1 else 0))
        }
        return cursor
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = 0

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = 0
}

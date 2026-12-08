package com.themis.check

import android.content.ContentResolver
import android.content.pm.PackageManager
import android.content.pm.ProviderInfo
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri

class MainActivity : ComponentActivity() {
    private companion object {
        val STATEMENT_URI: Uri =
            "content://com.themis.masvs_storage.statements/files/statement.txt".toUri()

        val DB_URI: Uri =
            "content://com.themis.masvs_storage.statements/databases/payments.db".toUri()

        val PREFS_URI: Uri =
            "content://com.themis.masvs_storage.statements/shared_prefs/session.xml".toUri()


    }

    private var statement by mutableStateOf("")

    // region UI

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Button(onClick = ::onButtonClick) {
                        Text(text = "Button")
                    }
                    Button(onClick = ::onProvidersButtonClick) {
                        Text(text = "Exported providers")
                    }
                    Text(text = statement, color = Color.White)
                }
            }
        }
    }

    private fun onProvidersButtonClick() {
        Thread {
            statement = getExportedProviders().mapNotNull { it.authority }.joinToString("\n")
        }.start()
    }

    private fun onButtonClick() {
        Thread {
//            statement = try {
//                contentResolver.openInputStream(STATEMENT_URI)
//                    ?.bufferedReader()
//                    ?.use { it.readText() }
//                    ?: "Could not open $STATEMENT_URI"
//            } catch (e: Exception) {
//                Log.e("A", "Failed to read statement", e)
//                "Error: ${e.message}"
//            }
//

            statement = ""

            val providers = getExportedProviders()//.filter { it.authority?.contains("storage") == true }

            val list = mutableListOf<Uri>()
            for (provider in providers) {
                list.addAll(
                    listOf(
                        "content://${provider.authority}/files".toUri(),
                        "content://${provider.authority}/shared_prefs".toUri(),
                        "content://${provider.authority}/databases".toUri(),
                    )
                )
            }

            Log.d("DUPA", list.toString())

            for (sublist in list) {
                try {
                    scan(contentResolver, sublist).forEach { uri ->
                        statement += "\n $uri"
                    }
                } catch (e: Throwable) {
                    Log.d("TAG", "CAUGHT $e")
                }
            }
        }.start()
    }

    // endregion

    fun scan(resolver: ContentResolver, directory: Uri): List<Uri> {
        val files = mutableListOf<Uri>()

        resolver.query(directory, null, null, null, null)?.use { cursor ->
            val nameColumn = cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)
            val isDirectoryColumn = cursor.getColumnIndexOrThrow("is_directory")

            while (cursor.moveToNext()) {
                val child = directory.buildUpon().appendPath(cursor.getString(nameColumn)).build()
                if (cursor.getInt(isDirectoryColumn) == 1) {
                    files += scan(resolver, child)
                } else {
                    files += child
                }
            }
        }

        return files
    }

    /** Returns the application ids of all installed apps, sorted alphabetically. */
    @Suppress("DEPRECATION") // The replacement overload requires API 33.
    fun getInstalledApplicationIds(): List<String> =
        packageManager.getInstalledApplications(0)
            .map { it.packageName }
            .sorted()

    /** Returns the exported content providers of all installed apps. */
    @Suppress("DEPRECATION") // The replacement overload requires API 33.
    fun getExportedProviders(): List<ProviderInfo> =
        packageManager.getInstalledPackages(PackageManager.GET_PROVIDERS)
            .flatMap { it.providers.orEmpty().asIterable() }
            .filter { it.exported }


}

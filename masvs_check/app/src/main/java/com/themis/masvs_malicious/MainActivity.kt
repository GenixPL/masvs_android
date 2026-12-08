package com.themis.check

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.content.ContentResolver
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
                    Text(text = statement, color = Color.White)
                }
            }
        }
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
//            statement += try {
//                contentResolver.openInputStream(DB_URI)
//                    ?.bufferedReader()
//                    ?.use { it.readText() }
//                    ?: "Could not open $DB_URI"
//            } catch (e: Exception) {
//                Log.e("A", "Failed to read db", e)
//                "Error: ${e.message}"
//            }
//
//            statement += try {
//                contentResolver.openInputStream(PREFS_URI)
//                    ?.bufferedReader()
//                    ?.use { it.readText() }
//                    ?: "Could not open $PREFS_URI"
//            } catch (e: Exception) {
//                Log.e("A", "Failed to read prefs", e)
//                "Error: ${e.message}"
//            }

            val appIds = getInstalledApplicationIds()

            val list = mutableListOf<Uri>()

            for (appId in appIds)
                list.addAll(
                    listOf(
                        "content://$appId.statements/files".toUri(),
                        "content://$appId.statements/shared_prefs".toUri(),
                        "content://$appId.statements/databases".toUri(),
//                        "content://com.themis.masvs_storage.statements/databases".toUri(),
                    )
                )

            //   <uses-permission android:name="android.permission.QUERY_ALL_PACKAGES" />
            //
            //  Then ask PackageManager:
            //
            //  val providers = packageManager
            //      .getInstalledPackages(PackageManager.GET_PROVIDERS) // use PackageInfoFlags on API 33+
            //      .flatMap { it.providers?.toList().orEmpty() }
            //      .filter { it.exported }
            //
            //  providers.forEach {
            //      Log.d(
            //          "Providers",
            //          "${it.packageName} | ${it.authority} | read=${it.readPermission} write=${it.writePermission}",
            //      )
            //  }

            for (sublist in list) {
                scan(contentResolver, sublist).forEach { uri ->
                    statement += "\n $sublist"

                    // Content
                    // val text = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }

                    statement += uri.toString().split("/").takeLast(2).joinToString("/")
                }

                statement += "\n"
            }

            statement = statement.replace(Regex("""(\r?\n){3,}"""), "\n\n")
        }.start()
    }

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


}

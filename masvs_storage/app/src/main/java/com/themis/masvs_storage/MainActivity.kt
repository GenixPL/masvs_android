package com.themis.masvs_storage

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Button(onClick = ::saveToInternalStorage) {
                        Text(text = "save to internal storage")
                    }
                }
            }
        }
    }

    private fun saveToInternalStorage() {
        val fileName = "sensitive_info.txt"
        val fileContents = "DUPA-SECRET-INTERNAL-STORAGE"
        File(filesDir, fileName).bufferedWriter().use { writer ->
            writer.write(fileContents)
        }

        Toast.makeText(this, "DONE", Toast.LENGTH_SHORT).show()
    }
}

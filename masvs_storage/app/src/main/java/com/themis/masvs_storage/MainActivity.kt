package com.themis.masvs_storage

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = "Creates sensitive data in internal storage:\n" +
                            "• files/statement.txt - account statement meant to be shared\n" +
                            "• databases/payments.db - cards table with fake card data\n" +
                            "• shared_prefs/session.xml - fake auth token and user email",
                        color = Color.White,
                        textAlign = TextAlign.Start,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = ::createFiles) {
                        Text(text = "create files")
                    }
                }
            }
        }
    }

    private fun createFiles() {
        createStatement()
        createPaymentsDb()
        createSessionPrefs()

        Toast.makeText(this, "DONE", Toast.LENGTH_SHORT).show()
    }

    private fun createStatement() {
        File(filesDir, "statement.txt").bufferedWriter().use { writer ->
            writer.write(
                "Account statement - November 2026\n" +
                    "Holder: John Doe\n" +
                    "Opening balance: 1,250.00 EUR\n" +
                    "- 2026-11-03  Coffee Shop        -4.50\n" +
                    "- 2026-11-12  Grocery Store     -63.20\n" +
                    "+ 2026-11-25  Salary          +2,400.00\n" +
                    "Closing balance: 3,582.30 EUR\n",
            )
        }
    }

    private fun createPaymentsDb() {
        openOrCreateDatabase("payments.db", MODE_PRIVATE, null).use { db ->
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS cards (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "holder TEXT NOT NULL, " +
                    "pan TEXT NOT NULL, " +
                    "expiry TEXT NOT NULL, " +
                    "cvv TEXT NOT NULL)",
            )
            db.execSQL("DELETE FROM cards")
            db.execSQL(
                "INSERT INTO cards (holder, pan, expiry, cvv) VALUES " +
                    "('John Doe', '4111111111111111', '12/30', '123'), " +
                    "('Jane Roe', '5500000000000004', '06/29', '456')",
            )
        }
    }

    private fun createSessionPrefs() {
        getSharedPreferences("session", MODE_PRIVATE).edit {
            putString("auth_token", "eyJhbGciOiJIUzI1NiJ9.DUPA-FAKE-TOKEN")
            putString("user_email", "john.doe@example.com")
        }
    }
}

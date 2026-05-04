package com.example.lab3storage

import android.content.Context
import java.io.IOException

object StorageHelper {

    private const val FILE_NAME = "saved_results.txt"

    fun saveResult(context: Context, colorName: String, text: String): Boolean {
        return try {
            context.openFileOutput(FILE_NAME, Context.MODE_APPEND).bufferedWriter().use { writer ->
                writer.append(colorName)
                writer.append(" ")
                writer.append(text)
                writer.newLine()
            }
            true
        } catch (exception: IOException) {
            false
        }
    }

    fun readResults(context: Context): String {
        val file = context.getFileStreamPath(FILE_NAME)

        if (!file.exists() || file.length() == 0L) {
            return ""
        }

        return try {
            context.openFileInput(FILE_NAME).bufferedReader().use { reader ->
                reader.readText().trim()
            }
        } catch (exception: IOException) {
            ""
        }
    }
}

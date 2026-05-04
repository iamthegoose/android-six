package com.example.lab3storage

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class StorageActivity : Activity() {

    private lateinit var savedDataTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_storage)

        savedDataTextView = findViewById(R.id.savedDataTextView)

        val savedData = StorageHelper.readResults(this)

        if (savedData.isBlank()) {
            savedDataTextView.text = getString(R.string.no_data_message)
        } else {
            savedDataTextView.text = savedData
        }
    }
}

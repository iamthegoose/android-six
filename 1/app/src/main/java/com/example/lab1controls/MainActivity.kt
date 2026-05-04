package com.example.lab1controls

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var inputEditText: EditText
    private lateinit var colorRadioGroup: RadioGroup
    private lateinit var okButton: Button
    private lateinit var cancelButton: Button
    private lateinit var resultTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        inputEditText = findViewById(R.id.inputEditText)
        colorRadioGroup = findViewById(R.id.colorRadioGroup)
        okButton = findViewById(R.id.okButton)
        cancelButton = findViewById(R.id.cancelButton)
        resultTextView = findViewById(R.id.resultTextView)

        okButton.setOnClickListener {
            val inputText = inputEditText.text.toString()
            val selectedColorId = colorRadioGroup.checkedRadioButtonId

            if (inputText.isBlank() || selectedColorId == -1) {
                Toast.makeText(
                    this,
                    "Завершіть введення всіх даних",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val selectedColor = when (selectedColorId) {
                R.id.redRadioButton -> Color.RED
                R.id.greenRadioButton -> Color.GREEN
                R.id.blueRadioButton -> Color.BLUE
                else -> Color.BLACK
            }

            resultTextView.text = inputText
            resultTextView.setTextColor(selectedColor)
        }

        cancelButton.setOnClickListener {
            inputEditText.text.clear()

            resultTextView.text = ""

            colorRadioGroup.clearCheck()
        }
    }
}

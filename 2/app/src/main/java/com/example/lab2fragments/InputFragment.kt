package com.example.lab2fragments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.fragment.app.Fragment

class InputFragment : Fragment() {

    private lateinit var inputEditText: EditText
    private lateinit var colorRadioGroup: RadioGroup
    private lateinit var okButton: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_input, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        inputEditText = view.findViewById(R.id.inputEditText)
        colorRadioGroup = view.findViewById(R.id.colorRadioGroup)
        okButton = view.findViewById(R.id.okButton)

        okButton.setOnClickListener {
            val inputText = inputEditText.text.toString()
            val selectedColorId = colorRadioGroup.checkedRadioButtonId

            if (inputText.isBlank() || selectedColorId == -1) {
                Toast.makeText(
                    requireContext(),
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

            (activity as? OnInputCompleteListener)?.onInputComplete(
                inputText,
                selectedColor
            )
        }
    }

    fun clearFields() {
        inputEditText.text.clear()
        colorRadioGroup.clearCheck()
    }

    interface OnInputCompleteListener {
        fun onInputComplete(inputText: String, selectedColor: Int)
    }
}

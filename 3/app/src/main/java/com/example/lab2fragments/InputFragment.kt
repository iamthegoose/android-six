package com.example.lab3storage

import android.content.Intent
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
    private lateinit var openButton: Button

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
        openButton = view.findViewById(R.id.openButton)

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

            val selectedColor: Int
            val selectedColorName: String

            when (selectedColorId) {
                R.id.redRadioButton -> {
                    selectedColor = Color.RED
                    selectedColorName = "RED"
                }

                R.id.greenRadioButton -> {
                    selectedColor = Color.GREEN
                    selectedColorName = "GREEN"
                }

                R.id.blueRadioButton -> {
                    selectedColor = Color.BLUE
                    selectedColorName = "BLUE"
                }

                else -> {
                    selectedColor = Color.BLACK
                    selectedColorName = "UNKNOWN"
                }
            }

            (activity as? OnInputCompleteListener)?.onInputComplete(
                inputText,
                selectedColor
            )

            val isSaved = StorageHelper.saveResult(
                requireContext(),
                selectedColorName,
                inputText
            )

            if (isSaved) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.save_success_message),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.save_error_message),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        openButton.setOnClickListener {
            val intent = Intent(requireContext(), StorageActivity::class.java)
            startActivity(intent)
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

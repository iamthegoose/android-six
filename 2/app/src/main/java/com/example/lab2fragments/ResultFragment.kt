package com.example.lab2fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment

class ResultFragment : Fragment() {

    private lateinit var resultTextView: TextView
    private lateinit var cancelButton: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_result, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        resultTextView = view.findViewById(R.id.resultTextView)
        cancelButton = view.findViewById(R.id.cancelButton)

        val resultText = arguments?.getString(ARG_TEXT) ?: ""
        val resultColor = arguments?.getInt(ARG_COLOR) ?: 0

        resultTextView.text = resultText
        resultTextView.setTextColor(resultColor)

        cancelButton.setOnClickListener {
            (activity as? OnCancelClickListener)?.onCancelClicked()
        }
    }

    interface OnCancelClickListener {
        fun onCancelClicked()
    }

    companion object {
        private const val ARG_TEXT = "ARG_TEXT"
        private const val ARG_COLOR = "ARG_COLOR"

        fun newInstance(text: String, color: Int): ResultFragment {
            val fragment = ResultFragment()
            val arguments = Bundle()
            arguments.putString(ARG_TEXT, text)
            arguments.putInt(ARG_COLOR, color)
            fragment.arguments = arguments
            return fragment
        }
    }
}

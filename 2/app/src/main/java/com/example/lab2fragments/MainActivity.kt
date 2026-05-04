package com.example.lab2fragments

import android.os.Bundle
import androidx.fragment.app.FragmentActivity

class MainActivity : FragmentActivity(),
    InputFragment.OnInputCompleteListener,
    ResultFragment.OnCancelClickListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(
                    R.id.inputFragmentContainer,
                    InputFragment(),
                    INPUT_FRAGMENT_TAG
                )
                .commit()
        }
    }

    override fun onInputComplete(inputText: String, selectedColor: Int) {
        val resultFragment = ResultFragment.newInstance(inputText, selectedColor)

        supportFragmentManager.beginTransaction()
            .replace(
                R.id.resultFragmentContainer,
                resultFragment,
                RESULT_FRAGMENT_TAG
            )
            .commit()
    }

    override fun onCancelClicked() {
        val inputFragment = supportFragmentManager
            .findFragmentByTag(INPUT_FRAGMENT_TAG) as? InputFragment
        inputFragment?.clearFields()

        val resultFragment = supportFragmentManager
            .findFragmentByTag(RESULT_FRAGMENT_TAG)

        if (resultFragment != null) {
            supportFragmentManager.beginTransaction()
                .remove(resultFragment)
                .commit()
        }
    }

    companion object {
        private const val INPUT_FRAGMENT_TAG = "INPUT_FRAGMENT"
        private const val RESULT_FRAGMENT_TAG = "RESULT_FRAGMENT"
    }
}

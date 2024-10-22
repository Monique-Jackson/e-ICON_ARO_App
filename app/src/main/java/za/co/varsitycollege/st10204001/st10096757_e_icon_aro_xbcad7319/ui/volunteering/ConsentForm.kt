package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import android.content.Context
import android.content.SharedPreferences
import android.widget.TextView
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper

class ConsentForm : Fragment() {
    private lateinit var firebaseHelper: FirebaseHelper
    private lateinit var sharedPreferences: SharedPreferences
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_consent_form, container, false)
        sharedPreferences = requireContext().getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        updateBackground(view)
        updateTextColors(view)

        // Initialize FirebaseHelper
        firebaseHelper = FirebaseHelper(requireContext())

        // Initialize buttons
        setupButtons(view)
        setupEditText(view)

        return view
    }
    // Code to force the text colour to change to white
    private fun updateTextColors(view: View) {
        val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
        val textColor = if (isDarkModeOn) resources.getColor(R.color.white, null) else resources.getColor(R.color.black, null)
        val greyTextColor = if (isDarkModeOn) resources.getColor(R.color.dark_grey, null) else resources.getColor(R.color.dark_grey, null)

        // Update text colors
        view.findViewById<TextView>(R.id.agreement_textView).setTextColor(greyTextColor)
        view.findViewById<TextView>(R.id.terms_textView).setTextColor(textColor)
        view.findViewById<TextView>(R.id.update_textView).setTextColor(greyTextColor)
        view.findViewById<TextView>(R.id.i_textView).setTextColor(textColor)
        view.findViewById<EditText>(R.id.name_editTextText).setTextColor(textColor)
        view.findViewById<TextView>(R.id.terms_heading_textView).setTextColor(textColor)
        view.findViewById<TextView>(R.id.bullet_a_textView).setTextColor(textColor)
        view.findViewById<TextView>(R.id.bullet_b_textView).setTextColor(textColor)
        view.findViewById<TextView>(R.id.bullet_c_textView).setTextColor(textColor)
        view.findViewById<TextView>(R.id.bullet_d_textView).setTextColor(textColor)
    }

    // This forces the background to change manually
    private fun updateBackground(view: View) {
        val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
        if (isDarkModeOn) {
            view.setBackgroundColor(resources.getColor(R.color.black, null))
        } else {
            view.setBackgroundColor(resources.getColor(R.color.white, null))
        }
    }

    //Navigation Buttons Set Up
    private fun setupButtons(view: View) {
        val backButton = view.findViewById<Button>(R.id.back_btn)
        val acceptButton = view.findViewById<Button>(R.id.accept_continue_button)

        backButton.setOnClickListener {
            findNavController().navigate(R.id.action_consentForm_to_volunteerScreen)
        }

        //Makes sure name entered matches the one in the database
        acceptButton.setOnClickListener {
            val nameEditText = view.findViewById<EditText>(R.id.name_editTextText)
            val enteredName = nameEditText.text.toString()

            // Get current user ID
            val currentUser = firebaseHelper.getCurrentUser()
            currentUser?.let {
                val uid = it.uid  // Using the UID to find the correct user node

                // Retrieve full name from the database
                firebaseHelper.getUserFullName(uid, { fullName ->
                    // Check if entered name matches full name from the database
                    if (enteredName.equals(fullName, ignoreCase = true)) {
                        // Update user's consent status in the database
                        firebaseHelper.updateUserConsent(uid, {
                            Toast.makeText(requireContext(), "Consent accepted!", Toast.LENGTH_SHORT).show()
                            findNavController().navigate(R.id.action_consentForm_to_volunteerApplication)
                        }, { error ->
                            Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
                        })
                    } else {
                        // Show error message to the user
                        Toast.makeText(requireContext(), "Name does not match.", Toast.LENGTH_SHORT).show()
                    }
                }, { error ->
                    Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
                })
            }
        }
    }

    // Setup EditText to enable/disable accept button based on input
    private fun setupEditText(view: View) {
        val nameEditText = view.findViewById<EditText>(R.id.name_editTextText)
        val acceptButton = view.findViewById<Button>(R.id.accept_continue_button)

        // Initially disable the accept button
        acceptButton.isEnabled = false

        nameEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Enable or disable the accept button based on whether there is text
                acceptButton.isEnabled = s.toString().isNotEmpty()
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }
}
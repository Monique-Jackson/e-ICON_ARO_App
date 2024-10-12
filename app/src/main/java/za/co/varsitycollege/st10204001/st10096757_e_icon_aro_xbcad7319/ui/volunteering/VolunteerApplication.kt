package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.authentication.SignIn

class VolunteerApplication : Fragment() {

    private lateinit var backBtn: ImageView
    private lateinit var submitBtn: Button
    private lateinit var howVolunteerSpinner: Spinner
    private lateinit var communityServiceSpinner: Spinner
    private lateinit var criminalRecSpinner: Spinner
    private lateinit var driversLicenceeSpinner: Spinner

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_volunteer_application, container, false)

        //Setting up components
        setupClickListeners(view)
        setupVolunteeSpinners(view)
        setupYesNoSpinners(view)

        return view
    }


    //Method for onClickListeners for Buttons
    private fun setupClickListeners(view: View) {

        // Initialize views and Firebase
        backBtn = view.findViewById(R.id.back_btn_imageView)
        submitBtn = view.findViewById(R.id.submit_button)


        // Navigate back on clicking the back button
        backBtn.setOnClickListener {
            findNavController().popBackStack() // Navigate back in the fragment stack
        }

    }

    //Method for setting up Spinner
    private fun setupVolunteeSpinners(view: View)  {
        howVolunteerSpinner = view.findViewById(R.id.how_volunteer_spinner)

        // Create an ArrayAdapter using the string array and a default spinner layout
        val adapter = context?.let {
            ArrayAdapter.createFromResource(
                it,
                R.array.volunteer_options,
                android.R.layout.simple_spinner_item
            )
        }

        // Specify the layout to use when the list of choices appears
        if (adapter != null) {
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        // Apply the adapter to the spinner
        howVolunteerSpinner.adapter = adapter
    }

    private fun setupYesNoSpinners(view: View)  {
        communityServiceSpinner = view.findViewById(R.id.com_serve_spinner)
        criminalRecSpinner = view.findViewById(R.id.criminal_rec_spinner)
        driversLicenceeSpinner = view.findViewById(R.id.drivers_licence_spinner)

        // Create an ArrayAdapter using the string array and a default spinner layout
        val adapter = context?.let {
            ArrayAdapter.createFromResource(
                it,
                R.array.yes_no_options,
                android.R.layout.simple_spinner_item
            )
        }

        // Specify the layout to use when the list of choices appears
        if (adapter != null) {
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        // Apply the adapter to the spinner
        communityServiceSpinner.adapter = adapter
        criminalRecSpinner.adapter = adapter
        driversLicenceeSpinner.adapter = adapter
    }
}
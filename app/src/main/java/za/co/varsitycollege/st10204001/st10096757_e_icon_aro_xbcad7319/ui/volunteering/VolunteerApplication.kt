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
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.authentication.SignIn

class VolunteerApplication : Fragment() {

    private lateinit var firebaseHelper: FirebaseHelper

    private lateinit var backBtn: ImageView
    private lateinit var submitBtn: Button
    private lateinit var howVolunteerSpinner: Spinner
    private lateinit var communityServiceSpinner: Spinner
    private lateinit var criminalRecSpinner: Spinner
    private lateinit var driversLicenceSpinner: Spinner

    private lateinit var firstNameEditText: TextInputEditText
    private lateinit var lastNameEditText: TextInputEditText
    private lateinit var emailEditText: TextInputEditText
    private lateinit var phoneEditText: TextInputEditText
    private lateinit var streetAddressEditText: TextInputEditText
    private lateinit var suburbEditText: TextInputEditText
    private lateinit var whyWorkEditText: TextInputEditText
    private lateinit var communityHoursEditText: TextInputEditText
    private lateinit var startDateEditText: TextInputEditText
    private lateinit var endDateEditText: TextInputEditText
    private lateinit var referenceNameEditText: TextInputEditText
    private lateinit var referenceNumberEditText: TextInputEditText
    private lateinit var emergencyNameEditText: TextInputEditText
    private lateinit var emergencyRelationshipEditText: TextInputEditText
    private lateinit var emergencyNumberEditText: TextInputEditText

    private lateinit var submitButton: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_volunteer_application, container, false)

        // Initialize views using findViewById
        firstNameEditText = view.findViewById(R.id.first_name_edit_text)
        lastNameEditText = view.findViewById(R.id.last_name_edit_text)
        emailEditText = view.findViewById(R.id.email_edit_text)
        phoneEditText = view.findViewById(R.id.phone_number_edit_text)
        streetAddressEditText = view.findViewById(R.id.street_address_edit_text)
        suburbEditText = view.findViewById(R.id.suburb_edit_text)
        whyWorkEditText = view.findViewById(R.id.why_work_edit_text)
        communityHoursEditText = view.findViewById(R.id.community_hours_edit_text)
        startDateEditText = view.findViewById(R.id.start_date_edit_text)
        endDateEditText = view.findViewById(R.id.end_date_edit_text)
        referenceNameEditText = view.findViewById(R.id.reference_name_edit_text)
        referenceNumberEditText = view.findViewById(R.id.reference_number_edit_text)
        emergencyNameEditText = view.findViewById(R.id.emergency_name_edit_text)
        emergencyRelationshipEditText = view.findViewById(R.id.emergency_relationship_edit_text)
        emergencyNumberEditText = view.findViewById(R.id.emergency_number_edit_text)

        firebaseHelper = FirebaseHelper(requireContext())
        submitButton = view.findViewById(R.id.submit_button)

        //Setting up components
        setupClickListeners(view)
        setupVolunteeSpinners(view)
        setupYesNoSpinners(view)
        submitButton.setOnClickListener {
            saveVolunteerInfo()
        }

        return view
    }

    private fun saveVolunteerInfo() {
        val firstName = firstNameEditText.text.toString().trim()
        val lastName = lastNameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val phoneNumber = phoneEditText.text.toString().trim()
        val streetAddress = streetAddressEditText.text.toString().trim()
        val suburb = suburbEditText.text.toString().trim()
        val whyWork = whyWorkEditText.text.toString().trim()
        val communityHours = communityHoursEditText.text.toString().trim()
        val startHours = startDateEditText.text.toString().trim()
        val endHours = endDateEditText.text.toString().trim()
        val referenceName = referenceNameEditText.text.toString().trim()
        val referenceNumber = referenceNumberEditText.text.toString().trim()
        val emergencyName = emergencyNameEditText.text.toString().trim()
        val emergencyRelationship = emergencyRelationshipEditText.text.toString().trim()
        val emergencyNumber = emergencyNumberEditText.text.toString().trim()

        // Get selected values from spinners
        val howVolunteer = howVolunteerSpinner.selectedItem.toString()
        val communityService = communityServiceSpinner.selectedItem.toString()
        val criminalRecord = criminalRecSpinner.selectedItem.toString()
        val driversLicence = driversLicenceSpinner.selectedItem.toString()

        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId != null) {
            val volunteerInfo = VolunteerInfo(
                firstName = firstName,
                lastName = lastName,
                email = email,
                phoneNumber = phoneNumber,
                streetAddress = streetAddress,
                suburb = suburb,
                whyWork = whyWork,
                howVolunteer = howVolunteer,
                communityService = communityService,
                communityHours = communityHours,
                startHours = startHours,
                endHours = endHours,
                referenceName = referenceName,
                referenceNumber = referenceNumber,
                emergencyName = emergencyName,
                emergencyRelationship = emergencyRelationship,
                emergencyNumber = emergencyNumber,
                criminalRecord = criminalRecord,
                driversLicence = driversLicence
            )

            // Save to Firebase using the helper
            firebaseHelper.saveVolunteerInfo(userId, volunteerInfo,
                onSuccess = { Toast.makeText(context, "Volunteer information saved!", Toast.LENGTH_SHORT).show() },
                onFailure = { e -> Toast.makeText(context, "Failed to save: ${e.message}", Toast.LENGTH_SHORT).show() }
            )
        } else {
            Toast.makeText(context, "User not authenticated", Toast.LENGTH_SHORT).show()
        }
    }

    //Method for onClickListeners for Buttons
    private fun setupClickListeners(view: View) {

        // Initialize views and Firebase
        backBtn = view.findViewById(R.id.back_btn_imageView)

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
        driversLicenceSpinner = view.findViewById(R.id.drivers_licence_spinner)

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
        driversLicenceSpinner.adapter = adapter
    }
}
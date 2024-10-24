package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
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
import android.content.Context
import android.content.SharedPreferences
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.authentication.SignIn
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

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

    private lateinit var sharedPreferences: SharedPreferences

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

        sharedPreferences = requireContext().getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        updateBackground(view)

        firebaseHelper = FirebaseHelper(requireContext())
        submitBtn = view.findViewById(R.id.submit_button)

        //Setting up components
        setupClickListeners(view)
        setupVolunteerSpinners(view)
        setupYesNoSpinners(view)

        startDateEditText.setOnClickListener {
            showDatePickerDialog(startDateEditText)
        }

        endDateEditText.setOnClickListener {
            showDatePickerDialog(endDateEditText)
        }

        submitBtn.setOnClickListener {
            saveVolunteerInfo()
        }

        return view
    }

    private fun updateBackground(view: View) {
        val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
        if (isDarkModeOn) {
            view.setBackgroundColor(resources.getColor(R.color.black, null))
        } else {
            view.setBackgroundColor(resources.getColor(R.color.white, null))
        }
    }

    private fun showDatePickerDialog(editText: EditText) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                // Format the date as needed
                val date = String.format("%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear)
                editText.setText(date)  // Set the selected date to the EditText
            }, year, month, day)

        datePickerDialog.show()
    }


    private fun saveVolunteerInfo() {
        val (isValid, message) = validateInputs()

        if (!isValid) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            return
        }

        // Get user input
        val firstName = firstNameEditText.text.toString().trim()
        val lastName = lastNameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()

        // Check if user exists
        firebaseHelper.checkUserDataExists(firstName, lastName, email,
            onSuccess = {
                // Proceed to save the volunteer info
                // Get selected values from spinners
                val howVolunteer = howVolunteerSpinner.selectedItem.toString()
                val communityService = communityServiceSpinner.selectedItem.toString()
                val criminalRecord = criminalRecSpinner.selectedItem.toString()
                val driversLicence = driversLicenceSpinner.selectedItem.toString()

                val userId = FirebaseAuth.getInstance().currentUser?.uid

                if (userId != null) {
                    // Create a unique application ID
                    val applicationId = FirebaseDatabase.getInstance()
                        .getReference("Users/clients").child(userId).child("volunteer").push().key

                    // Check if applicationId is null
                    if (applicationId != null) {
                        // Create the VolunteerInfo object
                        val volunteerInfo = VolunteerInfo(
                            firstName = firstName,
                            lastName = lastName,
                            email = email,
                            phoneNumber = phoneEditText.text.toString().trim(),
                            streetAddress = streetAddressEditText.text.toString().trim(),
                            suburb = suburbEditText.text.toString().trim(),
                            whyWork = whyWorkEditText.text.toString().trim(),
                            howVolunteer = howVolunteer,
                            communityService = communityService,
                            communityHours = communityHoursEditText.text.toString().trim(),
                            startHours = startDateEditText.text.toString().trim(),
                            endHours = endDateEditText.text.toString().trim(),
                            referenceName = referenceNameEditText.text.toString().trim(),
                            referenceNumber = referenceNumberEditText.text.toString().trim(),
                            emergencyName = emergencyNameEditText.text.toString().trim(),
                            emergencyRelationship = emergencyRelationshipEditText.text.toString().trim(),
                            emergencyNumber = emergencyNumberEditText.text.toString().trim(),
                            criminalRecord = criminalRecord,
                            driversLicence = driversLicence,
                            dateSubmitted = System.currentTimeMillis(), // Set the current timestamp
                            status = "pending" // Set default status
                        )

                        // Save to Firebase using the helper
                        firebaseHelper.saveVolunteerInfo(userId, volunteerInfo,
                            onSuccess = {
                                Toast.makeText(context, "Volunteer information saved!", Toast.LENGTH_SHORT).show()
                                findNavController().navigate(R.id.action_volunteerApplication_to_volunteerScreen) // Adjust the action ID
                            },
                            onFailure = { e ->
                                Toast.makeText(context, "Failed to save: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        )
                    } else {
                        Toast.makeText(context, "Failed to generate application ID.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "User not authenticated", Toast.LENGTH_SHORT).show()
                }
            },
            onFailure = { errorMessage ->
                Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun validateInputs(): Pair<Boolean, String> {
        val firstName = firstNameEditText.text.toString().trim()
        val lastName = lastNameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val phoneNumber = phoneEditText.text.toString().trim()
        val streetAddress = streetAddressEditText.text.toString().trim()
        val suburb = suburbEditText.text.toString().trim()
        val whyWork = whyWorkEditText.text.toString().trim()
        val communityHours = communityHoursEditText.text.toString().trim()
        val startDate = startDateEditText.text.toString().trim()
        val endDate = endDateEditText.text.toString().trim()
        val referenceName = referenceNameEditText.text.toString().trim()
        val referenceNumber = referenceNumberEditText.text.toString().trim()
        val emergencyName = emergencyNameEditText.text.toString().trim()
        val emergencyRelationship = emergencyRelationshipEditText.text.toString().trim()
        val emergencyNumber = emergencyNumberEditText.text.toString().trim()

        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || phoneNumber.isEmpty() ||
            streetAddress.isEmpty() || suburb.isEmpty() || whyWork.isEmpty() ||
            emergencyName.isEmpty() || emergencyRelationship.isEmpty() ||
            emergencyNumber.isEmpty()) {
            return Pair(false, "Please fill in all required fields.")
        }

        // Validate visible fields
        if (communityHoursEditText.visibility == View.VISIBLE && communityHours.isEmpty()) {
            return Pair(false, "Community hours must be filled when visible.")
        }
        if (startDateEditText.visibility == View.VISIBLE && startDate.isEmpty()) {
            return Pair(false, "Start date must be filled when visible.")
        }
        if (endDateEditText.visibility == View.VISIBLE && endDate.isEmpty()) {
            return Pair(false, "End date must be filled when visible.")
        }
        if (referenceNameEditText.visibility == View.VISIBLE && referenceName.isEmpty()) {
            return Pair(false, "Reference name must be filled when visible.")
        }
        if (referenceNumberEditText.visibility == View.VISIBLE) {
            if (referenceNumber.isEmpty()) {
                return Pair(false, "Reference number must be filled when visible.")
            }
            if (referenceNumber.length != 10 || !referenceNumber.all { it.isDigit() }) {
                return Pair(false, "Reference number must be 10 digits long and contain only digits.")
            }
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return Pair(false, "Please enter a valid email address.")
        }

        // Validate phone number, reference number, and emergency number
        val numbers = listOf(phoneNumber, emergencyNumber)

        for (number in numbers) {
            if (!number.all { it.isDigit() }) {
                return Pair(false, "All numbers must contain only digits.")
            }
            if (number.length != 10) {
                return Pair(false, "All numbers must be 10 digits long.")
            }
        }

        // Validate date order if both dates are visible
        if (startDateEditText.visibility == View.VISIBLE && endDateEditText.visibility == View.VISIBLE) {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            return try {
                val start = dateFormat.parse(startDate)
                val end = dateFormat.parse(endDate)

                if (end.before(start)) {
                    Pair(false, "End date cannot be before start date.")
                } else {
                    Pair(true, "")
                }
            } catch (e: Exception) {
                Pair(false, "Invalid date format.")
            }
        }

        return Pair(true, "") // All validations passed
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
    private fun setupVolunteerSpinners(view: View)  {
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

        // Set up a listener to enable/disable fields based on spinner selection
        communityServiceSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedOption = communityServiceSpinner.selectedItem.toString()
                if (selectedOption == "Yes") { // Adjust this string as needed based on your array
                    enableCommunityFields(true)
                } else {
                    enableCommunityFields(false)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Optional: handle case when nothing is selected
            }
        }
    }

    private fun enableCommunityFields(isVisible: Boolean) {
        val fields = listOf(
            communityHoursEditText,
            startDateEditText,
            endDateEditText,
            referenceNameEditText,
            referenceNumberEditText
        )

        fields.forEach { field ->
            field.visibility = if (isVisible) View.VISIBLE else View.GONE
            if (!isVisible) field.text?.clear() // Clear text when hiding
        }
    }

    private fun setDisabledFieldClickListener(editText: EditText) {
        editText.setOnClickListener {
            Toast.makeText(context, "This field is disabled. Please select 'Yes' in the corresponding option.", Toast.LENGTH_SHORT).show()
        }
    }
}
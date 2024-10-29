package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper



class VolunteerReview : Fragment() {

    private lateinit var backButton: ImageView
    private lateinit var firstNameTextView: TextView
    private lateinit var lastNameTextView: TextView
    private lateinit var emailTextView: TextView
    private lateinit var phoneNumberTextView: TextView
    private lateinit var streetAddressTextView: TextView
    private lateinit var suburbTextView: TextView
    private lateinit var whyWorkTextView: TextView
    private lateinit var howVolunteerAnswer: TextView
    private lateinit var comServeAnswer: TextView
    private lateinit var communityHoursTextView: TextView
    private lateinit var startDateTextView: TextView
    private lateinit var endDateTextView: TextView

    private lateinit var referenceNameTextView: TextView
    private lateinit var referenceNumberTextView: TextView
    private lateinit var emergencyNameTextView: TextView
    private lateinit var emergencyRelationshipTextView: TextView
    private lateinit var emergencyNumberTextView: TextView
    private lateinit var criminalRecordTextView: TextView
    private lateinit var driverLicenseTextView: TextView

    private lateinit var reasonEditView: EditText

    private var firebaseHelper: FirebaseHelper? = null
    private lateinit var approveButton: ImageButton
    private lateinit var denyButton: ImageButton

    private lateinit var clientId: String
    private var applicationId: String? = null // Store the application ID

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_volunteer_review, container, false)

        // Initialize firebaseHelper
        firebaseHelper = FirebaseHelper(requireContext())
        Log.d("VolunteerReview", "FirebaseHelper initialized: $firebaseHelper")

        // Initialize views by ID
        initializeViews(view)

        setupButtons(view)

        // Load user role
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            checkUserRole(userId)
        }

        // Get arguments directly from the Bundle
        arguments?.let { bundle ->
            clientId = bundle.getString("clientId") ?: ""
            applicationId = bundle.getString("applicationId") ?: ""
        }

        // Load the volunteer info
        loadVolunteerInfo()

        return view
    }

    private fun initializeViews(view: View) {
        firstNameTextView = view.findViewById(R.id.first_name_text_view)
        lastNameTextView = view.findViewById(R.id.last_name_text_view)
        emailTextView = view.findViewById(R.id.email_text_view)
        phoneNumberTextView = view.findViewById(R.id.phone_number_text_view)
        streetAddressTextView = view.findViewById(R.id.street_address_text_view)
        suburbTextView = view.findViewById(R.id.suburb_text_view)
        whyWorkTextView = view.findViewById(R.id.why_work_text_view)
        howVolunteerAnswer = view.findViewById(R.id.how_volunteer_answer)
        comServeAnswer = view.findViewById(R.id.com_serve_answer)
        communityHoursTextView = view.findViewById(R.id.community_hours_text_view)
        startDateTextView = view.findViewById(R.id.start_date_text_view)
        endDateTextView = view.findViewById(R.id.end_date_text_view)

        referenceNameTextView = view.findViewById(R.id.reference_name_text_view)
        referenceNumberTextView = view.findViewById(R.id.reference_number_text_view)
        emergencyNameTextView = view.findViewById(R.id.emergency_name_text_view)
        emergencyRelationshipTextView = view.findViewById(R.id.emergency_relationship_text_view)
        emergencyNumberTextView = view.findViewById(R.id.emergency_Number_text_view)
        criminalRecordTextView = view.findViewById(R.id.criminal_record_text_view)
        driverLicenseTextView = view.findViewById(R.id.drivers_license_text_view)

        approveButton = view.findViewById(R.id.confirmation_button)
        denyButton = view.findViewById(R.id.denied_button)
        backButton = view.findViewById(R.id.back_btn_imageView)

        reasonEditView = view.findViewById(R.id.reason_edit_view)
    }

    private fun loadVolunteerInfo() {
        // Assuming clientId and applicationId are instance variables
        Log.d("LoadVolunteerInfo", "Loading volunteer info for Client ID: $clientId, Application ID: $applicationId")

        firebaseHelper?.let { helper ->
            lifecycleScope.launch(Dispatchers.IO) {
                val volunteerInfo = applicationId?.let { helper.getVolunteerInfo(clientId, it) }

                withContext(Dispatchers.Main) {
                    if (volunteerInfo != null) {
                        populateUI(volunteerInfo)
                    } else {
                        Log.d("LoadVolunteerInfo", "No volunteer info found for Client ID: $clientId, Application ID: $applicationId")
                        // Toast.makeText(context, "No volunteer information found.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } ?: Log.e("VolunteerReview", "FirebaseHelper is not initialized")
    }

    private fun populateUI(volunteerInfo: VolunteerInfo) {
        firstNameTextView.text = volunteerInfo.firstName
        lastNameTextView.text = volunteerInfo.lastName
        emailTextView.text = volunteerInfo.email
        phoneNumberTextView.text = volunteerInfo.phoneNumber
        streetAddressTextView.text = volunteerInfo.streetAddress
        suburbTextView.text = volunteerInfo.suburb
        whyWorkTextView.text = volunteerInfo.whyWork
        howVolunteerAnswer.text = volunteerInfo.howVolunteer
        comServeAnswer.text = volunteerInfo.communityService
        communityHoursTextView.text = volunteerInfo.communityHours
        startDateTextView.text = volunteerInfo.startHours
        endDateTextView.text = volunteerInfo.endHours

        referenceNameTextView.text = volunteerInfo.referenceName
        referenceNumberTextView.text = volunteerInfo.referenceNumber
        emergencyNameTextView.text = volunteerInfo.emergencyName
        emergencyRelationshipTextView.text = volunteerInfo.emergencyRelationship
        emergencyNumberTextView.text = volunteerInfo.emergencyNumber
        criminalRecordTextView.text = volunteerInfo.criminalRecord
        driverLicenseTextView.text = volunteerInfo.driversLicence
    }

    private fun checkUserRole(userId: String) {
        val email = FirebaseAuth.getInstance().currentUser?.email
        if (email != null) {
            firebaseHelper?.checkUserRole(email) { role ->
                when (role) {
                    "employee" -> {
                        Log.d("UserRole", "Employee logged in: $email")
                        approveButton.visibility = View.VISIBLE
                        denyButton.visibility = View.VISIBLE

                        // Optionally, you can print out volunteer info here if needed
                        applicationId?.let { loadVolunteerInfo() }
                    }

                    "client" -> {
                        Log.d("UserRole", "Client logged in: $email")
                        approveButton.visibility = View.GONE
                        denyButton.visibility = View.GONE
                    }

                    else -> {
                        Log.d("UserRole", "Unknown role for user: $email")
                        approveButton.visibility = View.GONE
                        denyButton.visibility = View.GONE
                    }
                }
            }
        }
    }

    private fun setupButtons(view: View) {
        backButton.setOnClickListener {
            findNavController().navigate(R.id.action_volunteerReview_to_volunteerScreen)
        }

        approveButton.setOnClickListener {
            updateApplicationStatus("approved")
        }

        denyButton.setOnClickListener {
            val reasonForDenial = reasonEditView.text.toString().trim()
            if (reasonForDenial.isEmpty()) {
                Toast.makeText(requireContext(), "Please provide a reason for denial.", Toast.LENGTH_SHORT).show()
            } else {
                updateApplicationStatus("denied", reasonForDenial) // Pass the reason for denial
            }
        }
    }

    private fun updateApplicationStatus(newStatus: String, reasonForDenial: String? = null) {
        Log.d("UpdateStatus", "Entering updateApplicationStatus with newStatus: $newStatus, reasonForDenial: $reasonForDenial")

        if (applicationId == null) {
            Log.e("UpdateStatus", "Application ID is null, cannot proceed with update.")
            return
        }

        Log.d("UpdateStatus", "Preparing to update application status for Client ID: $clientId, Application ID: $applicationId to $newStatus")

        firebaseHelper?.updateApplicationStatus(clientId,
            applicationId!!, newStatus, reasonForDenial, {
            Log.d("UpdateStatus", "Status updated successfully.")
            Toast.makeText(requireContext(), "Application status updated to $newStatus", Toast.LENGTH_SHORT).show()
            findNavController().navigate(R.id.action_volunteerReview_to_volunteerScreen)
        }, { error ->
            Log.e("UpdateStatus", "Failed to update application status: $error")
            Toast.makeText(requireContext(), "Error updating status: $error", Toast.LENGTH_SHORT).show()
        })
    }
}

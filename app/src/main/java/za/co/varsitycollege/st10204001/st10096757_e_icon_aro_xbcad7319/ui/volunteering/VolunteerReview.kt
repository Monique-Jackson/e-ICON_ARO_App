package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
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


    private lateinit var firebaseHelper: FirebaseHelper

    private lateinit var approveButton: ImageButton
    private lateinit var denyButton: ImageButton
    private var applicationId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_volunteer_review, container, false)

        // Initialize firebaseHelper
        firebaseHelper = FirebaseHelper(requireContext())

        // Initialize views by ID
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

        setupButtons(view)

        // Get the current user's ID from Firebase Authentication
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId != null) {
            // Load volunteer info based on the userId
            loadVolunteerIds(userId)
        } else {
            // Handle the case when user is not authenticated
        }

        return view
    }

    private fun loadVolunteerIds(userId: String) {
        val databaseReference = FirebaseDatabase.getInstance().reference
        databaseReference.child("Users/clients").child(userId).child("volunteer")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val applicationIds = mutableListOf<String>()
                        for (applicationSnapshot in snapshot.children) {
                            applicationIds.add(applicationSnapshot.key.toString())
                        }

                        if (applicationIds.isNotEmpty()) {
                            val applicationId = applicationIds[0] // Get the first application ID
                            loadVolunteerInfo(userId, applicationId)
                        } else {
                            // Handle the case when no application IDs are found
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle any potential errors
                }
            })
    }

    private fun loadVolunteerInfo(clientId: String, applicationId: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            val volunteerInfo = firebaseHelper.getVolunteerInfo(clientId, applicationId)

            withContext(Dispatchers.Main) {
                if (volunteerInfo != null) {
                    // Populate the UI with data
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
                    // Continue populating other fields as needed
                } else {
                    // Handle the case where no data is found
                }
            }
        }
    }
    private fun setupButtons(view: View) {

        backButton = view.findViewById(R.id.back_btn_imageView)

        backButton.setOnClickListener {
            findNavController().navigate(R.id.action_donateScreen_to_donationForm)
        }

        approveButton.setOnClickListener {
            applicationId?.let { appId ->
                updateApplicationStatus(appId, "approved")
            }
        }

        denyButton.setOnClickListener {
            applicationId?.let { appId ->
                updateApplicationStatus(appId, "denied")
            }
        }
    }

    private fun updateApplicationStatus(applicationId: String, status: String) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            FirebaseHelper(requireContext()).updateApplicationStatus(userId, applicationId, status,
                onSuccess = {
                    Toast.makeText(requireContext(), "Application $status", Toast.LENGTH_SHORT).show()
                    // Optionally navigate back or update UI
                },
                onFailure = { error ->
                    Toast.makeText(requireContext(), "Error: $error", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}
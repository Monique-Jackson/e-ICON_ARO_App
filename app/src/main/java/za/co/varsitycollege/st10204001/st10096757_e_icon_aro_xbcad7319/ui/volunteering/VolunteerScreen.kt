package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import android.widget.LinearLayout
import android.widget.TextView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering.VolunteerScreenDirections


class VolunteerScreen : Fragment() {
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var volunteerReview: VolunteerReview


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_volunteer_screen, container, false)

        sharedPreferences = requireContext().getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        applyThemeToAllViews(view)

        // Initialize buttons
        setupButtons(view)
        loadVolunteerApplications(view)

        return view
    }

    // This forces the text colour to change to white
    private fun applyThemeToAllViews(view: View) {
        val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)

        // Traverse view hierarchy and update each view accordingly
        if (isDarkModeOn) {
            traverseAndApplyTheme(view, R.color.black, R.color.white)
        } else {
            traverseAndApplyTheme(view, R.color.white, R.color.black)
        }
    }

    // This changes the linearlayout, text and listview colours to dark mode
    private fun traverseAndApplyTheme(view: View, bgColorResId: Int, textColorResId: Int) {
        when (view) {
            is LinearLayout -> view.setBackgroundColor(resources.getColor(bgColorResId, null))
            is TextView -> view.setTextColor(resources.getColor(textColorResId, null))
            is ListView -> view.setBackgroundColor(resources.getColor(bgColorResId, null)) // Update ListView color
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                traverseAndApplyTheme(view.getChildAt(i), bgColorResId, textColorResId)
            }
        }
    }

    // Navigation Button Set Up
    private fun setupButtons(view: View) {
        val volunteerAppButton = view.findViewById<Button>(R.id.volunteer_application_button)
        val donationListView = view.findViewById<ListView>(R.id.application_status_listView)

        val firebaseHelper = FirebaseHelper(requireContext()) // Initialize FirebaseHelper

        volunteerAppButton.setOnClickListener {
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            Log.d("VolunteerScreen", "Volunteer Application Button Clicked")

            if (userId != null) {
                firebaseHelper.checkUserConsent(userId) { hasAcceptedConsent ->
                    Log.d("VolunteerScreen", "User consent status: $hasAcceptedConsent")
                    if (hasAcceptedConsent) {
                        findNavController().navigate(R.id.action_volunteerScreen_to_volunteerApplication)
                    } else {
                        findNavController().navigate(R.id.action_volunteerScreen_to_consentForm)
                    }
                }
            } else {
                Log.d("VolunteerScreen", "User not logged in")
                Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
            }
        }

        donationListView.setOnItemClickListener { parent, view, position, id ->
            val selectedApplication = parent.getItemAtPosition(position) as VolunteerApplicationData
            Log.d("VolunteerScreen", "Selected Application: ${selectedApplication.firstName} ${selectedApplication.lastName} (ID: ${selectedApplication.applicationId})")

            // Store the application ID in a shared ViewModel or a Singleton if needed
            val applicationId = selectedApplication.applicationId

            // Log the application ID being passed
            Log.d("VolunteerScreen", "Passing Application ID: $applicationId")

            // Navigate to VolunteerReview Fragment
            val action = za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering.VolunteerScreenDirections.actionVolunteerScreenToVolunteerReview(applicationId)
            findNavController().navigate(action)
        }
    }

    private fun loadVolunteerApplications(view: View) {
        val firebaseHelper = FirebaseHelper(requireContext())
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId != null) {
            // Get the user role first
            firebaseHelper.checkUserRole(FirebaseAuth.getInstance().currentUser?.email ?: "") { role ->
                if (role != null) {
                    firebaseHelper.getVolunteerApplications(userId, role, { applications ->

                        // Get the logged-in client's ID
                        val loggedInClientId = userId // Assuming the logged-in user is a client

                        // Create the adapter with the correct clientId
                        val adapter = VolunteerApplicationAdapter(requireContext(), applications, role, loggedInClientId)
                        val listView = view.findViewById<ListView>(R.id.application_status_listView)
                        listView.adapter = adapter

                    }, { error ->
                        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
                    })
                }
            }
        } else {
            Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
        }
    }
}

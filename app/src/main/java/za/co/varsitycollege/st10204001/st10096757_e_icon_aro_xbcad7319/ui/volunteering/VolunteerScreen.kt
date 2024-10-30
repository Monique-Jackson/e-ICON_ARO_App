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
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.TextView
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering.VolunteerScreenDirections


class VolunteerScreen : Fragment() {
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var volunteerReview: VolunteerReview

    private lateinit var volunteerListTextView: TextView
    private lateinit var volunteerListView: ListView


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_volunteer_screen, container, false)

        sharedPreferences = requireContext().getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        applyThemeToAllViews(view)
        volunteerListTextView = view.findViewById(R.id.volunteer_list_textView)
        volunteerListView = view.findViewById(R.id.volunteer_list_listView)

        // Initialize buttons
        setupButtons(view)
        loadVolunteerApplications(view)

        // Check user role
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            val userEmail = FirebaseAuth.getInstance().currentUser?.email
            if (userEmail != null) {
                FirebaseHelper(requireContext()).checkUserRole(userEmail) { role ->
                    if (role == "employee") {
                        // Show TextView and ListView for employees
                        volunteerListTextView.visibility = View.VISIBLE
                        volunteerListView.visibility = View.VISIBLE
                        setupVolunteerListView(view) // Set up the ListView for employees
                    } else {
                        // Hide TextView and ListView for non-employees
                        volunteerListTextView.visibility = View.GONE
                        volunteerListView.visibility = View.GONE
                    }
                }
            }
        } else {
            // User not logged in
            volunteerListTextView.visibility = View.GONE
            volunteerListView.visibility = View.GONE
        }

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

        // Check user role and set button visibility
        checkUserRoleAndSetupButton(volunteerAppButton, firebaseHelper)

        volunteerAppButton.setOnClickListener {
            val userId = FirebaseAuth.getInstance().currentUser?.uid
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
            // Get the client ID from the selected application
            val clientId = selectedApplication.clientId

            // Log the application ID being passed
            Log.d("VolunteerScreen", "Passing Application ID: $applicationId")

            // Navigate to VolunteerReview Fragment
            val action = clientId?.let {
                za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering.VolunteerScreenDirections.actionVolunteerScreenToVolunteerReview(
                    it, applicationId)
            }
            if (action != null) {
                findNavController().navigate(action)
            }
        }
    }

    private fun checkUserRoleAndSetupButton(volunteerAppButton: Button, firebaseHelper: FirebaseHelper) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        val userEmail = FirebaseAuth.getInstance().currentUser?.email // Get the user's email

        if (userId != null && userEmail != null) {
            firebaseHelper.checkUserRole(userEmail) { userRole ->
                Log.d("VolunteerScreen", "User role status: $userRole")
                when (userRole) {
                    "client" -> {
                        // User is a client, show the button
                        volunteerAppButton.visibility = View.VISIBLE
                    }
                    "employee" -> {
                        // User is an employee, hide the button
                        Log.d("VolunteerScreen", "User is an employee")
                        volunteerAppButton.visibility = View.GONE // or View.INVISIBLE
                        //Toast.makeText(requireContext(), "Employees cannot apply as volunteers", Toast.LENGTH_SHORT).show()
                    }
                    null -> {
                        // User role not recognized, hide the button
                        Log.d("VolunteerScreen", "User role not recognized")
                        volunteerAppButton.visibility = View.GONE
                        Toast.makeText(requireContext(), "User role not recognized", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } else {
            // User not logged in, hide the button
            volunteerAppButton.visibility = View.GONE
            Log.d("VolunteerScreen", "User not logged in")
            Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadVolunteerApplications(view: View) {
        val firebaseHelper = FirebaseHelper(requireContext())
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        Log.d("VolunteerScreen", "User ID: $userId")

        if (userId != null) {
            firebaseHelper.checkUserRole(FirebaseAuth.getInstance().currentUser?.email ?: "") { role ->
                if (isAdded) { // Check if the fragment is attached
                    Log.d("VolunteerScreen", "User role: $role")

                    if (role != null) {
                        if (role == "client") {
                            Log.d("VolunteerScreen", "Loading applications for client: $userId")
                            firebaseHelper.getVolunteerApplications(userId, role, { applications ->
                                if (isAdded) { // Check before using context
                                    Log.d("VolunteerScreen", "Client applications loaded: ${applications.size} applications found")
                                    val adapter = VolunteerApplicationAdapter(requireContext(), applications, role, userId)
                                    val listView = view.findViewById<ListView>(R.id.application_status_listView)
                                    listView.adapter = adapter
                                }
                            }, { error ->
                                if (isAdded) {
                                    Log.e("VolunteerScreen", "Error loading client applications: $error")
                                    Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
                                }
                            })
                        } else if (role == "employee") {
                            Log.d("VolunteerScreen", "Loading all applications for employee: $userId")
                            firebaseHelper.getVolunteerApplications(userId, role, { applications ->
                                if (isAdded) {
                                    Log.d("VolunteerScreen", "Employee applications loaded: ${applications.size} applications found")
                                    val adapter = VolunteerApplicationAdapter(requireContext(), applications, role, null)
                                    val listView = view.findViewById<ListView>(R.id.application_status_listView)
                                    listView.adapter = adapter

                                    // Set up item click listener to fetch specific client data
                                    listView.setOnItemClickListener { parent, view, position, id ->
                                        val selectedApplication = parent.getItemAtPosition(position) as VolunteerApplicationData
                                        val clientId = selectedApplication.clientId
                                        val applicationId = selectedApplication.applicationId
                                        Log.d("VolunteerScreen", "Selected Application ID: $applicationId for Client ID: $clientId")

                                        if (clientId != null) {
                                            fetchApplicationDetails(clientId, applicationId)
                                        }
                                    }
                                }
                            }, { error ->
                                if (isAdded) {
                                    Log.e("VolunteerScreen", "Error loading employee applications: $error")
                                    Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
                                }
                            })
                        }
                    } else {
                        Log.e("VolunteerScreen", "Role is null for user: $userId")
                    }
                }
            }
        } else {
            Log.e("VolunteerScreen", "User not logged in")
            if (isAdded) {
                Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun fetchApplicationDetails(clientId: String, applicationId: String) {
        if (!isAdded) return // Return early if fragment is not added

        val firebaseHelper = FirebaseHelper(requireContext())
        firebaseHelper.getVolunteerApplicationDetails(clientId, applicationId, { applicationDetails ->
            if (isAdded) { // Check if the fragment is still attached before navigating
                Log.d("VolunteerScreen", "Application Details for Client ID: $clientId, Application ID: $applicationId - $applicationDetails")
                val action = VolunteerScreenDirections.actionVolunteerScreenToVolunteerReview(clientId, applicationId)
                findNavController().navigate(action)
            }
        }, { error ->
            if (isAdded) {
                Log.e("VolunteerScreen", "Error fetching application details: $error")
                Toast.makeText(requireContext(), "Error fetching application details", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupVolunteerListView(view: View) {
        val volunteerListView = view.findViewById<ListView>(R.id.volunteer_list_listView)
        val firebaseHelper = FirebaseHelper(requireContext())

        // Check user role
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            firebaseHelper.checkUserRole(FirebaseAuth.getInstance().currentUser?.email!!) { role ->
                if (role == "employee") {
                    // Fetch approved applications
                    firebaseHelper.getApprovedApplications(
                        onSuccess = { applications ->
                            // Set up the custom adapter for ListView
                            val adapter = VolunteerListAdapter(requireContext(), applications)
                            volunteerListView.adapter = adapter
                            volunteerListView.visibility = View.VISIBLE
                        },
                        onFailure = { errorMessage ->
                            Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
                        }
                    )
                } else {
                    volunteerListView.visibility = View.GONE
                }
            }
        } else {
            volunteerListView.visibility = View.GONE
        }
    }
}

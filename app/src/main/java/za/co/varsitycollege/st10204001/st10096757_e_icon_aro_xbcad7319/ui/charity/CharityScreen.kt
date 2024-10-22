package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.charity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CalendarView
import android.widget.ListView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.type.Date as GoogleDate
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper

class CharityScreen : Fragment() {

    private val database: FirebaseFirestore = Firebase.firestore
    private lateinit var firebaseHelper: FirebaseHelper

    private lateinit var subscribeBtn: Button
    private lateinit var editBtn: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_charity_screen, container, false)

        firebaseHelper = FirebaseHelper(requireContext())
        setupClickListeners(view)

        // Load current events
        loadEvents(view)

        // Load past events
        loadPastEvents()

        // Check user role to set button visibility
        checkUserRole()

        return view
    }

    private fun setupClickListeners(view: View) {
        subscribeBtn = view.findViewById(R.id.newsletter_application_button)
        editBtn = view.findViewById(R.id.edit_button)
        //val listView = view.findViewById<ListView>(R.id.calendar_events_listView)

        subscribeBtn.setOnClickListener {
            val user = FirebaseAuth.getInstance().currentUser
            if (user != null) {
                val userId = user.uid // User ID
                val email = user.email ?: "default@example.com" // User email

                // Call the toggleSubscription method
                firebaseHelper.toggleSubscription(userId, email, requireContext()) { success, message ->
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
            }
        }

        editBtn.setOnClickListener {
            toggleVisibility()
        }
    }

    private fun toggleVisibility() {
        // Imrah's
    }

    private fun loadPastEvents() {
        // Imrah's
    }

    private fun loadEvents(view: View) {
        // Initialize ListView
        val eventListView: ListView = view.findViewById(R.id.calendar_events_listView)
        val calendar: CalendarView = view.findViewById(R.id.calendarView)

        //--------- hard code to test calender list view
        // Create a Date object by specifying year, month, and day
        val hardcodedDate = GoogleDate.newBuilder()
            .setYear(2024)
            .setMonth(10)
            .setDay(23)
            .build()

        // Sample data for clinics
        val events = listOf(
            Event("Pet Shop Pop Up", hardcodedDate)
        )

        // Set up the calendar date selection listener
        calendar.setOnDateChangeListener { _, year, month, dayOfMonth ->
            // Create a GoogleDate object for the selected date
            val selectedDate = GoogleDate.newBuilder()
                .setYear(year)
                .setMonth(month + 1) // Adjust for 1-based month
                .setDay(dayOfMonth)
                .build()

            // Compare the selected date with the hardcoded date (use equals method)
            if (selectedDate == hardcodedDate) {
                // Set up the adapter
                val adapter = EventsAdapter(requireContext(), events)
                eventListView.adapter = adapter
            } else {
                // Optional: Clear the ListView if the date does not match
                eventListView.adapter = null
            }
        }
        //--------- END: hard code
    }

    private fun checkUserRole() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val email = user.email ?: return
            firebaseHelper.checkUserRole(email) { role ->
                when (role) {
                    "employee" -> {
                        editBtn.visibility = View.GONE // Hide the edit button for employees
                        subscribeBtn.visibility = View.GONE // Hide the subscribe button for employees
                    }
                    "client" -> {
                        editBtn.visibility = View.GONE // Hide the edit button for clients
                        subscribeBtn.visibility = View.VISIBLE // Show the subscribe button for clients
                    }
                    else -> {
                        editBtn.visibility = View.GONE // Hide for unrecognized role
                        subscribeBtn.visibility = View.GONE // Hide for unrecognized role
                    }
                }
            }
        } else {
            // User not logged in
            editBtn.visibility = View.GONE
            subscribeBtn.visibility = View.GONE
        }
    }
}

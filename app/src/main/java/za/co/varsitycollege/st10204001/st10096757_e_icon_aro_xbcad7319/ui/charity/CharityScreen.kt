package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.charity

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import android.widget.CalendarView
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper
import java.time.LocalDate
import java.time.ZoneId

class CharityScreen : Fragment() {

    private val database: FirebaseFirestore = Firebase.firestore
    private lateinit var firebaseHelper: FirebaseHelper
    private lateinit var sharedPreferences: SharedPreferences


    private lateinit var subscribeBtn: Button

    private lateinit var uploadEventBtn: ImageButton
    private lateinit var uploadNewsletterBtn: ImageButton

    private lateinit var calendarView: CalendarView
    private lateinit var calendarEventsListView: ListView
    private val eventsList = mutableListOf<Event>()

    private lateinit var newslettersListView: ListView
    private lateinit var newsletterAdapter: NewsletterAdapter
    private val newsletters = mutableListOf<String>() // List to hold newsletter links
    private val PICK_PDF_REQUEST = 1

    // Add the constant for storage permission
    companion object {
        private const val STORAGE_PERMISSION_CODE = 101
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Log.d("CharityScreen", "onCreateView: Initializing the view.")
        val view = inflater.inflate(R.layout.fragment_charity_screen, container, false)

        firebaseHelper = FirebaseHelper(requireContext())
        setupClickListeners(view)

        // Initialize ListView
        val pastListView = view?.findViewById<ListView>(R.id.past_events_listView)

        Log.d("CharityScreen", "onCreateView: Fetching initial events.")
        fetchEvents() // Load events when the view is created

        // Initialize CalendarView and ListView
        calendarView = view.findViewById(R.id.calendarView)
        calendarEventsListView = view.findViewById(R.id.calendar_events_listView)

        // Set up the calendar view listener
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
            Log.d("CharityScreen", "onDateChange: Selected date is $selectedDate.")
            fetchEventsForDate(selectedDate) // Call the new method to fetch events
        }

        //Newsletter Stuffs
        newslettersListView = view.findViewById(R.id.newsletters_listView)
        newsletterAdapter = NewsletterAdapter(requireContext(), newsletters)
        newslettersListView.adapter = newsletterAdapter

        // Call to fetch existing newsletters from Firebase or local storage
        fetchAndDisplayNewsletters()

        // Set up the button to upload a newsletter
        val uploadNewsletterButton = view.findViewById<ImageButton>(R.id.upload_newsletter_button)
        uploadNewsletterButton.setOnClickListener {
            showFilePicker()// Implement this method
        }

        // Request storage permissions
        requestStoragePermissions()

        // Check user role to set button visibility
        checkUserRole()

        sharedPreferences =
            requireContext().getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        applyThemeToAllViews(view)

        return view
    }

    // ------------------------------------------ CALENDAR SELECT STUFFS-----------------------------------------------
    private fun fetchEventsForDate(selectedDate: LocalDate) {
        firebaseHelper.fetchEventsForDate(selectedDate) { eventsList ->
            if (eventsList.isEmpty()) {
                Toast.makeText(context, "No events for this date", Toast.LENGTH_SHORT).show()
            } else {
                updateCalendarEventsListView(eventsList) // Update the calendar events list view
            }
        }
    }

    private fun updateCalendarEventsListView(events: List<Event>) {
        val adapter = CalendarAdapter(requireContext(), events)
        calendarEventsListView.adapter = adapter
    }

    // ------------------------------------------ THEMES STUFFS-----------------------------------------------

    // This will force the background colour to change manually
    private fun applyThemeToAllViews(view: View?) {
        view?.let {
            val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
            val textColorResId = if (isDarkModeOn) R.color.white else R.color.black
            if (isDarkModeOn) {
                it.setBackgroundResource(R.drawable.dark_home_background)
            } else {
                it.setBackgroundResource(R.drawable.home_background)
            }
            traverseAndApplyTheme(it, textColorResId)
        }
    }

    @SuppressLint("ResourceAsColor")
    private fun traverseAndApplyTheme(view: View?, textColorResId: Int) {
        view?.let {
            if (it is TextView) {
                it.setTextColor(resources.getColor(textColorResId, null))
            }
            if (it is androidx.cardview.widget.CardView) {
                it.setCardBackgroundColor(resources.getColor(textColorResId, null))
            }
            if (it is LinearLayout) {
                it.setBackgroundResource(if (sharedPreferences.getBoolean("isDarkModeOn", false)) R.drawable.dark_home_background else R.drawable.home_background)
            }
            if (it is ListView || it is CalendarView) {
                it.setBackgroundColor(if (sharedPreferences.getBoolean("isDarkModeOn", false)) R.color.black else R.color.white)
            }
            if (it is ViewGroup) {
                for (i in 0 until it.childCount) {
                    traverseAndApplyTheme(it.getChildAt(i), textColorResId)
                }
            }
        }
    }

    // ------------------------------------------ BUTTONS STUFFS-----------------------------------------------
    private fun setupClickListeners(view: View) {
        subscribeBtn = view.findViewById(R.id.newsletter_application_button)

        uploadEventBtn = view.findViewById(R.id.upload_event_button)
        uploadNewsletterBtn = view.findViewById(R.id.upload_newsletter_button)
        val listView = view.findViewById<ListView>(R.id.calendar_events_listView)


        subscribeBtn.setOnClickListener {
            val user = FirebaseAuth.getInstance().currentUser
            if (user != null) {
                val userId = user.uid // User ID
                val email = user.email ?: "default@example.com" // User email

                // Call the toggleSubscription method
                firebaseHelper.toggleSubscription(
                    userId,
                    email,
                    requireContext()
                ) { success, message ->
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
            }
        }

        uploadEventBtn.setOnClickListener {
            val user = FirebaseAuth.getInstance().currentUser
            if (user != null) {
                firebaseHelper.checkUserRole(user.email ?: "default@example.com") { role ->
                    if (role == "employee") {
                        // Navigate to AddEvents fragment if the user is an employee
                        findNavController().navigate(R.id.action_charityScreen_to_eventAdd)
                    }
                }
            } else {
                Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
            }
        }


    }

    private fun toggleVisibility() {
        // Imrah's
    }

    // ------------------------------------------ USER ROLES STUFFS-----------------------------------------------
    private fun checkUserRole() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val email = user.email ?: return
            Log.d("UserRoleCheck", "Checking role for email: $email")

            firebaseHelper.checkUserRole(email) { role ->
                Log.d("UserRoleCheck", "User role retrieved: $role")
                when (role) {
                    "employee" -> {
                        Log.d("UserRoleCheck", "User is an employee.")
                        uploadEventBtn.visibility = View.VISIBLE
                        uploadNewsletterBtn.visibility = View.VISIBLE
                        subscribeBtn.visibility =
                            View.GONE // Hide the subscribe button for employees
                    }

                    "client" -> {
                        Log.d("UserRoleCheck", "User is a client.")
                        uploadEventBtn.visibility = View.GONE // Hide the edit button for clients
                        subscribeBtn.visibility =
                            View.VISIBLE // Show the subscribe button for clients
                        uploadNewsletterBtn.visibility = View.GONE

                    }

                    else -> {
                        Log.d("UserRoleCheck", "User role is unrecognized.")
                        uploadEventBtn.visibility = View.GONE // Hide for unrecognized role
                        subscribeBtn.visibility = View.GONE // Hide for unrecognized role
                        uploadNewsletterBtn.visibility = View.GONE
                    }
                }
            }
        } else {
            // User not logged in
            Log.d("UserRoleCheck", "No user is logged in.")
            uploadEventBtn.visibility = View.GONE
            subscribeBtn.visibility = View.GONE
            uploadNewsletterBtn.visibility = View.GONE
        }
    }

    // ------------------------------------------ ADDING EVENTS STUFFS-----------------------------------------------
    private fun fetchEvents() {
        firebaseHelper.fetchEvents { eventsList ->
            if (isAdded) { // Ensure fragment is attached before updating UI
                updateListView(eventsList)
            } else {
                Log.w("CharityScreen", "Fragment not attached. Unable to update events list.")
            }
        }
    }

    private fun updateListView(events: List<Event>) {
        if (isAdded) { // Ensure fragment is attached before accessing context
            val adapter = EventAdapter(requireContext(), events)
            view?.findViewById<ListView>(R.id.past_events_listView)?.adapter = adapter
        }
    }

    // ------------------------------------------ DOWNLOADING EVENTS STUFFS-----------------------------------------------
    private fun requestStoragePermissions() {
        if (ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(), arrayOf(android.Manifest.permission.WRITE_EXTERNAL_STORAGE), STORAGE_PERMISSION_CODE)
        }
    }

    // Handle the permission result
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == STORAGE_PERMISSION_CODE) {
            // Check if the permission was granted
            if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                // Permission granted, you can proceed with downloading
            } else {
                Toast.makeText(requireContext(), "Permission denied to write to storage.", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun showFilePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "application/pdf"
        startActivityForResult(intent, PICK_PDF_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_PDF_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            val pdfUri = data.data
            if (pdfUri != null) {
                uploadPdf(pdfUri)
            }
        }
    }

    // Ensure all context-related operations check isAdded()
    private fun uploadPdf(pdfUri: Uri) {
        firebaseHelper.uploadPdf(pdfUri,
            onSuccess = { link ->
                if (isAdded) {
                    Toast.makeText(requireContext(), "PDF uploaded successfully: $link", Toast.LENGTH_SHORT).show()
                    fetchAndDisplayNewsletters()
                }
            },
            onFailure = { e ->
                if (isAdded) {
                    Toast.makeText(requireContext(), "Upload failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun fetchAndDisplayNewsletters() {
        firebaseHelper.fetchNewsletters(
            onSuccess = { fetchedNewsletters ->
                if (isAdded) { // Check if fragment is attached
                    newsletters.clear()
                    newsletters.addAll(fetchedNewsletters)
                    newsletterAdapter.notifyDataSetChanged()
                } else {
                    Log.w("CharityScreen", "Fragment is not added. Cannot update newsletters.")
                }
            },
            onFailure = { e ->
                if (isAdded) {
                    Toast.makeText(requireContext(), "Error fetching newsletters: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun updateNewsletterListView(newsletters: List<String>) {
        // Your logic to update the ListView adapter with the new list
        // For example, create a new adapter and set it to the ListView
    }

}



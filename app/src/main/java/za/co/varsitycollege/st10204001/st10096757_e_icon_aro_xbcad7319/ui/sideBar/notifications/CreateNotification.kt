package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications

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
import android.widget.Spinner
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.FirebaseDatabase
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class CreateNotification : Fragment() {

    private lateinit var backBtn: ImageButton
    private lateinit var btnSendNotification: Button
    private lateinit var spinnerNotificationTitle: Spinner
    private lateinit var editTextNotificationDescription: EditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_create_notification, container, false)

        setupClickListeners(view)

        return view
    }

    private fun createNotification() {
        val database = FirebaseDatabase.getInstance()
        val notificationsRef = database.getReference("notifications")

        // Get user inputs
        val title = spinnerNotificationTitle.selectedItem.toString()  // Spinner selected item
        val description = editTextNotificationDescription.text.toString()  // Description input

        // Validation: Ensure that the fields are not empty
        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(context, "Please fill in both fields", Toast.LENGTH_SHORT).show()
            return
        }

        // Create a unique ID for each notification
        val notificationId = notificationsRef.push().key ?: return

        // Set up the notification details using the user inputs
        val notification = NotificationItem(
            id = notificationId,
            title = title,
            description = description,
            time = System.currentTimeMillis(),
            isRead = false
        )

        // Push the notification to Firebase
        notificationsRef.child(notificationId).setValue(notification)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(context, "Notification added!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Failed to add notification.", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun setupClickListeners(view: View) {
        backBtn = view.findViewById(R.id.imgBtnBack)
        btnSendNotification = view.findViewById(R.id.buttonSendNotification)
        spinnerNotificationTitle = view.findViewById(R.id.spinnerNotificationTitle)
        editTextNotificationDescription = view.findViewById(R.id.editTextNotificationDescription)

        backBtn.setOnClickListener {
            findNavController().popBackStack()
        }

        // Set up the click listener for the floating action button
        btnSendNotification.setOnClickListener {
            createNotification()  // Call the function to add the notification
        }

            val spinnerNotificationTitle = view.findViewById<Spinner>(R.id.spinnerNotificationTitle)

            // Array of notification titles
            val notificationTitles = arrayOf("Charity Event", "Donations", "Volunteering", "Mobile Clinics")

            // Create an ArrayAdapter using the string array and a default spinner layout
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, notificationTitles)

            // Specify the layout to use when the list of choices appears
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

            // Apply the adapter to the spinner
            spinnerNotificationTitle.adapter = adapter

            // Handle selection events if needed
            spinnerNotificationTitle.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                    val selectedTitle = parent.getItemAtPosition(position).toString()
                    Toast.makeText(context, "Selected: $selectedTitle", Toast.LENGTH_SHORT).show()
                }

                override fun onNothingSelected(parent: AdapterView<*>) {
                    // Handle no selection, if needed
                }
            }

    }
}
package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications

import android.os.Bundle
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
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper

class CreateNotification : Fragment() {

    private lateinit var backBtn: ImageButton
    private lateinit var btnSendNotification: Button
    private lateinit var spinnerNotificationTitle: Spinner
    private lateinit var editTextNotificationDescription: EditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_create_notification, container, false)
        initializeUIComponents(view)
        return view
    }

    private fun initializeUIComponents(view: View) {
        backBtn = view.findViewById(R.id.imgBtnBack)
        btnSendNotification = view.findViewById(R.id.buttonSendNotification)
        spinnerNotificationTitle = view.findViewById(R.id.spinnerNotificationTitle)
        editTextNotificationDescription = view.findViewById(R.id.editTextNotificationDescription)

        // Back button to navigate to the previous screen
        backBtn.setOnClickListener { findNavController().popBackStack() }

        // Set up the click listener for the send notification button
        btnSendNotification.setOnClickListener { createNotification() }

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
                // Handle no selection if needed
            }
        }
    }

    private fun createNotification() {
        val title = spinnerNotificationTitle.selectedItem.toString()
        val description = editTextNotificationDescription.text.toString()

        if (description.isNotBlank()) {
            val notificationId = FirebaseDatabase.getInstance().getReference("notifications").push().key!!

            FirebaseHelper(requireContext()).getAllClientUserIds(
                onSuccess = { clientUserIds ->
                    val userReadStatus = clientUserIds.associateWith { false }.toMutableMap()

                    val notification = NotificationItem(
                        id = notificationId,
                        title = title,
                        description = description,
                        time = System.currentTimeMillis(),
                        userReadStatus = userReadStatus
                    )

                    FirebaseDatabase.getInstance().getReference("notifications")
                        .child(notification.id)
                        .setValue(notification)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                findNavController().popBackStack()
                                Toast.makeText(requireContext(), "Notification sent successfully", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(requireContext(), "Failed to send notification", Toast.LENGTH_SHORT).show()
                            }
                        }
                },
                onFailure = { error ->
                    Toast.makeText(requireContext(), "Failed to get client user IDs: $error", Toast.LENGTH_SHORT).show()
                }
            )
        } else {
            Toast.makeText(requireContext(), "Please enter a description", Toast.LENGTH_SHORT).show()
        }
    }
}

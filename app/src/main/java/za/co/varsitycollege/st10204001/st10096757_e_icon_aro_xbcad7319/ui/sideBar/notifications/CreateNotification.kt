package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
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
import android.content.Context
import android.content.Context.NOTIFICATION_SERVICE
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.getSystemService
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.MainActivity
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper
import java.util.jar.Manifest

class CreateNotification : Fragment() {

    private lateinit var backBtn: ImageButton
    private lateinit var btnSendNotification: Button
    private lateinit var spinnerNotificationTitle: Spinner
    private lateinit var editTextNotificationDescription: EditText

    private lateinit var sharedPreferences: SharedPreferences

     override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_create_notification, container, false)
        sharedPreferences = requireContext().getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        applyThemeToAllViews(view)
        initializeUIComponents(view)
        return view
    }

    // This forces the linearlayout background to change to dark mode manually
    private fun applyThemeToAllViews(view: View) {
        val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
        val backgroundColor = if (isDarkModeOn) R.color.black else R.color.white
        val textColor = if (isDarkModeOn) R.color.white else R.color.black

        // Update backgrounds and text colors
        traverseAndApplyTheme(view, backgroundColor, textColor)
    }

    // This manually changes the text colour
    private fun traverseAndApplyTheme(view: View, bgColorResId: Int, textColorResId: Int) {
        if (view is LinearLayout || view is ListView) {
            view.setBackgroundColor(resources.getColor(bgColorResId, null))
        }
        if (view is TextView) {
            view.setTextColor(resources.getColor(textColorResId, null))
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                traverseAndApplyTheme(view.getChildAt(i), bgColorResId, textColorResId)
            }
        }
    }
    private fun initializeUIComponents(view: View) {
        backBtn = view.findViewById(R.id.imgBtnBack)
        btnSendNotification = view.findViewById(R.id.buttonSendNotification)
        spinnerNotificationTitle = view.findViewById(R.id.spinnerNotificationTitle)
        editTextNotificationDescription = view.findViewById(R.id.editTextNotificationDescription)

        // Back button to navigate to the previous screen
        backBtn.setOnClickListener { findNavController().popBackStack() }

        // Set up the click listener for the send notification button
        btnSendNotification.setOnClickListener {
            val title = spinnerNotificationTitle.selectedItem.toString()
            val description = editTextNotificationDescription.text.toString()

            if (description.isNotBlank()) {
                createNotification()
            } else {
                Toast.makeText(requireContext(), "Please enter a description", Toast.LENGTH_SHORT).show()
            }
        }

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
            FirebaseHelper(requireContext()).getAllClientUserIds(
                onSuccess = { clientUserIds ->
                    // Call the createNotification method
                    FirebaseHelper(requireContext()).createNotification(
                        title,
                        description,
                        clientUserIds,
                        onSuccess = { notificationId ->
                            // Call the floating notification after successfully sending notification
                            createFloatNotification(notificationId, title, description)
                            findNavController().popBackStack()
                            Toast.makeText(requireContext(), "Notification sent successfully", Toast.LENGTH_SHORT).show()
                        },
                        onFailure = { error ->
                            Toast.makeText(requireContext(), "Failed to create notification: $error", Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                onFailure = { error ->
                    Toast.makeText(requireContext(), "Failed to get client user IDs: $error", Toast.LENGTH_SHORT).show()
                }
            )
        } else {
            Toast.makeText(requireContext(), "Please enter a description", Toast.LENGTH_SHORT).show()
        }
    }

    @SuppressLint("MissingPermission")
    fun createFloatNotification(notificationId: String, title: String, description: String) {
        val channelId = "ARO_channel_id"
        val manager = requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel(channelId, manager, description)

        // Use System.currentTimeMillis() as a unique floating notification ID
        val floatingNotificationId = System.currentTimeMillis().toString()

        val notificationIntent = Intent(requireContext(), MainActivity::class.java).apply {
            putExtra("fragment_title", title)
            action = "ACTION_NOTIFICATION_CLICK"
        }

        val contentIntent = PendingIntent.getActivity(
            requireContext(), 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(requireContext(), channelId)
            .setSmallIcon(R.drawable.ic_notifications)
            .setLargeIcon(BitmapFactory.decodeResource(resources, R.drawable.ic_logo_black))
            .setContentTitle(title)
            .setContentText(description)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVibrate(longArrayOf(100, 1000, 200, 340))
            .setAutoCancel(true)
            .setTicker("Notification")
            .setContentIntent(contentIntent)

        NotificationManagerCompat.from(requireContext()).notify(floatingNotificationId.hashCode(), notificationBuilder.build())

        // Use FirebaseHelper to save floating notification under the correct notification node
        FirebaseHelper(requireContext()).saveFloatingNotificationToFirebase(notificationId, title, description)
    }

    private fun createNotificationChannel(channelId: String, manager: NotificationManager, description: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "FloatingNotifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                this.description = description
                enableVibration(true)
                vibrationPattern = longArrayOf(100, 1000, 200, 340)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(channel)
        }
    }

}
package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ListView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class NotificationsFragment : Fragment() {

    private lateinit var fabCreateNotification: FloatingActionButton
    private lateinit var backBtn: ImageButton
    private lateinit var notificationsAdapter: NotificationsAdapter
    private lateinit var notificationsManager: NotificationsManager
    private lateinit var listView: ListView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_notifications, container, false)

        // Initialize components and listeners
        initializeUIComponents(view)

        // Setup adapter and load notifications
        setupAdapter()
        loadNotifications()

        return view
    }

    private fun initializeUIComponents(view: View) {
        fabCreateNotification = view.findViewById(R.id.fab_create_notification)
        backBtn = view.findViewById(R.id.imgBtnBack)
        listView = view.findViewById(R.id.notifications_listView)

        // Back button to return to the previous screen
        backBtn.setOnClickListener { findNavController().popBackStack() }

        // Display FAB based on user role
        fabCreateNotification.visibility = if (checkUserRole()) View.VISIBLE else View.GONE
        fabCreateNotification.setOnClickListener { navigateToCreateNotification() }
    }

    private fun setupAdapter() {
        notificationsManager = NotificationsManager()
        notificationsAdapter = NotificationsAdapter(requireContext(), mutableListOf(), NotificationsManager())

        // Set the adapter for the ListView
        listView.adapter = notificationsAdapter

        // Set an item click listener to handle notification clicks
        listView.setOnItemClickListener { _, _, position, _ ->
            val selectedNotification = notificationsAdapter.getItem(position)
            selectedNotification?.let {
                handleNotificationClick(it.id)  // Pass the notification ID to mark as read
            }
        }
    }

    private fun loadNotifications() {
        notificationsManager.fetchNotificationsFromFirebase(
            onSuccess = { notifications ->
                notificationsAdapter.clear()
                notificationsAdapter.addAll(notifications)
                notificationsAdapter.notifyDataSetChanged()
            },
            onFailure = { error ->
                Toast.makeText(requireContext(), "Failed to load notifications: $error", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun checkUserRole(): Boolean {
        // Logic to check if user is an employee
        return true // Example: return true if the user is an employee
    }

    private fun navigateToCreateNotification() {
        findNavController().navigate(R.id.action_notificationsFragment_to_createNotification)
    }

    private fun handleNotificationClick(notificationId: String) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid // Get current user ID
        if (userId != null) {
            notificationsManager.markAsRead(notificationId, userId)
            Toast.makeText(requireContext(), "Notification marked as read", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "User not authenticated", Toast.LENGTH_SHORT).show()
        }
    }
}

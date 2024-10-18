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
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications.NotificationItem
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications.NotificationsAdapter

class NotificationsFragment : Fragment() {

    private lateinit var fabCreateNotification: FloatingActionButton
    private lateinit var backBtn: ImageButton
    private lateinit var listView: ListView
    private lateinit var notificationsAdapter: NotificationsAdapter
    private lateinit var notificationsManager: NotificationsManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_notifications, container, false)

        listView = view.findViewById(R.id.notifications_listView)

        // Initialize NotificationsManager and load the notifications
        notificationsManager = NotificationsManager()

        // Set up the adapter with sorted notifications
        val navController = findNavController()  // Get NavController
        notificationsAdapter = NotificationsAdapter(requireContext(), navController, notificationsManager)
        listView.adapter = notificationsAdapter

        setupClickListeners(view)

        // Fetch notifications from Firebase
        notificationsManager.fetchNotificationsFromFirebase(
            onSuccess = { notifications ->
                notificationsAdapter.clear()  // Clear existing notifications in the adapter
                notificationsAdapter.addAll(notifications)  // Add new notifications to the adapter
                notificationsAdapter.notifyDataSetChanged()  // Notify the adapter about the data change
            },
            onFailure = { error ->
                // Handle error
                Toast.makeText(requireContext(), "Failed to load notifications: $error", Toast.LENGTH_SHORT).show()
            }
        )

        // Notify adapter of changes
        notificationsAdapter.notifyDataSetChanged()

        return view
    }

    private fun setupClickListeners(view: View) {
        fabCreateNotification = view.findViewById(R.id.fab_create_notification)
        backBtn = view.findViewById(R.id.imgBtnBack)

        backBtn.setOnClickListener {
            findNavController().popBackStack()
        }

        // Check if the user is an employee
        val isEmployee = checkUserRole() // Implement this method according to your logic

        // Set FAB visibility based on user role
        if (isEmployee) {
            fabCreateNotification.visibility = View.VISIBLE
            fabCreateNotification.setOnClickListener {
                // Navigate to the Create Notification screen or open a dialog
                navigateToCreateNotification()
            }
        } else {
            fabCreateNotification.visibility = View.GONE // Hide for non-employees
        }
    }

    private fun checkUserRole(): Boolean {
        // Implement your logic to check if the user is an employee
        // This could involve checking a shared preference, user profile, etc.
        return true // Example: return true if the user is an employee
    }

    private fun navigateToCreateNotification() {
        // Navigate to the Create Notification Fragment or Activity
       findNavController().navigate(R.id.action_notificationsFragment_to_createNotification)
    }

}

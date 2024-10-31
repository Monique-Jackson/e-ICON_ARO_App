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
import android.content.Context
import android.content.SharedPreferences
import android.widget.LinearLayout
import android.widget.TextView
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.widget.NestedScrollView
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper

class NotificationsFragment : Fragment() {

    private lateinit var fabCreateNotification: FloatingActionButton
    private lateinit var backBtn: ImageButton
    private lateinit var notificationsAdapter: NotificationsAdapter
    private lateinit var notificationsManager: NotificationsManager
    private lateinit var listView: ListView
    private lateinit var firebaseHelper: FirebaseHelper

    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_notifications, container, false)
        sharedPreferences = requireContext().getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        applyThemeToAllViews(view)

        firebaseHelper = FirebaseHelper(requireContext())

        // Initialize components and listeners
        initializeUIComponents(view)

        // Setup adapter and load notifications
        setupAdapter()
        loadNotifications()

        // Check user role to set button visibility
        checkUserRole()

        return view
    }

    private fun applyThemeToAllViews(view: View) {
        val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
        val backgroundColor = if (isDarkModeOn) R.color.calender_text_light_grey else R.color.white
        val textColor = if (isDarkModeOn) R.color.white else R.color.black
        //val listViewColor = if (isDarkModeOn) R.color.white else R.color.black

        // Update backgrounds and text colors
        traverseAndApplyTheme(view, backgroundColor, textColor)
    }

    //This changes the linearlayout, text and listview colours to dark mode
    private fun traverseAndApplyTheme(view: View, bgColorResId: Int, textColorResId: Int) {

        if (view is TextView) {
            view.setTextColor(resources.getColor(textColorResId, null))
        }
        if (view is CoordinatorLayout && view.id == R.id.donateMidLayout) {
            view.setBackgroundResource(bgColorResId)
        }

        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                traverseAndApplyTheme(view.getChildAt(i), bgColorResId, textColorResId)
            }
        }
    }

    private fun initializeUIComponents(view: View) {
        fabCreateNotification = view.findViewById(R.id.fab_create_notification)
        backBtn = view.findViewById(R.id.imgBtnBack)
        listView = view.findViewById(R.id.notifications_listView)


        // Back button to return to the previous screen
        backBtn.setOnClickListener { findNavController().popBackStack() }

        // Check user role to set button visibility
        checkUserRole()
        // Display FAB based on user role
        //fabCreateNotification.visibility = if (checkUserRole()) View.VISIBLE else View.GONE
        fabCreateNotification.setOnClickListener { navigateToCreateNotification() }
    }

    private fun setupAdapter() {
        // Pass context to NotificationsManager and NotificationsAdapter
        notificationsManager = NotificationsManager(requireContext())
        notificationsAdapter = NotificationsAdapter(requireContext(), mutableListOf(), notificationsManager)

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
                if (isAdded) { // Check if fragment is still added
                    notificationsAdapter.clear()
                    notificationsAdapter.addAll(notifications)
                    notificationsAdapter.notifyDataSetChanged()
                }
            },
            onFailure = { error ->
                if (isAdded) { // Check if fragment is still added
                    Toast.makeText(requireContext(), "Failed to load notifications: $error", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun checkUserRole() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val email = user.email ?: return
            firebaseHelper.checkUserRole(email) { role ->
                when (role) {
                    "employee" -> {
                        fabCreateNotification.visibility = View.VISIBLE // Hide the edit button for employees
                    }
                    "client" -> {
                        fabCreateNotification.visibility = View.GONE // Hide the edit button for clients
                    }
                    else -> {
                        fabCreateNotification.visibility = View.GONE // Hide for unrecognized role
                    }
                }
            }
        } else {
            // User not logged in
            fabCreateNotification.visibility = View.GONE

        }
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

    /*private fun handleFloatNotificationClick(notificationId: String, floatingNotificationId: String) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid // Get current user ID
        if (userId != null) {
            notificationsManager.markFloatingNotificationAsRead(notificationId, floatingNotificationId, userId)
            Toast.makeText(requireContext(), "Floating notification marked as read", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "User not authenticated", Toast.LENGTH_SHORT).show()
        }
    }*/
}

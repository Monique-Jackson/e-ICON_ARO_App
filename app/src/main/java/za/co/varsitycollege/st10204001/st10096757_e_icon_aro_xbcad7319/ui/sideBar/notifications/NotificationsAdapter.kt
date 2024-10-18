package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.navigation.NavController
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class NotificationsAdapter(
    private val context: Context,
    private val navController: NavController,
    private val notificationsManager: NotificationsManager
) : ArrayAdapter<NotificationItem>(context, 0, notificationsManager.getSortedNotifications().toMutableList()) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_notification, parent, false)
        updateNotification(view, position)
        return view
    }

    private fun updateNotification(view: View, position: Int) {
        val titleTextView = view.findViewById<TextView>(R.id.notification_title)
        val descriptionTextView = view.findViewById<TextView>(R.id.notification_description)
        val notificationDateTextView = view.findViewById<TextView>(R.id.notification_date)
        val arrowButton = view.findViewById<ImageButton>(R.id.arrow_imageButton)

        val notification = getItem(position)

        titleTextView.text = notification?.title
        descriptionTextView.text = notification?.description
        notificationDateTextView.text = formatDate(notification?.time ?: 0L)

        // Set click listener for the arrow button
        arrowButton.setOnClickListener {
            notification?.let {
                // Navigate to the corresponding section of the app
                navigateToUpdate(it)

                // Mark the notification as read in the backend and frontend
                notificationsManager.markAsRead(it.id)

                // Refresh the notifications list in the adapter
                clear()  // Clear current items
                addAll(notificationsManager.getSortedNotifications())  // Add updated items
                notifyDataSetChanged()  // Notify adapter about data change
            }
        }

        // Change background color based on read/unread status
        if (notification?.isRead == true) {
            view.setBackgroundResource(R.color.transparent)  // Read
        } else {
            view.setBackgroundResource(R.color.notification_red)  // Unread
        }

    }

    private fun formatDate(time: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())  // Date only
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = time
        return sdf.format(calendar.time)
    }

    private fun navigateToUpdate(notification: NotificationItem) {
        when (notification.title) {
            "Charity Event" -> {
                navController.navigate(R.id.action_notificationsFragment_to_charityScreen)
            }
            "Donations" -> {
                navController.navigate(R.id.action_notificationsFragment_to_donateScreen)
            }
            "Volunteering" -> {
                navController.navigate(R.id.action_notificationsFragment_to_volunteerScreen)
            }
            "Mobile Clinics" -> {
                navController.navigate(R.id.action_notificationsFragment_to_clinicScreen)
            }
            else -> {
                Toast.makeText(context, "Notification: ${notification.title}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

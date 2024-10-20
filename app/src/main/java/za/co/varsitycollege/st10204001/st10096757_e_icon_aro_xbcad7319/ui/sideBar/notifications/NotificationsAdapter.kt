package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.navigation.Navigation
import com.google.firebase.auth.FirebaseAuth
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import java.text.SimpleDateFormat
import java.util.*

class NotificationsAdapter(
    context: Context,
    private val notifications: MutableList<NotificationItem>,
    private val notificationsManager: NotificationsManager // Pass NotificationsManager as a parameter
) : ArrayAdapter<NotificationItem>(context, 0, notifications) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val notification = getItem(position) // Get the current notification
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_notification, parent, false)

        // Populate the view with notification data
        val titleTextView: TextView = view.findViewById(R.id.notification_title)
        val descriptionTextView: TextView = view.findViewById(R.id.notification_description)
        val notificationDateTextView: TextView = view.findViewById(R.id.notification_date)
        val arrowButton: ImageButton = view.findViewById(R.id.arrow_imageButton)

        titleTextView.text = notification?.title
        descriptionTextView.text = notification?.description
        notificationDateTextView.text = formatDate(notification?.time ?: 0)

        // Get the current user ID
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        // Set the background color based on the user-specific read status
        if (notification != null) {
            view.setBackgroundResource(
                if (!(notification.userReadStatus[userId] ?: false)) // Check user-specific read status
                    R.color.notification_red
                else
                    R.color.transparent
            )
        }

        arrowButton.setOnClickListener {
            notification?.let {
                // Navigate to the corresponding section of the app
                navigateToUpdate(it, view)

                // Mark the notification as read for the current user
                userId?.let { userId ->
                    notificationsManager.markAsRead(it.id, userId)

                    // Update the notification object in the adapter list
                    it.userReadStatus[userId] = true // Set the local user read status to true

                    // Refresh the notifications list in the adapter
                    clear()  // Clear current items
                    addAll(notificationsManager.getSortedNotifications(userId))  // Add updated items
                    this@NotificationsAdapter.notifyDataSetChanged()  // Notify adapter about data change
                }
            }
        }

        return view
    }

    private fun formatDate(time: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val calendar = Calendar.getInstance().apply { timeInMillis = time }
        return sdf.format(calendar.time)
    }

    private fun navigateToUpdate(notification: NotificationItem, view: View) {
        // Use the context to get the NavController
        val navController = Navigation.findNavController(view)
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

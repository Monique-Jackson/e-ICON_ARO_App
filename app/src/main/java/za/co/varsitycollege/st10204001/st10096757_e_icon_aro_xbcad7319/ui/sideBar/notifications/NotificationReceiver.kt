package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.MainActivity
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper

class NotificationReceiver : BroadcastReceiver() {

    //When clicking on floating notification this gets triggered
    override fun onReceive(context: Context?, intent: Intent?) {
        val notificationId = intent?.getStringExtra("notification_id") ?: return
        val floatingNotificationId = intent.getStringExtra("floating_notification_id") ?: return
        val userId = FirebaseAuth.getInstance().currentUser?.uid // Get the current user's ID

        Log.d("NotificationReceiver", "Received notificationId: $notificationId, floatingNotificationId: $floatingNotificationId, userId: $userId")

        // Ensure the userId is valid
        if (userId != null) {
            // Create an instance of NotificationsManager
            val notificationsManager = context?.let { NotificationsManager(it) }

            // Call the method to mark the floating notification as read
            notificationsManager?.markFloatingNotificationAsRead(notificationId, floatingNotificationId, userId)

            // Optionally, you can also launch an activity or fragment if needed
            val activityIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            context?.startActivity(activityIntent)
        }
    }
}

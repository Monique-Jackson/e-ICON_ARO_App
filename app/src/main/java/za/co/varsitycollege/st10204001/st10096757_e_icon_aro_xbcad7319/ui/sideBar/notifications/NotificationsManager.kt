package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications

import android.content.Context
import android.util.Log
import androidx.core.content.ContentProviderCompat.requireContext
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper
import java.util.*

class NotificationsManager(private val context: Context)  {

    private val notificationsList = mutableListOf<NotificationItem>()

    fun getSortedNotifications(userId: String?): List<NotificationItem> {
        return notificationsList.sortedWith(compareByDescending<NotificationItem> {
            !(it.userReadStatus[userId] ?: false) // Check if read status is false for the current user
        }.thenByDescending { it.time })
    }

    fun markAsRead(notificationId: String, userId: String) {
        // No need for null check here since we expect a non-null userId
        // Update the local notification list
        val notification = notificationsList.find { it.id == notificationId }
        notification?.userReadStatus?.put(userId, true) // Mark as read for the user

        // Update Firebase
        FirebaseDatabase.getInstance().getReference("notifications")
            .child(notificationId)
            .child("userReadStatus")
            .child(userId)
            .setValue(true)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("NotificationsManager", "Notification marked as read for user: $userId.")
                } else {
                    Log.d("NotificationsManager", "Failed to mark as read: ${task.exception?.message}")
                }
            }
    }

    fun fetchNotificationsFromFirebase(
        onSuccess: (List<NotificationItem>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        FirebaseHelper(context).fetchNotifications(
            onSuccess = { notifications ->
                notificationsList.clear()
                notificationsList.addAll(notifications) // Directly use fetched notifications
                onSuccess(getSortedNotifications(FirebaseAuth.getInstance().currentUser?.uid))
            },
            onFailure = { error ->
                Log.e("NotificationsManager", "Failed to fetch notifications: $error")
                onFailure(error) // Pass the error message to the failure callback
            }
        )
    }

    //------------------------------------ Floating Notifications----------------------------------------------------

    // Method to mark floating notifications as read
    fun markFloatingNotificationAsRead(notificationId: String, floatingNotificationId: String, userId: String) {
        val notificationReference = FirebaseDatabase.getInstance().getReference("notifications")
//notifications. child (floatingnumber )

        // Reference to the specific floating notification
        val floatingNotificationRef = notificationReference.child(notificationId)
            .child("floatingNotifications")
            .child(floatingNotificationId)

        // Check if the floating notification exists
        floatingNotificationRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    // If it exists, update the userReadStatus
                    floatingNotificationRef.child("userReadStatus")
                        .child(userId)
                        .setValue(true)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                Log.d("NotificationsManager", "Floating notification marked as read for user: $userId.")
                            } else {
                                Log.d("NotificationsManager", "Failed to mark floating notification as read: ${task.exception?.message}")
                            }
                        }
                } else {
                    // If it doesn't exist, log that the floating notification was not found
                    Log.d("NotificationsManager", "Floating notification not found for ID: $floatingNotificationId under notificationId: $notificationId.")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("NotificationsManager", "Database error: ${error.message}")
            }
        })
    }

}

package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications

import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.util.PriorityQueue
import java.util.HashSet

class NotificationsManager {

    private val notificationsList = mutableListOf<NotificationItem>()

    // Return the sorted notifications list
    fun getSortedNotifications(): List<NotificationItem> {
        return notificationsList.sortedWith(compareByDescending<NotificationItem> { !it.isRead } // Unread first
            .thenByDescending { it.time })  // Most recent first
    }

    // Method to add a notification
    fun addNotification(notification: NotificationItem) {
        notificationsList.add(notification)  // Simply add it to the list
    }

    // Method to mark a notification as read
    fun markAsRead(notificationId: String) {
        // Find the notification and mark it as read
        val notification = notificationsList.find { it.id == notificationId }
        notification?.isRead = true

        // Update Firebase to mark the notification as read
        val database = FirebaseDatabase.getInstance()
        val notificationsRef = database.getReference("notifications").child(notificationId)
        notificationsRef.child("isRead").setValue(true).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("NotificationManager", "Notification marked as read in Firebase.")
            } else {
                Log.d("NotificationManager", "Failed to update notification in Firebase: ${task.exception?.message}")
            }
        }
    }

    // Fetch notifications from Firebase
    fun fetchNotificationsFromFirebase(
        onSuccess: (List<NotificationItem>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val database = FirebaseDatabase.getInstance()
        val notificationsRef = database.getReference("notifications")

        notificationsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                notificationsList.clear()  // Clear current list before adding fresh data
                for (notificationSnapshot in snapshot.children) {
                    val notification = notificationSnapshot.getValue(NotificationItem::class.java)
                    notification?.let {
                        addNotification(it)
                    }
                }
                // Call the success callback with the sorted notifications
                onSuccess(getSortedNotifications())
            }

            override fun onCancelled(error: DatabaseError) {
                // Call the failure callback with the error message
                onFailure(error.message)
            }
        })
    }
}


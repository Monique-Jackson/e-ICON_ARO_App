package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.util.*

class NotificationsManager {

    private val notificationsList = mutableListOf<NotificationItem>()

    /*fun getSortedNotifications(): List<NotificationItem> {
        return notificationsList.sortedWith(compareByDescending<NotificationItem> { !it.read }
            .thenByDescending { it.time })
    }*/

    fun getSortedNotifications(userId: String?): List<NotificationItem> {
        return notificationsList.sortedWith(compareByDescending<NotificationItem> {
            !(it.userReadStatus[userId] ?: false) // Check if read status is false for the current user
        }.thenByDescending { it.time })
    }

    /*fun markAsRead(notificationId: String) {
        val notification = notificationsList.find { it.id == notificationId }
        notification?.read = true
        FirebaseDatabase.getInstance().getReference("notifications")
            .child(notificationId).child("read").setValue(true)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("NotificationsManager", "Notification marked as read.")
                } else {
                    Log.d("NotificationsManager", "Failed to mark as read: ${task.exception?.message}")
                }
            }
    }*/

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
        FirebaseDatabase.getInstance().getReference("notifications")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    notificationsList.clear()
                    val userId = FirebaseAuth.getInstance().currentUser?.uid // Get current user ID

                    for (notificationSnapshot in snapshot.children) {
                        val notification = notificationSnapshot.getValue(NotificationItem::class.java)

                        notification?.let {
                            if (userId != null) { // Ensure userId is not null
                                it.userReadStatus[userId]?.let { readStatus ->
                                    it.userReadStatus[userId] = readStatus
                                } ?: run {
                                    it.userReadStatus[userId] = false // Set to false if not found
                                }
                            }
                            notificationsList.add(it)
                        }
                    }
                    onSuccess(getSortedNotifications(userId))
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("NotificationsManager", "Failed to fetch notifications: ${error.message}")
                    onFailure(error.message) // Handle the cancellation error
                }
            })
    }

    /*fun fetchNotificationsFromFirebase(
        onSuccess: (List<NotificationItem>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        FirebaseDatabase.getInstance().getReference("notifications")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    notificationsList.clear()
                    for (notificationSnapshot in snapshot.children) {
                        val notification = notificationSnapshot.getValue(NotificationItem::class.java)
                        notification?.let { notificationsList.add(it) }
                    }
                    onSuccess(getSortedNotifications())
                }

                override fun onCancelled(error: DatabaseError) {
                    onFailure(error.message)
                }
            })
    }*/
}

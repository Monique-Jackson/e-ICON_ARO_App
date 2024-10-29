package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications

data class NotificationItem(
    var id: String = "",
    var title: String = "",
    var description: String = "",
    var time: Long = 0L,
    var userReadStatus: MutableMap<String, Boolean> = mutableMapOf(), // User IDs and read status
    val floatingNotifications: MutableMap<String, FloatingNotification> = mutableMapOf() // New field for floating notifications
)

data class FloatingNotification(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val userReadStatus: MutableMap<String, Boolean> = mutableMapOf() // User IDs and read status
)



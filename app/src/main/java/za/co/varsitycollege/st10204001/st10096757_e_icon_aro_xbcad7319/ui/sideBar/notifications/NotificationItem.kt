package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications

data class NotificationItem(
    var id: String = "",
    var title: String = "",
    var description: String = "",
    var time: Long = 0L,
    //var read: Boolean = false
    var userReadStatus: MutableMap<String, Boolean> = mutableMapOf() // User IDs and read status
)



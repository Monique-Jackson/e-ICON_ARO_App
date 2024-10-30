package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.charity


import java.time.LocalDate

data class Event(
    var name: String? = null, // Use nullable types with default values
    var date: Long? = null, // Change this if you have a different date type
    var linkUrl: String? = null,
    var imageUrl: String? = null
) {
    // No-argument constructor is provided by default by Kotlin when default values are used
}

package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.charity

import com.google.type.Date
import com.google.type.DateTime

data class Event(
    val title: String = "",
    //val description: String = "",
    val date: Date,
    //val date: Timestamp = Timestamp.now(),
    val imageUrl: String = "",
    //val isPastEvent: Boolean = false
)

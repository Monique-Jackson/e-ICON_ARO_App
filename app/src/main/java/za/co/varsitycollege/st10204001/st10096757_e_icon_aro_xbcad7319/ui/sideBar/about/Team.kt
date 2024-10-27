package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.about

data class Team(
    val imageUrl: String?,
    val name: String,
    val position: String,
)
data class TeamMember(
    val name: String = "",
    val position: String = "",
    val imageUrl: String? = null // If you are storing image URLs
)


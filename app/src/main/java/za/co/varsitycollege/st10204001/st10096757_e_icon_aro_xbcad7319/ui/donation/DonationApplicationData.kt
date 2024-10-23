package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.donation

data class DonationApplicationData(
    val clientId: String? = null, // Include clientId
    val applicationId: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val status: String = "pending",
    val dateSubmitted: Long = System.currentTimeMillis()
)

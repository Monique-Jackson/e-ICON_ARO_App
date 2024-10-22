package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering

data class VolunteerInfo(
    val applicationId: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val streetAddress: String = "",
    val suburb: String = "",
    val whyWork: String = "",
    val howVolunteer: String = "",
    val communityService: String = "",
    val communityHours: String = "",
    val startHours: String = "",
    val endHours: String = "",
    val referenceName: String = "",
    val referenceNumber: String = "",
    val emergencyName: String = "",
    val emergencyRelationship: String = "",
    val emergencyNumber: String = "",
    val criminalRecord: String = "",
    val driversLicence: String = "",
    val dateSubmitted: Long = 0L,
    val status: String = "pending" // Default status
)

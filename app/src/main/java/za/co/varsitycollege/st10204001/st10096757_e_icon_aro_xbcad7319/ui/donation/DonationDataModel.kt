package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.donation

    data class DonationDataModel(
        val firstName: String = "",
        val lastName: String = "",
        val email: String = "",
        val phoneNumber: String = "",
        val streetAddress: String = "",
        val suburb: String = "",
        val donationItem: String,
        val pickUpAssistance: String,
        val whereDonate: String,
        val dateSubmitted: Long = 0L,
        val status: String = "pending",
        var photoUrl: String? = null,


    )


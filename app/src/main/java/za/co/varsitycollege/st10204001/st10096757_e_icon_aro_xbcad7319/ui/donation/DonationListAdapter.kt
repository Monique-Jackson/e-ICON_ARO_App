package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.donation

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering.VolunteerApplicationData

class DonationListAdapter (context: Context, private val applications: List<DonationApplicationData>) :
    ArrayAdapter<DonationApplicationData>(context, 0, applications) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_donation, parent, false)

        val application = applications[position]

        // Set applicant name and status
        view.findViewById<TextView>(R.id.donation_name).text = "${application.firstName} ${application.lastName}"
        view.findViewById<TextView>(R.id.donation_status).text = application.status

        return view
    }
}
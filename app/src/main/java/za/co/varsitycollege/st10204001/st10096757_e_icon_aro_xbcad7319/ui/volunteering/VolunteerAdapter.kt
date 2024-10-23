package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.TextView
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class VolunteerInfoAdapter(
    context: Context,
    private val volunteers: List<VolunteerInfo>
) : ArrayAdapter<VolunteerInfo>(context, 0, volunteers) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val volunteer = volunteers[position]
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_donation, parent, false)

        // Find views
        val nameTextView = view.findViewById<TextView>(R.id.volunteer_name)
        val statusTextView = view.findViewById<TextView>(R.id.volunteer_status)
        val dateSubmittedTextView = view.findViewById<TextView>(R.id.application_date)

        // Set volunteer information
        nameTextView.text = context.getString(R.string.volunteer_full_name, volunteer.firstName, volunteer.lastName)
        statusTextView.text = volunteer.status
        dateSubmittedTextView.text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(volunteer.dateSubmitted))

        // Optional button click listeners (adjust as needed)
        val approvedBtn = view.findViewById<ImageButton>(R.id.approved_btn)
        val deniedBtn = view.findViewById<ImageButton>(R.id.denied_btn)

        approvedBtn.setOnClickListener {
            // Handle approval logic
        }

        deniedBtn.setOnClickListener {
            // Handle denial logic
        }

        return view
    }


}
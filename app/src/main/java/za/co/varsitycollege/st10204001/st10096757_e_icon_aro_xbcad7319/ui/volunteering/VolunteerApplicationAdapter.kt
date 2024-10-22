package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class VolunteerApplicationAdapter(
    private val context: Context,
    private val applications: List<VolunteerApplicationData>,
    private val userRole: String // Add user role parameter
) : ArrayAdapter<VolunteerApplicationData>(context, 0, applications)  {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val application = getItem(position)

        // Inflate the view if it's not recycled
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_volunteer, parent, false)

        // Find views
        val firstNameTextView = view.findViewById<TextView>(R.id.volunteer_name)
        val statusTextView = view.findViewById<TextView>(R.id.volunteer_status)
        val dateSubmittedTextView = view.findViewById<TextView>(R.id.application_date)
        val approvedBtn = view.findViewById<ImageButton>(R.id.approved_btn)
        val deniedBtn = view.findViewById<ImageButton>(R.id.denied_btn)

        // Populate views with data
        application?.let {
            firstNameTextView.text = it.firstName
            statusTextView.text = it.status
            dateSubmittedTextView.text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(it.dateSubmitted))
        }

        // Show/hide buttons based on user role
        if (userRole == "employee") {
            approvedBtn.visibility = View.VISIBLE
            deniedBtn.visibility = View.VISIBLE
        } else {
            approvedBtn.visibility = View.GONE
            deniedBtn.visibility = View.GONE
        }

        return view
    }
}
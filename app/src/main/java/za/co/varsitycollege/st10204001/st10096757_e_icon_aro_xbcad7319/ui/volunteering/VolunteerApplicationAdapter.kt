package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class VolunteerApplicationAdapter(
    context: Context,
    private var applications: List<VolunteerApplicationData>,
    private val userRole: String,
    private val clientId: String? = null // Pass clientId for filtering client applications
) : ArrayAdapter<VolunteerApplicationData>(context, 0, applications) {

    private var filteredApplications: List<VolunteerApplicationData> = applications

    init {
        Log.d("VolunteerApplicationAdapter", "Initializing with userRole: $userRole, clientId: $clientId")
        filterApplicationsByRole()
    }

    private fun filterApplicationsByRole() {
        filteredApplications = when {
            userRole == "employee" -> {
                // For employees, show only applications with status "pending" or "denied"
                val pendingAndDeniedApplications = applications.filter { it.status == "pending" || it.status == "denied" }
                Log.d("VolunteerApplicationAdapter", "Filtered applications for employee: ${pendingAndDeniedApplications.size} found")
                pendingAndDeniedApplications
            }
            userRole == "client" && clientId != null -> {
                // For clients, show all applications under their client ID regardless of status
                val clientApplications = applications.filter { it.clientId == clientId }
                Log.d("VolunteerApplicationAdapter", "Filtered applications for client $clientId: ${clientApplications.size} found")
                clientApplications
            }
            else -> {
                Log.w("VolunteerApplicationAdapter", "No valid role or clientId provided. Returning empty list.")
                emptyList()
            }
        }
    }

    override fun getCount(): Int {
        val count = filteredApplications.size
        Log.d("VolunteerApplicationAdapter", "getCount called: $count applications available")
        return count
    }

    override fun getItem(position: Int): VolunteerApplicationData? {
        val application = filteredApplications.getOrNull(position)
        Log.d("VolunteerApplicationAdapter", "getItem called for position $position: ${application?.firstName} found")
        return application
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val application = getItem(position)

        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_volunteer, parent, false)

        // Find views
        val firstNameTextView = view.findViewById<TextView>(R.id.volunteer_name)
        val statusTextView = view.findViewById<TextView>(R.id.volunteer_status)
        val reasonTextView = view.findViewById<TextView>(R.id.volunteer_reason) // Reference to the reason TextView
        val dateSubmittedTextView = view.findViewById<TextView>(R.id.application_date)

        application?.let {
            firstNameTextView.text = it.firstName
            statusTextView.text = it.status
            dateSubmittedTextView.text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(it.dateSubmitted))

            // Set the reason for denial if the status is denied
            reasonTextView.text = if (it.status == "denied") it.reasonForDenial else ""

            Log.d("VolunteerApplicationAdapter", "Displaying application for ${it.firstName}, status: ${it.status}")
        } ?: run {
            Log.w("VolunteerApplicationAdapter", "No application found for position $position")
        }

        return view
    }
}

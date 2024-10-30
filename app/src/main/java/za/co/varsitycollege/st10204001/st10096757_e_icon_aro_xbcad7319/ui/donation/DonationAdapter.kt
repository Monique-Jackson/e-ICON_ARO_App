package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.donation

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DonationAdapter (
    private val context: Context,
    private var applications: List<DonationApplicationData>,
    private val userRole: String
) : ArrayAdapter<DonationApplicationData>(context, 0, applications) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val application = getItem(position)

        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_donation, parent, false)

        // Find views
        val firstNameTextView = view.findViewById<TextView>(R.id.donation_name)
        val statusTextView = view.findViewById<TextView>(R.id.donation_status)
        val dateSubmittedTextView = view.findViewById<TextView>(R.id.application_date)
        val reasonTextView = view.findViewById<TextView>(R.id.donation_reason)  // Add this line
        // val approvedBtn = view.findViewById<ImageButton>(R.id.approved_btn)
        //  val deniedBtn = view.findViewById<ImageButton>(R.id.denied_btn)

        application?.let {
            firstNameTextView.text = it.firstName
            statusTextView.text = it.status
            dateSubmittedTextView.text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(
                Date(it.dateSubmitted)
            )
            when (it.status.toLowerCase()) {
                "pending" -> {
                    statusTextView.setTextColor(context.getColor(R.color.orange))
                    reasonTextView.visibility = View.GONE  // Hide reason for pending
                }
                "approved" -> {
                    statusTextView.setTextColor(context.getColor(R.color.green))
                    reasonTextView.visibility = View.GONE  // Hide reason for approved
                }
                "denied" -> {
                    statusTextView.setTextColor(context.getColor(R.color.red))
                    if (!it.reasonForDenial.isNullOrEmpty()) {
                        reasonTextView.visibility = View.VISIBLE
                        reasonTextView.text = "Reason: ${it.reasonForDenial}"
                    } else {
                        reasonTextView.visibility = View.GONE
                    }
                }
                else -> {
                    statusTextView.setTextColor(context.getColor(R.color.black))
                    reasonTextView.visibility = View.GONE  // Hide reason for any other status
                }
            }
        }

        return view
    }

    private fun fetchUpdatedApplicationData(clientId: String, applicationId: String, statusTextView: TextView, dateSubmittedTextView: TextView) {
        FirebaseHelper(context).getDonationApplicationData(clientId, applicationId,
            onSuccess = { updatedApplication ->
                // Update the UI with the latest status and date
                statusTextView.text = updatedApplication.status
                dateSubmittedTextView.text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(
                    Date(updatedApplication.dateSubmitted)
                )
            },
            onFailure = { error ->
                Log.e("FetchUpdate", "Failed to fetch updated application data: $error")
            }
        )
    }
    //-----------------------------------------------For ListViewVounteer into donation page
    //===============================================END:
}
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
            // val approvedBtn = view.findViewById<ImageButton>(R.id.approved_btn)
          //  val deniedBtn = view.findViewById<ImageButton>(R.id.denied_btn)

            application?.let {
                firstNameTextView.text = it.firstName
                statusTextView.text = it.status
                dateSubmittedTextView.text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(
                    Date(it.dateSubmitted)
                )
            }

            // Show/hide buttons based on user role
         /*   if (userRole == "employee") {
                approvedBtn.visibility = View.VISIBLE
                deniedBtn.visibility = View.VISIBLE

                approvedBtn.setOnClickListener {
                    application?.let { app ->
                        Log.d("UpdateStatus", "Attempting to approve application for Client ID: ${app.clientId}, Application ID: ${app.applicationId}")
                        app.clientId?.let { clientId ->
                            FirebaseHelper(context).updateDonationStatus(clientId, app.applicationId, "approved",
                                onSuccess = {
                                    // Retrieve the updated application data from the database
                                    fetchUpdatedApplicationData(clientId, app.applicationId, statusTextView, dateSubmittedTextView)
                                    Toast.makeText(context, "Application approved", Toast.LENGTH_SHORT).show()
                                },
                                onFailure = { error ->
                                    Toast.makeText(context, "Error: $error", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    } ?: Log.e("UpdateStatus", "Application data is null")
                }

                deniedBtn.setOnClickListener {
                    application?.let { app ->
                        Log.d("UpdateStatus", "Attempting to deny application for Client ID: ${app.clientId}, Application ID: ${app.applicationId}")
                        app.clientId?.let { clientId ->
                            FirebaseHelper(context).updateDonationStatus(clientId, app.applicationId, "denied",
                                onSuccess = {
                                    // Retrieve the updated application data from the database
                                    fetchUpdatedApplicationData(clientId, app.applicationId, statusTextView, dateSubmittedTextView)
                                    Toast.makeText(context, "Application denied", Toast.LENGTH_SHORT).show()
                                },
                                onFailure = { error ->
                                    Toast.makeText(context, "Error: $error", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    } ?: Log.e("UpdateStatus", "Application data is null")
                }
            } else {
                approvedBtn.visibility = View.GONE
                deniedBtn.visibility = View.GONE
            }
*/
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
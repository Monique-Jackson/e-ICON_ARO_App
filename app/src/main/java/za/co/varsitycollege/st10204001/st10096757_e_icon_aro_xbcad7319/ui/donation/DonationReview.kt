package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.donation

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper

class DonationReview : Fragment() {

    private lateinit var backButton: ImageView

    private lateinit var confirmationButton: ImageButton
    private lateinit var deniedButton: ImageButton

    private lateinit var firebaseHelper: FirebaseHelper
    private lateinit var reasonEditView: EditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_donation_review, container, false)
        firebaseHelper = FirebaseHelper(requireContext())
        setupButtons(view)
        reasonEditView = view.findViewById(R.id.reason_edit_view)

        displayDonationDetails(view)
        setupActionButtons(view)
        checkUserRoleAndUpdateUI()

        return view
    }

    private fun checkUserRoleAndUpdateUI() {
        val currentUser = firebaseHelper.getCurrentUser()
        currentUser?.email?.let { email ->
            firebaseHelper.checkUserRole(email) { role ->
                // Update UI on the main thread
                activity?.runOnUiThread {
                    when (role) {
                        "employee" -> {
                            confirmationButton.visibility = View.VISIBLE
                            deniedButton.visibility = View.VISIBLE
                        }
                        else -> {
                            confirmationButton.visibility = View.GONE
                            deniedButton.visibility = View.GONE
                        }
                    }
                }
            }
        }
    }

    private fun setupActionButtons(view: View?) {
        confirmationButton = view?.findViewById(R.id.confirmation_button) ?: return
        deniedButton = view?.findViewById(R.id.denied_button) ?: return

        confirmationButton?.setOnClickListener {
            updateApplicationStatus("approved")
        }
        deniedButton?.setOnClickListener {
            val reasonForDenial = reasonEditView.text.toString().trim()
            if (reasonForDenial.isEmpty()) {
                Toast.makeText(requireContext(), "Please provide a reason for denial.", Toast.LENGTH_SHORT).show()
            } else {
                updateApplicationStatus("denied", reasonForDenial) // Pass the reason for denial
            }
        }
    }

    private fun updateApplicationStatus(newStatus: String, reasonForDenial: String? = null) {
        val applicationId = arguments?.getString("applicationId")
        val clientId = arguments?.getString("clientId")

        if (applicationId != null && clientId != null) {
            /*val firebaseHelper = FirebaseHelper(requireContext())
            firebaseHelper.updateDonationStatus(clientId, applicationId, newStatus, reasonForDenial) { success ->
                if (success.toBoolean()) {
                    Toast.makeText(context, "Application $newStatus", Toast.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.action_donationReview_to_donateScreen)
                }
                else {
                    Toast.makeText(context, "Failed to update status", Toast.LENGTH_SHORT).show()
                }
            }*/

            firebaseHelper?.updateDonationStatus(clientId,
                applicationId!!, newStatus, reasonForDenial, {
                    Log.d("UpdateStatus", "Status updated successfully.")
                    Toast.makeText(requireContext(), "Application status updated to $newStatus", Toast.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.action_donationReview_to_donateScreen)
                }, { error ->
                    Log.e("UpdateStatus", "Failed to update application status: $error")
                    Toast.makeText(requireContext(), "Error updating status: $error", Toast.LENGTH_SHORT).show()
                })
        }
    }

    private fun displayDonationDetails(view: View?) {
        arguments?.let { args ->
            // Display all the donation details
            view?.findViewById<TextView>(R.id.firstname_text_view)?.text = args.getString("firstName", "")
            view?.findViewById<TextView>(R.id.lastname_text_view)?.text = args.getString("lastName", "")
            view?.findViewById<TextView>(R.id.email_text_view)?.text = args.getString("email", "")
            view?.findViewById<TextView>(R.id.phone_number_text_view)?.text = args.getString("phoneNumber", "")
            view?.findViewById<TextView>(R.id.what_donate_static_text)?.text = args.getString("whatDonate", "")
            view?.findViewById<TextView>(R.id.pick_up_static_text)?.text = args.getString("needPickup", "")
            view?.findViewById<TextView>(R.id.where_donate_static_text)?.text = args.getString("whereDonate", "")
            view?.findViewById<TextView>(R.id.street_address_text_view)?.text = args.getString("streetAddress", "")
            view?.findViewById<TextView>(R.id.suburb_text_view)?.text = args.getString("suburb", "")

            val imageUrl = args.getString("imageUrl", "") // Assuming you have a key for the image URL in args
            val donationImageView = view?.findViewById<ImageView>(R.id.donation_image_view)
            donationImageView?.let {
                Glide.with(it.context)
                    .load(imageUrl)// Error image if loading fails
                    .into(it)
            }
        }
    }

    private fun setupButtons(view: View) {
        backButton = view.findViewById(R.id.back_btn_imageView)

        backButton.setOnClickListener {
            findNavController().navigate(R.id.action_donationReview_to_donateScreen)
        }
    }
}
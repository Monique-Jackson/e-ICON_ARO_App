package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.donation

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper

class DonationForm : Fragment() {

    private lateinit var backBtn: ImageView
    private lateinit var submitBtn: Button
    private lateinit var firebaseHelper: FirebaseHelper
    private lateinit var streetAddressEditText: TextInputEditText
    private lateinit var suburbEditText: TextInputEditText


    override fun onAttach(context: Context) {
        super.onAttach(context)
        // Initialize FirebaseHelper with context
        firebaseHelper = FirebaseHelper(context)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_donation_form, container, false)

        setupDonationItemsSpinner(view)
        setupPickUpSpinner(view)
        setupWhereDonateSpinner(view)
        setupClickListeners(view)

        streetAddressEditText = view.findViewById(R.id.street_address_editText)
        suburbEditText = view.findViewById(R.id.suburb_editText)

        return view
    }

    private fun setupWhereDonateSpinner(view: View) {
        val whereDonateOptions = arrayOf("Drop Off", "Pick Up")
        val whereDonateSpinner: Spinner = view.findViewById(R.id.where_donate_spinner)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, whereDonateOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        whereDonateSpinner.adapter = adapter

        // Set item selected listener
        whereDonateSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                // Call updateAddressFieldVisibility with the selected option
                updateAddressFieldVisibility(whereDonateOptions[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Optional: Handle case when nothing is selected if needed
            }
        }
    }


    private fun updateAddressFieldVisibility(selection: String) {
        if (selection == "Pick Up") {
            streetAddressEditText.visibility = View.VISIBLE
            suburbEditText.visibility = View.VISIBLE
        } else {
            streetAddressEditText.visibility = View.GONE
            suburbEditText.visibility = View.GONE
        }
    }

    private fun setupPickUpSpinner(view: View) {
        val pickUpSpinner: Spinner = view.findViewById(R.id.pick_up_spinner)
        val pickUpOptions = arrayOf("Yes", "No")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, pickUpOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        pickUpSpinner.adapter = adapter
    }

    // Method to set up the donation items spinner
    private fun setupDonationItemsSpinner(view: View) {
        val items = listOf("Newspaper", "Blankets", "Dog Food", "Cat Food", "Garden Tools", "Cat Litters")
        val spinner: Spinner = view.findViewById(R.id.what_donate_spinner)

        // Create an ArrayAdapter using the string array and a default spinner layout
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, items)

        // Specify the layout to use when the list of choices appears
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        // Apply the adapter to the spinner
        spinner.adapter = adapter
    }

    // Method for onClickListeners for Buttons
    private fun setupClickListeners(view: View) {
        // Initialize views
        backBtn = view.findViewById(R.id.back_btn_imageView)
        submitBtn = view.findViewById(R.id.submit_button)

        // Navigate back on clicking the back button
        backBtn.setOnClickListener {
            findNavController().popBackStack() // Navigate back in the fragment stack
        }

        // Handle the submit button click
        submitBtn.setOnClickListener {
            submitDonation()
        }
    }

    private fun submitDonation() {
        // Collect user input
        val firstName = view?.findViewById<TextInputEditText>(R.id.firstnameeditText)?.text.toString()
        val lastName = view?.findViewById<TextInputEditText>(R.id.last_name_editText)?.text.toString()
        val email = view?.findViewById<TextInputEditText>(R.id.email_editText)?.text.toString()
        val phoneNumber = view?.findViewById<TextInputEditText>(R.id.phone_number_editText)?.text.toString()
        val streetAddress = streetAddressEditText.text.toString()
        val suburb = suburbEditText.text.toString()

        // Get the selected item from the spinner
        val spinner: Spinner = view?.findViewById(R.id.what_donate_spinner) ?: return
        val selectedItem = spinner.selectedItem.toString()

        val pickUpSpinner: Spinner = view?.findViewById(R.id.pick_up_spinner) ?: return
        val selectedPickUpAssistance = pickUpSpinner.selectedItem.toString()

        val whereDonateSpinner: Spinner = view?.findViewById(R.id.where_donate_spinner) ?: return
        val selectedWhereDonate = whereDonateSpinner.selectedItem.toString()

        // Create a DonationDataModel object including the selected donation item
        val donation = DonationDataModel(
            firstName,
            lastName,
            email,
            phoneNumber,
            streetAddress,
            suburb,
            selectedItem,
            selectedPickUpAssistance,
            selectedWhereDonate,
            status = "pending",
            dateSubmitted = System.currentTimeMillis(),


        )

        // Save donation to Firebase
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId != null) {
            // Save donation to Firebase under the correct user ID
            firebaseHelper.saveDonation(userId, donation, requireContext()) { success ->
                if (success) {
                    // Handle success (e.g., show a message to the user)
                } else {
                    // Handle failure (e.g., show an error message)
                }
            }
        } else {
            // Handle the case where the user is not authenticated
            // Show an error message to the user
            Toast.makeText(requireContext(), "User not authenticated. Please log in.", Toast.LENGTH_SHORT).show()
        }

        //User clicks submit, take back to form
    }
}

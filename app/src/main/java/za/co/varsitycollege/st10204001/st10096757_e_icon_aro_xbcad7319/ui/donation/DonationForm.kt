package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.donation

import android.content.SharedPreferences
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ListView
import androidx.navigation.fragment.findNavController
import com.google.firebase.database.DatabaseReference
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class DonationForm : Fragment() {

    private lateinit var listView: ListView
    private lateinit var backBtn: ImageButton
    private lateinit var submitBtn: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_donation_form, container, false)

        setupClickListeners(view)

        backBtn.setOnClickListener {
            findNavController().popBackStack() // Navigate back in the fragment stack
        }


        return view
    }


    //Method for onClickListeners for Buttons
    private fun setupClickListeners(view: View) {

        // Initialize views and Firebase
        listView = view.findViewById(R.id.donation_form_listView)
        backBtn = view.findViewById(R.id.back_btn_imageView)
        submitBtn = view.findViewById(R.id.submit_button)

        // Navigate back on clicking the back button
        backBtn.setOnClickListener {
            findNavController().popBackStack() // Navigate back in the fragment stack
        }

    }
}
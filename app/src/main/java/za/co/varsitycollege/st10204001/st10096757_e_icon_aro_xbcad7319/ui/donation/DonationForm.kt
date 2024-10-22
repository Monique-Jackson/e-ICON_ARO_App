package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.donation

import android.content.SharedPreferences
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ListView
import android.widget.LinearLayout
import androidx.navigation.fragment.findNavController
import com.google.firebase.database.DatabaseReference
import android.content.Context
import android.widget.TextView
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class DonationForm : Fragment() {

    private lateinit var backBtn: ImageView
    private lateinit var submitBtn: Button
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_donation_form, container, false)

        sharedPreferences = requireContext().getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        applyThemeToAllViews(view)
        setupClickListeners(view)

        return view
    }

    private fun applyThemeToAllViews(view: View) {
        val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
        val backgroundColor = if (isDarkModeOn) R.color.black else R.color.white
        val donationTextColor = if (isDarkModeOn) R.color.white else R.color.black

        traverseAndApplyTheme(view, backgroundColor)

        // Specific update for the donation_textView
        val donationTextView = view.findViewById<TextView>(R.id.donation_textView)
        donationTextView.setTextColor(resources.getColor(donationTextColor, null))
    }

    private fun traverseAndApplyTheme(view: View, bgColorResId: Int) {
        if (view is LinearLayout) {
            view.setBackgroundColor(resources.getColor(bgColorResId, null))
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                traverseAndApplyTheme(view.getChildAt(i), bgColorResId)
            }
        }
    }


    //Method for onClickListeners for Buttons
    private fun setupClickListeners(view: View) {

        // Initialize views and Firebase
        backBtn = view.findViewById(R.id.back_btn_imageView)
        submitBtn = view.findViewById(R.id.submit_button)

        // Navigate back on clicking the back button
        backBtn.setOnClickListener {
            findNavController().popBackStack() // Navigate back in the fragment stack
        }

    }
}
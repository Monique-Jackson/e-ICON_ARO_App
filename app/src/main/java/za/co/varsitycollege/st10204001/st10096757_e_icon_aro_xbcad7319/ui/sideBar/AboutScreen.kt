package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.navigation.fragment.findNavController
import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.widget.SwitchCompat
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R


class AboutScreen : Fragment() {

    private lateinit var backBtn: ImageButton
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view =  inflater.inflate(R.layout.fragment_about_screen, container, false)
        sharedPreferences = requireContext().getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        setupClickListeners(view)
        updateBackground(view)

        return view
    }

    // This will force the background colour to change manually
    private fun updateBackground(view: View) {
        val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
        if (isDarkModeOn) {
            view.setBackgroundColor(resources.getColor(R.color.black, null))
        } else {
            view.setBackgroundColor(resources.getColor(R.color.white, null))
        }
    }
    //Method for onClickListeners for Buttons
    private fun setupClickListeners(view: View) {

        // Initialize views and Firebase
        backBtn = view.findViewById(R.id.imageBtnBack)

        // Navigate back on clicking the back button
        backBtn.setOnClickListener {
            findNavController().popBackStack() // Navigate back in the fragment stack
        }

    }

}
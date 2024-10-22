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
import android.widget.LinearLayout
import android.widget.TextView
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
        applyThemeToAllViews(view)

        return view
    }

    // Code to force the text colour to change to white

    private fun applyThemeToAllViews(view: View) {
        val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)

        // Traverse view hierarchy and update each view accordingly
        if (isDarkModeOn) {
            traverseAndApplyTheme(view, R.color.black, R.color.white)
        } else {
            traverseAndApplyTheme(view, R.color.white, R.color.black)
        }
    }
// this will change the linearlayout background colour
    private fun traverseAndApplyTheme(view: View, bgColorResId: Int, textColorResId: Int) {
        if (view is LinearLayout) {
            view.setBackgroundColor(resources.getColor(bgColorResId, null))
        }
        if (view is TextView) {
            view.setTextColor(resources.getColor(textColorResId, null))
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                traverseAndApplyTheme(view.getChildAt(i), bgColorResId, textColorResId)
            }
        }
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
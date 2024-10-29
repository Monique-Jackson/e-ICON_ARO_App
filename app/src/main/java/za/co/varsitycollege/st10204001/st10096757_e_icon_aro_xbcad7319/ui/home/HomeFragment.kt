package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.home

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.cardview.widget.CardView
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Window
import android.widget.TextView
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.databinding.FragmentHomeBinding
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering.VolunteerScreen
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.clinics.ClinicScreen
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.charity.CharityScreen
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.donation.DonateScreen
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.donation.DonationForm


class HomeFragment : Fragment() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        drawerLayout = requireActivity().findViewById(R.id.drawer_layout)

        setupClickListeners(view)

        sharedPreferences = requireContext().getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        updateBackground(view)
        applyThemeToAllViews(view)

        return view
    }

    // This will force the background colour to change manually
    private fun updateBackground(view: View) {
        val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
        if (isDarkModeOn) {
            view.setBackgroundResource(R.drawable.dark_home_background)
        } else {
            view.setBackgroundResource(R.drawable.home_background)
        }
    }

    // method to change block and text colour
    private fun applyThemeToAllViews(view: View?) {
        view?.let {
            val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
            val textColorResId = if (isDarkModeOn) R.color.white else R.color.black
            val cardBgColorResId = if (isDarkModeOn) R.color.black else R.color.white

            traverseAndApplyTheme(it, textColorResId, cardBgColorResId)
        }
    }

    private fun traverseAndApplyTheme(view: View?, textColorResId: Int, cardBgColorResId: Int) {
        view?.let {
            if (it is TextView) {
                it.setTextColor(resources.getColor(textColorResId, null))
            }
            if (it is androidx.cardview.widget.CardView) {
                it.setCardBackgroundColor(resources.getColor(cardBgColorResId, null))
            }
            if (it is ViewGroup) {
                for (i in 0 until it.childCount) {
                    traverseAndApplyTheme(it.getChildAt(i), textColorResId, cardBgColorResId)
                }
            }
        }
    }

    private fun setupClickListeners(view : View) {
        // Initialize views
        /*val volunteer = view.findViewById<View>(R.id.volunteerBlock)
        val clinics = view.findViewById<View>(R.id.clinicsBlock)
        val events = view.findViewById<View>(R.id.eventsBlock)
        val donate = view.findViewById<View>(R.id.donateBlock)*/
        val btnSidebar = view.findViewById<ImageButton>(R.id.btnSidebar)
        //val btnMoreInfo = view.findViewById<ImageButton>(R.id.btnMoreInfo)

        /*volunteer.setOnClickListener {
            findNavController().navigate(R.id.action_navigation_home_to_volunteerScreen)
        }

        clinics.setOnClickListener {
            findNavController().navigate(R.id.action_navigation_home_to_clinicScreen)
        }

        events.setOnClickListener {
            findNavController().navigate(R.id.action_navigation_home_to_charityScreen)
        }

        donate.setOnClickListener {
            findNavController().navigate(R.id.action_navigation_home_to_donateScreen)
        }*/

        btnSidebar.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                drawerLayout.openDrawer(GravityCompat.START)
            }
        }

        /*btnMoreInfo.setOnClickListener {
            showDialogBox()
        }*/
    }

    /*private fun showDialogBox() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_box)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val btnClose: ImageButton = dialog.findViewById(R.id.imageButtonClose)
        /*val btnDonate: Button = dialog.findViewById(R.id.btnDonate)

        btnDonate.setOnClickListener {

        }*/

        btnClose.setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()
    }*/
}
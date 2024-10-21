package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ListView
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class VolunteerScreen : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_volunteer_screen, container, false)

        // Initialize buttons
        setupButtons(view)

        return view
    }

    //Navigation Button Set Up
    private fun setupButtons(view: View) {
        val volunteerAppButton = view.findViewById<Button>(R.id.volunteer_application_button)
        val listView = view.findViewById<ListView>(R.id.application_status_listView)


        volunteerAppButton.setOnClickListener {
            findNavController().navigate(R.id.action_volunteerScreen_to_consentForm)
        }
    }
}
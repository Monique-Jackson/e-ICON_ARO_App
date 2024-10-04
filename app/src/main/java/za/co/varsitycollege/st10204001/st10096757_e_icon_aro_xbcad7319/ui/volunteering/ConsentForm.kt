package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.navigation.fragment.findNavController
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class ConsentForm : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_consent_form, container, false)

        // Initialize buttons
        setupButtons(view)

        return view
    }

    private fun setupButtons(view: View) {
        val backButton = view.findViewById<Button>(R.id.back_button)
        val acceptButton = view.findViewById<Button>(R.id.accept_button)

        backButton.setOnClickListener {
            findNavController().navigate(R.id.action_consentForm_to_volunteerScreen)
        }

        acceptButton.setOnClickListener {
            findNavController().navigate(R.id.action_consentForm_to_volunteerApplication)
        }

        //   Toast.makeText(requireContext(), "Identifying music will be added in the POE.", Toast.LENGTH_SHORT).show()

    }


}
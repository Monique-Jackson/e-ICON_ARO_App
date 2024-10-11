package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class ConsentForm : Fragment() {

    private lateinit var backButton : Button
    private lateinit var acceptButton : Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_consent_form, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize buttons and set up click listeners
        setupButtons(view)
    }

    private fun setupButtons(view: View) {
        acceptButton = view.findViewById(R.id.accept_continue_button)
        backButton = view.findViewById(R.id.back_btn)

        backButton.setOnClickListener {
            findNavController().navigate(R.id.action_consentForm_to_volunteerScreen)
        }

        acceptButton.setOnClickListener {
            findNavController().navigate(R.id.action_consentForm_to_volunteerApplication)
        }

        //   Toast.makeText(requireContext(), "", Toast.LENGTH_SHORT).show()

    }


}
package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ListView
import androidx.navigation.fragment.findNavController
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class VolunteerReview : Fragment() {

    private lateinit var backButton: ImageView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_volunteer_review, container, false)

        setupButtons(view)

        return view
    }

    private fun setupButtons(view: View) {

        backButton = view.findViewById(R.id.back_btn_imageView)

        backButton.setOnClickListener {
            findNavController().navigate(R.id.action_donateScreen_to_donationForm)
        }
    }
}
package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.charity

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.google.firebase.firestore.FirebaseFirestore
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.databinding.FragmentCharityScreenBinding

class CharityScreen : Fragment() {

    private val database = FirebaseFirestore.getInstance()

    private lateinit var subscribeBtn: Button
    private lateinit var editBtn: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view =  inflater.inflate(R.layout.fragment_charity_screen, container, false)

        setupClickListeners(view)

        // Load past events
        loadPastEvents()
        return view
    }


    //Method for onClickListeners for Buttons
    private fun setupClickListeners(view: View) {

        subscribeBtn = view.findViewById(R.id.newsletter_application_button)
        editBtn = view.findViewById(R.id.edit_button)

        // Show/Hide newsletter form
        subscribeBtn.setOnClickListener {
            subscribeToNewsletter()
        }

        editBtn.setOnClickListener {
            toggleVisibility()
        }
    }

    private fun subscribeToNewsletter() {

    }

    private fun toggleVisibility() {

/*        val formVisibility = binding.newsletterForm.visibility

        if (formVisibility == View.GONE) {
            binding.newsletterForm.visibility = View.VISIBLE
        } else {
            binding.newsletterForm.visibility = View.GONE
        }*/
    }

    private fun loadPastEvents() {
     /*   val pastEvents = listOf(
            Event(title = "World Animal Day Breakfast", description = "A fundraising breakfast event to support animal rescue efforts.", imageUrl = "world_animal_day_poster", isPastEvent = true)
        )

        val adapter = PastEventsAdapter(requireContext(), pastEvents)
        binding.pastEventsListView.adapter = adapter*/
    }
}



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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.databinding.FragmentCharityScreenBinding
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper

class CharityScreen : Fragment() {

    private val database = FirebaseFirestore.getInstance()
    private lateinit var firebaseHelper: FirebaseHelper

    private lateinit var subscribeBtn: Button
    private lateinit var editBtn: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view =  inflater.inflate(R.layout.fragment_charity_screen, container, false)

        firebaseHelper = FirebaseHelper(requireContext())
        setupClickListeners(view)

        // Load past events
        loadPastEvents()
        return view
    }


    //Method for onClickListeners for Buttons
    private fun setupClickListeners(view: View) {

        subscribeBtn = view.findViewById(R.id.newsletter_application_button)
        editBtn = view.findViewById(R.id.edit_button)


        subscribeBtn.setOnClickListener {
            val user = FirebaseAuth.getInstance().currentUser
            if (user != null) {
                val userId = user.uid // User ID
                val email = user.email ?: "default@example.com" // User email

                // Call the toggleSubscription method
                firebaseHelper.toggleSubscription(userId, email, requireContext()) { success, message ->
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
            }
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



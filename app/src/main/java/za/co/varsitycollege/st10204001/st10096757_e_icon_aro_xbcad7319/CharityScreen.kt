package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.Event
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.databinding.FragmentCharityScreenBinding
import java.util.*

class CharityScreen : Fragment() {
    private lateinit var binding: FragmentCharityScreenBinding
    private val database = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentCharityScreenBinding.inflate(inflater, container, false)

        // Show/Hide newsletter form
        binding.newsletterApplicationButton.setOnClickListener {
            toggleNewsletterFormVisibility()
        }

        // Handle newsletter form submission
        binding.newsletterSubmitButton.setOnClickListener {
            submitNewsletterForm()
        }

        // Load past events
        loadPastEvents()
        return binding.root
    }

    private fun toggleNewsletterFormVisibility() {
        val formVisibility = binding.newsletterForm.visibility
        if (formVisibility == View.GONE) {
            binding.newsletterForm.visibility = View.VISIBLE
        } else {
            binding.newsletterForm.visibility = View.GONE
        }
    }

    private fun submitNewsletterForm() {
        val name = binding.newsletterName.text.toString().trim()
        val email = binding.newsletterEmail.text.toString().trim()

        if (name.isNotEmpty() && email.isNotEmpty()) {
            val user = hashMapOf("name" to name, "email" to email)
            database.collection("newsletterSubscribers")
                .add(user)
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "Subscribed successfully!", Toast.LENGTH_SHORT).show()
                    binding.newsletterForm.visibility = View.GONE
                }
                .addOnFailureListener {
                    Toast.makeText(requireContext(), "Subscription failed. Try again.", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(requireContext(), "Please fill in all fields.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadPastEvents() {
        val pastEvents = listOf(
            Event(title = "World Animal Day Breakfast", description = "A fundraising breakfast event to support animal rescue efforts.", imageUrl = "world_animal_day_poster", isPastEvent = true)
        )

        val adapter = PastEventsAdapter(requireContext(), pastEvents)
        binding.pastEventsListView.adapter = adapter
    }
}



package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.databinding.FragmentNotificationsBinding

class NotificationsFragment : Fragment() {

    private lateinit var backBtn: ImageButton

    private var _binding: FragmentNotificationsBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)
        val view: View = binding.root

        setupClickListeners(view)

        return view
    }


    //Method for onClickListeners for Buttons
    private fun setupClickListeners(view: View) {

        // Initialize views and Firebase
        backBtn = view.findViewById(R.id.imgBtnBack)

        // Navigate back on clicking the back button
        backBtn.setOnClickListener {
            findNavController().popBackStack() // Navigate back in the fragment stack
        }

    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
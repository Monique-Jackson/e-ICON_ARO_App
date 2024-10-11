package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.databinding.FragmentHomeBinding
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering.VolunteerScreen

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null

    private lateinit var drawerLayout: DrawerLayout

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val homeViewModel =
            ViewModelProvider(this).get(HomeViewModel::class.java)

        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root

        /*val textView: TextView = binding.textHome
        homeViewModel.text.observe(viewLifecycleOwner) {
            textView.text = it
        }*/

        // Find the DrawerLayout in your activity (or fragment)
        drawerLayout = requireActivity().findViewById(R.id.drawer_layout)

        // Set up click listeners
        setupClickListeners()

        return root
    }

    //Method for onClickListeners for Buttons
    private fun setupClickListeners() {
        // Access the Button using view binding
        val sideBarBtn: ImageButton = binding.btnSidebar

        // Set the click listener
        sideBarBtn.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                drawerLayout.openDrawer(GravityCompat.START)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
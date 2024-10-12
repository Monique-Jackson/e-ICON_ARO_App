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
import androidx.fragment.app.FragmentTransaction
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.databinding.FragmentHomeBinding
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering.VolunteerScreen
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.clinics.ClinicScreen
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.charity.CharityScreen
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.donation.DonateScreen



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
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        drawerLayout = requireActivity().findViewById(R.id.drawer_layout)
        setupClickListeners()
        return binding.root
    }

    private fun setupClickListeners() {
        binding.root.findViewById<View>(R.id.volunteerBlock).setOnClickListener {
            replaceFragment(VolunteerScreen())
        }
        binding.root.findViewById<View>(R.id.clinicsBlock).setOnClickListener {
            replaceFragment(ClinicScreen())
        }
        binding.root.findViewById<View>(R.id.eventsBlock).setOnClickListener {
            replaceFragment(CharityScreen())
        }
        binding.root.findViewById<View>(R.id.donateBlock).setOnClickListener {
            replaceFragment(DonateScreen())
        }

        val btnSidebar = binding.root.findViewById<ImageButton>(R.id.btnSidebar)
        btnSidebar.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                drawerLayout.openDrawer(GravityCompat.START)
            }
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        val transaction = requireActivity().supportFragmentManager.beginTransaction()
        transaction.replace(R.id.nav_host_fragment, fragment) // Updated to use nav_host_fragment
        transaction.addToBackStack(null)
        transaction.commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentTransaction
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.databinding.FragmentHomeBinding
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.clinics.ClinicScreen
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering.VolunteerScreen

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        /*val homeViewModel =
            ViewModelProvider(this).get(HomeViewModel::class.java)*/

        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root

        /*val textView: TextView = binding.textHome
        homeViewModel.text.observe(viewLifecycleOwner) {
            textView.text = it
        }*/
        // Set onClickListener for clinicsBlock
        /*binding.clinicsBlock.setOnClickListener {
            navigateToClinicScreen()
        }*/

        return root
    }

    /*private fun navigateToClinicScreen() {
        val clinicScreenFragment = ClinicScreen()
        val transaction: FragmentTransaction = parentFragmentManager.beginTransaction()
        transaction.replace(R.id.clinicScreenFragment, clinicScreenFragment)
        transaction.addToBackStack(null)
        transaction.commit()
    }*/

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
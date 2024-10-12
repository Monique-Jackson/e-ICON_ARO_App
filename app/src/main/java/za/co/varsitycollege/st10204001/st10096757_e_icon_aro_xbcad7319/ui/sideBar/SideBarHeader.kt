package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.fragment.findNavController
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class SideBarHeader : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_side_bar_header, container, false)

        // Set up click listeners
        setupClickListeners(view)

        return view
    }

    //Method for onClickListeners for Buttons
    private fun setupClickListeners(view: View) {
        // Access the Button using view binding
        val imagBtnBack = view.findViewById<ImageButton>(R.id.imagBtnBack)
        Log.d("SideBarHeader", "View created! imagBtnBack: $imagBtnBack")

        // Set the click listener
        imagBtnBack.setOnClickListener {

            // Log click event for debugging
            Log.d("SideBarHeader", "Back button clicked!")

            // Get the DrawerLayout directly from the activity context
            val drawerLayout = activity?.findViewById<DrawerLayout>(R.id.drawer_layout)
            drawerLayout?.let {
                if (it.isDrawerOpen(GravityCompat.START)) {
                    it.closeDrawer(GravityCompat.START) // Close the drawer if it’s open
                }
            }

            // Navigate back to the previous screen
            findNavController().popBackStack()
        }
    }
}
package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper

class SideBarHeader : Fragment() {

   // private lateinit var firebaseHelper: FirebaseHelper
    //private lateinit var auth: FirebaseAuth
    //private lateinit var userNameTextView: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_side_bar_header, container, false)

        // Set up click listeners
        // setupClickListeners(view)

        // Load user name
        // loadUserInfo()

        return view
    }
}
    //Method for onClickListeners for Buttons
  /*  private fun setupClickListeners(view: View) {
        // Initialize FirebaseAuth
        auth = FirebaseAuth.getInstance()
        firebaseHelper = FirebaseHelper(requireContext())

        userNameTextView = view.findViewById(R.id.lblUserName)

    }*/

   /* private fun loadUserInfo() {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            // Load user full name
            firebaseHelper.getUserFullName(uid, { fullName ->
                userNameTextView.text = fullName
            }, { errorMessage ->
                userNameTextView.text = "Error loading name: $errorMessage"
                Log.e("SideBarHeader", "Error loading name: $errorMessage")
            })
        } else {
            userNameTextView.text = "User not authenticated"
            Log.e("SideBarHeader", "User not authenticated")
        }
    }*/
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
import androidx.core.content.ContentProviderCompat
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper

class SideBarHeader : Fragment() {

    private lateinit var firebaseHelper: FirebaseHelper
    private lateinit var auth: FirebaseAuth
    private lateinit var userNameTextView: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_side_bar_header, container, false)

        // Initialize FirebaseAuth and FirebaseHelper
        auth = FirebaseAuth.getInstance()
        firebaseHelper = FirebaseHelper(requireContext())

        // Initialize userNameTextView
        userNameTextView = view.findViewById(R.id.lblUserName)

        // Load user info
        loadUserInfo()

        return view
    }

    private fun loadUserInfo() {
        val user = auth.currentUser
        if (user != null) {
            Log.d("SideBarHeader", "User is authenticated: ${user.email}")

            // Load user email
            val email = user.email
            if (email != null) {
                Log.d("SideBarHeader", "Loading role for email: $email")
                // Load user role
                firebaseHelper.checkUserRole(email) { role ->
                    Log.d("SideBarHeader", "Role found: $role")
                    when (role) {
                        "client" -> {
                            Log.d("SideBarHeader", "Loading client info for UID: ${user.uid}")
                            loadClientInfo(user.uid)
                        }
                        "employee" -> {
                            Log.d("SideBarHeader", "Loading employee info for UID: ${user.uid}")
                            loadEmployeeInfo(user.uid)
                        }
                        else -> {
                            Log.e("SideBarHeader", "Unknown role: $role")
                            handleError("Unknown role: $role")
                        }
                    }
                }
            } else {
                Log.e("SideBarHeader", "User email is null")
                handleError("User email is null")
            }
        } else {
            userNameTextView.text = "User not authenticated"
            Log.e("SideBarHeader", "User not authenticated")
        }
    }

    private fun loadClientInfo(clientId: String) {
        Log.d("SideBarHeader", "Fetching client full name for client ID: $clientId")
        firebaseHelper.getUserFullName(clientId, { fullName ->
            Log.d("SideBarHeader", "Client full name retrieved: $fullName")
            userNameTextView.text = fullName
        }, { errorMessage ->
            Log.e("SideBarHeader", "Error loading client name: $errorMessage")
            handleError("Error loading client name: $errorMessage")
        })
    }

    private fun loadEmployeeInfo(employeeId: String) {
        Log.d("SideBarHeader", "Fetching employee full name for employee ID: $employeeId")
        firebaseHelper.getEmployeeFullName(employeeId, { fullName ->
            Log.d("SideBarHeader", "Employee full name retrieved: $fullName")
            userNameTextView.text = fullName
        }, { errorMessage ->
            Log.e("SideBarHeader", "Error loading employee name: $errorMessage")
            handleError("Error loading employee name: $errorMessage")
        })
    }

    private fun handleError(message: String) {
        userNameTextView.text = message
        Log.e("SideBarHeader", message)
    }
}
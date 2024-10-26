package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.about

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.navigation.fragment.findNavController
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.authentication.SignUp
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.charity.Event
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.charity.PastEventsAdapter
import java.time.LocalDate


class AboutScreen : Fragment() {

    private val database: FirebaseFirestore = Firebase.firestore
    private lateinit var firebaseHelper: FirebaseHelper

    private lateinit var editBtn: Button
    private lateinit var addEmployeeBtn: ImageButton

    private lateinit var backBtn: ImageButton
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view =  inflater.inflate(R.layout.fragment_about_screen, container, false)
        firebaseHelper = FirebaseHelper(requireContext())
        sharedPreferences = requireContext().getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        setupClickListeners(view)
        updateBackground(view)
        applyThemeToAllViews(view)

        // Check user role to set button visibility
        checkUserRole()

        // Initialize ListView
        val teamListView = view?.findViewById<ListView>(R.id.team_members_listView)

        // Sample data for clinics
        val members = listOf(
            Team(R.drawable.member_1, "TEAGAN SCHWERIN", "Executive Director"),
            Team(R.drawable.member_2, "DR NATASHA CLARK", "Head Veterinarian")
        )

        // Set up the adapter
        val adapter = TeamMembersAdapter(requireContext(), members)
        if (teamListView != null) {
            teamListView.adapter = adapter
        }



        return view
    }

    // Code to force the text colour to change to white

    private fun applyThemeToAllViews(view: View) {
        val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)

        // Traverse view hierarchy and update each view accordingly
        if (isDarkModeOn) {
            traverseAndApplyTheme(view, R.color.black, R.color.white)
        } else {
            traverseAndApplyTheme(view, R.color.white, R.color.black)
        }
    }
// this will change the linearlayout background colour
    private fun traverseAndApplyTheme(view: View, bgColorResId: Int, textColorResId: Int) {
        if (view is LinearLayout) {
            view.setBackgroundColor(resources.getColor(bgColorResId, null))
        }
        if (view is TextView) {
            view.setTextColor(resources.getColor(textColorResId, null))
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                traverseAndApplyTheme(view.getChildAt(i), bgColorResId, textColorResId)
            }
        }
    }


    // This will force the background colour to change manually
    private fun updateBackground(view: View) {
        val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
        if (isDarkModeOn) {
            view.setBackgroundColor(resources.getColor(R.color.black, null))
        } else {
            view.setBackgroundColor(resources.getColor(R.color.white, null))
        }
    }
    //Method for onClickListeners for Buttons
    private fun setupClickListeners(view: View) {

        // Initialize views and Firebase
        backBtn = view.findViewById(R.id.imageBtnBack)
        editBtn = view.findViewById(R.id.edit_button)
        addEmployeeBtn = view.findViewById(R.id.upload_member_button)

        // Navigate back on clicking the back button
        backBtn.setOnClickListener {
            findNavController().popBackStack() // Navigate back in the fragment stack
        }
        editBtn.setOnClickListener {
            toggleVisibility()
        }
        addEmployeeBtn.setOnClickListener {
            findNavController().navigate(R.id.action_aboutScreen_to_employee)
        }

    }

    private fun toggleVisibility() {
        // Imrah's
    }

    private fun checkUserRole() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val email = user.email ?: return
            firebaseHelper.checkUserRole(email) { role ->
                when (role) {
                    "employee" -> {
                        editBtn.visibility = View.GONE // Hide the edit button for employees
                    }
                    "client" -> {
                        editBtn.visibility = View.GONE // Hide the edit button for clients
                    }
                    else -> {
                        editBtn.visibility = View.GONE // Hide for unrecognized role
                    }
                }
            }
        } else {
            // User not logged in
            editBtn.visibility = View.GONE
        }
    }

}
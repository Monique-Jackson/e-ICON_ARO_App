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
import android.util.Log
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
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

    private lateinit var teamRecyclerView: RecyclerView
    private lateinit var teamMembersAdapter: TeamMembersAdapter

    private val database: FirebaseFirestore = Firebase.firestore
    private lateinit var firebaseHelper: FirebaseHelper
    private val teamMembers = mutableListOf<Team>()
    private lateinit var teamMembersDatabase: DatabaseReference

    private lateinit var deleteEmployeeBtn: ImageButton
    private lateinit var addEmployeeBtn: ImageButton

    private lateinit var backBtn: ImageButton
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view =  inflater.inflate(R.layout.fragment_about_screen, container, false)

        teamMembersDatabase = FirebaseDatabase.getInstance().reference.child("teamMembers")

        firebaseHelper = FirebaseHelper(requireContext())

        addEmployeeBtn = view.findViewById(R.id.upload_member_button)
        addEmployeeBtn.visibility = View.GONE

        // Check user role
        checkUserRole()


        sharedPreferences = requireContext().getSharedPreferences("themePrefs", Context.MODE_PRIVATE)

        teamRecyclerView = view.findViewById(R.id.team_members_recyclerView)
        teamRecyclerView.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        teamMembersAdapter = TeamMembersAdapter(
            requireContext(),
            mutableListOf(),
            firebaseHelper // Pass the firebaseHelper instance
        )

        teamRecyclerView.apply {
            //layoutManager = LinearLayoutManager(context)
            adapter = teamMembersAdapter
            // Add item decoration for spacing if needed
            //addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
        }

        setupClickListeners(view)
        updateBackground(view)
        applyThemeToAllViews(view)

        // Check user role to set button visibility
        //checkUserRole()

        // Initialize ListView

        fetchTeamMembers()

        return view
    }

    private fun checkUserRole() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val email = user.email ?: return
            firebaseHelper.checkUserRole(email) { role ->
                when (role) {
                    "employee" -> {
                        addEmployeeBtn.visibility = View.VISIBLE
                    }
                    else -> {
                        addEmployeeBtn.visibility = View.GONE
                    }
                }
            }
        } else {
            addEmployeeBtn.visibility = View.GONE
        }
    }

    private fun fetchTeamMembers() {
        teamMembersDatabase.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val teamList = mutableListOf<Team>()

                for (memberSnapshot in snapshot.children) {

                    val name = memberSnapshot.child("name").getValue(String::class.java) ?: ""
                    val position = memberSnapshot.child("position").getValue(String::class.java) ?: ""
                    val imageUrl = memberSnapshot.child("imageUrl").getValue(String::class.java)

                    val team = Team(imageUrl, name, position)
                    teamList.add(team)
                }

                teamMembersAdapter.updateMembers(teamList)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    context,
                    "Error loading team members: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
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
        addEmployeeBtn = view.findViewById(R.id.upload_member_button)

        // Navigate back on clicking the back button
        backBtn.setOnClickListener {
            findNavController().popBackStack() // Navigate back in the fragment stack
        }
        addEmployeeBtn.setOnClickListener {
            findNavController().navigate(R.id.action_aboutScreen_to_employee)
        }
    }

    private fun toggleVisibility() {
        // Imrah's
    }

    // ------------------------------------------ USER ROLES STUFFS-----------------------------------------------
    /*private fun checkUserRole() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val email = user.email ?: return
            Log.d("UserRoleCheck", "Checking role for email: $email")

            firebaseHelper.checkUserRole(email) { role ->
                Log.d("UserRoleCheck", "User role retrieved: $role")
                when (role) {
                    "employee" -> {
                        Log.d("UserRoleCheck", "User is an employee.")
                        addEmployeeBtn.visibility = View.VISIBLE // Show the add button for employees
                        deleteEmployeeBtn.visibility = View.VISIBLE // Show the delete button for employees
                    }

                    "client" -> {
                        Log.d("UserRoleCheck", "User is a client.")
                        addEmployeeBtn.visibility = View.GONE // Hide the add button for clients
                        deleteEmployeeBtn.visibility = View.GONE // Hide the delete button for clients
                    }

                    else -> {
                        Log.d("UserRoleCheck", "User role is unrecognized.")
                        addEmployeeBtn.visibility = View.GONE // Hide for unrecognized role
                        deleteEmployeeBtn.visibility = View.GONE // Hide for unrecognized role
                    }
                }
            }
        } else {
            // User not logged in
            Log.d("UserRoleCheck", "No user is logged in.")
            addEmployeeBtn.visibility = View.GONE
            deleteEmployeeBtn.visibility = View.GONE
        }
    }*/

}
package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar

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
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R


class SettingsScreen : Fragment() {

    private lateinit var backBtn: ImageButton
    private lateinit var switchDarkMode: SwitchCompat

    private lateinit var txtFullName: EditText
    private lateinit var btnSaveChanges: Button

    private lateinit var contactLayout: LinearLayout

    private lateinit var sharedPreferences: SharedPreferences

    private lateinit var database: DatabaseReference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_settings_screen, container, false)

        database = FirebaseDatabase.getInstance().reference

        sharedPreferences = requireContext().getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        setupClickListeners(view)
        setupDarkModeSwitch(view)
        updateBackground(view)

        txtFullName = view.findViewById(R.id.txtFullName)

        // Load the current user's full name
        loadUserFullName()

        return view
    }

    private fun loadUserFullName() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            database.child("Users").child("clients").child(uid).child("fullName").get()
                .addOnSuccessListener { dataSnapshot ->
                    val fullName = dataSnapshot.getValue(String::class.java)
                    txtFullName.setText(fullName)
                }.addOnFailureListener {
                    // Handle failure
                    Toast.makeText(context, "Failed to load full name", Toast.LENGTH_SHORT).show()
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
        btnSaveChanges = view.findViewById(R.id.btnSaveChanges)
        contactLayout = view.findViewById(R.id.contact_layout)

        // Navigate back on clicking the back button
        backBtn.setOnClickListener {
            findNavController().popBackStack() // Navigate back in the fragment stack
        }

        btnSaveChanges.setOnClickListener {
            val newFullName = txtFullName.text.toString()
            if (newFullName.isNotEmpty()) {
                updateUserFullName(newFullName)
            } else {
                // Notify user that the name cannot be empty
                Toast.makeText(context, "Full name cannot be empty", Toast.LENGTH_SHORT).show()
            }
        }

        contactLayout.setOnClickListener{
            findNavController().navigate(R.id.action_settingsScreen_to_contactScreen)
        }

    }

    private fun updateUserFullName(newFullName: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            database.child("Users").child("clients").child(uid).child("fullName").setValue(newFullName)
                .addOnSuccessListener {
                    // Notify user of success
                    Toast.makeText(context, "Full name updated successfully", Toast.LENGTH_SHORT).show()
                }.addOnFailureListener { exception ->
                    // Handle failure
                    Toast.makeText(context, "Failed to update full name: ${exception.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    // Method to setup Dark Mode Switch
    private fun setupDarkModeSwitch(view: View) {
        switchDarkMode = view.findViewById(R.id.switchDarkMode)
        val editor = sharedPreferences.edit()
        val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)

        // Apply the saved theme at the startup
        if (isDarkModeOn) {
            switchDarkMode.isChecked = true
        } else {
            switchDarkMode.isChecked = false
        }

        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                editor.putBoolean("isDarkModeOn", true)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                editor.putBoolean("isDarkModeOn", false)
            }
            editor.apply()
            // Recreate the activity to apply the new theme
            activity?.recreate()
        }
    }
}
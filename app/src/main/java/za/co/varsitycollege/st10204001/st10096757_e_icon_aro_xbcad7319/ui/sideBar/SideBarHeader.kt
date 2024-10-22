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

    private lateinit var firebaseHelper: FirebaseHelper
    private lateinit var auth: FirebaseAuth
    private lateinit var userNameTextView: TextView
    private lateinit var imageProfile: ImageView
    private val PICK_IMAGE_REQUEST = 1
    private lateinit var imageUri: Uri

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_side_bar_header, container, false)

        // Set up click listeners
        setupClickListeners(view)

        // Load user name and profile image
        loadUserInfo()

        return view
    }

    //Method for onClickListeners for Buttons
    private fun setupClickListeners(view: View) {
        // Initialize FirebaseAuth
        auth = FirebaseAuth.getInstance()
        firebaseHelper = FirebaseHelper(requireContext())

        userNameTextView = view.findViewById(R.id.lblUserName)
        imageProfile = view.findViewById(R.id.imageProfile)

        imageProfile.setOnClickListener {
            openFileChooser()
        }

    }

    private fun loadUserInfo() {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            // Load user full name
            firebaseHelper.getUserFullName(uid, { fullName ->
                userNameTextView.text = fullName
            }, { errorMessage ->
                userNameTextView.text = "Error loading name: $errorMessage"
                Log.e("SideBarHeader", "Error loading name: $errorMessage")
            })

            // Load profile image
            firebaseHelper.getProfileImageUrl(uid, { imageUrl ->
                if (imageUrl != null) {
                    // Use Glide or Picasso to load the image
                    Glide.with(this).load(imageUrl).into(imageProfile)
                } else {
                    imageProfile.setImageResource(R.drawable.ic_profile)
                }
            }, { errorMessage ->
                imageProfile.setImageResource(R.drawable.ic_profile) // Show a default image
                Toast.makeText(requireContext(), "Error loading profile image: $errorMessage", Toast.LENGTH_SHORT).show()
                Log.e("SideBarHeader", "Error loading profile image: $errorMessage")
            })
        } else {
            userNameTextView.text = "User not authenticated"
            Log.e("SideBarHeader", "User not authenticated")
        }
    }

    private fun openFileChooser() {
        val intent = Intent()
        intent.type = "image/*"
        intent.action = Intent.ACTION_GET_CONTENT
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.data != null) {
            imageUri = data.data!!
            imageProfile.setImageURI(imageUri)

            // Upload image and save URL
            val uid = auth.currentUser?.uid
            if (uid != null) {
                firebaseHelper.uploadProfileImageToFirebaseStorage(uid, imageUri, { imageUrl ->
                    firebaseHelper.saveProfileImageUrl(uid, imageUrl, {
                        Toast.makeText(requireContext(), "Profile image uploaded successfully!", Toast.LENGTH_SHORT).show()
                    }, { errorMessage ->
                        Toast.makeText(requireContext(), "Failed to save image URL: $errorMessage", Toast.LENGTH_SHORT).show()
                        Log.e("SideBarHeader", "Failed to save image URL: $errorMessage")
                    })
                }, { errorMessage ->
                    Toast.makeText(requireContext(), "Failed to upload image: $errorMessage", Toast.LENGTH_SHORT).show()
                    Log.e("SideBarHeader", "Failed to upload image: $errorMessage")
                })
            } else {
                Toast.makeText(requireContext(), "User not authenticated. Cannot upload image.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
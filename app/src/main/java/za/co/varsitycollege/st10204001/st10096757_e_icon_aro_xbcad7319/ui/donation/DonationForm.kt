package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.donation

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper

class DonationForm : Fragment() {


    private lateinit var backBtn: ImageView
    private lateinit var submitBtn: Button
    private lateinit var firebaseHelper: FirebaseHelper
    private lateinit var streetAddressEditText: TextInputEditText
    private lateinit var suburbEditText: TextInputEditText
    //------------------------------------------------------------------------ADD Photo
    private lateinit var photoImageView: ImageView
    private lateinit var selectPhotoButton: Button
    private var photoUri: Uri? = null

    private lateinit var cameraPermissionLauncher: ActivityResultLauncher<String>
    private lateinit var galleryPermissionLauncher: ActivityResultLauncher<String>
    private lateinit var cameraLauncher: ActivityResultLauncher<Uri>
    private lateinit var galleryLauncher: ActivityResultLauncher<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        registerLaunchers()
    }

    private fun registerLaunchers() {
        cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                launchCamera()
            } else {
                showPermissionDeniedMessage("Camera")
            }
        }

        galleryPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                launchGallery()
            } else {
                showPermissionDeniedMessage("Gallery")
            }
        }

        cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                photoUri?.let { uri ->
                    photoImageView.visibility = View.VISIBLE
                    photoImageView.setImageURI(uri)
                }
            }
        }

        galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                photoUri = it
                photoImageView.visibility = View.VISIBLE
                photoImageView.setImageURI(it)
            }
        }
    }

    private fun showPermissionDeniedMessage(permissionType: String) {
        Toast.makeText(
            requireContext(),
            "$permissionType permission denied. Cannot proceed.",
            Toast.LENGTH_SHORT
        ).show()
    }
//========================================================================END: ADD Photo



    override fun onAttach(context: Context) {
        super.onAttach(context)
        // Initialize FirebaseHelper with context
        firebaseHelper = FirebaseHelper(context)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_donation_form, container, false)

//--------------------------------------Photo added
        photoImageView = view.findViewById(R.id.photoImageView)
        selectPhotoButton = view.findViewById(R.id.selectPhotoButton)

        setupPhotoSelection()
//=======================================Photo

        setupDonationItemsSpinner(view)
        setupPickUpSpinner(view)
        setupWhereDonateSpinner(view)
        setupClickListeners(view)

        streetAddressEditText = view.findViewById(R.id.street_address_editText)
        suburbEditText = view.findViewById(R.id.suburb_editText)

        return view
    }
    //------------------------------------------------Photo added------------------------
    private fun setupPhotoSelection() {
        selectPhotoButton.setOnClickListener {
            showImagePickerDialog()
        }
    }

    private fun showImagePickerDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Select Image Source")
            .setItems(arrayOf("Take Photo", "Choose from Gallery")) { _, which ->
                when (which) {
                    0 -> checkCameraPermission()
                    1 -> checkGalleryPermission()
                }
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun checkGalleryPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED -> {
                launchGallery()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.READ_EXTERNAL_STORAGE) -> {
                showPermissionRationaleDialog("Gallery", Manifest.permission.READ_EXTERNAL_STORAGE)
            }
            else -> {
                galleryPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
    }

    private fun launchGallery() {
        galleryLauncher.launch("image/*")
    }

    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                launchCamera()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) -> {
                showPermissionRationaleDialog("Camera", Manifest.permission.CAMERA)
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun showPermissionRationaleDialog(permissionType: String, permission: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Permission Required")
            .setMessage("$permissionType permission is required to select images. Please grant the permission.")
            .setPositiveButton("OK") { _, _ ->
                when (permission) {
                    Manifest.permission.CAMERA -> cameraPermissionLauncher.launch(permission)
                    Manifest.permission.READ_EXTERNAL_STORAGE -> galleryPermissionLauncher.launch(permission)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun launchCamera() {
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.TITLE, "New Picture")
            put(MediaStore.Images.Media.DESCRIPTION, "From Camera")
        }

        photoUri = requireActivity().contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            contentValues
        )

        photoUri?.let { uri ->
            cameraLauncher.launch(uri)
        }
    }
//================================================    Photo added ===============================

    private fun setupWhereDonateSpinner(view: View) {
        val whereDonateOptions = arrayOf("Drop Off", "Pick Up")
        val whereDonateSpinner: Spinner = view.findViewById(R.id.where_donate_spinner)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, whereDonateOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        whereDonateSpinner.adapter = adapter

        // Set item selected listener
        whereDonateSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                // Call updateAddressFieldVisibility with the selected option
                updateAddressFieldVisibility(whereDonateOptions[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Optional: Handle case when nothing is selected if needed
            }
        }
    }


    private fun updateAddressFieldVisibility(selection: String) {
        if (selection == "Pick Up") {
            streetAddressEditText.visibility = View.VISIBLE
            suburbEditText.visibility = View.VISIBLE
        } else {
            streetAddressEditText.visibility = View.GONE
            suburbEditText.visibility = View.GONE
        }
    }

    private fun setupPickUpSpinner(view: View) {
        val pickUpSpinner: Spinner = view.findViewById(R.id.pick_up_spinner)
        val pickUpOptions = arrayOf("Yes", "No")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, pickUpOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        pickUpSpinner.adapter = adapter
    }

    // Method to set up the donation items spinner
    private fun setupDonationItemsSpinner(view: View) {
        val items = listOf("Newspaper", "Blankets", "Dog Food", "Cat Food", "Garden Tools", "Cat Litters","Household Goods")
        val spinner: Spinner = view.findViewById(R.id.what_donate_spinner)

        // Create an ArrayAdapter using the string array and a default spinner layout
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, items)

        // Specify the layout to use when the list of choices appears
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        // Apply the adapter to the spinner
        spinner.adapter = adapter
    }

    // Method for onClickListeners for Buttons
    private fun setupClickListeners(view: View) {
        // Initialize views
        backBtn = view.findViewById(R.id.back_btn_imageView)
        submitBtn = view.findViewById(R.id.submit_button)

        // Navigate back on clicking the back button
        backBtn.setOnClickListener {
            findNavController().popBackStack() // Navigate back in the fragment stack
        }

        // Handle the submit button click
        submitBtn.setOnClickListener {
            submitDonation()
        }
    }

    private fun submitDonation() {
        // Collect user input
        val firstName = view?.findViewById<TextInputEditText>(R.id.firstnameeditText)?.text.toString().trim()
        val lastName = view?.findViewById<TextInputEditText>(R.id.last_name_editText)?.text.toString().trim()
        val email = view?.findViewById<TextInputEditText>(R.id.email_editText)?.text.toString().trim()
        val phoneNumber = view?.findViewById<TextInputEditText>(R.id.phone_number_editText)?.text.toString().trim()
        val streetAddress = streetAddressEditText.text.toString().trim()
        val suburb = suburbEditText.text.toString().trim()

        // Validate input
        if (!isValidName(firstName)) {
            Toast.makeText(requireContext(), "Please enter a valid first name (only one First Name word).", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isValidName(lastName)) {
            Toast.makeText(requireContext(), "Please enter a valid last name (only one Last Name word).", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isValidEmail(email)) {
            Toast.makeText(requireContext(), "Please enter a valid email address.", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isValidPhoneNumber(phoneNumber)) {
            Toast.makeText(requireContext(), "Please enter a valid phone number (10 digits).", Toast.LENGTH_SHORT).show()
            return
        }

        // Get the selected item from the spinner
        val spinner: Spinner = view?.findViewById(R.id.what_donate_spinner) ?: return
        val selectedItem = spinner.selectedItem.toString()

        val pickUpSpinner: Spinner = view?.findViewById(R.id.pick_up_spinner) ?: return
        val selectedPickUpAssistance = pickUpSpinner.selectedItem.toString()

        val whereDonateSpinner: Spinner = view?.findViewById(R.id.where_donate_spinner) ?: return
        val selectedWhereDonate = whereDonateSpinner.selectedItem.toString()

        // Check if photoUri is not null
        if (photoUri != null) {
            firebaseHelper.uploadImageToFirebase(photoUri!!, { downloadUrl ->
                // Create a DonationDataModel object including the selected donation item and the photo URL
                val donation = DonationDataModel(
                    firstName,
                    lastName,
                    email,
                    phoneNumber,
                    streetAddress,
                    suburb,
                    selectedItem,
                    selectedPickUpAssistance,
                    selectedWhereDonate,
                    System.currentTimeMillis(),
                    "pending",
                    downloadUrl
                )

                // Save donation to Firebase
                val userId = FirebaseAuth.getInstance().currentUser?.uid

                if (userId != null) {
                    firebaseHelper.saveDonation(userId, donation, requireContext()) { success ->
                        if (success) {
                            Toast.makeText(requireContext(), "Donation submitted successfully!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(requireContext(), "Failed to submit donation. Please try again.", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    Toast.makeText(requireContext(), "User not authenticated. Please log in.", Toast.LENGTH_SHORT).show()
                }
            }, {
                Toast.makeText(requireContext(), "Failed to upload image. Please try again.", Toast.LENGTH_SHORT).show()
            })
        } else {
            Toast.makeText(requireContext(), "Please select a photo to upload.", Toast.LENGTH_SHORT).show()
        }
    }

    // Helper methods for validation
    private fun isValidName(name: String): Boolean {
        return name.isNotEmpty() && !name.contains(" ") // Check if there's only one word
    }

    private fun isValidEmail(email: String): Boolean {
        val emailPattern = android.util.Patterns.EMAIL_ADDRESS
        return emailPattern.matcher(email).matches()
    }

    private fun isValidPhoneNumber(phone: String): Boolean {
        return phone.length == 10 && phone.all { it.isDigit() }
    }


}

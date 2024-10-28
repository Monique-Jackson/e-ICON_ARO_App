package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.about

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.*
import androidx.navigation.fragment.findNavController
import android.widget.Toast


class Employee : Fragment() {
    private lateinit var imageView: ImageView
    private lateinit var uploadButton: Button
    private var imageUri: Uri? = null

    private lateinit var txtEmployeeName: EditText
    private lateinit var spinnerEmployeePosition: Spinner

    fun addImagesToGallery() {
        val images = arrayOf(R.drawable.member_1, R.drawable.member_2,R.drawable.rushda, R.drawable.lindseyconcer, R.drawable.gary, R.drawable.nuhraandavids ) // Add your drawable images here
        val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
        val myAppDir = File(picturesDir, "EmployeeImages")

        if (!myAppDir.exists()) {
            myAppDir.mkdirs()
        }

        images.forEachIndexed { index, drawableResId ->
            // Generate a unique filename for each image
            val imageFileName = "member_${index + 1}.jpeg"
            val imageFile = File(myAppDir, imageFileName)

            // Only copy if the file doesn't already exist
            if (!imageFile.exists()) {
                copyDrawableToStorage(drawableResId, imageFile)
            }

            // Notify media scanner about the new file so it appears in the gallery
            MediaScannerConnection.scanFile(requireContext(), arrayOf(imageFile.toString()), null, null)
        }
    }

    private fun copyDrawableToStorage(drawableResId: Int, outputFile: File) {
        val inputStream: InputStream = resources.openRawResource(drawableResId)
        val outputStream: OutputStream = FileOutputStream(outputFile)
        val buffer = ByteArray(1024)
        var bytesRead: Int
        while (inputStream.read(buffer).also { bytesRead = it } != -1) {
            outputStream.write(buffer, 0, bytesRead)
        }
        inputStream.close()
        outputStream.close()
    }

    // Define a list of positions
    private val positions = arrayOf("Executive Director", "Head Veterinarian", "Finance & Operations Manager",
        "Head of Fundraising & Communications", "Spokesdog",
        "Fundraising Coordinator", "Admin Receptionist", "Clinic Receptionist",
        "Senior Field Worker", "Animal Welfare Assistant",
        "Special Projects Co-ordinator", "Mobile Supervisor", "Theatre Supervisor",
        "Theatre Assistant", "Animal Welfare Assistant",
        "Veterinarian", "Maintenance Assistant and Driver", "House Keeper",
        "Animal Welfare Assistant", "ARO Board Members")

    // Activity result launcher for gallery selection
    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                imageUri = uri
                imageView.setImageURI(uri)
            }
        }
    }

    // Activity result launcher for camera
    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            imageUri?.let { uri ->
                imageView.setImageURI(uri)
            }
        }
    }

    // Separate launchers for each permission
    private val cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            takePicture()
        } else {
            Toast.makeText(requireContext(), "Camera permission is required to take a photo", Toast.LENGTH_SHORT).show()
        }
    }

    private val galleryPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            openGallery()
        } else {
            Toast.makeText(requireContext(), "Storage permission is required to access the gallery", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_employee, container, false)

        // Initialize views
        imageView = view.findViewById(R.id.imageEmployee)
        uploadButton = view.findViewById(R.id.upload_image_button)
        txtEmployeeName = view.findViewById(R.id.txtEmployeeName)
        spinnerEmployeePosition = view.findViewById(R.id.spinnerEmployeePosition)

        // Set up spinner adapter
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, positions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerEmployeePosition.adapter = adapter

        addImagesToGallery()

        val btnAddEmployee: Button = view.findViewById(R.id.btnAddEmployee)
        btnAddEmployee.setOnClickListener {
            val name = txtEmployeeName.text.toString().trim()
            val position = spinnerEmployeePosition.selectedItem.toString()

            if (name.isNotEmpty() && position.isNotEmpty()) {
                // Call FirebaseHelper to add team member with image
                val firebaseHelper = FirebaseHelper(requireContext())
                firebaseHelper.uploadImageAndAddTeamMember(
                    name,
                    position,
                    imageUri,
                    onSuccess = {
                        Toast.makeText(requireContext(), "Team member added successfully", Toast.LENGTH_SHORT).show()

                        // Navigate back to the About Screen
                        findNavController().navigate(R.id.action_employee_to_aboutScreen)

                        // Clear the form
                        txtEmployeeName.text.clear()
                        spinnerEmployeePosition.setSelection(0)
                        imageView.setImageResource(android.R.drawable.ic_menu_gallery)
                        imageUri = null
                    },
                    onFailure = { errorMessage ->
                        Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
                    }
                )
            } else {
                Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show()
            }
        }


        // Set click listener for upload button
        uploadButton.setOnClickListener {
            showImagePickerDialog()
        }

        return view
    }

    private fun showImagePickerDialog() {
        val options = arrayOf("Take Photo", "Choose from Gallery")

        AlertDialog.Builder(requireContext())
            .setTitle("Select Image")
            .setItems(options) { _, index ->
                when (index) {
                    0 -> checkCameraPermission()
                    1 -> checkGalleryPermission()
                }
            }
            .show()
    }

    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            takePicture()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun checkGalleryPermission() {
        when {
            // For Android 13 and above
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                val permission = Manifest.permission.READ_MEDIA_IMAGES
                when {
                    ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED -> {
                        openGallery()
                    }
                    shouldShowRequestPermissionRationale(permission) -> {
                        showPermissionRationaleDialog(permission)
                    }
                    else -> {
                        galleryPermissionLauncher.launch(permission)
                    }
                }
            }
            // For Android 12 and below
            else -> {
                val permission = Manifest.permission.READ_EXTERNAL_STORAGE
                when {
                    ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED -> {
                        openGallery()
                    }
                    shouldShowRequestPermissionRationale(permission) -> {
                        showPermissionRationaleDialog(permission)
                    }
                    else -> {
                        galleryPermissionLauncher.launch(permission)
                    }
                }
            }
        }
    }

    private fun showPermissionRationaleDialog(permission: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Permission Required")
            .setMessage("This permission is required to access your gallery. Please grant the permission to continue.")
            .setPositiveButton("Grant") { _, _ ->
                galleryPermissionLauncher.launch(permission)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        galleryLauncher.launch(intent)
    }

    private fun takePicture() {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFileName = "JPEG_${timeStamp}_"
        val storageDir = requireContext().getExternalFilesDir(null)
        val imageFile = File.createTempFile(imageFileName, ".jpg", storageDir)

        imageUri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.provider",
            imageFile
        )

        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, imageUri)
        }
        cameraLauncher.launch(intent)
    }
}

package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.charity

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper
import java.time.LocalDate

class EventAdd : Fragment() {
    private lateinit var calendarView: CalendarView
    private lateinit var txtEventName: EditText
    private lateinit var txtEventLink: EditText
    private lateinit var imageEvent: ImageView
    private lateinit var btnAddEvent: Button
    private lateinit var uploadImageButton: Button
    private var imageUri: Uri? = null
    private var linkUri: Uri? = null
    private val firebaseHelper by lazy { FirebaseHelper(requireContext()) }
    private val storageRef: StorageReference = FirebaseStorage.getInstance().reference
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Log.d("EventAdd", "onCreateView called")

        val view = inflater.inflate(R.layout.fragment_event_add, container, false)
        sharedPreferences = requireContext().getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        applyThemeToAllViews(view)

        calendarView = view.findViewById(R.id.calendarViewEvents)
        txtEventName = view.findViewById(R.id.txtEventName)
        txtEventLink = view.findViewById(R.id.txtEventLink)
        imageEvent = view.findViewById(R.id.imageEvent)
        btnAddEvent = view.findViewById(R.id.btnAddEvent)
        uploadImageButton = view.findViewById(R.id.upload_image_button)

        uploadImageButton.setOnClickListener {
            Log.d("EventAdd", "Upload Image button clicked")
            pickImageFromGallery()
        }

        btnAddEvent.setOnClickListener {
            Log.d("EventAdd", "Add Event button clicked")
            saveEvent()
        }

        return view
    }

    private fun applyThemeToAllViews(view: View) {
        val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
        val textColor = if (isDarkModeOn) R.color.white else R.color.black
        val linearLayoutColor = if (isDarkModeOn) R.drawable.round_corners_ver_2_dark else R.drawable.round_corners_ver_2
        traverseAndApplyTheme(view, textColor, linearLayoutColor)
    }

    private fun traverseAndApplyTheme(view: View, textColorResId: Int, linearLayoutColorResId: Int) {
        if (view is TextView) {
            view.setTextColor(resources.getColor(textColorResId, null))
        }
        if (view is LinearLayout && view.id == R.id.eventAddMidLayout) {
            view.setBackgroundResource(linearLayoutColorResId)
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                traverseAndApplyTheme(view.getChildAt(i), textColorResId, linearLayoutColorResId)
            }
        }
    }


        private fun pickImageFromGallery() {
        Log.d("EventAdd", "pickImageFromGallery called")
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        startActivityForResult(intent, IMAGE_PICK_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == IMAGE_PICK_CODE && resultCode == -1) {
            imageUri = data?.data
            Log.d("EventAdd", "Image picked: $imageUri")
            imageEvent.setImageURI(imageUri)
        } else {
            Log.d("EventAdd", "Image picking canceled or failed")
        }
    }

    private fun saveEvent() {
        val selectedDateMillis = calendarView.date // This is already in milliseconds
        val eventName = txtEventName.text.toString()
        val eventLink = txtEventLink.text.toString() // Get the link from the EditText

        if (imageUri != null && eventName.isNotEmpty()) {
            val filePath = storageRef.child("images/${System.currentTimeMillis()}.jpg")
            filePath.putFile(imageUri!!).addOnSuccessListener {
                filePath.downloadUrl.addOnSuccessListener { uri ->
                    // Create the event object with the link included
                    val event = Event(
                        name = eventName,
                        date = selectedDateMillis,
                        linkUrl = eventLink, // Add the link URL here
                        imageUrl = uri.toString()
                    )
                    firebaseHelper?.addEvent(event) { success ->
                        if (success) {
                            Toast.makeText(requireContext(), "Event added successfully", Toast.LENGTH_SHORT).show()
                            findNavController().navigate(R.id.action_eventAdd_to_charityScreen)
                        } else {
                            Toast.makeText(requireContext(), "Failed to add event", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }.addOnFailureListener {
                Toast.makeText(requireContext(), "Image upload failed", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val IMAGE_PICK_CODE = 1000
    }
}

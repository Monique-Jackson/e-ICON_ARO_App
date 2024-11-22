package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.home

import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.cardview.widget.CardView
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.util.Log
import android.view.Window
import android.widget.EditText
import android.widget.ImageView
import android.widget.MediaController
import android.widget.TextView
import android.widget.Toast
import android.widget.VideoView
import androidx.lifecycle.lifecycleScope
import cjh.WaveProgressBarlibrary.WaveProgressBar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.databinding.FragmentHomeBinding
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering.VolunteerScreen
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.clinics.ClinicScreen
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.charity.CharityScreen
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.donation.DonateScreen
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.donation.DonationForm


class HomeFragment : Fragment() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var videoView: VideoView
    private lateinit var videoView2: VideoView
    private lateinit var firebaseHelper: FirebaseHelper

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        drawerLayout = requireActivity().findViewById(R.id.drawer_layout)

        setupClickListeners(view)

        sharedPreferences = requireContext().getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        updateBackground(view)
        applyThemeToAllViews(view)

        // Define the total goal and current amount
        val totalGoal = 1_000_000_000 // Total goal
        var currentAmount = 100_000_000 //Had to be updated or bubble wouldn't appear...

        val waveProgressBar = view.findViewById<WaveProgressBar>(R.id.waveProgressbar)

        // Calculate initial progress
        val progressPercentage = (currentAmount.toFloat() / totalGoal * 100).toInt()
        waveProgressBar.setProgress(progressPercentage)

        // Set click listener on the progress bar
        waveProgressBar.setOnClickListener {
            val user = FirebaseAuth.getInstance().currentUser
            val email = user?.email

            if (email != null) {
                context?.let { it1 ->
                    FirebaseHelper(it1).checkUserRole(email) { role ->
                        if (role == "employee") {
                            showInputDialog(currentAmount, totalGoal, waveProgressBar)
                        } else {
                            Toast.makeText(context, "You do not have permission to edit the progress.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } else {
                Toast.makeText(context, "User is not logged in.", Toast.LENGTH_SHORT).show()
            }
        }

        videoView = view.findViewById(R.id.videoView)
        videoView2 = view.findViewById(R.id.videoView2)
        firebaseHelper = context?.let { FirebaseHelper(it) }!!

        // Fetch video URL from Firebase Realtime Database
        fetchVideoUrls(listOf("video1", "video2"))

        return view
    }

    private fun fetchVideoUrls(videoIds: List<String>) {
        lifecycleScope.launch {
            val videoUrls = mutableListOf<String>()
            for (videoId in videoIds) {
                fetchVideoUrl(videoId)?.let { videoUrl ->
                    videoUrls.add(videoUrl)
                }
            }
            playVideos(videoUrls)
        }
    }

    private suspend fun fetchVideoUrl(videoId: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                firebaseHelper.fetchVideoUrl(videoId)
            } catch (e: Exception) {
                Log.e("HomeFragment", "Error fetching video URL for $videoId: ${e.message}")
                null
            }
        }.also { videoUrl ->
            withContext(Dispatchers.Main) {
                if (videoUrl == null && isAdded) {
                    Toast.makeText(requireContext(), "Video URL for $videoId not found.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun playVideos(videoUrls: List<String>) {
        // Play the first video
        if (videoUrls.isNotEmpty()) {
            val uri = Uri.parse(videoUrls[0])
            videoView.setVideoURI(uri)
            val mediaController = MediaController(context)
            mediaController.setAnchorView(videoView)
            videoView.setMediaController(mediaController)
            videoView.start() // Start playing the first video

            // Set on completion listener to detect when video finishes
            videoView.setOnCompletionListener {
                Log.d("HomeFragment", "Video 1 finished")
                // You can stop the video or perform another action here
                videoView.stopPlayback()
            }
        }

        // Optionally, play the second video if it exists
        if (videoUrls.size > 1) {
            val uri2 = Uri.parse(videoUrls[1])
            videoView2.setVideoURI(uri2)
            val mediaController2 = MediaController(context)
            mediaController2.setAnchorView(videoView2)
            videoView2.setMediaController(mediaController2)
            //videoView2.start() // Start playing the second video

            // Set on completion listener for the second video
            videoView2.setOnCompletionListener {
                Log.d("HomeFragment", "Video 2 finished")
                // Stop playback after the second video finishes
                videoView2.stopPlayback()
            }
        }
    }

    private fun showInputDialog(currentAmount: Int, totalGoal: Int, waveProgressBar: WaveProgressBar) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_input_amount, null)
        val editTextAmount = dialogView.findViewById<EditText>(R.id.editTextAmount)
        val buttonSubmit = dialogView.findViewById<Button>(R.id.buttonSubmit)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setTitle("Add Amount")
            .create()

        buttonSubmit.setOnClickListener {
            val inputAmount = editTextAmount.text.toString().toIntOrNull()
            if (inputAmount != null && inputAmount > 0) {
                // Update the current amount
                val newAmount = currentAmount + inputAmount

                // Call the FirebaseHelper to update the amount
                context?.let { it1 ->
                    FirebaseHelper(it1).updateAmount(newAmount, {
                        Toast.makeText(context, "Amount updated successfully!", Toast.LENGTH_SHORT).show()

                        // Update the progress bar
                        val progressPercentage = (newAmount.toFloat() / totalGoal * 100).toInt()
                        waveProgressBar.setProgress(progressPercentage)
                    }, { errorMessage ->
                        Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                    })
                }

                dialog.dismiss()
            } else {
                Toast.makeText(context, "Please enter a valid amount.", Toast.LENGTH_SHORT).show()
            }
        }



        dialog.show()
    }

    // This will force the background colour to change manually
    private fun updateBackground(view: View) {
        val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
        if (isDarkModeOn) {
            view.setBackgroundResource(R.drawable.dark_home_background)
        } else {
            view.setBackgroundResource(R.drawable.home_background)
        }
    }

    // method to change block and text colour
    private fun applyThemeToAllViews(view: View?) {
        view?.let {
            val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
            val textColorResId = if (isDarkModeOn) R.color.white else R.color.black
            val cardBgColorResId = if (isDarkModeOn) R.color.black else R.color.white

            traverseAndApplyTheme(it, textColorResId, cardBgColorResId)
        }
    }

    private fun traverseAndApplyTheme(view: View?, textColorResId: Int, cardBgColorResId: Int) {
        view?.let {
            if (it is TextView) {
                it.setTextColor(resources.getColor(textColorResId, null))
            }
            if (it is androidx.cardview.widget.CardView) {
                it.setCardBackgroundColor(resources.getColor(cardBgColorResId, null))
            }
            if (it is ViewGroup) {
                for (i in 0 until it.childCount) {
                    traverseAndApplyTheme(it.getChildAt(i), textColorResId, cardBgColorResId)
                }
            }
        }
    }

    private fun setupClickListeners(view : View) {
        // Initialize views
        val btnSidebar = view.findViewById<ImageButton>(R.id.btnSidebar)
        val btnMoreInfo = view.findViewById<Button>(R.id.btnMoreInfo)

        btnSidebar.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                drawerLayout.openDrawer(GravityCompat.START)
            }
        }

        btnMoreInfo.setOnClickListener {
            showDialogBox()
        }
    }

    private fun showDialogBox() {
        // Inflate the dialog layout
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_box, null)

        // Build and display the AlertDialog
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        // Find buttons in the dialogView and set click listeners
        val imageButtonClose = dialogView.findViewById<ImageView>(R.id.imageButtonClose)
        val donateButton = dialogView.findViewById<Button>(R.id.btnDonate)

        imageButtonClose.setOnClickListener {
            dialog.dismiss()  // Close the dialog
        }

        donateButton.setOnClickListener {
            // URL to open when Donate button is clicked
            val url = "https://www.animalrescue.org.za/donate/"

            // Create an Intent to open the URL in a browser
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)  // Start the browser activity

            dialog.dismiss()  // Optionally dismiss the dialog
        }

        // Show the dialog
        dialog.show()
    }

    override fun onPause() {
        super.onPause()
        // Pause video playback when fragment is paused
        videoView.pause()
        videoView2.pause()
    }

    override fun onResume() {
        super.onResume()
        // Optionally resume playback when fragment is resumed (if needed)
        videoView.start()
        videoView2.start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Stop video playback and release resources
        videoView.stopPlayback()
        videoView2.stopPlayback()

        // Cancel ongoing coroutines to avoid memory leaks
        lifecycleScope.cancel()
    }
}
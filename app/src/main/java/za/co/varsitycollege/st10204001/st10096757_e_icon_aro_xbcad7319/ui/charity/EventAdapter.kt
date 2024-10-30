package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.charity

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.bumptech.glide.Glide
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EventAdapter(private val context: Context, private val events: List<Event>) : ArrayAdapter<Event>(context, 0, events) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_past_event, parent, false)

        // Reference your views
        val eventImageView: ImageView = view.findViewById(R.id.event_image)
        val eventNameTextView: TextView = view.findViewById(R.id.txtEventName)
        val eventDateTextView: TextView = view.findViewById(R.id.txtEventDate)
        val eventLinkTextView: TextView = view.findViewById(R.id.txtEventLink) // Link TextView
        val downloadButton: ImageButton = view.findViewById(R.id.download_image_button)

        // Get the event for this position
        val event = getItem(position)

        // Set the event data
        eventNameTextView.text = event?.name ?: "Event Name" // Fallback if null
        eventDateTextView.text = formatDate(event?.date) // Format the date

        // Load the image using Glide
        Glide.with(context)
            .load(event?.imageUrl) // Ensure event.imageUrl is the correct URL
            .into(eventImageView)

        // Set the link and its click listener
        eventLinkTextView.text = event?.linkUrl ?: "No link available"
        eventLinkTextView.setOnClickListener {
            event?.linkUrl?.let { linkUrl ->
                openLink(linkUrl)
            } ?: Toast.makeText(context, "No link available", Toast.LENGTH_SHORT).show()
        }

        // Set up download button click listener
        downloadButton.setOnClickListener {
            event?.imageUrl?.let { imageUrl ->
                downloadImage(imageUrl)
            } ?: Toast.makeText(context, "No image URL available", Toast.LENGTH_SHORT).show()
        }

        return view
    }

    private fun formatDate(dateMillis: Long?): String {
        val date = Date(dateMillis ?: 0)
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(date)
    }

    private fun openLink(linkUrl: String) {
        // Ensure the link starts with http:// or https://
        val formattedUrl = when {
            linkUrl.startsWith("http://") -> linkUrl
            linkUrl.startsWith("https://") -> linkUrl
            else -> "http://$linkUrl" // Default to http://
        }

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(formattedUrl))
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "No application found to open the link", Toast.LENGTH_SHORT).show()
        }
    }

    private fun downloadImage(imageUrl: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Download the image as Bitmap
                val bitmap = Glide.with(context)
                    .asBitmap()
                    .load(imageUrl)
                    .submit()
                    .get() // Block until the image is downloaded

                // Save the bitmap to external storage
                saveImageToGallery(bitmap)
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Error downloading image: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private suspend fun saveImageToGallery(bitmap: Bitmap) {
        withContext(Dispatchers.Main) {
            // Create a directory in external storage
            val directory = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "MyApp")
            if (!directory.exists()) {
                directory.mkdirs()
            }

            // Create a file in the directory
            val file = File(directory, "${System.currentTimeMillis()}.jpg")
            try {
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
                }
                // Show a Toast to notify the user
                Toast.makeText(context, "Image downloaded successfully: ${file.absolutePath}", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Failed to save image: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.charity

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import android.app.DownloadManager
import android.content.Context.DOWNLOAD_SERVICE
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class NewsletterAdapter(context: Context, private val newsletters: List<String>) : ArrayAdapter<String>(context, 0, newsletters) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_newsletter, parent, false)

        val newsletterTextView: TextView = view.findViewById(R.id.txtNewsletter)
        val viewButton: Button = view.findViewById(R.id.view_newsletter_button)
        val downloadButton: ImageButton = view.findViewById(R.id.download_image_button)

        // Set the newsletter link
        val newsletterLink = getItem(position) ?: ""
        newsletterTextView.text = newsletterLink

        viewButton.setOnClickListener {
            // Create an Intent to open the link in a browser
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(newsletterLink)
            }

            // Check if there's an app to handle this intent
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
            } else {
                Toast.makeText(context, "No application found to open the link.", Toast.LENGTH_SHORT).show()
            }
        }

        downloadButton.setOnClickListener {
            downloadPdf(newsletterLink)
        }

        return view
    }

    private fun downloadPdf(url: String) {
        val request = DownloadManager.Request(Uri.parse(url))
        request.setTitle("Downloading PDF")
        request.setDescription("Downloading newsletter...")
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "newsletter.pdf")

        val downloadManager = context.getSystemService(DOWNLOAD_SERVICE) as DownloadManager
        downloadManager.enqueue(request)

        Toast.makeText(context, "Download started. Please be patient.", Toast.LENGTH_SHORT).show()
    }
}

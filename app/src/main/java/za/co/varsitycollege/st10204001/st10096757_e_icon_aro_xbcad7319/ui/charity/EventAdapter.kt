package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.charity

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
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

        // Get the event for this position
        val event = getItem(position)

        // Set the event data
        eventNameTextView.text = event?.name ?: "Event Name" // Fallback if null
        eventDateTextView.text = formatDate(event?.date) // Format the date

        // Load the image using Glide
        Glide.with(context)
            .load(event?.imageUrl) // Ensure event.imageUrl is the correct URL
            .into(eventImageView)

        return view
    }

    private fun formatDate(dateMillis: Long?): String {
        // Convert the dateMillis to a readable format, e.g., using SimpleDateFormat
        val date = Date(dateMillis ?: 0)
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(date)
    }
}
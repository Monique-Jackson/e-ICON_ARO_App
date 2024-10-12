package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319

import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.Event

class PastEventsAdapter(
    private val context: Context,
    private val events: List<Event>
) : ArrayAdapter<Event>(context, 0, events) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_past_event, parent, false)
        val event = getItem(position)

        val eventImage = view.findViewById<ImageView>(R.id.event_image)
        val eventTitle = view.findViewById<TextView>(R.id.title)

        view.findViewById<TextView>(R.id.title)

        // Load image using Glide or directly from drawable
        event?.imageUrl?.let { imageUrl ->
            when (imageUrl) {
                "world_animal_day_poster" -> eventImage.setImageResource(R.drawable.past_octposter)
                else -> Glide.with(context).load(imageUrl).into(eventImage)
            }
        }
        eventTitle.text = event?.title

        view.setOnClickListener {
            showPoster(event)
        }

        return view
    }

    private fun showPoster(event: Event?) {
        // Show a dialog with the event poster from drawables
        event?.let {
            val dialog = Dialog(context)
            dialog.setContentView(R.layout.dialog_event_poster)
            val posterImage = dialog.findViewById<ImageView>(R.id.poster_image)
            when (it.imageUrl) {
                "world_animal_day_poster" -> posterImage.setImageResource(R.drawable.past_octposter)
            }
            dialog.show()
        }
    }
}
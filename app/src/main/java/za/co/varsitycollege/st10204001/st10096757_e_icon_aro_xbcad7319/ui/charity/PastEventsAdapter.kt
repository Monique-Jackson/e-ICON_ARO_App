package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.charity
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class PastEventsAdapter (private val context: Context, private var events: List<Event>) : BaseAdapter() {

    override fun getCount(): Int = events.size

    override fun getItem(position: Int): Event = events[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_past_event, parent, false)

        val event = getItem(position)

        // Find views and set values
        val eventImage: ImageView = view.findViewById(R.id.event_image)
        val eventName: TextView = view.findViewById(R.id.txtEventName)
        val eventDate: TextView = view.findViewById(R.id.txtEventDate)

        // Set event title
        eventImage.setImageResource(event.imageResId)
        eventName.text = event.title
        eventDate.text = event.date.toString()

        return view
    }
}
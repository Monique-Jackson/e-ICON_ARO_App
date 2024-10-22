package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.charity

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class EventsAdapter (private val context: Context, private var events: List<Event>) : BaseAdapter() {

    override fun getCount(): Int = events.size

    override fun getItem(position: Int): Event = events[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_charity_calendar, parent, false)

        val event = getItem(position)

        // Find views and set values
        val eventName: TextView = view.findViewById(R.id.event_name)
        val eventDate: TextView = view.findViewById(R.id.event_date_time)

        // Set event title
        eventName.text = event.title

        // Convert the Date object to a string in the desired format
        val formattedDate = "${event.date.day}-${event.date.month}-${event.date.year}"

        // Set formatted date to TextView
        eventDate.text = formattedDate

        return view
    }
}

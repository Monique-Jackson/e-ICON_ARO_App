package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.about

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class TeamMembersAdapter (private val context: Context, private var members: List<Team>) : BaseAdapter() {

    override fun getCount(): Int = members.size

    override fun getItem(position: Int): Team = members[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_team, parent, false)

        val member = getItem(position)

        // Find views and set values
        val memberImage: ImageView = view.findViewById(R.id.imageEmployee)
        val memberName: TextView = view.findViewById(R.id.txtMemberName)
        val memberPosition: TextView = view.findViewById(R.id.txtPosition)

        // Set event title
        memberImage.setImageResource(member.memberImageResId)
        memberName.text = member.name
        memberPosition.text = member.position

        return view
    }
}
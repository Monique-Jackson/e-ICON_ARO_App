package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.about

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import com.bumptech.glide.Glide

class TeamMembersAdapter(
    private val context: Context,
    private var members: MutableList<Team> = mutableListOf()
) : RecyclerView.Adapter<TeamMembersAdapter.TeamMemberViewHolder>() {

    class TeamMemberViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val memberImage: ImageView = view.findViewById(R.id.imageEmployee)
        val memberName: TextView = view.findViewById(R.id.txtMemberName)
        val memberPosition: TextView = view.findViewById(R.id.txtPosition)
        val deleteButton: ImageButton = view.findViewById(R.id.delete_member_button)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TeamMemberViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_team, parent, false)
        return TeamMemberViewHolder(view)
    }

    override fun onBindViewHolder(holder: TeamMemberViewHolder, position: Int) {
        val member = members[position]

        // Load image using Glide
        if (!member.imageUrl.isNullOrEmpty()) {
            Glide.with(context)
                .load(member.imageUrl)
                .placeholder(R.drawable.member_1) // Show default image while loading
                .error(R.drawable.member_1) // Show default image if loading fails
                .centerCrop()
                .into(holder.memberImage)
        } else {
            // Set default image if no URL is available
            holder.memberImage.setImageResource(R.drawable.member_1)
        }

        holder.memberName.text = member.name
        holder.memberPosition.text = member.position
    }

    override fun getItemCount() = members.size

    fun updateMembers(newMembers: List<Team>) {
        members.clear()
        members.addAll(newMembers)
        notifyDataSetChanged()
    }
}
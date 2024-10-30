package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.about

import android.app.Activity
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper

class TeamMembersAdapter(
    private val context: Context,
    private var members: MutableList<Team> = mutableListOf(),
    private val firebaseHelper: FirebaseHelper
) : RecyclerView.Adapter<TeamMembersAdapter.TeamMemberViewHolder>() {

    private val teamMembersDatabase = FirebaseDatabase.getInstance().reference.child("teamMembers")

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

        holder.deleteButton.visibility = View.GONE

        // Check user role
        val currentUser = FirebaseAuth.getInstance().currentUser
        currentUser?.let { user ->
            firebaseHelper.checkUserRole(user.email!!) { role ->
                // Update UI on the main thread
                (context as? Activity)?.runOnUiThread {
                    holder.deleteButton.visibility = if (role == "employee") View.VISIBLE else View.GONE
                }
            }
        }

        holder.deleteButton.setOnClickListener {
            deleteMember(position, member)
        }
    }

    private fun deleteMember(position: Int, member: Team) {
        if (position < 0 || position >= members.size) {
            Toast.makeText(
                context,
                "Failed to delete team member: Invalid position",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        teamMembersDatabase.orderByChild("name").equalTo(member.name)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for (memberSnapshot in snapshot.children) {
                        val pos = memberSnapshot.child("position").getValue(String::class.java)
                        if (pos == member.position) {
                            memberSnapshot.ref.removeValue()
                                .addOnSuccessListener {
                                    // Ensure position is still valid after Firebase operation
                                    if (position < members.size) {
                                        members.removeAt(position)
                                        notifyItemRemoved(position)
                                        notifyItemRangeChanged(position, members.size)
                                    }
                                    Toast.makeText(
                                        context,
                                        "Team member deleted successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .addOnFailureListener { e ->
                                    Toast.makeText(
                                        context,
                                        "Failed to delete team member: ${e.message}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            break
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        context,
                        "Error: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun deleteImageFromStorage(imageUrl: String?) {
        if (imageUrl != null) {
            val storage = FirebaseStorage.getInstance()
            val storageRef = storage.getReferenceFromUrl(imageUrl)

            storageRef.delete()
                .addOnSuccessListener {
                    // Image deleted successfully
                }
                .addOnFailureListener { e ->
                    // Handle any errors
                    Toast.makeText(
                        context,
                        "Failed to delete image: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }

    override fun getItemCount() = members.size

    fun updateMembers(newMembers: List<Team>) {
        members.clear()
        members.addAll(newMembers)
        notifyDataSetChanged()
    }
}
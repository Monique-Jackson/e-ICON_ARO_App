package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        // Ensure context is not null
        context ?: return

        // Retrieve the title from the intent extras
        val title = intent?.getStringExtra("fragment_title") ?: return

        // Navigate based on the title
        val navController = findNavControllerFromContext(context)
        when (title) {
            "Charity Event" -> {
                navController.navigate(R.id.action_global_charityScreen) // Ensure this action exists
            }
            "Donations" -> {
                navController.navigate(R.id.action_global_donateScreen) // Ensure this action exists
            }
            "Volunteering" -> {
                navController.navigate(R.id.action_global_volunteerScreen) // Ensure this action exists
            }
            "Mobile Clinics" -> {
                navController.navigate(R.id.action_global_clinicScreen) // Ensure this action exists
            }
            else -> {
                Toast.makeText(context, "No destination for this notification", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun findNavControllerFromContext(context: Context): NavController {
        // Cast the context to AppCompatActivity to find NavController
        if (context is AppCompatActivity) {
            val navHostFragment = context.supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
            return navHostFragment.navController
        }
        throw IllegalArgumentException("Context is not an instance of AppCompatActivity")
    }
}

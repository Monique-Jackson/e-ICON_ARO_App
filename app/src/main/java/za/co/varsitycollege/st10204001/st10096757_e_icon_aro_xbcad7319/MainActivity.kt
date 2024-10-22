package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.databinding.ActivityMainBinding
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.authentication.SignIn

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

// Apply theme based on SharedPreferences
        val themePreferences = getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        val isDarkModeOn = themePreferences.getBoolean("isDarkModeOn", false)
        if (isDarkModeOn) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()

        drawerLayout = findViewById(R.id.drawer_layout)

        // Check if the user is remembered
        val sharedPreferences = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
        val isRemembered = sharedPreferences.getBoolean("isRemembered", false)
        val currentUser = firebaseAuth.currentUser // Check current auth state

        if (!isRemembered && currentUser == null) {
            // If not remembered and no current user, navigate to SignIn activity
            val intent = Intent(this, SignIn::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish() // Close MainActivity
            return // Exit onCreate
        }

        // Initialize NavController
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // Check for user role from intent
        val userRole = intent.getStringExtra("userRole")

        // Navigate to the appropriate fragment based on user role
        when (userRole) {
            "client" -> navController.navigate(R.id.navigation_home)
            "employee" -> navController.navigate(R.id.navigation_home) // Adjust this to your employee home fragment ID
            else -> navController.navigate(R.id.navigation_home) // Default to home for unknown roles
        }

        // Setup Bottom Navigation
        val navView: BottomNavigationView = binding.navView
        navView.setupWithNavController(navController)

        // Handle Bottom Navigation item selection
        navView.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    navController.navigate(R.id.navigation_home)
                    true
                }
                R.id.donateScreen -> {
                    navController.navigate(R.id.donateScreen)
                    true
                }
                R.id.volunteerScreen -> {
                    navController.navigate(R.id.volunteerScreen)
                    true
                }
                R.id.charityScreen -> {
                    navController.navigate(R.id.charityScreen)
                    true
                }
                R.id.clinicScreen -> {
                    navController.navigate(R.id.clinicScreen)
                    true
                }
                else -> false
            }
        }

        // Set up NavigationView (sidebar) to work with the NavController
        val navViewDrawer: NavigationView = findViewById(R.id.nav_view_drawer)
        navViewDrawer.setupWithNavController(navController)

        // Handle menu item clicks from the side menu (NavigationView)
        navViewDrawer.setNavigationItemSelectedListener { menuItem ->
            val handled = when (menuItem.itemId) {
                R.id.linkPaymentDonation -> {
                    // Handle payment donation navigation
                    true
                }
                R.id.lblNotification -> {
                    navController.navigate(R.id.notificationsFragment)
                    true
                }
                R.id.lblSettings -> {
                    navController.navigate(R.id.settingsScreen)
                    true
                }
                R.id.lblAbout -> {
                    navController.navigate(R.id.aboutScreen)
                    true
                }
                R.id.lblLogOut -> {
                    // Handle log out
                    firebaseAuth.signOut()

                    // Clear the "Remember Me" data
                    val sharedPreferences = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                    val editor = sharedPreferences.edit()
                    editor.clear()
                    editor.apply()

                    // Navigate to the SignIn activity
                    val intent = Intent(this, SignIn::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                    true
                }
                else -> false
            }

            // Close the drawer after a menu item is selected
            if (handled) {
                drawerLayout.closeDrawer(navViewDrawer)
            }

            handled
        }

    }

    // Enable or disable the drawer based on the fragment
    private fun setDrawerEnabled(enabled: Boolean) {
        if (enabled) {
            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED)
        } else {
            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
        }
    }
}

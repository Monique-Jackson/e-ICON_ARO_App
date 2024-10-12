package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319

import android.content.Intent
import android.os.Bundle
import android.util.Log
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.Navigation
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.navigation.NavigationView
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.databinding.ActivityMainBinding
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.authentication.SignIn


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var drawerLayout: DrawerLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        drawerLayout = findViewById(R.id.drawer_layout)

        // Write a message to the database
        val database = Firebase.database
        val myRef = database.getReference("message")

        myRef.setValue("Hello, World!")


        // Initialize NavController
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // Setup Bottom Navigation
        val navView: BottomNavigationView = binding.navView
        navView.setupWithNavController(navController)

        // Handle Bottom Navigation item selection
        navView.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    // Clear back stack and navigate to Home Fragment
                    navController.popBackStack(R.id.navigation_home, false)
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


        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.navigation_home, R.id.donateScreen, R.id.volunteerScreen, R.id.charityScreen, R.id.clinicScreen
            )
        )


        // Set up the NavigationView (sidebar) to work with the NavController
        val navViewDrawer: NavigationView = findViewById(R.id.nav_view_drawer)
        navViewDrawer.setupWithNavController(navController)

        // Handle menu item clicks from the side menu (NavigationView)
        navViewDrawer.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.linkPaymentDonation -> {
                   // navController.navigate(R.id.paymentDonationFragment)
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
                    // Handle log out (e.g., clear user session or perform any necessary actions)

                    // Create an intent to navigate to SignInActivity
                    val intent = Intent(this, SignIn::class.java)

                    // Optionally, clear the back stack so the user cannot return to the main activity after logging out
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

                    // Start the SignInActivity
                    startActivity(intent)

                    true
                }

                else -> false
            }.also { isHandled ->
                Log.d("MainActivity", "Menu item clicked: ${menuItem.title}, Handled: $isHandled")
            }
        }

        // Listener to handle fragment changes and enable/disable the drawer
        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id == R.id.homeFragment) {
                setDrawerEnabled(true)  // Show drawer only in HomeFragment
            } else {
                setDrawerEnabled(false) // Hide drawer in other fragments
            }
        }
    }

    // Enable or disable the drawer based on the fragment
    private fun setDrawerEnabled(enabled: Boolean) {
        if (enabled) {
            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED) // Enable drawer in HomeFragment
        } else {
            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)  // Disable drawer elsewhere
        }
    }

}
//This is a test

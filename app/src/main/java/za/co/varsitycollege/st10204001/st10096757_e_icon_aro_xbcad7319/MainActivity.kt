package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import androidx.appcompat.app.AppCompatDelegate
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.databinding.ActivityMainBinding
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.authentication.SignIn
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications.NotificationsManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var lblUserName: TextView
    private lateinit var notificationsManager: NotificationsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Apply theme based on SharedPreferences
        val themePreferences = getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        val isDarkModeOn = themePreferences.getBoolean("isDarkModeOn", false)
        AppCompatDelegate.setDefaultNightMode(if (isDarkModeOn) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        })

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()
        drawerLayout = findViewById(R.id.drawer_layout)

        // Check if the user is remembered
        val sharedPreferences = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
        val isRemembered = sharedPreferences.getBoolean("isRemembered", false)
        val currentUser = firebaseAuth.currentUser
        notificationsManager = NotificationsManager(this)

        if (!isRemembered && currentUser == null) {
            // Navigate to SignIn activity if not remembered and no current user
            val intent = Intent(this, SignIn::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }

        // Fetch the user's role after confirming they are logged in
        currentUser?.let {
            val email = it.email ?: return@let // Ensure you have an email
            Log.d("MainActivity", "Checking role for user: $email")

            val firebaseHelper = FirebaseHelper(this)
            firebaseHelper.checkUserRole(email) { userRole ->
                if (userRole != null) {
                    Log.d("MainActivity", "User role found: $userRole")
                    // Navigate to the appropriate fragment based on user role
                    navigateToFragment(userRole)
                    fetchUserName(it.uid, userRole)
                } else {
                    Log.d("MainActivity", "User role not recognized, defaulting to guest")
                    navigateToFragment("guest")
                    fetchUserName(it.uid, "guest")
                }
            }
        }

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
        navViewDrawer.setupWithNavController((supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment).navController)

        // Find the TextView for the user's name in the sidebar header
        val headerView: View = navViewDrawer.getHeaderView(0) // Get the first header view
        lblUserName = headerView.findViewById(R.id.lblUserName)

        // Setup sidebar navigation
        setupDrawerNavigation()
    }

    private fun setupDrawerNavigation() {
        // Set up NavigationView (sidebar) to work with the NavController
        val navViewDrawer: NavigationView = findViewById(R.id.nav_view_drawer)
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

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
                    handleLogOut()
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

    private fun handleLogOut() {
        // Handle log out logic
        val sharedPreferences = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
        firebaseAuth.signOut()

        // Clear the "Remember Me" data
        sharedPreferences.edit().clear().apply()

        // Navigate to the SignIn activity
        val intent = Intent(this, SignIn::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun fetchUserName(uid: String, userRole: String) {
        Log.d("MainActivity", "fetchUserName called with UID: $uid and role: $userRole")
        val firebaseHelper = FirebaseHelper(this)

        if (userRole == "client") {
            Log.d("MainActivity", "Fetching full name for client with UID: $uid")
            firebaseHelper.getUserFullName(uid, { fullName ->
                lblUserName.text = fullName
                Log.d("MainActivity", "Client name fetched: $fullName")
            }, { error ->
                Log.e("MainActivity", "Error fetching client name: $error")
                lblUserName.text = "Guest"
                Log.d("MainActivity", "Failed to fetch client name: $error")
            })
        } else if (userRole == "employee") {
            Log.d("MainActivity", "Fetching full name for employee with UID: $uid")
            firebaseHelper.getEmployeeFullName(uid, { fullName ->
                lblUserName.text = fullName
                Log.d("MainActivity", "Employee name fetched: $fullName")
            }, { error ->
                Log.e("MainActivity", "Error fetching employee name: $error")
                lblUserName.text = "Guest"
                Log.d("MainActivity", "Failed to fetch employee name: $error")
            })
        } else {
            lblUserName.text = "Guest"
        }
    }

    // Helper method to navigate based on user role
    private fun navigateToFragment(userRole: String) {
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        Log.d("Navigation", "Navigating to fragment based on role: $userRole")

        when (userRole) {
            "client" -> navController.navigate(R.id.navigation_home)
            "employee" -> navController.navigate(R.id.navigation_home) // Adjust for employee home fragment
            else -> navController.navigate(R.id.navigation_home) // Default to home
        }
    }

    // Enable or disable the drawer based on the fragment
    private fun setDrawerEnabled(enabled: Boolean) {
        drawerLayout.setDrawerLockMode(if (enabled) {
            DrawerLayout.LOCK_MODE_UNLOCKED
        } else {
            DrawerLayout.LOCK_MODE_LOCKED_CLOSED
        })
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)

        Log.d("MainActivity", "onNewIntent called")

        val action = intent?.action
        Log.d("MainActivity", "Intent action: $action")

        if (action == "ACTION_NOTIFICATION_CLICK") {
            val floatingNotificationId = intent.getStringExtra("floating_notification_id")
            val notificationId = intent.getStringExtra("notification_id")
            val userId = FirebaseAuth.getInstance().currentUser?.uid

            Log.d("MainActivity", "Received floatingNotificationId: $floatingNotificationId, notificationId: $notificationId, userId: $userId")

            if (!floatingNotificationId.isNullOrEmpty() && !notificationId.isNullOrEmpty() && userId != null) {
                notificationsManager.markFloatingNotificationAsRead(notificationId, floatingNotificationId, userId)
                Log.d("MainActivity", "markFloatingNotificationAsRead called with notificationId: $notificationId, floatingNotificationId: $floatingNotificationId, userId: $userId")
            } else {
                Log.d("MainActivity", "Required data is missing; could not mark notification as read.")
            }
        } else {
            Log.d("MainActivity", "No matching action found in intent")
        }
    }


}

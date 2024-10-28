package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.authentication

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.MainActivity
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications.CreateNotification

class SignIn : AppCompatActivity() {

    private lateinit var txtEmail: EditText
    private lateinit var txtPassword: EditText
    private lateinit var btnSignIn: Button
    private lateinit var lblSignUp: TextView
    private lateinit var firebaseHelper: FirebaseHelper
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var rememberMeCheckBox: CheckBox
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var createNotification: CreateNotification

    private lateinit var lblForgotPassword: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_in)

        firebaseAuth = FirebaseAuth.getInstance()
        firebaseHelper = FirebaseHelper(this)
        sharedPreferences = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
        rememberMeCheckBox = findViewById(R.id.remember_me_checkedTextView)
        createNotification = CreateNotification()

        // Initialize UI components
        txtEmail = findViewById(R.id.txtEmail)
        txtPassword = findViewById(R.id.txtPassword)
        btnSignIn = findViewById(R.id.btnSignIn)
        lblSignUp = findViewById(R.id.lblSignUp)
        lblForgotPassword = findViewById(R.id.lblForgotPassword)

        lblForgotPassword.setOnClickListener {
            val intent = Intent(this, ForgotPassword::class.java)
            startActivity(intent)
        }

        // Load remembered user email
        checkCurrentUser()

        // Set up click listeners
        setupClickListeners()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun checkCurrentUser() {
        // Check if user is remembered
        val isRemembered = sharedPreferences.getBoolean("isRemembered", false)
        val savedEmail = sharedPreferences.getString("userEmail", null)

        Log.d("SignInActivity", "Is remembered: $isRemembered, Saved email: $savedEmail")

        if (isRemembered && savedEmail != null) {
            // User has opted to be remembered, automatically log them in
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish() // Close SignIn activity
        } else {
            // User is not remembered, log them out if they are logged in
            val currentUser = firebaseAuth.currentUser
            Log.d("SignInActivity", "Current user: ${currentUser?.email}")
            if (currentUser != null) {
                firebaseAuth.signOut() // Log out the user
            }
        }
    }

    private fun setupClickListeners() {
        // Sign In button click listener
        btnSignIn.setOnClickListener {
            val email = txtEmail.text.toString().trim()
            val password = txtPassword.text.toString().trim()

            if (validateInput(email, password)) {
                signInUser(email, password)
            }
        }

        // Click Listener for Signing Up
        lblSignUp.setOnClickListener {
            val intent = Intent(this, SignUp::class.java)
            startActivity(intent)
        }
    }

    private fun signInUser(email: String, password: String) {
        firebaseHelper.signIn(email, password,
            onSuccess = {
                // Sign-in success
                Toast.makeText(this, "Sign-in successful!", Toast.LENGTH_SHORT).show()

                // Check if "Remember Me" is checked and save user session
                if (rememberMeCheckBox.isChecked) {
                    val editor = sharedPreferences.edit()
                    editor.putString("userEmail", email)
                    editor.putBoolean("isRemembered", true)
                    editor.apply()
                } else {
                    // Clear saved email and "Remember Me" status if unchecked
                    sharedPreferences.edit().clear().apply()
                }

                // Fetch the logged-in user's ID
                val loggedInUserId = getCurrentUserId() // Ensure this method returns the current user's ID

                // Check user role
                firebaseHelper.checkUserRole(email) { role ->
                    when (role) {
                        "client" -> {
                            // Call method to display notifications for the client
                            firebaseHelper.displayRelevantNotificationsForUser(loggedInUserId, createNotification)

                            // Start MainActivity with userRole
                            val intent = Intent(this, MainActivity::class.java)
                            intent.putExtra("userRole", "client")
                            startActivity(intent)
                            finish()
                        }
                        "employee" -> {
                            // Call method to display notifications for the employee
                            firebaseHelper.displayRelevantNotificationsForUser(loggedInUserId, createNotification)

                            // Start MainActivity with userRole
                            val intent = Intent(this, MainActivity::class.java)
                            intent.putExtra("userRole", "employee")
                            startActivity(intent)
                            finish()
                        }
                        else -> {
                            Toast.makeText(this, "User role not recognized", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
            onFailure = { errorMessage ->
                // If sign-in fails, display a message to the user.
                Toast.makeText(this, "Authentication failed: $errorMessage", Toast.LENGTH_SHORT).show()
            }
        )
    }


    private fun validateInput(email: String, password: String): Boolean {
        if (email.isEmpty()) {
            Toast.makeText(this, "Email is required", Toast.LENGTH_SHORT).show()
            return false
        }
        if (password.isEmpty()) {
            Toast.makeText(this, "Password is required", Toast.LENGTH_SHORT).show()
            return false
        }
        // Additional validation can be added here (e.g., email format, password strength)
        return true
    }

    private fun getCurrentUserId(): String = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

}

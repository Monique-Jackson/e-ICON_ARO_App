package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.authentication

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat.startActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper

class SignUp : AppCompatActivity() {

    private lateinit var firebaseHelper: FirebaseHelper
    private lateinit var sharedPreferences: SharedPreferences

    //private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up)
        sharedPreferences = getSharedPreferences("themePrefs", Context.MODE_PRIVATE)

        val rootView = findViewById<View>(R.id.main)
        updateBackground(rootView)
        applyThemeToAllViews(rootView)


        firebaseHelper = FirebaseHelper(this)

        //auth = FirebaseAuth.getInstance()

        // Set up click listeners
        setupClickListeners()

//------Default:
        // Set an OnApplyWindowInsetsListener for the view with ID 'main'
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            // Retrieve the insets for the system bars (status bar, navigation bar)
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Adjust the padding of the view 'v' to accommodate the system bars
            // This ensures that content is not obscured by the status or navigation bars
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            // Return the insets for further processing, if needed
            insets
        }

    }

    private fun updateBackground(view: View) {
        val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
        if (isDarkModeOn) {
            view.setBackgroundColor(resources.getColor(R.color.black, null))
        } else {
            view.setBackgroundColor(resources.getColor(R.color.white, null))
        }
    }

    private fun applyThemeToAllViews(view: View?) {
        view?.let {
            val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
            val textColorResId = if (isDarkModeOn) R.color.white else R.color.black
            val bgColorResId = if (isDarkModeOn) R.color.dark_grey else R.color.white

            traverseAndApplyTheme(it, textColorResId, bgColorResId)
        }
    }

    private fun traverseAndApplyTheme(view: View?, textColorResId: Int, bgColorResId: Int) {
        view?.let {
            if (it is TextView) {
                it.setTextColor(resources.getColor(textColorResId, null))
            }
            if (it is LinearLayout) {
                it.setBackgroundColor(resources.getColor(bgColorResId, null))
            }
            if (it is ViewGroup) {
                for (i in 0 until it.childCount) {
                    traverseAndApplyTheme(it.getChildAt(i), textColorResId, bgColorResId)
                }
            }
        }
    }

    //Method for onClickListeners for Buttons
    private fun setupClickListeners() {

        val nameEditText: EditText = findViewById(R.id.txtName)
        val emailEditText: EditText = findViewById(R.id.txtEmail)
        val passwordEditText: EditText = findViewById(R.id.txtPassword)
        val confirmPasswordEditText: EditText = findViewById(R.id.txtConfirmPassword)
        val signUpButton: Button = findViewById(R.id.btnSignUp)
        val signInTextView: TextView = findViewById(R.id.lblSignIn)

        //Click Listener for Signing Up
        signUpButton.setOnClickListener{
            val name = nameEditText.text.toString().trim()
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()
            val confirmPassword = confirmPasswordEditText.text.toString().trim()

            if (validateInput(name, email, password, confirmPassword)) {
                firebaseHelper.signUp(email, password, name,
                    onSuccess = {
                        Toast.makeText(this, "Sign up successful", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this, SignIn::class.java)
                        startActivity(intent)
                        finish()
                    },
                    onFailure = { errorMessage ->
                        Toast.makeText(this, "Sign up failed: $errorMessage", Toast.LENGTH_SHORT).show()
                    })
            }
        }

        //Click Listener for Signing In
        signInTextView.setOnClickListener{
            val intent = Intent(this, SignIn::class.java)
            startActivity(intent)
        }
    }

    private fun validateInput(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Boolean {
        if (name.isEmpty()) {
            Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show()
            return false
        }
        if (email.isEmpty() || !isValidEmail(email)) {
            Toast.makeText(this, "Valid email is required", Toast.LENGTH_SHORT).show()
            return false
        }
        if (!isValidPassword(password)) {
            return false
        }

        if (confirmPassword != password) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun isValidPassword(password: String): Boolean {
        val passwordRegex = """^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@#$%^&+=!]).{8,}$""".toRegex()

        return if (!passwordRegex.matches(password)) {
            Toast.makeText(
                this,
                "Password must be at least 8 characters, include a digit, " +
                        "a lowercase letter, an uppercase letter, and a special character.",
                Toast.LENGTH_LONG
            ).show()
            false
        } else {
            true
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
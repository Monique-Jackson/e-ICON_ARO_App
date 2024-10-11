package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.authentication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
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

class SignIn : AppCompatActivity() {

    private lateinit var txtEmail: EditText
    private lateinit var txtPassword: EditText
    private lateinit var btnSignIn: Button
    private lateinit var lblSignUp: TextView

    //private lateinit var auth: FirebaseAuth
    private lateinit var firebaseHelper: FirebaseHelper


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_in)

        //auth = FirebaseAuth.getInstance()
        firebaseHelper = FirebaseHelper(this)

        // Set up click listeners
        setupClickListeners()
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


    }


    //Method for onClickListeners for Buttons
    private fun setupClickListeners() {

        txtEmail = findViewById(R.id.txtEmail)
        txtPassword = findViewById(R.id.txtPassword)
        btnSignIn = findViewById(R.id.btnSignIn)
        lblSignUp = findViewById(R.id.lblSignUp)

        // Sign In button click listener
        btnSignIn.setOnClickListener {
            val email = txtEmail.text.toString().trim()
            val password = txtPassword.text.toString().trim()

            if (validateInput(email, password)) {
                signInUser(email, password)
            }
        }

        //Click Listener for Signing Up
        lblSignUp.setOnClickListener{
            val intent = Intent(this, SignUp::class.java)
            startActivity(intent)
        }
    }

    private fun signInUser(email: String, password: String) {
        firebaseHelper.signIn(email, password,
            onSuccess = {
                // Sign-in success
                Toast.makeText(this, "Sign-in successful!", Toast.LENGTH_SHORT).show()

                // Start MainActivity which handles navigation
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()  // Close SignIn activity
            },
            onFailure = { errorMessage ->
                // If sign-in fails, display a message to the user.
                Toast.makeText(this, "Authentication failed: $errorMessage", Toast.LENGTH_SHORT).show()
            })
        /*
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Sign-in success
                    Toast.makeText(this, "Sign-in successful!", Toast.LENGTH_SHORT).show()

                    // Start MainActivity which handles navigation
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()  // Close SignIn activity
                } else {
                    // If sign-in fails, display a message to the user.
                    Toast.makeText(this, "Authentication failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
        */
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
}
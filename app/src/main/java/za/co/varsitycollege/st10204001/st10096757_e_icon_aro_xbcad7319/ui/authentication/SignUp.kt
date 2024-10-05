package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.authentication

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class SignUp : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up)

        auth = FirebaseAuth.getInstance()

        // Set up click listeners
        setupClickListeners()

//------Default:Not sure what this is
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
//======END: Default:Not sure what this is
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

            if (isValidEmail(email) ) {
                createAccount(email, password)
            } else {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            }
        }

        //Click Listener for Signing In
        signInTextView.setOnClickListener{
            val intent = Intent(this, SignIn::class.java)
            startActivity(intent)
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun createAccount(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Sign up success
                    Toast.makeText(baseContext, "Sign up successful", Toast.LENGTH_SHORT).show()
                    // Navigate to Sign In
                    val intent = Intent(this, SignIn::class.java)
                    startActivity(intent)
                } else {
                    // If sign up fails, display a message to the user.
                    Toast.makeText(baseContext, "Sign up failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }
}
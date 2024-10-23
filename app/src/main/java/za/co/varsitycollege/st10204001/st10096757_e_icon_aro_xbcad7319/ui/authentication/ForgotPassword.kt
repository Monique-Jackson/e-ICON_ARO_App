package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.authentication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class ForgotPassword : AppCompatActivity() {

    private lateinit var edtEmail: EditText
    private lateinit var edtNewPassword: EditText
    private lateinit var edtConfirmPassword: EditText
    private lateinit var btnResetPassword: Button
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance()

        // Get references to UI elements
        edtEmail = findViewById(R.id.txtEmail)  // Match with XML ID
        edtNewPassword = findViewById(R.id.txtNewPassword)  // Match with XML ID
        edtConfirmPassword = findViewById(R.id.txtConfirmPassword)  // Match with XML ID
        btnResetPassword = findViewById(R.id.btnResetPassword)  // Match with XML ID

        // Handle password reset button click
        btnResetPassword.setOnClickListener {
            val email = edtEmail.text.toString().trim()
            val newPassword = edtNewPassword.text.toString().trim()
            val confirmPassword = edtConfirmPassword.text.toString().trim()

            if (email.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            } else if (newPassword != confirmPassword) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            } else {
                // Call password reset function
                resetPasswordForUser(email, newPassword)
            }
        }
    }

    private fun resetPasswordForUser(email: String, newPassword: String) {
        // Find the user by email
        auth.fetchSignInMethodsForEmail(email).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val signInMethods = task.result?.signInMethods
                if (signInMethods.isNullOrEmpty()) {
                    // User with the email does not exist
                    Toast.makeText(this, "No account found with this email", Toast.LENGTH_SHORT).show()
                } else {
                    // Proceed with password update
                    val user = auth.currentUser
                    if (user != null && user.email == email) {
                        updatePassword(user, newPassword)
                    } else {
                        Toast.makeText(this, "Please sign in with this account first", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updatePassword(user: FirebaseUser, newPassword: String) {
        user.updatePassword(newPassword).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(this, "Password successfully reset!", Toast.LENGTH_SHORT).show()
                finish() // Close the activity
            } else {
                Toast.makeText(this, "Failed to reset password: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

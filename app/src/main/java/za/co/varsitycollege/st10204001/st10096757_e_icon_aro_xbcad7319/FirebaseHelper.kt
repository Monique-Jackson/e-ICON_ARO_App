package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering.VolunteerInfo

class FirebaseHelper(private val context: Context) {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    //-------------Realtime
    private val database: DatabaseReference = FirebaseDatabase.getInstance().getReference("Users")
    //============END: Realtime

    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    // Function to create an account(sSign)
    fun createAccount(email: String, password: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Notify activity of success
                    onSuccess()
                } else {
                    // Notify activity of failure and pass the error message
                    onFailure(task.exception?.message ?: "Sign up failed.")
                }
            }
    }

    fun signUp(email: String, password: String, fullName: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser: FirebaseUser? = auth.currentUser
                    firebaseUser?.let {
                        val uid = it.uid
                        saveUserToRealtime(uid, fullName, email, onSuccess, onFailure)
                    }
                } else {
                    onFailure(task.exception?.message ?: "Sign-up failed")
                }
            }
    }

    private fun saveUserToRealtime(
        uid: String,
        fullName: String,
        email: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val user = mapOf(
            "fullName" to fullName,
            "email" to email
        )
        database.child(uid).setValue(user)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onFailure(exception.message ?: "Failed to save user data")
            }
    }

    // You can add more Firebase-related functions like signIn, passwordReset, etc.
    fun signIn(email: String, password: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onSuccess()
                } else {
                    onFailure(task.exception?.message ?: "Sign in failed.")
                }
            }
    }

    fun signOut() {
        auth.signOut()
    }

    fun getUserFullName(uid: String, onSuccess: (String) -> Unit, onFailure: (String) -> Unit) {
        database.child(uid).child("fullName").get()
            .addOnSuccessListener { dataSnapshot ->
                if (dataSnapshot.exists()) {
                    val fullName = dataSnapshot.value as String
                    onSuccess(fullName)
                } else {
                    onFailure("User not found.")
                }
            }
            .addOnFailureListener { exception ->
                onFailure(exception.message ?: "Failed to retrieve user data.")
            }
    }

    //Firebase Volunteer Helper Section:
    fun saveVolunteerInfo(userId: String, volunteerInfo: VolunteerInfo, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val databaseReference = database.child(userId).child("Volunteer")
        databaseReference.setValue(volunteerInfo)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onFailure(e) }
    }
}

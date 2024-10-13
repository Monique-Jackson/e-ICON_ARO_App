package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.authentication.ClientUser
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
                        saveUserToRealtime(uid, fullName, email, "client", onSuccess, onFailure)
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
        role: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val user = ClientUser(
            fullName = fullName,
            email = email,
            role = role
        )

        database.child("clients").child(uid).setValue(user) // Update path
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

    //Sign In Function: Checks user roles
    fun checkUserRole(email: String, onRoleChecked: (String?) -> Unit) {
        // Check if the user is a client
        database.child("clients").orderByChild("email").equalTo(email).get()
            .addOnSuccessListener { clientSnapshot ->
                if (clientSnapshot.exists()) {
                    // User is a client
                    onRoleChecked("client")
                } else {
                    // Check if the user is an employee
                    database.child("employees").orderByChild("email").equalTo(email).get()
                        .addOnSuccessListener { employeeSnapshot ->
                            if (employeeSnapshot.exists()) {
                                // User is an employee
                                onRoleChecked("employee")
                            } else {
                                // User role not recognized
                                onRoleChecked(null)
                            }
                        }
                        .addOnFailureListener { exception ->
                            Log.e("CheckUserRole", "Failed to check employee role: ${exception.message}")
                            onRoleChecked(null) // Handle failure
                        }
                }
            }
            .addOnFailureListener { exception ->
                Log.e("CheckUserRole", "Failed to check client role: ${exception.message}")
                onRoleChecked(null) // Handle failure
            }
    }

    //Gets user's full name for consent form
    fun getUserFullName(uid: String, onSuccess: (String) -> Unit, onFailure: (String) -> Unit) {
        database.child("clients").child(uid).child("fullName").get()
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
        val databaseReference = database.child("clients").child(userId).child("volunteer")

        // Assuming volunteerInfo is a data class that needs to be converted to a map
        databaseReference.setValue(volunteerInfo)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onFailure(e) }
    }

    //Cross checking database to see if user matches
    fun checkUserDataExists(
        firstName: String,
        lastName: String,
        email: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val query = database.child("clients")

        // Check for existing email
        query.orderByChild("email").equalTo(email).get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val userSnapshot = snapshot.children.firstOrNull()
                    val userFirstName = userSnapshot?.child("fullName")?.value?.toString()?.split(" ")?.get(0)
                    val userLastName = userSnapshot?.child("fullName")?.value?.toString()?.split(" ")?.get(1)

                    if (userFirstName == firstName && userLastName == lastName) {
                        onSuccess() // Data matches
                    } else {
                        onFailure("Name does not match the provided email.")
                    }
                } else {
                    onFailure("No user found with this email.")
                }
            }
            .addOnFailureListener { exception ->
                onFailure(exception.message ?: "Failed to check user data.")
            }
    }
}



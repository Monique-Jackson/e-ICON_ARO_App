package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.authentication.ClientUser
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.charity.Event
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.donation.DonationApplicationData
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.donation.DonationDataModel
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.about.TeamMember
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications.CreateNotification
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications.FloatingNotification
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.sideBar.notifications.NotificationItem
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering.VolunteerApplicationData
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering.VolunteerInfo
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

//(private val database: DatabaseReference = FirebaseDatabase.getInstance().getReference("Users"))
//(private val context: Context)
class FirebaseHelper (private val context: Context){

    private val databaseFire: FirebaseFirestore = Firebase.firestore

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

    fun updateAmount(newAmount: Int, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        database.child("amounts").child("current").setValue(newAmount)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { exception ->
                onFailure(exception.message ?: "Failed to update amount.")
            }
    }

    private val databaseVideo = FirebaseDatabase.getInstance().reference.child("Videos")

    suspend fun fetchVideoUrl(videoId: String): String? {
        Log.d("FirebaseHelper", "Fetching video URL for videoId: $videoId")

        return withContext(Dispatchers.IO) {
            // Use a CompletableDeferred to wait for the callback
            val result = CompletableDeferred<String?>()

            databaseVideo.child(videoId).child("url").addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val videoUrl = snapshot.getValue(String::class.java)
                    Log.d("FirebaseHelper", "Video URL fetched: $videoUrl")
                    result.complete(videoUrl)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FirebaseHelper", "Error fetching video URL: ${error.message}")
                    result.complete(null)
                }
            })

            // Await the result from the deferred
            result.await()
        }
    }

    //Sign In Function: Checks user roles
    fun checkUserRole(email: String, onRoleChecked: (String?) -> Unit) {

        //added
        Log.d("UserRole", "Checking role for email: $email")
        //
        // Check if the user is a client
        database.child("clients").orderByChild("email").equalTo(email).get()
            .addOnSuccessListener { clientSnapshot ->
                //added
                Log.d("UserRole", "Client snapshot exists: ${clientSnapshot.exists()}")
                Log.d("UserRole", "Client snapshot value: ${clientSnapshot.value}")
                //
                if (clientSnapshot.exists()) {
                    //added
                    Log.d("UserRole", "User is a client")
                    //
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

    fun addUserRole(email: String, role: String, onComplete: (Boolean) -> Unit) {
        val userData = hashMapOf(
            "email" to email
        )

        val path = if (role == "client") "clients" else "employees"

        // Generate a new unique key for the user
        val newUserRef = database.child(path).push()

        newUserRef.setValue(userData)
            .addOnSuccessListener {
                Log.d("UserRole", "Successfully added user with role: $role")
                onComplete(true)
            }
            .addOnFailureListener { e ->
                Log.e("UserRole", "Failed to add user role: ${e.message}")
                onComplete(false)
            }
    }


    //---------------------------------------------------- VOLUNTEER METHODS ---------------------------------------------------------
    // Function to retrieve volunteer info
    suspend fun getVolunteerInfo(clientId: String, applicationId: String): VolunteerInfo? {
        return try {
            val snapshot = database.child("clients/$clientId/volunteer/$applicationId").get().await()
            snapshot.getValue(VolunteerInfo::class.java)
        } catch (e: Exception) {
            Log.e("FirebaseHelper", "Error fetching volunteer info: ${e.message}")
            null
        }
    }

    //Gets user's full name for consent form
    fun getUserFullName(uid: String, onSuccess: (String) -> Unit, onFailure: (String) -> Unit) {
        Log.d("FirebaseHelper", "Fetching full name for client with UID: $uid")
        database.child("clients").child(uid).child("fullName").get()
            .addOnSuccessListener { dataSnapshot ->
                if (dataSnapshot.exists()) {
                    val fullName = dataSnapshot.value as String
                    onSuccess(fullName)
                    Log.d("FirebaseHelper", "Full name fetched: $fullName")
                } else {
                    onFailure("User not found.")
                }
            }
            .addOnFailureListener { exception ->
                onFailure(exception.message ?: "Failed to retrieve user data.")
            }
    }

    fun getEmployeeFullName(uid: String, onSuccess: (String) -> Unit, onFailure: (String) -> Unit) {
        Log.d("FirebaseHelper", "Fetching full name for employee with UID: $uid")
        database.child("employees").child(uid).child("fullName").get()
            .addOnSuccessListener { dataSnapshot ->
                if (dataSnapshot.exists()) {
                    val fullName = dataSnapshot.value as String
                    onSuccess(fullName)
                    Log.d("FirebaseHelper", "Full name fetched: $fullName")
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
        // Create a unique application ID
        val applicationId = FirebaseDatabase.getInstance().getReference("Users/clients").child(userId).child("volunteer").push().key ?: return

        // Define the path to save the volunteer information
        val databaseReference = database.child("clients").child(userId).child("volunteer").child(applicationId)

        // Set the value to the database reference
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

    fun updateUserConsent(uid: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        val userConsentData = hashMapOf<String, Any>("acceptedConsent" to true)

        // Update the user's node under clients with the acceptedConsent attribute
        database.child("clients").child(uid).updateChildren(userConsentData)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it.message ?: "Failed to update consent") }
    }

    /*fun getVolunteerApplications(userId: String, onSuccess: (List<VolunteerApplicationData>) -> Unit, onFailure: (String) -> Unit) {
        val dbRef = FirebaseDatabase.getInstance().getReference("Users/clients").child(userId).child("volunteer")

        dbRef.get().addOnSuccessListener { snapshot ->
            // Here we're mapping each child to VolunteerApplicationData
            val applications = snapshot.children.mapNotNull { childSnapshot ->
                childSnapshot.getValue(VolunteerApplicationData::class.java)
            }
            onSuccess(applications)
        }.addOnFailureListener { exception ->
            onFailure(exception.message ?: "Error retrieving applications")
        }
    }*/

    fun getVolunteerApplications(userId: String, role: String, onSuccess: (List<VolunteerApplicationData>) -> Unit, onFailure: (String) -> Unit) {
        if (role == "employee") {
            // For employees, fetch all pending applications from all clients
            val dbRef = database.child("clients")

            dbRef.get().addOnSuccessListener { clientsSnapshot ->
                val allPendingApplications = mutableListOf<VolunteerApplicationData>()
                Log.d("VolunteerApps", "Clients Snapshot Count: ${clientsSnapshot.childrenCount}")

                for (clientSnapshot in clientsSnapshot.children) {
                    val clientId = clientSnapshot.key // Get the client ID
                    Log.d("VolunteerApps", "Processing client: $clientId")

                    val volunteerApplications = clientSnapshot.child("volunteer")
                    volunteerApplications.children.mapNotNull { childSnapshot ->
                        // Get the application ID as key
                        val applicationId = childSnapshot.key ?: return@mapNotNull null
                        val applicationData = childSnapshot.getValue(VolunteerApplicationData::class.java)

                        if (applicationData != null) {
                            Log.d("VolunteerApps", "Found application: ID: $applicationId, First Name: ${applicationData.firstName}, Status: ${applicationData.status}")
                            // Include clientId when creating VolunteerApplicationData
                            applicationData.copy(applicationId = applicationId, clientId = clientId) // Add clientId
                        } else {
                            Log.e("VolunteerApps", "No application data found for Application ID: $applicationId")
                            null
                        }
                    }.filter { it.status == "pending" }.let {
                        allPendingApplications.addAll(it)
                    }
                }

                Log.d("VolunteerApps", "Total Pending Applications: ${allPendingApplications.size}")
                onSuccess(allPendingApplications)
            }.addOnFailureListener { exception ->
                Log.e("VolunteerApps", "Error retrieving applications: ${exception.message}")
                onFailure(exception.message ?: "Error retrieving applications")
            }
        } else {
            // For clients, fetch all their applications
            val dbRef = database.child("clients").child(userId).child("volunteer")

            dbRef.get().addOnSuccessListener { snapshot ->
                Log.d("VolunteerApps", "Client's Volunteer Applications Count: ${snapshot.childrenCount}")
                val applications = snapshot.children.mapNotNull { childSnapshot ->
                    val applicationId = childSnapshot.key ?: return@mapNotNull null
                    val applicationData = childSnapshot.getValue(VolunteerApplicationData::class.java)

                    Log.d("VolunteerApps", "Found application: ID: $applicationId, First Name: ${applicationData?.firstName}, Status: ${applicationData?.status}")
                    applicationData?.copy(applicationId = applicationId, clientId = userId) // Use userId as clientId
                }

                // Remove the pending filter
                Log.d("VolunteerApps", "Total Applications for Client: ${applications.size}")
                onSuccess(applications) // Return all applications for the client
            }.addOnFailureListener { exception ->
                Log.e("VolunteerApps", "Error retrieving applications: ${exception.message}")
                onFailure(exception.message ?: "Error retrieving applications")
            }
        }
    }

    fun updateApplicationStatus(clientId: String, applicationId: String, newStatus: String, reasonForDenial: String?, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        // Adjusting the reference path to correctly point to the clients node
        val applicationRef = FirebaseDatabase.getInstance().getReference("Users/clients").child(clientId).child("volunteer").child(applicationId)

        Log.d("UpdateStatus", "Attempting to update status for Application ID: $applicationId, Client ID: $clientId to Status: $newStatus")

        // Update status first
        applicationRef.child("status").setValue(newStatus).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("UpdateStatus", "Successfully updated status for Application ID: $applicationId to Status: $newStatus")

                // If the status is denied, update the reason for denial
                if (newStatus == "denied" && reasonForDenial != null) {
                    Log.d("UpdateStatus", "Updating reason for denial for Application ID: $applicationId to: $reasonForDenial")

                    applicationRef.child("reasonForDenial").setValue(reasonForDenial).addOnCompleteListener { reasonTask ->
                        if (reasonTask.isSuccessful) {
                            Log.d("UpdateStatus", "Successfully updated reason for denial for Application ID: $applicationId")
                            onSuccess()
                        } else {
                            Log.e("UpdateStatus", "Failed to update reason for Application ID: $applicationId, Error: ${reasonTask.exception?.message}")
                            onFailure(reasonTask.exception?.message ?: "Error updating reason")
                        }
                    }
                } else {
                    onSuccess()
                }
            } else {
                Log.e("UpdateStatus", "Failed to update status for Application ID: $applicationId, Error: ${task.exception?.message}")
                onFailure(task.exception?.message ?: "Error updating status")
            }
        }
    }

    fun getApprovedApplications(onSuccess: (List<VolunteerApplicationData>) -> Unit, onFailure: (String) -> Unit) {
        val dbRef = database.child("clients")
        dbRef.get().addOnSuccessListener { clientsSnapshot ->
            val approvedApplications = mutableListOf<VolunteerApplicationData>()

            for (clientSnapshot in clientsSnapshot.children) {
                val volunteerApplications = clientSnapshot.child("volunteer")
                volunteerApplications.children.mapNotNull { childSnapshot ->
                    val applicationData = childSnapshot.getValue(VolunteerApplicationData::class.java)
                    if (applicationData?.status == "approved") {
                        applicationData.copy(clientId = clientSnapshot.key) // Optionally add clientId
                    } else {
                        null
                    }
                }.let {
                    approvedApplications.addAll(it)
                }
            }
            onSuccess(approvedApplications)
        }.addOnFailureListener { exception ->
            onFailure(exception.message ?: "Error retrieving approved applications")
        }
    }
    fun getVolunteerApplicationDetails(clientId: String, applicationId: String, onSuccess: (VolunteerApplicationData) -> Unit, onFailure: (String) -> Unit) {
        val dbRef = database.child("clients").child(clientId).child("volunteer").child(applicationId)
        dbRef.get().addOnSuccessListener { snapshot ->
            val applicationData = snapshot.getValue(VolunteerApplicationData::class.java)
            if (applicationData != null) {
                onSuccess(applicationData)
            } else {
                onFailure("No application data found.")
            }
        }.addOnFailureListener { exception ->
            onFailure(exception.message ?: "Error retrieving application details.")
        }
    }

    fun getVolunteerApplicationData(clientId: String, applicationId: String, onSuccess: (VolunteerApplicationData) -> Unit, onFailure: (String) -> Unit) {
        val dbRef = database.child("clients").child(clientId).child("volunteer").child(applicationId)

        dbRef.get().addOnSuccessListener { snapshot ->
            val applicationData = snapshot.getValue(VolunteerApplicationData::class.java)
            if (applicationData != null) {
                onSuccess(applicationData)
            } else {
                onFailure("Application not found")
            }
        }.addOnFailureListener { exception ->
            onFailure(exception.message ?: "Error fetching application data")
        }
    }

    fun checkUserConsent(userId: String, callback: (Boolean) -> Unit) {
        val databaseReference = FirebaseDatabase.getInstance().getReference("Users/clients/$userId")

        databaseReference.child("acceptedConsent").get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                val acceptedConsent = snapshot.getValue(Boolean::class.java) ?: false
                callback(acceptedConsent)
            } else {
                callback(false) // User data doesn't exist
            }
        }.addOnFailureListener {
            callback(false) // Handle errors appropriately, e.g., show a toast or log
        }
    }
    // ------------------------------------------ NEWSLETTER SUBSCRIPTION -----------------------------------------------
    // Method to subscribe/unsubscribe user
    fun toggleSubscription(userId: String, email: String, context: Context, callback: (Boolean, String) -> Unit) {
        val databaseReference = FirebaseDatabase.getInstance().getReference("Subscriptions/$userId")

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val subscriptionDate = dateFormat.format(Date())

        databaseReference.get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                // If the document exists, toggle the subscription status
                val isActive = snapshot.child("isActive").getValue(Boolean::class.java) ?: false
                databaseReference.child("isActive").setValue(!isActive).addOnSuccessListener {
                    val message = if (!isActive) {
                        "Subscribed to the newsletter!"
                    } else {
                        "Unsubscribed from the newsletter!"
                    }
                    callback(true, message)
                }.addOnFailureListener { e ->
                    callback(false, "Failed to update subscription: ${e.message}")
                }
            } else {
                // If the document doesn't exist, create a new subscription
                val subscriptionData = hashMapOf(
                    "email" to email,
                    "subscriptionDate" to subscriptionDate,
                    "isActive" to true
                )

                databaseReference.setValue(subscriptionData).addOnSuccessListener {
                    callback(true, "Subscribed to the newsletter!")
                }.addOnFailureListener { e ->
                    callback(false, "Error subscribing: ${e.message}")
                }
            }
        }.addOnFailureListener { e ->
            callback(false, "Error checking subscription: ${e.message}")
        }
    }
    // Method to retrieve subscribed users
    fun getSubscribedUsers(callback: (List<String>) -> Unit) {
        databaseFire.collection("Subscriptions")
            .whereEqualTo("isActive", true)
            .get()
            .addOnSuccessListener { documents ->
                val subscribedEmails = mutableListOf<String>()
                for (document in documents) {
                    val email = document.getString("email")
                    if (email != null) {
                        subscribedEmails.add(email)
                    }
                }
                callback(subscribedEmails)
            }
            .addOnFailureListener { e ->
                callback(emptyList()) // Return an empty list on failure
            }
    }


    // ------------------------------------------ NOTIFICATIONS STUFFS-----------------------------------------------


    fun createNotification(
        title: String,
        description: String,
        clientUserIds: List<String>,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val notificationId = FirebaseDatabase.getInstance().getReference("notifications").push().key ?: return

        val userReadStatus = clientUserIds.associateWith { false }.toMutableMap()

        val notification = NotificationItem(
            id = notificationId,
            title = title,
            description = description,
            time = System.currentTimeMillis(),
            userReadStatus = userReadStatus
        )

        FirebaseDatabase.getInstance().getReference("notifications")
            .child(notification.id)
            .setValue(notification)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Loop through each user to create their floating notification
                    for (userId in clientUserIds) {
                        val floatingNotificationId = FirebaseDatabase.getInstance().getReference("notifications")
                            .child(notificationId)
                            .child("floatingNotifications")
                            .push().key ?: continue // Skip if key generation fails

                        saveFloatingNotificationToFirebase(notificationId, floatingNotificationId, title, description, listOf(userId))
                    }
                    onSuccess(notificationId)
                } else {
                    onFailure("Failed to send notification")
                }
            }
    }

    fun fetchNotifications(
        onSuccess: (List<NotificationItem>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        FirebaseDatabase.getInstance().getReference("notifications")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val notificationsList = mutableListOf<NotificationItem>()
                    val userId = FirebaseAuth.getInstance().currentUser?.uid // Get current user ID

                    for (notificationSnapshot in snapshot.children) {
                        val notification = notificationSnapshot.getValue(NotificationItem::class.java)

                        notification?.let {
                            if (userId != null) { // Ensure userId is not null
                                it.userReadStatus[userId] = it.userReadStatus[userId] ?: false // Set to false if not found
                            }
                            notificationsList.add(it)
                        }
                    }
                    onSuccess(notificationsList) // Return the fetched notifications
                }

                override fun onCancelled(error: DatabaseError) {
                    onFailure(error.message) // Handle the cancellation error
                }
            })
    }

    //Saves the floating notification to Firebase under the specified notification ID.
    // Adjust saveFloatingNotificationToFirebase to accept floatingNotificationId
    fun saveFloatingNotificationToFirebase(
        notificationId: String,
        floatingNotificationId: String, // Add this parameter
        title: String,
        description: String,
        clientUserIds: List<String>
    ) {
        Log.d("FirebaseHelper", "Calling saveFloatingNotificationToFirebase")
        val database = FirebaseDatabase.getInstance().reference

        // Initialize user read status for each user
        val userReadStatus = clientUserIds.associateWith { false }

        // Create the floating notification with all fields
        val floatingNotification = FloatingNotification(
            id = floatingNotificationId,
            title = title,
            description = description,
            timestamp = System.currentTimeMillis(), // Include timestamp
            userReadStatus = userReadStatus
        )

        Log.d("FirebaseHelper", "Saving notification with ID: $floatingNotificationId for notificationId: $notificationId")

        // Save to Firebase under the same ID
        database.child("notifications")
            .child(notificationId)
            .child("floatingNotifications")
            .child(floatingNotificationId)
            .setValue(floatingNotification)
            .addOnSuccessListener {
                Log.d("FirebaseHelper", "Floating notification saved successfully.")
                // Retrieve the floating notification here
                retrieveFloatingNotification(notificationId, floatingNotificationId)
            }
            .addOnFailureListener { error ->
                Log.e("FirebaseHelper", "Failed to save floating notification: ${error.message}")
            }
    }

    //Retrieves the floating notification from Firebase to display or manipulate.
    private fun retrieveFloatingNotification(notificationId: String, floatingNotificationId: String) {
        val database = FirebaseDatabase.getInstance().reference
        database.child("notifications")
            .child(notificationId)
            .child("floatingNotifications")
            .child(floatingNotificationId)  // Ensure this matches what was saved
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val retrievedNotification = snapshot.getValue(FloatingNotification::class.java)
                        Log.d("FirebaseHelper", "Floating notification retrieved: $retrievedNotification")
                    } else {
                        Log.d("FirebaseHelper", "Floating notification not found for ID: $floatingNotificationId under notificationId: $notificationId")
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FirebaseHelper", "Error retrieving floating notification: ${error.message}")
                }
            })
    }


    /*fun fetchFloatingNotifications(
        onSuccess: (List<FloatingNotification>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        FirebaseDatabase.getInstance().getReference("floatingNotifications")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val floatingNotificationsList = mutableListOf<FloatingNotification>()
                    val userId = FirebaseAuth.getInstance().currentUser?.uid // Get current user ID

                    for (notificationSnapshot in snapshot.children) {
                        val floatingNotification = notificationSnapshot.getValue(FloatingNotification::class.java)

                        floatingNotification?.let {
                            // If userId is not null, ensure the read status is correctly set
                            if (userId != null) {
                                // Check user-specific read status, default to false if not found
                                val isRead = it.userReadStatus[userId] ?: false
                                it.userReadStatus[userId] = isRead
                            }
                            floatingNotificationsList.add(it)
                        }
                    }
                    onSuccess(floatingNotificationsList) // Return the fetched floating notifications
                }

                override fun onCancelled(error: DatabaseError) {
                    onFailure(error.message) // Handle the cancellation error
                }
            })
    }*/

    fun displayRelevantNotificationsForUser(userId: String, createNotification: CreateNotification) {
      /*  database.child("floating_notifications").child(userId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    snapshot.children.forEach { notificationSnapshot ->
                        val notification = notificationSnapshot.getValue(NotificationItem::class.java)
                        notification?.let {
                            createNotification.createFloatNotification(it.title, it.description)
                        }
                    }
                    if (!snapshot.exists()) {
                        Log.d("Notifications", "No notifications found for user $userId.")
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(context, "Failed to retrieve notifications: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })*/
    }

    fun getAllClientUserIds(onSuccess: (List<String>) -> Unit, onFailure: (String) -> Unit) {
        val clientUserIds = mutableListOf<String>()

        FirebaseDatabase.getInstance().getReference("users")
            .orderByChild("role")
            .equalTo("client")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for (userSnapshot in snapshot.children) {
                        val userId = userSnapshot.key // Get user ID
                        if (userId != null) {
                            clientUserIds.add(userId)
                        }
                    }
                    onSuccess(clientUserIds)
                }

                override fun onCancelled(error: DatabaseError) {
                    onFailure(error.message)
                }
            })
    }
//============================================END: Notifications  ============================================

    // ------------------------------------------ SIDEBAR STUFFS-----------------------------------------------
    fun uploadProfileImageToFirebaseStorage(uid: String, imageUri: Uri, onSuccess: (String) -> Unit, onFailure: (String) -> Unit) {
        val storageReference = FirebaseStorage.getInstance().getReference("profileImages/$uid.jpg")

        storageReference.putFile(imageUri)
            .addOnSuccessListener { taskSnapshot ->
                storageReference.downloadUrl.addOnSuccessListener { uri ->
                    val imageUrl = uri.toString()
                    // Call the success callback with the image URL
                    onSuccess(imageUrl)
                }
            }
            .addOnFailureListener { exception ->
                // Call the failure callback with the error message
                onFailure(exception.message ?: "Failed to upload image")
            }
    }

    fun saveProfileImageUrl(uid: String, imageUrl: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        val userRef = FirebaseDatabase.getInstance().getReference("clients").child(uid)
        userRef.child("profileImageUrl").setValue(imageUrl)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onFailure(exception.message ?: "Failed to save image URL")
            }
    }

    fun getProfileImageUrl(uid: String, onSuccess: (String?) -> Unit, onFailure: (String) -> Unit) {
        val userRef = FirebaseDatabase.getInstance().getReference("clients").child(uid)
        userRef.child("profileImageUrl").get()
            .addOnSuccessListener { dataSnapshot ->
                val imageUrl = dataSnapshot.value as? String
                onSuccess(imageUrl)
            }
            .addOnFailureListener { exception ->
                onFailure(exception.message ?: "Failed to retrieve profile image URL")
            }
    }

    //---------------------------------------------------- Donation  ---------------------------------------------------------
    fun saveDonation(userId: String, donationDataModel: DonationDataModel, context: Context, callback: (Boolean) -> Unit) {
        val databaseReference = FirebaseDatabase.getInstance().reference
        val donationId = databaseReference.push().key
        val donationRef = databaseReference.child("Users")
            .child("clients")
            .child(userId)
            .child("donations")
            .child(donationId ?: "")

        donationRef.setValue(donationDataModel).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(context, "Donation saved successfully!", Toast.LENGTH_SHORT).show()
                callback(true)  // Indicate success
            } else {
                Toast.makeText(context, "Failed to save donation.", Toast.LENGTH_SHORT).show()
                callback(false)  // Indicate failure
            }
        }
    }



//======================================================== END:Donation=======================================================


    fun getDonationApplications(userId: String, role: String, onSuccess: (List<DonationApplicationData>) -> Unit, onFailure: (String) -> Unit) {
        if (role == "employee") {
            // For employees, fetch all pending applications from all clients
            val dbRef = database.child("clients")

            dbRef.get().addOnSuccessListener { clientsSnapshot ->
                val allPendingApplications = mutableListOf<DonationApplicationData>()
                Log.d("DonationApps", "Clients Snapshot Count: ${clientsSnapshot.childrenCount}")

                for (clientSnapshot in clientsSnapshot.children) {
                    val clientId = clientSnapshot.key // Get the client ID
                    Log.d("DonationApps", "Processing client: $clientId")

                    val donationApplications = clientSnapshot.child("donations")
                    donationApplications.children.mapNotNull { childSnapshot ->
                        // Get the application ID as key
                        val applicationId = childSnapshot.key ?: return@mapNotNull null
                        val applicationData = childSnapshot.getValue(DonationApplicationData::class.java)

                        if (applicationData != null) {
                            Log.d("DonationApps", "Found application: ID: $applicationId, First Name: ${applicationData.firstName}, Status: ${applicationData.status}")
                            // Include clientId when creating VolunteerApplicationData
                            applicationData.copy(applicationId = applicationId, clientId = clientId) // Add clientId
                        } else {
                            Log.e("DonationApps", "No application data found for Application ID: $applicationId")
                            null
                        }
                    }.filter { it.status == "pending" }.let {
                        allPendingApplications.addAll(it)
                    }
                }

                Log.d("DonationApps", "Total Pending Applications: ${allPendingApplications.size}")
                onSuccess(allPendingApplications)
            }.addOnFailureListener { exception ->
                Log.e("DonationApps", "Error retrieving applications: ${exception.message}")
                onFailure(exception.message ?: "Error retrieving applications")
            }
        } else {
            // For clients, fetch all their applications (not just pending)
            val dbRef = database.child("clients").child(userId).child("donations")

            dbRef.get().addOnSuccessListener { snapshot ->
                Log.d("DonationApps", "Client's Donation Applications Count: ${snapshot.childrenCount}")
                val applications = snapshot.children.mapNotNull { childSnapshot ->
                    val applicationId = childSnapshot.key ?: return@mapNotNull null
                    val applicationData = childSnapshot.getValue(DonationApplicationData::class.java)

                    Log.d("DonationApps", "Found application: ID: $applicationId, First Name: ${applicationData?.firstName}, Status: ${applicationData?.status}")
                    applicationData?.copy(applicationId = applicationId, clientId = userId)
                }

                Log.d("DonationApps", "Total Applications for Client: ${applications.size}")
                onSuccess(applications)
            }.addOnFailureListener { exception ->
                Log.e("DonationApps", "Error retrieving applications: ${exception.message}")
                onFailure(exception.message ?: "Error retrieving applications")
            }
        }
    }

    fun updateDonationStatus(clientId: String, applicationId: String, newStatus: String, reasonForDenial: String?, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        // Adjusting the reference path to correctly point to the clients node
        val applicationRef = FirebaseDatabase.getInstance().getReference("Users/clients").child(clientId).child("donations").child(applicationId)

        Log.d("UpdateStatus", "Attempting to update status for Application ID: $applicationId, Client ID: $clientId to Status: $newStatus")

        // Update status first
        applicationRef.child("status").setValue(newStatus).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("UpdateStatus", "Successfully updated status for Application ID: $applicationId to Status: $newStatus")

                // If the status is denied, update the reason for denial
                if (newStatus == "denied" && reasonForDenial != null) {
                    Log.d("UpdateStatus", "Updating reason for denial for Application ID: $applicationId to: $reasonForDenial")

                    applicationRef.child("reasonForDenial").setValue(reasonForDenial).addOnCompleteListener { reasonTask ->
                        if (reasonTask.isSuccessful) {
                            Log.d("UpdateStatus", "Successfully updated reason for denial for Application ID: $applicationId")
                            onSuccess()
                        } else {
                            Log.e("UpdateStatus", "Failed to update reason for Application ID: $applicationId, Error: ${reasonTask.exception?.message}")
                            onFailure(reasonTask.exception?.message ?: "Error updating reason")
                        }
                    }
                } else {
                    onSuccess()
                }
            } else {
                Log.e("UpdateStatus", "Failed to update status for Application ID: $applicationId, Error: ${task.exception?.message}")
                onFailure(task.exception?.message ?: "Error updating status")
            }
        }
    }

    fun getDonationApplicationData(clientId: String, applicationId: String, onSuccess: (VolunteerApplicationData) -> Unit, onFailure: (String) -> Unit) {
        val dbRef = database.child("clients").child(clientId).child("donations").child(applicationId)

        dbRef.get().addOnSuccessListener { snapshot ->
            val applicationData = snapshot.getValue(VolunteerApplicationData::class.java)
            if (applicationData != null) {
                onSuccess(applicationData)
            } else {
                onFailure("Application not found")
            }
        }.addOnFailureListener { exception ->
            onFailure(exception.message ?: "Error fetching application data")
        }
    }

    //-----------------------------------Picture
    private val storage = FirebaseStorage.getInstance()

    fun uploadDonationImage(userId: String, imageUri: Uri, callback: (String?) -> Unit) {
        val timestamp = System.currentTimeMillis()
        val imagePath = "donations/$userId/images/$timestamp.jpg"
        val storageRef = storage.reference.child(imagePath)

        storageRef.putFile(imageUri)
            .continueWithTask { task ->
                if (!task.isSuccessful) {
                    task.exception?.let { throw it }
                }
                storageRef.downloadUrl
            }
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val downloadUrl = task.result.toString()
                    callback(downloadUrl)
                } else {
                    callback(null)
                }
            }
    }

    fun uploadImageToFirebase(uri: Uri, onSuccess: (String) -> Unit, onFailure: () -> Unit) {
        val storageReference = FirebaseStorage.getInstance().reference
        val fileReference = storageReference.child("donation_images/${System.currentTimeMillis()}.jpg")

        fileReference.putFile(uri)
            .addOnSuccessListener {
                fileReference.downloadUrl.addOnSuccessListener { downloadUri ->
                    onSuccess(downloadUri.toString())
                }.addOnFailureListener {
                    onFailure()
                }
            }.addOnFailureListener {
                onFailure()
            }
    }

    fun updateDonationStatus(
        clientId: String,
        applicationId: String,
        newStatus: String,
        onComplete: (String) -> Unit
    ) {
        val donationRef = database.child("clients")
            .child(clientId)
            .child("donations")
            .child(applicationId)
            .child("status")
        donationRef.setValue(newStatus)
            .addOnSuccessListener {
                onComplete("true")
            }
            .addOnFailureListener {
                onComplete("false")
            }
    }

    fun getApprovedDonation(onSuccess: (List<DonationApplicationData>) -> Unit, onFailure: (String) -> Unit) {
        val dbRef = database.child("clients")
        dbRef.get().addOnSuccessListener { clientsSnapshot ->
            val approvedDonation = mutableListOf<DonationApplicationData>()

            for (clientSnapshot in clientsSnapshot.children) {
                val donationApplications = clientSnapshot.child("donations")
                donationApplications.children.mapNotNull { childSnapshot ->
                    val applicationData = childSnapshot.getValue(DonationApplicationData::class.java)
                    if (applicationData?.status == "approved") {
                        applicationData.copy(clientId = clientSnapshot.key) // Optionally add clientId
                    } else {
                        null
                    }
                }.let {
                    approvedDonation.addAll(it)
                }
            }
            onSuccess(approvedDonation)
        }.addOnFailureListener { exception ->
            onFailure(exception.message ?: "Error retrieving approved applications")
        }
    }
    //--------------------------------------------Team member--------------------------------------------
    private val teamMembersDatabase: DatabaseReference = FirebaseDatabase.getInstance().reference.child("teamMembers")

    fun uploadImageAndAddTeamMember(
        name: String,
        position: String,
        imageUri: Uri?,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        if (imageUri == null) {
            // If no image is selected, just save the team member data without an image URL
            addTeamMember(name, position, null, onSuccess, onFailure)
            return
        }

        // Create a unique filename for the image
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFileName = "team_member_${timestamp}"

        // Reference to the image file in Firebase Storage
        val imageRef = storage.reference.child("team_members/${imageFileName}")

        // Upload the image
        imageRef.putFile(imageUri)
            .addOnSuccessListener { taskSnapshot ->
                // Get the download URL
                imageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                    // Now save the team member data with the image URL
                    addTeamMember(name, position, downloadUri.toString(), onSuccess, onFailure)
                }.addOnFailureListener { exception ->
                    onFailure(exception.message ?: "Failed to get download URL")
                }
            }
            .addOnFailureListener { exception ->
                onFailure(exception.message ?: "Failed to upload image")
            }
    }

    fun addTeamMember(name: String, position: String, imageUrl: String?, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        // Create a new TeamMember object
        val teamMember = TeamMember(name, position, imageUrl)

        // Use the separate reference for team members
        val teamMemberRef = teamMembersDatabase.push()

        // Save the team member to the database at root level
        teamMemberRef.setValue(teamMember)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onFailure(exception.message ?: "Failed to save team member data")
            }
    }

//============================================END: Team member  ============================================


//====================================END:     Picture
//--------------------------------------------Reset Password --------------------------------------------

//============================================END: Reset Password  ============================================

    // ------------------------------------------ EVENTS STUFFS-----------------------------------------------

    private val databaseEvents: DatabaseReference = FirebaseDatabase.getInstance().getReference("Events")
    fun addEvent(event: Event, onComplete: (Boolean) -> Unit) {

        val eventId = databaseEvents.push().key // Generate a unique key for the event
        eventId?.let { id ->
            databaseEvents.child(id).setValue(event).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FirebaseHelper", "Event added successfully: $event")
                    onComplete(true)
                } else {
                    Log.e("FirebaseHelper", "Failed to add event: ${task.exception?.message}")
                    onComplete(false)
                }
            }
        } ?: onComplete(false) // Handle case where ID generation fails
    }

    fun fetchEvents(callback: (List<Event>) -> Unit) {
        val eventsList = mutableListOf<Event>()
        val databaseRef = FirebaseDatabase.getInstance().getReference("Events")

        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                eventsList.clear() // Clear the list to avoid duplicates
                for (eventSnapshot in snapshot.children) {
                    val event = eventSnapshot.getValue(Event::class.java)
                    if (event != null) {
                        eventsList.add(event)
                    }
                }
                callback(eventsList) // Pass the list back to the caller
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseError", "Failed to read events: ${error.message}")
            }
        })
    }

    fun fetchEventsForDate(selectedDate: LocalDate, callback: (List<Event>) -> Unit) {
        val selectedDateMillis = localDateToMillis(selectedDate)
        val nextDayMillis = localDateToMillis(selectedDate.plusDays(1))

        val databaseRef = FirebaseDatabase.getInstance().getReference("Events")
        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val eventsList = mutableListOf<Event>()
                for (eventSnapshot in snapshot.children) {
                    val event = eventSnapshot.getValue(Event::class.java)
                    if (event != null && event.date != null && event.imageUrl != null) {
                        if (event.date in selectedDateMillis until nextDayMillis) {
                            eventsList.add(event)
                        }
                    }
                }
                callback(eventsList) // Return the list to the callback
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseError", "Failed to read events: ${error.message}")
                callback(emptyList()) // Return an empty list on error
            }
        })
    }

    private fun localDateToMillis(date: LocalDate): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(date.year, date.monthValue - 1, date.dayOfMonth, 0, 0, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private val databaseRef = FirebaseDatabase.getInstance().getReference("Newsletters")
    private val storageRef = FirebaseStorage.getInstance().reference
    fun uploadPdf(pdfUri: Uri, onSuccess: (String) -> Unit, onFailure: (Exception) -> Unit) {
        val pdfRef = storageRef.child("newsletters/${System.currentTimeMillis()}.pdf")
        pdfRef.putFile(pdfUri)
            .addOnSuccessListener {
                pdfRef.downloadUrl.addOnSuccessListener { uri ->
                    savePdfLinkToDatabase(uri.toString(), onSuccess, onFailure)
                }
            }
            .addOnFailureListener { e -> onFailure(e) }
    }

    private fun savePdfLinkToDatabase(link: String, onSuccess: (String) -> Unit, onFailure: (Exception) -> Unit) {
        databaseRef.push().setValue(link)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onSuccess(link)
                } else {
                    onFailure(Exception("Failed to save link"))
                }
            }
    }

    fun fetchNewsletters(onSuccess: (List<String>) -> Unit, onFailure: (Exception) -> Unit) {
        val newslettersList = mutableListOf<String>()
        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                newslettersList.clear()
                for (newsletterSnapshot in snapshot.children) {
                    val link = newsletterSnapshot.getValue(String::class.java)
                    link?.let { newslettersList.add(it) }
                }
                // Call onSuccess with the updated list
                onSuccess(newslettersList)
            }

            override fun onCancelled(error: DatabaseError) {
                // Call onFailure with an exception message
                onFailure(Exception("Failed to read newsletters: ${error.message}"))
            }
        })
    }

}
//===================================END OF CLASS===========================================


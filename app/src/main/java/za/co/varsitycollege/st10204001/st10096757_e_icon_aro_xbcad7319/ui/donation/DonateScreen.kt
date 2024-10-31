package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.donation

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ListView
import androidx.navigation.fragment.findNavController
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.MarkerOptions
import com.google.type.LatLng
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.NestedScrollView
import com.google.firebase.auth.FirebaseAuth
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.firebase.FirebaseHelper
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering.VolunteerApplicationAdapter
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering.VolunteerInfo
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.volunteering.VolunteerListAdapter


class DonateScreen : Fragment(), OnMapReadyCallback {

    private lateinit var map: GoogleMap
    private lateinit var collectionFormButton: Button
    private lateinit var listView: ListView
    private lateinit var sharedPreferences: SharedPreferences


    private lateinit var donationFormListView: ListView

    private lateinit var donationListTextView: TextView
    private lateinit var donationListView: ListView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_donate_screen, container, false)
        sharedPreferences =
            requireContext().getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        applyThemeToAllViews(view)

        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        donationFormListView = view.findViewById(R.id.donation_form_listView)
        donationListTextView = view.findViewById(R.id.donation_list_textView)
        donationListView = view.findViewById(R.id.donation_list_listView)

        // Initialize buttons
        setupButtons(view)
        loadDonationApplications(view)

        // Check user role
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            val userEmail = FirebaseAuth.getInstance().currentUser?.email
            if (userEmail != null) {
                FirebaseHelper(requireContext()).checkUserRole(userEmail) { role ->
                    if (role == "employee") {
                        // Show TextView and ListView for employees
                        donationListTextView.visibility = View.VISIBLE
                        donationListView.visibility = View.VISIBLE
                        setupDonationListView(view) // Set up the ListView for employees
                    } else {
                        // Hide TextView and ListView for non-employees
                        donationListTextView.visibility = View.GONE
                        donationListView.visibility = View.GONE
                    }
                }
            }
        } else {
            // User not logged in
            donationListTextView.visibility = View.GONE
            donationListView.visibility = View.GONE
        }
        // Reference to the correct ListView using the view parameter
        //listView = view.findViewById(R.id.donation_form_listView)


        // Retrieve volunteers from Firebase
        /*FirebaseHelper(requireContext()).getVolunteers({ volunteers ->
            adapter = DonationAdapter(requireContext(), volunteers)
            listView.adapter = adapter
        }, { error ->
            Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
        })
        val dummyVolunteers = listOf(
            VolunteerInfo("John", "Doe", "Approved", System.currentTimeMillis().toString()),
            VolunteerInfo("Jane", "Smith", "Pending", System.currentTimeMillis().toString())
        )

        adapter = VolunteerInfoAdapter(requireContext(), dummyVolunteers)
        listView.adapter = adapter*/


        return view
    }

    private fun loadDonationApplications(view: View) {
        val firebaseHelper = FirebaseHelper(requireContext())
        val currentUser = FirebaseAuth.getInstance().currentUser

        if (currentUser != null) {
            val email = currentUser.email
            Log.d("DonateScreen", "Current user email: $email")

            if (email != null) {
                firebaseHelper.checkUserRole(email) { role ->
                    Log.d("DonateScreen", "Received role: $role")

                    if (role == null) {
                        // If role is not found, automatically add as client
                        firebaseHelper.addUserRole(email, "client") { success ->
                            if (success) {
                                // Retry loading donations after adding role
                                loadDonationApplications(view)
                            } else {
                                Toast.makeText(
                                    requireContext(),
                                    "Error: Could not set user role",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    } else {
                        // Continue with existing logic for loading donations
                        firebaseHelper.getDonationApplications(
                            currentUser.uid,
                            role,
                            { applications ->
                                if (applications.isEmpty()) {
                                    view.findViewById<TextView>(R.id.empty_state_text)?.apply {
                                        visibility = View.VISIBLE
                                        text =
                                            "No donations found. Create a new donation using the button below."
                                    }
                                    view.findViewById<ListView>(R.id.donation_form_listView)?.visibility =
                                        View.GONE
                                } else {
                                    view.findViewById<TextView>(R.id.empty_state_text)?.visibility =
                                        View.GONE
                                    val listView =
                                        view.findViewById<ListView>(R.id.donation_form_listView)
                                    listView?.visibility = View.VISIBLE
                                    val adapter =
                                        DonationAdapter(requireContext(), applications, role)
                                    listView?.adapter = adapter
                                }
                            },
                            { error ->
                                Toast.makeText(
                                    requireContext(),
                                    "Error: $error",
                                    Toast.LENGTH_SHORT
                                ).show()
                            })
                    }
                }
            } else {
                Toast.makeText(
                    requireContext(),
                    "Error: User email not found",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
        }
    }

    // Method to change the background and text colour
    private fun applyThemeToAllViews(view: View) {
        val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
        val textColor = if (isDarkModeOn) R.color.white else R.color.black
        val nestedScrollViewColor = if (isDarkModeOn) R.drawable.round_corners_ver_2_dark else R.drawable.round_corners_ver_2
        traverseAndApplyTheme(view, textColor, nestedScrollViewColor)
    }

    private fun traverseAndApplyTheme(
        view: View,
        textColorResId: Int,
        linearLayoutColorResId: Int
    ) {
        if (view is TextView) {
            view.setTextColor(resources.getColor(textColorResId, null))
        }
        if (view is NestedScrollView && view.id == R.id.donateMidLayout) {
            view.setBackgroundResource(linearLayoutColorResId)
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                traverseAndApplyTheme(view.getChildAt(i), textColorResId, linearLayoutColorResId)
            }
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap

        // Add a marker at a specific location (e.g., a donation center) and move the camera
        val donationCenterLocation = com.google.android.gms.maps.model.LatLng(
            -34.0346,
            18.5285
            //-34.0,
            //151.0
        ) // Replace with your desired location
        map.addMarker(MarkerOptions().position(donationCenterLocation).title("Donation Center"))
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(donationCenterLocation, 15f)) // Zoom level can be adjusted
    }

    private fun setupButtons(view: View) {
        collectionFormButton = view.findViewById(R.id.collection_form_button)
        listView = view.findViewById(R.id.donation_form_listView)


        collectionFormButton.setOnClickListener {
            findNavController().navigate(R.id.action_donateScreen_to_donationForm)
        }

        donationFormListView.setOnItemClickListener { parent, view, position, id ->
            val donation = donationFormListView.adapter.getItem(position) as DonationApplicationData
            val bundle = Bundle().apply {
                putString("firstName", donation.firstName)
                putString("lastName", donation.lastName)
                putString("email", donation.email)
                putString("phoneNumber", donation.phoneNumber)
                putString("whatDonate", donation.donationItem)
                putString("needPickup", donation.pickUpAssistance)
                putString("whereDonate", donation.whereDonate)
                putString("streetAddress", donation.streetAddress)
                putString("suburb", donation.suburb)
                putString("applicationId", donation.applicationId)
                putString("status", donation.status)
                putString("clientId", donation.clientId)
                putString("imageUrl", donation.imageUrl)

            }
            findNavController().navigate(R.id.action_donateScreen_to_donationReview, bundle)
            //findNavController().navigate(R.id.action_donateScreen_to_donationReview)
        }
    }

    private fun setupDonationListView(view: View) {
        val donationListView = view.findViewById<ListView>(R.id.donation_list_listView)
        val firebaseHelper = FirebaseHelper(requireContext())

        // Check user role
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            firebaseHelper.checkUserRole(FirebaseAuth.getInstance().currentUser?.email!!) { role ->
                if (role == "employee") {
                    // Fetch approved applications
                    firebaseHelper.getApprovedDonation(
                        onSuccess = { applications ->
                            // Set up the custom adapter for ListView
                            val adapter = DonationListAdapter(requireContext(), applications)
                            donationListView.adapter = adapter
                            donationListView.visibility = View.VISIBLE
                        },
                        onFailure = { errorMessage ->
                            Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
                        }
                    )
                } else {
                    donationListView.visibility = View.GONE
                }
            }
        } else {
            donationListView.visibility = View.GONE
        }
    }
}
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

import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class DonateScreen : Fragment(), OnMapReadyCallback {

    private lateinit var map: GoogleMap
    private lateinit var collectionFormButton: Button
    private lateinit var listView: ListView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_donate_screen, container, false)

        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        // Initialize buttons
        setupButtons(view)

        return view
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
    }

}
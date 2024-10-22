package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.clinics

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.navigation.fragment.findNavController
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class ClinicMap : Fragment(), OnMapReadyCallback {

    private lateinit var googleMap: GoogleMap
    private lateinit var backButton: ImageButton

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_clinic_map, container, false)

        // Initialize the map fragment
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        setupClickListeners(view)

        return view
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        // Get the location passed via arguments (optional)
        val lat = arguments?.getDouble("latitude") ?: 0.0
        val lng = arguments?.getDouble("longitude") ?: 0.0
        val location = LatLng(lat, lng)

        // Check if the location is valid
        if (lat != 0.0 && lng != 0.0) {
            googleMap.addMarker(MarkerOptions().position(location).title("Clinic Location"))
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 15f))
        } else {
            Log.d("ClinicMap", "Invalid latitude or longitude.")
        }
    }

    //Method for onClickListeners for Buttons
    private fun setupClickListeners(view: View) {

        // Initialize views and Firebase
        backButton = view.findViewById(R.id.imageBtnBack)

        // Navigate back on clicking the back button
        backButton.setOnClickListener {
            findNavController().popBackStack() // Navigate back in the fragment stack
        }

    }

}
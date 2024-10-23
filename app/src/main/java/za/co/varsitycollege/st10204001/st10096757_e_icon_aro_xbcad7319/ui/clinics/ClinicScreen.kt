package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.clinics

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import android.content.Context
import android.content.SharedPreferences
import android.widget.CalendarView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.MapActivity

class ClinicScreen : Fragment() {
    private lateinit var sharedPreferences: SharedPreferences
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {

        // Inflate the layout for this fragment
        val rootView = inflater.inflate(R.layout.fragment_clinic_screen, container, false)
        sharedPreferences = requireContext().getSharedPreferences("themePrefs", Context.MODE_PRIVATE)
        applyThemeToAllViews(view)
        // Initialize ListView
        val clinicListView: ListView = rootView.findViewById(R.id.listViewClinics)

        // Sample data for clinics
        val clinics = listOf(
            Clinic("Topcor Clinic", "Sithandatu & new Eisleben Rd\nClose to the high school.", "079 672 6080", "Monday 10:00 - 11:00\nWednesday 10:00 - 11:00"),
            Clinic("Nyanga Mau Mau Clinic", "Corner Sinthandathu & Qumbu Rd, Nyanga\nBy Cala Dairy", "079 672 6080", "Monday 11:30 - 12:30\nWednesday 11:30 - 12:30"),
            Clinic("KTC Clinic", "Cnr Mjodo & Ntamo Street, Nyanga\nAt the community hall", "079 672 6080", "Monday 14:00 - 15:00\nWednesday 14:00 - 15:00"),
            Clinic("Siyahala Clinic", "Emithini Fruit & Veg stand, opposite mechanics", "079 672 6080", "Tuesday 10:00 - 11:00\nThursday 10:00 - 11:00"),
            Clinic("Philippi Clinic", "Sinqolamthi Street\nAt Inzame Zabantu Clinic", "079 672 6080", "Tuesday 11:30 - 12:30\nThursday 11:30 - 12:30"),
            Clinic("Gugulethu", "Cnr NY2 & NY3\nBehind SASSA", "079 672 6080", "Tuesday 14:00 - 15:00\nThursday 14:00 - 15:00"),

            Clinic("Samora Clinic", "Oliver Tambo dr\nNext to library, Samora", "060 771 8889", "Monday 10:00 - 11:00\nWednesday 10:00 - 11:00"),
            Clinic("Mfuleni", "O'nqubeloni Str\nNext to the hostel/flat", "060 771 8889", "Monday 11:30 - 12:30\nWednesday 11:30 - 12:30"),
            Clinic("Leiden Clinic", "Corner of Hindle Road & Delft Main Road\nOpposite McDonald's", "060 771 8889", "Monday 14:00 - 15:00\nWednesday 14:00 - 15:00"),
            Clinic("Malibu Village Clinic", "London Way\nOpposite Cafe/Tuck shop, Malibu Village", "060 771 8889", "Tuesday 10:00 - 11:00\nThursday 10:00 - 11:00"),
            Clinic("Wesbank Clinic", "7 Silversands Rd, Vogelvlei", "060 771 8889", "Tuesday 11:30 - 12:30\nThursday 11:30 - 12:30"),
            Clinic("Delft South Clinic", "C/O Delft Main & Welwitschia Rd\nBy the library opposite GOAL", "060 771 8889", "Tuesday 14:00 - 15:00\nThursday 14:00 - 15:00")
        )

        // Set up the adapter
        val adapter = ClinicAdapter(requireContext(), clinics)
        clinicListView.adapter = adapter

        // Added Manneng
        val latLngMap = mapOf(
            "Topcor Clinic" to Pair(-33.965, 18.554),
            "Nyanga Mau Mau Clinic" to Pair(-33.983, 18.587),
            "KTC Clinic" to Pair(-33.978, 18.575),
            "Siyahala Clinic" to Pair(-33.971, 18.578),
            "Philippi Clinic" to Pair(-34.005, 18.583),
            "Gugulethu" to Pair(-33.960, 18.574),
            "Samora Clinic" to Pair(-33.985, 18.573),
            "Mfuleni" to Pair(-33.960, 18.677),
            "Leiden Clinic" to Pair(-33.964, 18.681),
            "Malibu Village Clinic" to Pair(-33.976, 18.646),
            "Wesbank Clinic" to Pair(-33.951, 18.623),
            "Delft South Clinic" to Pair(-33.972, 18.630)
        )

        // Handle clinic item clicks to open Google Map
        clinicListView.setOnItemClickListener { _, _, position, _ ->
            val selectedClinic = clinics[position]
            val clinicLocation = latLngMap[selectedClinic.name]

            // Start the MapActivity with the clinic's location
            clinicLocation?.let {
                val intent = Intent(requireContext(), MapActivity::class.java).apply {
                    putExtra("LATITUDE", it.first)
                    putExtra("LONGITUDE", it.second)
                }
                startActivity(intent)
            }
        }
        // END:added Manneng

        return rootView
    }

    private fun applyThemeToAllViews(view: View?) {
        view?.let {
            val isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false)
            val textColorResId = if (isDarkModeOn) R.color.white else R.color.black
            val bgColorResId = if (isDarkModeOn) R.color.dark_grey else R.color.white
            val listViewBgColorResId = if (isDarkModeOn) R.color.dark_grey else R.color.black

            traverseAndApplyTheme(it, textColorResId, bgColorResId, listViewBgColorResId)
        }
    }

    private fun traverseAndApplyTheme(view: View?, textColorResId: Int, bgColorResId: Int, listViewBgColorResId: Int) {
        view?.let {
            if (it is TextView) {
                it.setTextColor(resources.getColor(textColorResId, null))
            }
            if (it is LinearLayout || it is RelativeLayout) { // Handling RelativeLayout here
                it.setBackgroundColor(resources.getColor(bgColorResId, null))
            }
            if (it is ListView) {
                it.setBackgroundColor(resources.getColor(listViewBgColorResId, null))
            }
            if (it is ViewGroup) {
                for (i in 0 until it.childCount) {
                    traverseAndApplyTheme(it.getChildAt(i), textColorResId, bgColorResId, listViewBgColorResId)
                }
            }
        }
    }
        }

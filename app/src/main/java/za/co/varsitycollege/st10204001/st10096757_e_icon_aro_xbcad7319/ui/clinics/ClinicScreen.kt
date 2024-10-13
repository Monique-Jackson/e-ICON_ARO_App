package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.clinics

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class ClinicScreen : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {

        // Inflate the layout for this fragment
        val rootView = inflater.inflate(R.layout.fragment_clinic_screen, container, false)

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

        return rootView
    }
}
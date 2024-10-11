package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.clinics

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R
// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
//private const val ARG_PARAM1 = "param1"
//private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [ClinicScreen.newInstance] factory method to
 * create an instance of this fragment.
 */
class ClinicScreen : Fragment() {
    // TODO: Rename and change types of parameters
    //private var param1: String? = null
    //private var param2: String? = null

    /*override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }*/

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        //return inflater.inflate(R.layout.fragment_clinic_screen, container, false)
        // Inflate the layout for this fragment
        val rootView = inflater.inflate(R.layout.fragment_clinic_screen, container, false)

        // Initialize ListView
        val clinicListView: ListView = rootView.findViewById(R.id.listViewClinics)

        // Sample data for clinics
        val clinics = listOf(
            Clinic("Topcor Clinic", "Sithandatu and new Eisleben Rd", "079 672 6080", "Monday 10:00 - 11:00\nWednesday 10:00 - 11:00"),
            Clinic("Health Clinic", "Main Rd, Cape Town", "021 123 4567", "Tuesday 09:00 - 12:00\nThursday 14:00 - 16:00")
        )

        // Set up the adapter
        val adapter = ClinicAdapter(requireContext(), clinics)
        clinicListView.adapter = adapter

        return rootView
    }

    /*companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment ClinicScreen.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic fun newInstance(param1: String, param2: String) =
                ClinicScreen().apply {
                    arguments = Bundle().apply {
                        putString(ARG_PARAM1, param1)
                        putString(ARG_PARAM2, param2)
                    }
                }
    }*/
}
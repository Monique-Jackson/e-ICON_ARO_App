package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.clinics

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class ClinicAdapter(private val context: Context, private val clinics: List<Clinic>) : BaseAdapter() {

    override fun getCount(): Int = clinics.size

    override fun getItem(position: Int): Clinic = clinics[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_clinic, parent, false)

        val clinic = getItem(position)

        // Find views and set values
        val clinicName: TextView = view.findViewById(R.id.lblClinicName)
        val clinicAddress: TextView = view.findViewById(R.id.lblClinicAddress)
        val clinicNumber: TextView = view.findViewById(R.id.lblClinicNumber)
        val clinicHours: TextView = view.findViewById(R.id.lblClinicHours)

        clinicName.text = clinic.name
        clinicAddress.text = clinic.address
        clinicNumber.text = clinic.number
        clinicHours.text = clinic.hours

        return view
    }
}

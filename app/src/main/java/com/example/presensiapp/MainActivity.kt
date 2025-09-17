package com.example.presensiapp

import android.annotation.SuppressLint
import android.app.Dialog
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import com.example.presensiapp.databinding.ActivityMainBinding
import com.example.presensiapp.databinding.DialogExitBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var selectedStatus = ""
    private var sickReason = ""

    private val statusOptions = arrayOf(
        "Hadir tepat waktu",
        "Sakit",
        "Terlambat",
        "Izin"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinner()
        setupSubmitButton()
        setupExitButton()
    }

    private fun setupSpinner() {
        with(binding) {
            val adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_item,
                statusOptions
            )
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerStatus.adapter = adapter

            spinnerStatus.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                    selectedStatus = statusOptions[position]

                    if (selectedStatus == "Sakit") {
                        etKeteranganSakit.visibility = View.VISIBLE
                        etKeteranganSakit.hint = "Keterangan"
                    } else {
                        etKeteranganSakit.visibility = View.GONE
                        etKeteranganSakit.text.clear() // Clear the text when hidden
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>) {
                    // Do nothing
                }
            }
        }
    }

    @SuppressLint("DefaultLocale")
    private fun setupSubmitButton() {
        binding.btnSubmit.setOnClickListener {
            val datePicker = binding.tanggalHadir
            val selectedDate = "${datePicker.dayOfMonth}/${datePicker.month + 1}/${datePicker.year}"

            val timePicker = binding.timeHadir
            val selectedTime = String.format("%02d:%02d", timePicker.hour, timePicker.minute)

            var message = ""
            if (selectedStatus == "Sakit") {
                sickReason = binding.etKeteranganSakit.text.toString()
                message = if (sickReason.isNotEmpty()) {
                    "Tanggal: $selectedDate Jam: $selectedTime Status: $selectedStatus Keterangan: $sickReason"
                } else {
                    "Tanggal: $selectedDate Jam: $selectedTime Status: $selectedStatus (Keterangan kosong)"
                }
            } else {
                message = "Tanggal: $selectedDate Jam: $selectedTime Status: $selectedStatus"
            }

            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }

    private fun setupExitButton() {
        binding.btnExit.setOnClickListener {
            val dialog = DialogExit()
            dialog.show(supportFragmentManager, "dialogExit")
        }
    }
}

// Custom Dialog Fragment untuk Exit
class DialogExit : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireActivity())
        val inflater = requireActivity().layoutInflater
        val binding = DialogExitBinding.inflate(inflater)

        with(binding) {
            btnYes.setOnClickListener {
                requireActivity().finish()
            }

            btnNo.setOnClickListener {
                dismiss()
            }
        }

        builder.setView(binding.root)
        return builder.create()
    }
}
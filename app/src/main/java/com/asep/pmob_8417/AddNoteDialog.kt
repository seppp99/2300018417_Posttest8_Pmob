package com.asep.pmob_8417

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.asep.pmob_8417.databinding.UploadDialogBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddNoteDialog(
    private val context: Context,
    private val notesRef: DatabaseReference,
    private val existingNote: Note? = null
) {
    private val isEditMode = existingNote != null

    fun show() {
        val binding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        // Isi data jika Edit Mode
        if (isEditMode && existingNote != null) {
            binding.etTitle.setText(existingNote.title)
            binding.etDescription.setText(existingNote.description)
            binding.etDeadline.setText(existingNote.deadline)
        }

        // Setup DatePicker dengan Validasi MinDate
        binding.etDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePickerDialog = DatePickerDialog(
                context,
                { _, year, month, day ->
                    val selectedCal = Calendar.getInstance()
                    selectedCal.set(year, month, day)
                    val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    binding.etDeadline.setText(format.format(selectedCal.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            // FITUR PENTING: Mencegah pemilihan tanggal yang sudah lewat
            datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
            datePickerDialog.show()
        }

        val titleText = if (isEditMode) "Edit Tugas" else "Tambah Tugas"
        val btnText = if (isEditMode) "SIMPAN" else "TAMBAH"

        MaterialAlertDialogBuilder(context)
            .setTitle(titleText)
            .setView(binding.root)
            .setPositiveButton(btnText) { _, _ ->
                val title = binding.etTitle.text.toString().trim()
                val desc = binding.etDescription.text.toString().trim()
                val deadline = binding.etDeadline.text.toString().trim()

                if (title.isEmpty() || deadline.isEmpty()) {
                    Toast.makeText(context, "Judul dan Deadline wajib diisi!", Toast.LENGTH_SHORT).show()
                } else {
                    saveOrUpdate(title, desc, deadline)
                }
            }
            .setNegativeButton("BATAL") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun saveOrUpdate(title: String, desc: String, deadline: String) {
        if (isEditMode && existingNote?.id != null) {
            // Update
            val updates = mapOf(
                "title" to title,
                "description" to desc,
                "deadline" to deadline
            )
            notesRef.child(existingNote.id!!).updateChildren(updates)
                .addOnSuccessListener { Toast.makeText(context, "Diupdate!", Toast.LENGTH_SHORT).show() }
        } else {
            // Add Baru
            val newNoteMap = mapOf(
                "title" to title,
                "description" to desc,
                "deadline" to deadline,
                "isCompleted" to false
            )
            notesRef.push().setValue(newNoteMap)
                .addOnSuccessListener { Toast.makeText(context, "Tugas ditambah!", Toast.LENGTH_SHORT).show() }
        }
    }
}
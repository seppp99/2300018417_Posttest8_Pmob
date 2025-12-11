package com.asep.pmob_8417

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.SimpleItemAnimator
import com.asep.pmob_8417.databinding.ActivityMainBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity(), OnNoteClickListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var notesRef: DatabaseReference
    private val noteAdapter = NoteAdapter(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        } catch (e: Exception) {
            Log.w("MainActivity", "Persistence already enabled")
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 2. SETUP RECYCLERVIEW
        binding.rvBooks.layoutManager = LinearLayoutManager(this)

        (binding.rvBooks.itemAnimator as? SimpleItemAnimator)?.supportsChangeAnimations = false

        // Pasang adapter ke RecyclerView
        binding.rvBooks.adapter = noteAdapter

        // 3. SETUP FIREBASE
        notesRef = FirebaseDatabase.getInstance().getReference("notes")
        notesRef.keepSynced(true) // Sync background agar data tetap update

        fetchData()
        setupAddButton()
    }

    private fun fetchData() {
        // Tampilkan Loading Bar saat pertama kali ambil data
        binding.progressBar.visibility = View.VISIBLE

        notesRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val noteList = mutableListOf<Note>()

                // Ambil data dari Firebase
                for (data in snapshot.children) {
                    try {
                        val note = data.getValue(Note::class.java)
                        note?.id = data.key
                        // Pastikan status isCompleted terbaca dari Firebase
                        note?.let { noteList.add(it) }
                    } catch (e: Exception) {
                        Log.e("MainActivity", "Error parsing: ${e.message}")
                    }
                }

                val sortedList = noteList.sortedBy { it.isCompleted }

                noteAdapter.submitList(sortedList.toList())

                // Sembunyikan Loading setelah data muncul
                binding.progressBar.visibility = View.GONE
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                binding.progressBar.visibility = View.GONE
            }
        })
    }

    private fun setupAddButton() {
        binding.fabAddBooks.setOnClickListener {
            AddNoteDialog(this, notesRef).show()
        }
    }


    override fun onItemClick(note: Note, position: Int) {
        AddNoteDialog(this, notesRef, note).show()
    }

    // Hapus Data (Klik Sampah)
    override fun onDeleteClick(note: Note, position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Tugas")
            .setMessage("Yakin hapus '${note.title}'?")
            .setPositiveButton("Hapus") { _, _ ->
                note.id?.let {
                    notesRef.child(it).removeValue()
                        .addOnSuccessListener { Toast.makeText(this, "Terhapus", Toast.LENGTH_SHORT).show() }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // Checkbox Klik (Simpan status ke Firebase)
    override fun onCheckBoxClick(note: Note, isChecked: Boolean) {
        val noteId = note.id
        if (noteId != null) {
            notesRef.child(noteId).child("isCompleted").setValue(isChecked)
        }
    }
}
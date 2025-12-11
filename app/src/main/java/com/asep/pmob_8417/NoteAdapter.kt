package com.asep.pmob_8417

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.asep.pmob_8417.databinding.ItemNoteBinding

interface OnNoteClickListener {
    fun onDeleteClick(note: Note, position: Int)
    fun onItemClick(note: Note, position: Int)
    fun onCheckBoxClick(note: Note, isChecked: Boolean)
}

class NoteAdapter(
    private val listener: OnNoteClickListener
) : ListAdapter<Note, NoteAdapter.NoteViewHolder>(NoteDiffCallback()) {

    // DiffUtil untuk membandingkan data (Mencegah reset massal)
    class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem == newItem
        }
    }

    inner class NoteViewHolder(private val binding: ItemNoteBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(note: Note) {
            binding.tvTitle.text = note.title
            binding.tvDescription.text = note.description
            binding.tvDeadline.text = note.deadline

            // 1. Reset Listener agar tidak bentrok
            binding.cbComplete.setOnCheckedChangeListener(null)
            binding.cbComplete.setOnClickListener(null)

            // 2. Set status awal
            binding.cbComplete.isChecked = note.isCompleted

            // 3. Terapkan Warna & Coretan Awal (Saat aplikasi dibuka)
            updateCardView(note.isCompleted, bindingAdapterPosition)

            // 4. Listener Klik Checkbox
            binding.cbComplete.setOnClickListener {
                val isChecked = binding.cbComplete.isChecked


                // Langsung ubah warna & coretan SAAT DIKLIK (Visual Instant)
                if (bindingAdapterPosition != RecyclerView.NO_POSITION) {
                    updateCardView(isChecked, bindingAdapterPosition)
                }

                // Kirim perubahan ke MainActivity -> Firebase
                listener.onCheckBoxClick(note, isChecked)
            }

            // Listener Klik Card (Edit)
            binding.root.setOnClickListener {
                if (bindingAdapterPosition != RecyclerView.NO_POSITION) {
                    listener.onItemClick(note, bindingAdapterPosition)
                }
            }

            // Listener Klik Delete
            binding.ivDelete.setOnClickListener {
                if (bindingAdapterPosition != RecyclerView.NO_POSITION) {
                    listener.onDeleteClick(note, bindingAdapterPosition)
                }
            }
        }

        // Fungsi logika visual
        private fun updateCardView(isCompleted: Boolean, position: Int) {
            if (isCompleted) {
                // === KONDISI SELESAI ===
                // Warna Abu Gelap
                binding.cardViewNote.setCardBackgroundColor(Color.parseColor("#212121"))

                // Warna Teks Redup
                binding.tvTitle.setTextColor(Color.parseColor("#616161"))
                binding.tvDescription.setTextColor(Color.parseColor("#616161"))
                binding.tvDeadline.setTextColor(Color.parseColor("#616161"))

                // CORET JUDUL (Strike Through)
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

            } else {
                // === KONDISI BELUM SELESAI (AKTIF) ===
                // Hapus Coretan
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

                // Warna Teks Terang
                binding.tvTitle.setTextColor(Color.parseColor("#FFFFFF"))
                binding.tvDescription.setTextColor(Color.parseColor("#E0E0E0"))
                binding.tvDeadline.setTextColor(Color.parseColor("#B2DFDB"))

                // LOGIKA WARNA SELANG-SELING
                if (position % 2 == 0) {
                    // Posisi Genap -> COKLAT (#5C3740)
                    binding.cardViewNote.setCardBackgroundColor(Color.parseColor("#5C3740"))
                } else {
                    // Posisi Ganjil -> HIJAU (#344C3D)
                    binding.cardViewNote.setCardBackgroundColor(Color.parseColor("#344C3D"))
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
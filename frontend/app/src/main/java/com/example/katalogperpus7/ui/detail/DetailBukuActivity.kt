package com.example.katalogperpus7.ui.detail

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.katalogperpus7.R
import com.example.katalogperpus7.data.model.Buku
import com.example.katalogperpus7.data.session.SessionManager
import com.example.katalogperpus7.databinding.ActivityDetailBukuBinding
import com.example.katalogperpus7.ui.form.FormBukuActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class DetailBukuActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_BUKU_ID = "extra_buku_id"
    }

    private lateinit var binding: ActivityDetailBukuBinding
    private val viewModel: DetailBukuViewModel by viewModels()

    private var bukuId: Long = 0
    private var currentBuku: Buku? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBukuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        bukuId = intent.getLongExtra(EXTRA_BUKU_ID, 0L)

        setupListeners()
        observeViewModel()

        if (bukuId > 0) {
            viewModel.loadDetail(bukuId)
        } else {
            Toast.makeText(this, "ID Buku tidak valid", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        applyRoleUi()
        if (bukuId > 0) {
            viewModel.loadDetail(bukuId)
        }
    }

    /** Tombol Ubah/Hapus hanya untuk admin; pengunjung hanya melihat detail. */
    private fun applyRoleUi() {
        binding.layoutActions.visibility = if (SessionManager.isAdmin) View.VISIBLE else View.GONE
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnUbah.setOnClickListener {
            if (!SessionManager.isAdmin) return@setOnClickListener
            val intent = Intent(this, FormBukuActivity::class.java).apply {
                putExtra(FormBukuActivity.EXTRA_BUKU_ID, bukuId)
            }
            startActivity(intent)
        }

        binding.btnHapus.setOnClickListener {
            if (!SessionManager.isAdmin) return@setOnClickListener
            showDeleteConfirmationDialog()
        }
    }

    private fun showDeleteConfirmationDialog() {
        val judul = currentBuku?.judulBuku ?: "Buku ini"
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Buku")
            .setMessage("Apakah Anda yakin ingin menghapus '$judul'? Data dan sampul akan terhapus dari database.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.hapusBuku(bukuId)
            }
            .show()
    }

    private fun observeViewModel() {
        viewModel.bukuDetail.observe(this) { buku ->
            if (buku != null) {
                currentBuku = buku
                binding.tvJudulBuku.text = buku.judulBuku
                binding.tvDetailTahun.text = buku.tahunTerbit.toString()
                binding.tvDetailEksemplar.text = buku.jumlahEksemplar.toString()

                if (buku.jumlahEksemplar > 0) {
                    binding.tvDetailStatus.text = "Tersedia"
                    binding.tvDetailStatus.setTextColor(getColor(R.color.ink))
                } else {
                    binding.tvDetailStatus.text = "Habis"
                    binding.tvDetailStatus.setTextColor(getColor(R.color.orange_alert))
                }

                if (!buku.dibuatPada.isNullOrEmpty()) {
                    binding.tvDibuatPada.visibility = View.VISIBLE
                    binding.tvDibuatPada.text = "Ditambahkan: ${buku.dibuatPada}"
                } else {
                    binding.tvDibuatPada.visibility = View.GONE
                }

                if (!buku.fotoSampul.isNullOrEmpty()) {
                    binding.layoutCoverFallback.visibility = View.GONE
                    binding.imgBigSampul.visibility = View.VISIBLE
                    Glide.with(this)
                        .load(buku.fotoSampul)
                        .placeholder(R.drawable.bg_cover_placeholder)
                        .centerCrop()
                        .into(binding.imgBigSampul)
                } else {
                    binding.layoutCoverFallback.visibility = View.VISIBLE
                    binding.imgBigSampul.visibility = View.GONE
                }
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.layoutLoading.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.isDeleting.observe(this) { isDeleting ->
            binding.layoutLoading.visibility = if (isDeleting) View.VISIBLE else View.GONE
            binding.btnHapus.isEnabled = !isDeleting
            binding.btnUbah.isEnabled = !isDeleting
        }

        viewModel.errorMessage.observe(this) { msg ->
            if (!msg.isNullOrEmpty()) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.deleteSuccess.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "Buku berhasil dihapus!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}

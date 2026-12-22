package com.example.katalogperpus7.ui.form

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.bumptech.glide.Glide
import com.example.katalogperpus7.R
import com.example.katalogperpus7.data.session.SessionManager
import com.example.katalogperpus7.databinding.ActivityFormBukuBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File
import java.io.FileOutputStream

class FormBukuActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_BUKU_ID = "extra_buku_id"
    }

    private lateinit var binding: ActivityFormBukuBinding
    private val viewModel: FormBukuViewModel by viewModels()

    private var currentStok: Int = 1
    private var photoUri: Uri? = null

    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && viewModel.capturedPhotoFile != null) {
            displayPhotoPreview(viewModel.capturedPhotoFile)
        }
    }

    private val selectGalleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            handleGalleryUri(uri)
        }
    }

    private val requestCameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchCamera()
        } else {
            Toast.makeText(this, "Izin kamera diperlukan untuk mengambil foto sampul", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Form tambah/ubah khusus admin.
        if (!SessionManager.isAdmin) {
            Toast.makeText(this, "Fitur ini hanya untuk admin", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding = ActivityFormBukuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val bukuId = intent.getLongExtra(EXTRA_BUKU_ID, 0L)
        if (bukuId > 0) {
            viewModel.loadBukuDetail(bukuId)
        }

        setupUI()
        setupListeners()
        observeViewModel()
    }

    private fun setupUI() {
        updateStokDisplay()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.cardFoto.setOnClickListener {
            showImageSourceDialog()
        }

        binding.btnFotoUlang.setOnClickListener {
            showImageSourceDialog()
        }

        binding.btnMinus.setOnClickListener {
            if (currentStok > 0) {
                currentStok--
                updateStokDisplay()
            }
        }

        binding.btnPlus.setOnClickListener {
            currentStok++
            updateStokDisplay()
        }

        binding.btnSimpan.setOnClickListener {
            val judul = binding.etJudul.text.toString()
            val tahunStr = binding.etTahun.text.toString()
            viewModel.validateAndSave(this, judul, tahunStr, currentStok)
        }
    }

    private fun showImageSourceDialog() {
        val options = arrayOf("Ambil Foto (Kamera)", "Pilih dari Galeri")
        MaterialAlertDialogBuilder(this)
            .setTitle("Pilih Sumber Foto Sampul")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openCamera()
                    1 -> openGallery()
                }
            }
            .show()
    }

    private fun openGallery() {
        selectGalleryLauncher.launch("image/*")
    }

    private fun handleGalleryUri(uri: Uri) {
        try {
            val tempFile = File.createTempFile("sampul_gallery_", ".jpg", cacheDir)
            contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(tempFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            viewModel.capturedPhotoFile = tempFile
            displayPhotoPreview(tempFile)
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal mengambil foto dari galeri: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCamera()
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchCamera() {
        try {
            val photoFile = File.createTempFile("sampul_", ".jpg", cacheDir)
            viewModel.capturedPhotoFile = photoFile
            val uri = FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.fileprovider",
                photoFile
            )
            photoUri = uri
            takePictureLauncher.launch(uri)
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal membuka kamera: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun displayPhotoPreview(file: File?) {
        if (file == null || !file.exists()) return
        binding.layoutPlaceholder.visibility = View.GONE
        binding.imgPreview.visibility = View.VISIBLE
        binding.btnFotoUlang.visibility = View.VISIBLE

        Glide.with(this)
            .load(file)
            .centerCrop()
            .into(binding.imgPreview)
    }

    private fun updateStokDisplay() {
        binding.tvStok.text = currentStok.toString()
    }

    private fun observeViewModel() {
        viewModel.bukuDetail.observe(this) { buku ->
            if (buku != null) {
                binding.tvTitle.text = "Ubah Buku"
                binding.btnSimpan.text = "Perbarui Buku"
                binding.etJudul.setText(buku.judulBuku)
                binding.etTahun.setText(buku.tahunTerbit.toString())
                currentStok = buku.jumlahEksemplar
                updateStokDisplay()

                if (!buku.fotoSampul.isNullOrEmpty()) {
                    binding.layoutPlaceholder.visibility = View.GONE
                    binding.imgPreview.visibility = View.VISIBLE
                    binding.btnFotoUlang.visibility = View.VISIBLE
                    Glide.with(this)
                        .load(buku.fotoSampul)
                        .placeholder(R.drawable.bg_cover_placeholder)
                        .centerCrop()
                        .into(binding.imgPreview)
                }
            }
        }

        viewModel.validationError.observe(this) { error ->
            if (error != null) {
                if (error.judulError != null) {
                    binding.tvErrorJudul.visibility = View.VISIBLE
                    binding.tvErrorJudul.text = error.judulError
                } else {
                    binding.tvErrorJudul.visibility = View.GONE
                }

                if (error.tahunError != null) {
                    binding.tvErrorTahun.visibility = View.VISIBLE
                    binding.tvErrorTahun.text = error.tahunError
                } else {
                    binding.tvErrorTahun.visibility = View.GONE
                }

                if (error.stokError != null) {
                    binding.tvErrorStok.visibility = View.VISIBLE
                    binding.tvErrorStok.text = error.stokError
                } else {
                    binding.tvErrorStok.visibility = View.GONE
                }
            } else {
                binding.tvErrorJudul.visibility = View.GONE
                binding.tvErrorTahun.visibility = View.GONE
                binding.tvErrorStok.visibility = View.GONE
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.layoutLoading.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.isSaving.observe(this) { isSaving ->
            binding.layoutLoading.visibility = if (isSaving) View.VISIBLE else View.GONE
            binding.btnSimpan.isEnabled = !isSaving
        }

        viewModel.errorMessage.observe(this) { msg ->
            if (!msg.isNullOrEmpty()) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.saveSuccess.observe(this) { success ->
            if (success) {
                val message = if (viewModel.isEditMode) "Buku berhasil diperbarui!" else "Buku berhasil ditambahkan!"
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            }
        }
    }
}

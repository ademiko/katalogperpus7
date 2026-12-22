package com.example.katalogperpus7.ui.main

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.katalogperpus7.R
import com.example.katalogperpus7.data.session.SessionManager
import com.example.katalogperpus7.databinding.ActivityMainBinding
import com.example.katalogperpus7.ui.detail.DetailBukuActivity
import com.example.katalogperpus7.ui.form.FormBukuActivity
import com.example.katalogperpus7.ui.login.LoginActivity
import com.example.katalogperpus7.ui.splash.SplashActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var adapter: BukuAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()
        observeViewModel()

        viewModel.loadBuku()
    }

    override fun onResume() {
        super.onResume()
        applyRoleUi()
        viewModel.loadBuku()
    }

    /** Admin: bisa tambah buku dan keluar. Pengunjung: hanya melihat, bisa pindah ke login admin. */
    private fun applyRoleUi() {
        val isAdmin = SessionManager.isAdmin
        binding.tvHeaderTitle.text = if (isAdmin) "Halo, Admin" else "Halo, Pengunjung"
        binding.tvHeaderSubtitle.text =
            if (isAdmin) "Kelola koleksi & stok buku" else "Lihat koleksi & stok buku"
        binding.btnTambah.visibility = if (isAdmin) View.VISIBLE else View.GONE
        binding.btnKeluar.text = if (isAdmin) "Keluar" else "Masuk Admin"
    }

    private fun setupRecyclerView() {
        adapter = BukuAdapter { buku ->
            val intent = Intent(this, DetailBukuActivity::class.java).apply {
                putExtra(DetailBukuActivity.EXTRA_BUKU_ID, buku.id)
            }
            startActivity(intent)
        }
        binding.rvBuku.layoutManager = LinearLayoutManager(this)
        binding.rvBuku.adapter = adapter
    }

    private fun setupListeners() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadBuku()
        }

        binding.btnTambah.setOnClickListener {
            if (!SessionManager.isAdmin) return@setOnClickListener
            val intent = Intent(this, FormBukuActivity::class.java)
            startActivity(intent)
        }

        binding.btnKeluar.setOnClickListener {
            if (SessionManager.isAdmin) {
                SessionManager.logout()
                val intent = Intent(this, SplashActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                }
                startActivity(intent)
            } else {
                startActivity(Intent(this, LoginActivity::class.java))
            }
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.onSearchQueryChanged(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnFilterSemua.setOnClickListener {
            viewModel.setFilter("SEMUA")
            updateFilterButtons("SEMUA")
        }

        binding.btnFilterTersedia.setOnClickListener {
            viewModel.setFilter("TERSEDIA")
            updateFilterButtons("TERSEDIA")
        }

        binding.btnFilterHabis.setOnClickListener {
            viewModel.setFilter("HABIS")
            updateFilterButtons("HABIS")
        }
    }

    private fun updateFilterButtons(selected: String) {
        val activeBg = ContextCompat.getColorStateList(this, R.color.ink)
        val activeText = ContextCompat.getColor(this, R.color.lime_500)
        val inactiveBg = ContextCompat.getColorStateList(this, R.color.white)
        val inactiveText = ContextCompat.getColor(this, R.color.ink)

        when (selected) {
            "SEMUA" -> {
                binding.btnFilterSemua.backgroundTintList = activeBg
                binding.btnFilterSemua.setTextColor(activeText)
                binding.btnFilterTersedia.backgroundTintList = inactiveBg
                binding.btnFilterTersedia.setTextColor(inactiveText)
                binding.btnFilterHabis.backgroundTintList = inactiveBg
                binding.btnFilterHabis.setTextColor(inactiveText)
            }
            "TERSEDIA" -> {
                binding.btnFilterSemua.backgroundTintList = inactiveBg
                binding.btnFilterSemua.setTextColor(inactiveText)
                binding.btnFilterTersedia.backgroundTintList = activeBg
                binding.btnFilterTersedia.setTextColor(activeText)
                binding.btnFilterHabis.backgroundTintList = inactiveBg
                binding.btnFilterHabis.setTextColor(inactiveText)
            }
            "HABIS" -> {
                binding.btnFilterSemua.backgroundTintList = inactiveBg
                binding.btnFilterSemua.setTextColor(inactiveText)
                binding.btnFilterTersedia.backgroundTintList = inactiveBg
                binding.btnFilterTersedia.setTextColor(inactiveText)
                binding.btnFilterHabis.backgroundTintList = activeBg
                binding.btnFilterHabis.setTextColor(activeText)
            }
        }
    }

    private fun observeViewModel() {
        viewModel.filteredList.observe(this) { list ->
            adapter.submitList(list)
            if (list.isEmpty()) {
                binding.layoutEmpty.visibility = View.VISIBLE
                if (viewModel.currentQuery.isNotBlank()) {
                    binding.tvEmptyTitle.text = "Judul Tidak Ditemukan"
                    binding.tvEmptySubtitle.text = "Tidak ada buku yang cocok dengan '${viewModel.currentQuery}'"
                } else {
                    binding.tvEmptyTitle.text = "Belum Ada Buku"
                    binding.tvEmptySubtitle.text =
                        if (SessionManager.isAdmin) "Ketuk 'Tambah Buku' untuk menambahkan koleksi baru."
                        else "Koleksi buku akan tampil di sini."
                }
            } else {
                binding.layoutEmpty.visibility = View.GONE
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.swipeRefresh.isRefreshing = false
            binding.progressBar.visibility = if (isLoading && adapter.itemCount == 0) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(this) { msg ->
            if (!msg.isNullOrEmpty()) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.totalCount.observe(this) { count ->
            binding.tvStatTotal.text = count.toString()
        }

        viewModel.tersediaCount.observe(this) { count ->
            binding.tvStatTersedia.text = count.toString()
        }

        viewModel.habisCount.observe(this) { count ->
            binding.tvStatHabis.text = count.toString()
        }
    }
}

package com.example.katalogperpus7.ui.splash

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.katalogperpus7.data.session.SessionManager
import com.example.katalogperpus7.databinding.ActivitySplashBinding
import com.example.katalogperpus7.ui.login.LoginActivity
import com.example.katalogperpus7.ui.main.MainActivity

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Sesi admin masih berlaku: langsung ke daftar buku tanpa memilih peran lagi.
        if (SessionManager.isAdmin) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnPengunjung.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        binding.btnAdmin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }
}

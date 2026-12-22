package com.example.katalogperpus7.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.katalogperpus7.databinding.ActivityLoginBinding
import com.example.katalogperpus7.ui.main.MainActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnMasuk.setOnClickListener { submit() }
        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit()
                true
            } else {
                false
            }
        }

        observeViewModel()
    }

    private fun submit() {
        viewModel.login(
            binding.etUsername.text?.toString().orEmpty(),
            binding.etPassword.text?.toString().orEmpty()
        )
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressLogin.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnMasuk.isEnabled = !isLoading
        }

        viewModel.errorMessage.observe(this) { msg ->
            if (msg.isNullOrEmpty()) {
                binding.tvLoginError.visibility = View.GONE
            } else {
                binding.tvLoginError.visibility = View.VISIBLE
                binding.tvLoginError.text = msg
            }
        }

        viewModel.loginSuccess.observe(this) { success ->
            if (success) {
                // Mulai ulang dari daftar buku sebagai admin; tombol Kembali tidak mengembalikan ke login.
                val intent = Intent(this, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                }
                startActivity(intent)
                finish()
            }
        }
    }
}

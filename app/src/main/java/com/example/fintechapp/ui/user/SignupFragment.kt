package com.example.fintechapp.ui.user

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.fintechapp.R
import com.example.fintechapp.databinding.FragmentSignupBinding
import com.example.fintechapp.util.LoginUtils
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth

class SignupFragment : Fragment(R.layout.fragment_signup) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentSignupBinding.bind(view)
        binding.btnRegister.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            if (!LoginUtils.validateEmail(email)) {
                binding.etEmail.error = getString(R.string.invalid_email)
                return@setOnClickListener
            }
            if (!LoginUtils.validatePassword(password)) {
                binding.etPassword.error = getString(R.string.invalid_password)
                return@setOnClickListener
            }
            if (password != binding.etPassword2.text.toString()) {
                binding.etPassword2.error = getString(R.string.password_mismatch)
                return@setOnClickListener
            }
            binding.btnRegister.isEnabled = false
            FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (this.view === view && !task.isSuccessful) {
                        binding.btnRegister.isEnabled = true
                        Snackbar.make(view, R.string.signup_failed, Snackbar.LENGTH_LONG).show()
                    }
                }
        }
    }
}

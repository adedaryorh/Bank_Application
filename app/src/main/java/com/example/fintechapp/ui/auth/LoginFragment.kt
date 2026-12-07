package com.example.fintechapp.ui.auth

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.fintechapp.R
import com.example.fintechapp.databinding.FragmentLoginBinding
import com.example.fintechapp.util.LoginUtils
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import androidx.navigation.fragment.findNavController

class LoginFragment : Fragment(R.layout.fragment_login) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentLoginBinding.bind(view)
        binding.btnLogin.setOnClickListener {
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
            binding.btnLogin.isEnabled = false
            FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (this.view === view && !task.isSuccessful) {
                        binding.btnLogin.isEnabled = true
                        Snackbar.make(view, R.string.login_failed, Snackbar.LENGTH_LONG).show()
                    }
                }
        }
        binding.tvForgotPassword.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            if (!LoginUtils.validateEmail(email)) {
                binding.etEmail.error = getString(R.string.invalid_email)
                return@setOnClickListener
            }

            binding.tvForgotPassword.isEnabled = false
            FirebaseAuth.getInstance().sendPasswordResetEmail(email).addOnCompleteListener { task ->
                if (this.view === view) {
                    binding.tvForgotPassword.isEnabled = true
                    val message = if (task.isSuccessful || task.exception is FirebaseAuthInvalidUserException) {
                        R.string.password_reset_requested
                    } else {
                        R.string.password_reset_failed
                    }
                    Snackbar.make(view, message, Snackbar.LENGTH_LONG).show()
                }
            }
        }
        binding.tvSignup.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_signupFragment)
        }
    }
}

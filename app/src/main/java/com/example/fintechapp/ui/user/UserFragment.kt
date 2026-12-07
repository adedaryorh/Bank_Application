package com.example.fintechapp.ui.user

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.fintechapp.R
import com.example.fintechapp.databinding.FragmentUsersBinding
import com.google.firebase.auth.FirebaseAuth

class UserFragment : Fragment(R.layout.fragment_users) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentUsersBinding.bind(view)
        val auth = FirebaseAuth.getInstance()
        binding.profileEmail.text = auth.currentUser?.email.orEmpty()
        binding.signOut.setOnClickListener { auth.signOut() }
    }
}

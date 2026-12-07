package com.example.fintechapp.ui.accounts

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.fintechapp.R
import com.example.fintechapp.databinding.FragmentAccountsBinding
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.activityViewModel

class AccountsFragment : Fragment(R.layout.fragment_accounts) {
    private val accountsViewModel: AccountsViewModel by activityViewModel()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentAccountsBinding.bind(view)
        val adapter = AccountAdapter()
        binding.accounts.adapter = adapter
        binding.transfer.isEnabled = false
        binding.transfer.setOnClickListener {
            findNavController().navigate(R.id.action_accounts_to_transfer)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                accountsViewModel.accounts.collect { result ->
                    val accounts = result.getOrDefault(emptyList())
                    adapter.submitList(accounts)
                    binding.accountsError.isVisible = result.isFailure
                    binding.transfer.isEnabled = accounts.size >= 2
                }
            }
        }
    }
}

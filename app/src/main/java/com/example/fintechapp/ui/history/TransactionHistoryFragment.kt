package com.example.fintechapp.ui.history

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.fintechapp.R
import com.example.fintechapp.databinding.FragmentTransactionHistoryBinding
import com.example.fintechapp.ui.accounts.AccountsViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.activityViewModel

class TransactionHistoryFragment : Fragment(R.layout.fragment_transaction_history) {
    private val accountsViewModel: AccountsViewModel by activityViewModel()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentTransactionHistoryBinding.bind(view)
        val adapter = TransactionAdapter()
        binding.transactions.adapter = adapter
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                accountsViewModel.history.collect { result ->
                    val transactions = result.getOrDefault(emptyList())
                    adapter.submitList(transactions)
                    binding.historyMessage.isVisible = transactions.isEmpty()
                    binding.historyMessage.setText(
                        if (result.isFailure) R.string.history_unavailable else R.string.no_transactions
                    )
                }
            }
        }
    }
}

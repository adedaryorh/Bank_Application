package com.example.fintechapp.ui.transfer

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.fintechapp.R
import com.example.fintechapp.data.model.Account
import com.example.fintechapp.databinding.FragmentTransferBinding
import com.example.fintechapp.util.displayName
import com.example.fintechapp.ui.accounts.AccountsViewModel
import com.google.android.material.snackbar.Snackbar
import java.math.BigDecimal
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.activityViewModel

class TransferFragment : Fragment(R.layout.fragment_transfer) {
    private val accountsViewModel: AccountsViewModel by activityViewModel()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentTransferBinding.bind(view)
        var accounts = emptyMap<String, Account>()
        binding.review.isEnabled = false

        childFragmentManager.setFragmentResultListener(
            TransferReviewDialogFragment.TRANSFER_COMPLETE,
            viewLifecycleOwner
        ) { _, _ ->
            binding.amount.text?.clear()
            Snackbar.make(view, R.string.transfer_completed, Snackbar.LENGTH_LONG).show()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                accountsViewModel.accounts.collect { result ->
                    accounts = result.getOrDefault(emptyList()).associateBy { it.displayName() }
                    binding.fromAccount.setAdapter(
                        ArrayAdapter(requireContext(), R.layout.item_dropdown_account, accounts.keys.toList())
                    )
                    binding.toAccount.setAdapter(
                        ArrayAdapter(requireContext(), R.layout.item_dropdown_account, accounts.keys.toList())
                    )
                    binding.review.isEnabled = accounts.size >= 2
                    if (result.isFailure) {
                        Snackbar.make(view, R.string.accounts_unavailable, Snackbar.LENGTH_LONG).show()
                    }
                }
            }
        }

        binding.review.setOnClickListener {
            binding.fromAccountLayout.error = null
            binding.toAccountLayout.error = null
            binding.amountLayout.error = null

            val source = accounts[binding.fromAccount.text.toString()] ?: run {
                binding.fromAccountLayout.error = getString(R.string.transfer_source_required)
                return@setOnClickListener
            }
            val destination = accounts[binding.toAccount.text.toString()] ?: run {
                binding.toAccountLayout.error = getString(R.string.transfer_destination_required)
                return@setOnClickListener
            }
            if (source.id == destination.id) {
                binding.toAccountLayout.error = getString(R.string.transfer_same_account)
                return@setOnClickListener
            }

            val amount = binding.amount.text.toString().replace(',', '.').toBigDecimalOrNull()
            if (amount == null || amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 2) {
                binding.amountLayout.error = getString(R.string.transfer_invalid_amount)
                return@setOnClickListener
            }
            if (amount > BigDecimal.valueOf(source.accountBalance)) {
                binding.amountLayout.error = getString(R.string.transfer_insufficient_funds)
                return@setOnClickListener
            }
            if (childFragmentManager.findFragmentByTag(REVIEW_TAG) == null) {
                TransferReviewDialogFragment.newInstance(source, destination, amount)
                    .showNow(childFragmentManager, REVIEW_TAG)
            }
        }
    }

    private companion object {
        const val REVIEW_TAG = "transfer-review"
    }
}

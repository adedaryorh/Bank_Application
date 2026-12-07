package com.example.fintechapp.ui.transfer

import android.app.Dialog
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.example.fintechapp.R
import com.example.fintechapp.data.model.Account
import com.example.fintechapp.databinding.DialogTransferConfirmationBinding
import com.example.fintechapp.util.displayName
import com.example.fintechapp.util.formatDemoAmount
import com.example.fintechapp.ui.accounts.AccountsViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import java.math.BigDecimal
import java.util.UUID
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.activityViewModel

class TransferReviewDialogFragment : DialogFragment() {
    private val accountsViewModel: AccountsViewModel by activityViewModel()
    private var confirmationRequested = false

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val args = requireArguments()
        val binding = DialogTransferConfirmationBinding.inflate(layoutInflater)
        val amount = args.getString(AMOUNT).orEmpty().toBigDecimal()
        binding.fromAccountName.text = args.getString(SOURCE_NAME)
        binding.toAccountName.text = args.getString(DESTINATION_NAME)
        binding.transferAmount.text = formatDemoAmount(amount)

        binding.cancel.setOnClickListener { dismiss() }
        binding.confirm.setOnClickListener {
            confirmationRequested = true
            binding.confirm.isEnabled = false
            binding.cancel.isEnabled = false
            isCancelable = false
            lifecycleScope.launch {
                val result = accountsViewModel.performTransfer(
                    args.getString(TRANSFER_ID).orEmpty(),
                    args.getString(SOURCE_ID).orEmpty(),
                    args.getString(DESTINATION_ID).orEmpty(),
                    amount
                )
                result.onSuccess {
                    parentFragmentManager.setFragmentResult(TRANSFER_COMPLETE, Bundle.EMPTY)
                    dismissAllowingStateLoss()
                }.onFailure {
                    confirmationRequested = false
                    Snackbar.make(binding.root, it.message ?: getString(R.string.transfer_failed), Snackbar.LENGTH_LONG).show()
                    binding.confirm.isEnabled = true
                    binding.cancel.isEnabled = true
                    isCancelable = true
                }
            }
        }
        if (savedInstanceState?.getBoolean(CONFIRMATION_REQUESTED) == true) {
            binding.confirm.post { binding.confirm.performClick() }
        }
        return MaterialAlertDialogBuilder(requireContext()).setView(binding.root).create()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(CONFIRMATION_REQUESTED, confirmationRequested)
        super.onSaveInstanceState(outState)
    }

    companion object {
        const val TRANSFER_COMPLETE = "transfer-complete"
        private const val CONFIRMATION_REQUESTED = "confirmation-requested"
        private const val TRANSFER_ID = "transfer-id"
        private const val SOURCE_ID = "source-id"
        private const val DESTINATION_ID = "destination-id"
        private const val SOURCE_NAME = "source-name"
        private const val DESTINATION_NAME = "destination-name"
        private const val AMOUNT = "amount"

        fun newInstance(source: Account, destination: Account, amount: BigDecimal) =
            TransferReviewDialogFragment().apply {
                arguments = bundleOf(
                    TRANSFER_ID to UUID.randomUUID().toString(),
                    SOURCE_ID to source.id,
                    DESTINATION_ID to destination.id,
                    SOURCE_NAME to source.displayName(),
                    DESTINATION_NAME to destination.displayName(),
                    AMOUNT to amount.toPlainString()
                )
            }
    }
}

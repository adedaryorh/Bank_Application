package com.example.fintechapp.ui.accounts

import androidx.lifecycle.ViewModel
import com.example.fintechapp.data.repository.AccountRepository
import java.math.BigDecimal
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalCoroutinesApi::class)
class AccountsViewModel(private val repository: AccountRepository) : ViewModel() {
    private val currentUserId = MutableStateFlow<String?>(null)

    val accounts = currentUserId.flatMapLatest { userId ->
        if (userId == null) flowOf(Result.success(emptyList()))
        else repository.getAccountsForUser(userId).map { Result.success(it) }.catch { emit(Result.failure(it)) }
    }

    val history = currentUserId.flatMapLatest { userId ->
        if (userId == null) flowOf(Result.success(emptyList()))
        else repository.getHistory(userId).map { Result.success(it) }.catch { emit(Result.failure(it)) }
    }

    fun setCurrentUser(userId: String?) {
        currentUserId.value = userId
    }

    suspend fun performTransfer(transferId: String, sourceId: String, destinationId: String, amount: BigDecimal) =
        currentUserId.value?.let { repository.performTransfer(it, transferId, sourceId, destinationId, amount) }
            ?: Result.failure(IllegalStateException("Sign in to transfer funds"))
}

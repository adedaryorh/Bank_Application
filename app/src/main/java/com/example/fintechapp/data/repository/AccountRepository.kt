package com.example.fintechapp.data.repository

import androidx.room.withTransaction
import com.example.fintechapp.data.local.BankDatabase
import com.example.fintechapp.data.model.Account
import com.example.fintechapp.data.model.Transaction
import java.math.BigDecimal
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

class AccountRepository(private val database: BankDatabase) {
    private val accounts = database.accountDao()
    private val transactions = database.transactionDao()

    fun getAccountsForUser(userId: String) = flow {
        database.withTransaction {
            if (!accounts.hasAccounts(userId)) {
                accounts.insertAccount(
                    Account(customerId = userId, accountHolder = "Demo", accountType = "Checking", accountBalance = 1000.0)
                )
                accounts.insertAccount(
                    Account(customerId = userId, accountHolder = "Demo", accountType = "Savings", accountBalance = 0.0)
                )
            }
        }
        emitAll(accounts.getAccountsForUser(userId))
    }

    fun getHistory(userId: String) = transactions.getHistoryForUser(userId)

    suspend fun performTransfer(
        userId: String,
        transferId: String,
        sourceId: String,
        destinationId: String,
        amount: BigDecimal
    ): Result<Transaction> {
        return try {
            require(sourceId != destinationId) { "Select two different accounts" }
            require(amount.signum() > 0 && amount.stripTrailingZeros().scale() <= 2 && amount.toDouble().isFinite()) {
                "Enter a positive amount with up to two decimal places"
            }
            val transaction = database.withTransaction {
                val source = accounts.getAccountById(sourceId)?.takeIf { it.customerId == userId }
                    ?: error("Source account is unavailable")
                val destination = accounts.getAccountById(destinationId)?.takeIf { it.customerId == userId }
                    ?: error("Destination account is unavailable")

                transactions.getTransactionById(transferId)?.let { existing ->
                    check(existing.sourceAccountId == sourceId &&
                        existing.destinationAccountId == destinationId &&
                        BigDecimal.valueOf(existing.transferAmount).compareTo(amount) == 0
                    ) { "Transfer details changed. Start a new transfer." }
                    return@withTransaction existing
                }

                val remaining = BigDecimal.valueOf(source.accountBalance).subtract(amount)
                require(remaining.signum() >= 0) { "Insufficient funds" }
                val received = BigDecimal.valueOf(destination.accountBalance).add(amount)
                check(received.toDouble().isFinite()) { "Destination balance is too large" }
                check(accounts.updateAccount(source.copy(accountBalance = remaining.toDouble())) == 1)
                check(accounts.updateAccount(destination.copy(accountBalance = received.toDouble())) == 1)

                Transaction(
                    id = transferId,
                    sourceAccountId = sourceId,
                    destinationAccountId = destinationId,
                    transferAmount = amount.toDouble()
                ).also { transactions.insertTransaction(it) }
            }
            Result.success(transaction)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

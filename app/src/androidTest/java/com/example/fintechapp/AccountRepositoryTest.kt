package com.example.fintechapp

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.fintechapp.data.local.BankDatabase
import com.example.fintechapp.data.repository.AccountRepository
import java.math.BigDecimal
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AccountRepositoryTest {
    private lateinit var database: BankDatabase
    private lateinit var repository: AccountRepository

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, BankDatabase::class.java).build()
        repository = AccountRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun repeatedConfirmationDebitsOnceAndRecordsOneTransfer() = runBlocking {
        val (checking, savings) = repository.getAccountsForUser("alice").first()

        repeat(2) {
            repository.performTransfer(
                "alice", "transfer-id", checking.id, savings.id, BigDecimal("10.13")
            ).getOrThrow()
        }

        val balances = repository.getAccountsForUser("alice").first().map { it.accountBalance }
        assertEquals(listOf(989.87, 10.13), balances)
        assertEquals(1, repository.getHistory("alice").first().size)
        assertTrue(repository.getHistory("bob").first().isEmpty())
    }

    @Test
    fun invalidTransfersLeaveBalancesAndHistoryUntouched() = runBlocking {
        val original = repository.getAccountsForUser("alice").first()
        val (checking, savings) = original
        val otherUserAccount = repository.getAccountsForUser("bob").first().first()

        assertTrue(repository.performTransfer(
            "alice", "overdraw", checking.id, savings.id, BigDecimal("1000.01")
        ).isFailure)
        assertTrue(repository.performTransfer(
            "alice", "wrong-owner", checking.id, otherUserAccount.id, BigDecimal.ONE
        ).isFailure)
        assertTrue(repository.performTransfer(
            "alice", "same-account", checking.id, checking.id, BigDecimal.ONE
        ).isFailure)
        assertTrue(repository.performTransfer(
            "alice", "fractional-kobo", checking.id, savings.id, BigDecimal("0.001")
        ).isFailure)

        assertEquals(original, repository.getAccountsForUser("alice").first())
        assertTrue(repository.getHistory("alice").first().isEmpty())
    }
}

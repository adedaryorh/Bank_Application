package com.example.fintechapp.util

import com.example.fintechapp.data.model.Account
import java.text.NumberFormat
import java.util.Currency

fun formatDemoAmount(amount: Number): String = NumberFormat.getCurrencyInstance().apply {
    currency = Currency.getInstance("NGN")
}.format(amount)

fun Account.displayName(): String = "$accountType · ${id.takeLast(8)}"

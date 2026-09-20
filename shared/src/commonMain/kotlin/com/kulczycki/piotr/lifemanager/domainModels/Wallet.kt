package com.kulczycki.piotr.lifemanager.domainModels


// Implementation for future
data class Wallet (
    val id: Int,
    val balances: Map<Currency, Long>,
    )
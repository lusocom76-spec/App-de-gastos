package com.example.di

import android.content.Context
import com.example.data.local.MisGastosDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.FinanceRepository

class AppContainer(context: Context) {
    private val database: MisGastosDatabase by lazy {
        MisGastosDatabase.getInstance(context.applicationContext)
    }

    val financeRepository: FinanceRepository by lazy {
        FinanceRepository(database.financeDao())
    }

    val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context.applicationContext)
    }
}

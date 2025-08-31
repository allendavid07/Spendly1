package com.tidybitz.spendly

import android.app.Application
import com.tidybitz.spendly.data.AppDatabase

class SpendlyApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
}
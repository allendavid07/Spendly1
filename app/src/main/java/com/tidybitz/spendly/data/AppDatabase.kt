package com.tidybitz.spendly.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Transaction::class, ParentCategory::class, SubCategory::class], version = 3)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "spendly_database"
                )
                    .addCallback(DatabaseCallback(context))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    prepopulateCategories(database.categoryDao())
                }
            }
        }

        suspend fun prepopulateCategories(categoryDao: CategoryDao) {
            // --- EXPENSE CATEGORIES ---
            var parentId = categoryDao.insertParentCategory(ParentCategory(name = "Housing", emoji = "🏠"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Rent", emoji = "🏠"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Utilities", emoji = "💡"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Home Insurance", emoji = "🛡️"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Property Taxes", emoji = "🧾"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Maintenance & Repairs", emoji = "🧰"))

            parentId = categoryDao.insertParentCategory(ParentCategory(name = "Transportation", emoji = "🚗"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Gas/Fuel", emoji = "⛽"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Public Transit", emoji = "🚆"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Ride-sharing", emoji = "🚖"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Car Insurance", emoji = "🛡️"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Maintenance & Repairs", emoji = "🔧"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Parking/Tolls", emoji = "🅿️"))

            parentId = categoryDao.insertParentCategory(ParentCategory(name = "Food & Groceries", emoji = "🛒"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Groceries", emoji = "🛒"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Dining Out", emoji = "🍽️"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Coffee/Snacks", emoji = "☕"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Fruits & Vegetables", emoji = "🥦"))

            parentId = categoryDao.insertParentCategory(ParentCategory(name = "Personal & Healthcare", emoji = "🧑‍⚕️"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Health Insurance", emoji = "🛡️"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Medical Expenses", emoji = "💊"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Personal Care", emoji = "🧴"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Gym/Fitness", emoji = "🏋️"))

            parentId = categoryDao.insertParentCategory(ParentCategory(name = "Debt Payments", emoji = "💳"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Credit Card Payments", emoji = "💳"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Student Loans", emoji = "🎓"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Personal Loans", emoji = "🧾"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Home Loan", emoji = "🏠"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Vehicle Loan", emoji = "🚘"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Other", emoji = "🗂️"))

            parentId = categoryDao.insertParentCategory(ParentCategory(name = "Entertainment & Recreation", emoji = "🎟️"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Subscriptions", emoji = "📺"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Hobbies", emoji = "🎨"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Movies/Events", emoji = "🎬"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Vacations/Travel", emoji = "✈️"))

            parentId = categoryDao.insertParentCategory(ParentCategory(name = "Child/Family Care", emoji = "👨‍👩‍👧"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Childcare", emoji = "👶"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Education", emoji = "🎒"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Allowance", emoji = "💸"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Pet Care", emoji = "🐾"))

            parentId = categoryDao.insertParentCategory(ParentCategory(name = "Shopping", emoji = "🛍️"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Clothing/Shoes", emoji = "👚"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Electronics", emoji = "📱"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Home Goods", emoji = "🪑"))

            parentId = categoryDao.insertParentCategory(ParentCategory(name = "Savings & Investments", emoji = "🏦"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Savings (Transfers)", emoji = "🏦"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Investments", emoji = "📈"))

            parentId = categoryDao.insertParentCategory(ParentCategory(name = "Miscellaneous", emoji = "🧩"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Gifts", emoji = "🎁"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Charity/Donations", emoji = "🤝"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Cash", emoji = "💵"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Other", emoji = "🗂️"))

            // --- INCOME CATEGORIES ---
            parentId = categoryDao.insertParentCategory(ParentCategory(name = "Primary Income", emoji = "💼"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Salary/Wages", emoji = "💼"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Tips/Bonus", emoji = "🎉"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Self-Employment/Freelance", emoji = "🧰"))

            parentId = categoryDao.insertParentCategory(ParentCategory(name = "Other Income", emoji = "🌱"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Investments", emoji = "📈"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Gifts", emoji = "🎁"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Rental Income", emoji = "🏠"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Refunds/Reimbursements", emoji = "♻️"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Alimony/Child Support", emoji = "👨‍👩‍⚖️"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Tax Refund", emoji = "🧾"))
            categoryDao.insertSubCategory(SubCategory(parentId = parentId, name = "Other", emoji = "🗂️"))
        }
    }
}
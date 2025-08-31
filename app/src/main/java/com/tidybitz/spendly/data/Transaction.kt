package com.tidybitz.spendly.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation
import androidx.room.TypeConverter
import java.util.Date

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val subCategoryId: Long,
    val amount: Double,
    val currency: String,
    val description: String?,
    val type: TransactionType,
    val date: Date
)

data class TransactionWithDetails(
    @Embedded
    val transaction: Transaction,
    @Relation(
        parentColumn = "subCategoryId",
        entityColumn = "id"
    )
    val subCategory: SubCategory
)

class Converters {
    @TypeConverter
    fun fromTransactionType(type: TransactionType): String {
        return type.name
    }

    @TypeConverter
    fun toTransactionType(name: String): TransactionType {
        return TransactionType.valueOf(name)
    }

    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}
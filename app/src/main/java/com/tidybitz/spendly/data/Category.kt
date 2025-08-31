package com.tidybitz.spendly.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "parent_categories")
data class ParentCategory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val emoji: String
)

@Entity(
    tableName = "sub_categories",
    foreignKeys = [ForeignKey(
        entity = ParentCategory::class,
        parentColumns = ["id"],
        childColumns = ["parentId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class SubCategory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val parentId: Long,
    val name: String,
    val emoji: String // <-- NEW FIELD
)
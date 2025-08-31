package com.tidybitz.spendly.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Insert
    suspend fun insertParentCategory(parentCategory: ParentCategory): Long

    @Insert
    suspend fun insertSubCategory(subCategory: SubCategory)

    @Transaction
    @Query("SELECT * FROM parent_categories")
    fun getAllParentCategories(): Flow<List<ParentCategory>>

    @Transaction
    @Query("SELECT * FROM sub_categories WHERE parentId = :parentId")
    fun getSubCategories(parentId: Long): Flow<List<SubCategory>>

    @Query("SELECT * FROM parent_categories")
    suspend fun getAllParentCategoriesList(): List<ParentCategory>

    @Query("SELECT * FROM sub_categories WHERE parentId = :parentId")
    suspend fun getSubCategoriesList(parentId: Long): List<SubCategory>
}
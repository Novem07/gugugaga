package com.vitalpulse.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vitalpulse.app.data.local.entity.SavedMealEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedMealDao {

    @Query("SELECT * FROM saved_meals ORDER BY savedAtMillis DESC")
    fun observeAll(): Flow<List<SavedMealEntity>>

    @Query("SELECT id FROM saved_meals")
    fun observeSavedIds(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_meals WHERE id = :id)")
    suspend fun isSaved(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(meal: SavedMealEntity)

    @Query("DELETE FROM saved_meals WHERE id = :id")
    suspend fun deleteById(id: String)
}

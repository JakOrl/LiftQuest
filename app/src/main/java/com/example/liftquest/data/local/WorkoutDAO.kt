package com.example.liftquest.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

//==========================================
// Workout DAO
//==========================================
@Dao
interface WorkoutDao {

    @Insert
    suspend fun insert(workout: Workout): Long

    @Query("SELECT * FROM workouts ORDER BY dateMillis DESC")
    fun getAll(): Flow<List<Workout>>

    @Query("DELETE FROM workouts")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM workouts")
    suspend fun count(): Int

    @Query("SELECT * FROM workouts WHERE id = :id")
    suspend fun getById(id: Int): Workout?
}
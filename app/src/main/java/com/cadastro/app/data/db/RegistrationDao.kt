package com.cadastro.app.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface RegistrationDao {

    @Query("SELECT * FROM registrations ORDER BY name ASC")
    suspend fun getAll(): List<RegistrationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(registration: RegistrationEntity)

    @Update
    suspend fun update(registration: RegistrationEntity)

    @Delete
    suspend fun delete(registration: RegistrationEntity)

    @Query("DELETE FROM registrations WHERE id = :id")
    suspend fun deleteById(id: String)
}

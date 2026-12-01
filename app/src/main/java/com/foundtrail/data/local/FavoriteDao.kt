package com.foundtrail.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorite")
    fun getAllFavorites(): Flow<List<FavoriteFlight>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite WHERE departure_code = :dep AND destination_code = :dest)")
    fun isFavorite(dep: String, dest: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteFlight)

    @Delete
    suspend fun delete(favorite: FavoriteFlight)

    @Query("DELETE FROM favorite WHERE departure_code = :dep AND destination_code = :dest")
    suspend fun deleteByCodes(dep: String, dest: String)
}
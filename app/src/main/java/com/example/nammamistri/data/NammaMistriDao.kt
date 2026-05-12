package com.example.nammamistri.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NammaMistriDao {
    @Query("SELECT * FROM sites ORDER BY createdAt DESC")
    fun observeSites(): Flow<List<SiteEntity>>

    @Insert
    suspend fun insertSite(site: SiteEntity): Long

    @Query("SELECT * FROM rates WHERE siteId = :siteId ORDER BY label")
    fun observeRates(siteId: Long): Flow<List<RateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRates(rates: List<RateEntity>)

    @Query("UPDATE rates SET value = :value WHERE id = :id")
    suspend fun updateRate(id: Long, value: Double)

    @Query("DELETE FROM rates WHERE siteId = :siteId")
    suspend fun deleteRatesForSite(siteId: Long)

    @Query("SELECT * FROM estimates WHERE siteId = :siteId ORDER BY createdAt DESC")
    fun observeEstimates(siteId: Long): Flow<List<EstimateEntity>>

    @Insert
    suspend fun insertEstimate(estimate: EstimateEntity)

    @Query("DELETE FROM estimates WHERE id = :id")
    suspend fun deleteEstimate(id: Long)

    @Query("SELECT * FROM labor_entries WHERE siteId = :siteId ORDER BY date DESC")
    fun observeLabor(siteId: Long): Flow<List<LaborEntity>>

    @Insert
    suspend fun insertLabor(labor: LaborEntity)

    @Query("DELETE FROM labor_entries WHERE id = :id")
    suspend fun deleteLabor(id: Long)

    @Query("SELECT * FROM site_photos WHERE siteId = :siteId ORDER BY capturedAt DESC")
    fun observePhotos(siteId: Long): Flow<List<SitePhotoEntity>>

    @Insert
    suspend fun insertPhoto(photo: SitePhotoEntity)

    @Query("DELETE FROM site_photos WHERE id = :id")
    suspend fun deletePhoto(id: Long)
}

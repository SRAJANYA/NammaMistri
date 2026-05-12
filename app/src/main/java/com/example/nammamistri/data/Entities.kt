package com.example.nammamistri.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "sites")
data class SiteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val ownerName: String = "",
    val location: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "rates",
    foreignKeys = [
        ForeignKey(
            entity = SiteEntity::class,
            parentColumns = ["id"],
            childColumns = ["siteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("siteId"), Index(value = ["siteId", "rateKey"], unique = true)]
)
data class RateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siteId: Long,
    val rateKey: String,
    val label: String,
    val unit: String,
    val value: Double
)

@Entity(
    tableName = "estimates",
    foreignKeys = [
        ForeignKey(
            entity = SiteEntity::class,
            parentColumns = ["id"],
            childColumns = ["siteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("siteId")]
)
data class EstimateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siteId: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val lengthMeters: Double,
    val widthMeters: Double,
    val heightMeters: Double,
    val wallThicknessMeters: Double,
    val openingsSqm: Double,
    val mortarRatio: Int,
    val wallVolume: Double,
    val bricks: Int,
    val cementBags: Int,
    val sandCubicMeters: Double,
    val estimatedCost: Double
)

@Entity(
    tableName = "labor_entries",
    foreignKeys = [
        ForeignKey(
            entity = SiteEntity::class,
            parentColumns = ["id"],
            childColumns = ["siteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("siteId")]
)
data class LaborEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siteId: Long,
    val workerName: String,
    val role: String,
    val daysPresent: Double,
    val dailyWage: Double,
    val advancePaid: Double,
    val date: Long = System.currentTimeMillis()
) {
    val earned: Double get() = daysPresent * dailyWage
    val balanceDue: Double get() = earned - advancePaid
}

@Entity(
    tableName = "site_photos",
    foreignKeys = [
        ForeignKey(
            entity = SiteEntity::class,
            parentColumns = ["id"],
            childColumns = ["siteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("siteId")]
)
data class SitePhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siteId: Long,
    val uri: String,
    val caption: String = "Work progress",
    val capturedAt: Long = System.currentTimeMillis()
)

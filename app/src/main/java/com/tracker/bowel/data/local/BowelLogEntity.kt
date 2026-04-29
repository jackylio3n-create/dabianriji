package com.tracker.bowel.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bowel_logs",
    indices = [
        Index(value = ["local_date"]),
        Index(value = ["logged_at_epoch_millis"]),
    ],
)
data class BowelLogEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "logged_at_epoch_millis") val loggedAtEpochMillis: Long,
    @ColumnInfo(name = "local_date") val localDate: String,
    @ColumnInfo(name = "note") val note: String? = null,
)

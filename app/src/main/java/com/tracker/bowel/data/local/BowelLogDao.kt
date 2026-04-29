package com.tracker.bowel.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BowelLogDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: BowelLogEntity)

    @Query("DELETE FROM bowel_logs WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query(
        """
        SELECT * FROM bowel_logs
        WHERE local_date = :localDate
        ORDER BY logged_at_epoch_millis DESC
        """,
    )
    fun observeLogsByDate(localDate: String): Flow<List<BowelLogEntity>>

    @Query("SELECT COUNT(*) FROM bowel_logs WHERE local_date = :localDate")
    fun observeLogCountByDate(localDate: String): Flow<Int>

    @Query(
        """
        SELECT DISTINCT local_date FROM bowel_logs
        WHERE local_date BETWEEN :startDate AND :endDate
        """,
    )
    fun observeLoggedDatesInRange(
        startDate: String,
        endDate: String,
    ): Flow<List<String>>
}

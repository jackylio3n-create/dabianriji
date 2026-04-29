package com.tracker.bowel.data

import android.content.Context
import com.tracker.bowel.common.formatter.BowelLogDateTimeFormatter
import com.tracker.bowel.common.time.DeviceTimeProvider
import com.tracker.bowel.common.time.TimeProvider
import com.tracker.bowel.data.local.TrackerDatabase
import com.tracker.bowel.data.repository.OfflineBowelLogRepository
import com.tracker.bowel.domain.repository.BowelLogRepository
import com.tracker.bowel.domain.usecase.AddBowelLogUseCase
import com.tracker.bowel.domain.usecase.DeleteBowelLogUseCase
import com.tracker.bowel.domain.usecase.ObserveDaysWithLogsInMonthUseCase
import com.tracker.bowel.domain.usecase.ObserveLogCountByDateUseCase
import com.tracker.bowel.domain.usecase.ObserveLogsByDateUseCase
import com.tracker.bowel.domain.usecase.ObserveTodayLogsUseCase

object TrackerDataModule {
    val timeProvider: TimeProvider = DeviceTimeProvider()
    val formatter: BowelLogDateTimeFormatter by lazy { BowelLogDateTimeFormatter(timeProvider) }

    @Volatile
    private var bowelLogRepository: BowelLogRepository? = null

    fun bowelLogRepository(context: Context): BowelLogRepository {
        return bowelLogRepository ?: synchronized(this) {
            bowelLogRepository ?: OfflineBowelLogRepository(
                TrackerDatabase.getInstance(context).bowelLogDao(),
            ).also { repository ->
                bowelLogRepository = repository
            }
        }
    }

    fun addBowelLogUseCase(context: Context): AddBowelLogUseCase =
        AddBowelLogUseCase(bowelLogRepository(context), timeProvider)

    fun deleteBowelLogUseCase(context: Context): DeleteBowelLogUseCase =
        DeleteBowelLogUseCase(bowelLogRepository(context))

    fun observeTodayLogsUseCase(context: Context): ObserveTodayLogsUseCase =
        ObserveTodayLogsUseCase(bowelLogRepository(context), timeProvider)

    fun observeLogsByDateUseCase(context: Context): ObserveLogsByDateUseCase =
        ObserveLogsByDateUseCase(bowelLogRepository(context))

    fun observeLogCountByDateUseCase(context: Context): ObserveLogCountByDateUseCase =
        ObserveLogCountByDateUseCase(bowelLogRepository(context))

    fun observeDaysWithLogsInMonthUseCase(context: Context): ObserveDaysWithLogsInMonthUseCase =
        ObserveDaysWithLogsInMonthUseCase(bowelLogRepository(context))
}

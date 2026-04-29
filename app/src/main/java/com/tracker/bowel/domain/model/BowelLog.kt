package com.tracker.bowel.domain.model

import java.time.LocalDate

data class BowelLog(
    val id: String,
    val loggedAtEpochMillis: Long,
    val date: LocalDate,
    val note: String? = null,
)

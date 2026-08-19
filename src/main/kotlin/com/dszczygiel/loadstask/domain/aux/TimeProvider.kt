package com.dszczygiel.loadstask.domain.aux

import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime

object TimeProvider {

    var clock: Clock = Clock.systemUTC()

    fun dateTime(): LocalDateTime = LocalDateTime.now(clock)

    fun date(): LocalDate = LocalDate.now(clock)
}

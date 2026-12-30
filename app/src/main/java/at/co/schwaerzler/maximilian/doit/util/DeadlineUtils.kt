/*
 * Copyright 2026 Maximilian Schwärzler
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */

package at.co.schwaerzler.maximilian.doit.util

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/**
 * Combines a date picked in a Material `DatePicker` with a time of day in [timeZone].
 *
 * @param pickerMillis The picker's selection, which is always midnight **UTC** of the chosen day.
 */
fun deadlineFromPicker(
    pickerMillis: Long,
    hour: Int,
    minute: Int,
    timeZone: TimeZone = TimeZone.currentSystemDefault()
): Instant {
    val date = Instant.fromEpochMilliseconds(pickerMillis).toLocalDateTime(TimeZone.UTC).date
    return LocalDateTime(date, LocalTime(hour, minute)).toInstant(timeZone)
}

/**
 * Returns the value a Material `DatePicker` needs to preselect the day on which this instant falls
 * in [timeZone]: midnight **UTC** of that day.
 */
fun Instant.toPickerMillis(timeZone: TimeZone = TimeZone.currentSystemDefault()): Long =
    toLocalDateTime(timeZone).date.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

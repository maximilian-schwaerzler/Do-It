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

import kotlinx.datetime.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.time.Instant

class DeadlineUtilsTest {

    private val newYork = TimeZone.of("America/New_York")
    private val vienna = TimeZone.of("Europe/Vienna")
    private val auckland = TimeZone.of("Pacific/Auckland")

    /** What the date picker returns when the user selects 10 May 2026. */
    private val may10 = Instant.parse("2026-05-10T00:00:00Z").toEpochMilliseconds()

    // deadlineFromPicker

    @Test
    fun deadlineFromPicker_westOfUtc_keepsPickedDay() {
        assertEquals(
            Instant.parse("2026-05-10T14:30:00-04:00"),
            deadlineFromPicker(may10, 14, 30, newYork)
        )
    }

    @Test
    fun deadlineFromPicker_eastOfUtc_keepsPickedDay() {
        assertEquals(
            Instant.parse("2026-05-10T14:30:00+02:00"),
            deadlineFromPicker(may10, 14, 30, vienna)
        )
        assertEquals(
            Instant.parse("2026-05-10T14:30:00+12:00"),
            deadlineFromPicker(may10, 14, 30, auckland)
        )
    }

    @Test
    fun deadlineFromPicker_dayOfDstChange_usesOffsetAtPickedTime() {
        val dstStart = Instant.parse("2026-03-29T00:00:00Z").toEpochMilliseconds()
        assertEquals(
            Instant.parse("2026-03-29T01:30:00+01:00"),
            deadlineFromPicker(dstStart, 1, 30, vienna)
        )
        assertEquals(
            Instant.parse("2026-03-29T14:30:00+02:00"),
            deadlineFromPicker(dstStart, 14, 30, vienna)
        )
    }

    // toPickerMillis

    @Test
    fun toPickerMillis_earlyMorningEastOfUtc_selectsLocalDay() {
        assertEquals(may10, Instant.parse("2026-05-10T00:30:00+02:00").toPickerMillis(vienna))
    }

    @Test
    fun toPickerMillis_lateEveningWestOfUtc_selectsLocalDay() {
        assertEquals(may10, Instant.parse("2026-05-10T23:30:00-04:00").toPickerMillis(newYork))
    }

    @Test
    fun pickerRoundTrip_keepsDeadline() {
        for (timeZone in listOf(newYork, vienna, auckland, TimeZone.UTC)) {
            for (hour in listOf(0, 12, 23)) {
                val deadline = deadlineFromPicker(may10, hour, 15, timeZone)
                assertEquals("$timeZone $hour:15", may10, deadline.toPickerMillis(timeZone))
            }
        }
    }
}

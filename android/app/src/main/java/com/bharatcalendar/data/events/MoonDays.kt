package com.bharatcalendar.data.events

import com.bharatcalendar.data.local.DayEntity

const val STARS = 27
const val TITHIS = 30

/** A day that carries the wanted birth star or tithi. */
data class MoonDay(
    val epochDay: Long,
    val traditionalYear: Int,
    /** False when it starts and ends between this sunrise and the next. */
    val atSunrise: Boolean
)

/**
 * The days of the traditional month [monthIndex] that carry [wanted].
 *
 * Stars run 1..27 and tithis 1..30, and the dataset gives the one in force at
 * sunrise. A short one can fall wholly between two sunrises, so the day it
 * passes in is returned too. [days] must be consecutive and in date order.
 */
fun moonDays(
    days: List<DayEntity>,
    monthIndex: Int,
    wanted: Int,
    cycle: Int,
    valueAtSunrise: (DayEntity) -> Int?
): List<MoonDay> {
    val inForce = days.mapIndexedNotNull { index, day ->
        val value = valueAtSunrise(day) ?: return@mapIndexedNotNull null
        // Amavasya can still be running at the sunrise of a day the calendar
        // already counts as the next month. The tithi belongs to the old month.
        val before = days.getOrNull(index - 1)
        val month = if (cycle == TITHIS && value == TITHIS && before != null &&
            day.traditionalDay == 1
        ) before else day
        if (value == wanted && month.traditionalMonthIndex == monthIndex) {
            MoonDay(day.epochDay, month.traditionalYear, atSunrise = true)
        } else {
            null
        }
    }
    return (inForce + skippedDays(days, monthIndex, wanted, cycle, valueAtSunrise))
        .sortedBy { it.epochDay }
}

private fun skippedDays(
    days: List<DayEntity>,
    monthIndex: Int,
    wanted: Int,
    cycle: Int,
    valueAtSunrise: (DayEntity) -> Int?
): List<MoonDay> {
    val before = Math.floorMod(wanted - 2, cycle) + 1
    val after = Math.floorMod(wanted, cycle) + 1
    return days.zipWithNext().mapNotNull { (day, next) ->
        // A lunar month opens with tithi 1, so a skipped 1 belongs to the month
        // of the following sunrise. Stars use solar months and stay with the day.
        val month = if (cycle == TITHIS && wanted == 1) next else day
        if (month.traditionalMonthIndex == monthIndex &&
            valueAtSunrise(day) == before && valueAtSunrise(next) == after
        ) {
            MoonDay(day.epochDay, month.traditionalYear, atSunrise = false)
        } else {
            null
        }
    }
}

/**
 * The days ticked to begin with: the later one in each traditional year, which
 * is the usual custom when a star comes twice. The user can change the choice.
 */
fun suggestedDays(found: List<MoonDay>): Set<Long> =
    found.groupBy { it.traditionalYear }.values.map { it.last().epochDay }.toSet()

package chronos.skyco.online.core.calendar

import java.time.LocalDate
import java.time.Period
import java.time.temporal.ChronoUnit

data class AgeCalculation(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDaysLived: Long,
    val nextBirthday: LocalDate?,
    val daysUntilNextBirthday: Long?
)

data class DateDifference(
    val totalDays: Long,
    val fullWeeks: Long,
    val remainingDays: Long,
    val years: Int,
    val months: Int,
    val days: Int
)

/** Calculates age from a Gregorian birth date and Gregorian anniversary. */
fun calculateAge(birthDate: LocalDate, today: LocalDate): AgeCalculation {
    require(!birthDate.isAfter(today)) { "Birth date cannot be in the future." }

    val period = Period.between(birthDate, today)
    val nextBirthday = nextGregorianBirthday(birthDate, today)
    return AgeCalculation(
        years = period.years,
        months = period.months,
        days = period.days,
        totalDaysLived = ChronoUnit.DAYS.between(birthDate, today),
        nextBirthday = nextBirthday,
        daysUntilNextBirthday = nextBirthday?.let { ChronoUnit.DAYS.between(today, it) }
    )
}

/** Calculates age from a BS birth date, using only bundled year mappings for BS anniversaries. */
fun calculateAge(birthDate: BsDate, engine: CalendarEngine, today: LocalDate): AgeCalculation {
    val birthAdDate = engine.toAd(birthDate.year, birthDate.month, birthDate.day)
    val age = calculateAge(birthAdDate, today)
    val nextBirthday = nextBsBirthday(birthDate, engine, today)

    return age.copy(
        nextBirthday = nextBirthday,
        daysUntilNextBirthday = nextBirthday?.let { ChronoUnit.DAYS.between(today, it) }
    )
}

/** Returns the absolute elapsed difference between dates, with a calendar period breakdown. */
fun calculateDateDifference(firstDate: LocalDate, secondDate: LocalDate): DateDifference {
    val earlier = minOf(firstDate, secondDate)
    val later = maxOf(firstDate, secondDate)
    val period = Period.between(earlier, later)
    val totalDays = ChronoUnit.DAYS.between(earlier, later)

    return DateDifference(
        totalDays = totalDays,
        fullWeeks = totalDays / 7,
        remainingDays = totalDays % 7,
        years = period.years,
        months = period.months,
        days = period.days
    )
}

private fun nextGregorianBirthday(birthDate: LocalDate, today: LocalDate): LocalDate? =
    (today.year..today.year + 8).firstNotNullOfOrNull { year ->
        runCatching { LocalDate.of(year, birthDate.monthValue, birthDate.dayOfMonth) }
            .getOrNull()
            ?.takeUnless { it.isBefore(today) }
    }

private fun nextBsBirthday(birthDate: BsDate, engine: CalendarEngine, today: LocalDate): LocalDate? {
    val currentBsYear = runCatching { engine.toBs(today).bsDate.year }.getOrNull() ?: return null

    for (year in currentBsYear..engine.lastYear) {
        val anniversary = runCatching {
            engine.toAd(year, birthDate.month, birthDate.day)
        }.getOrNull() ?: continue
        if (!anniversary.isBefore(today)) return anniversary
    }

    return null
}

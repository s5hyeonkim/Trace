package kr.kotlines.trace.domain

/** 한국 표준시. 서머타임이 없어서 UTC+9로 자정과 월요일을 자른다. */
object KoreaTime {
    const val OFFSET_MILLIS: Long = 9L * 60 * 60 * 1000
    const val DAY_MILLIS: Long = 24L * 60 * 60 * 1000
    const val HOME_WEEKS: Int = 18

    fun epochDay(epochMillis: Long): Long = (epochMillis + OFFSET_MILLIS).floorDiv(DAY_MILLIS)

    fun startOfDay(epochMillis: Long): Long = epochDay(epochMillis) * DAY_MILLIS - OFFSET_MILLIS

    /** 그 주 월요일 00:00 KST. */
    fun startOfWeek(epochMillis: Long): Long =
        startOfDay(epochMillis) - mondayIndex(epochMillis) * DAY_MILLIS

    /** 월요일 0, 일요일 6. 1970-01-01은 목요일이다. */
    fun mondayIndex(epochMillis: Long): Int = (epochDay(epochMillis) + 3).mod(7L).toInt()

    fun day(epochMillis: Long): String {
        val (year, month, day) = civil(epochDay(epochMillis))
        return buildString {
            append(year.toString().padStart(4, '0'))
            append('-')
            append(month.toString().padStart(2, '0'))
            append('-')
            append(day.toString().padStart(2, '0'))
        }
    }

    fun previousDay(day: String): String = day(startOfLabeledDay(day) - DAY_MILLIS)

    fun at(year: Int, month: Int, day: Int, hour: Int = 0, minute: Int = 0, second: Int = 0): Long {
        val days = civilToEpochDay(year, month, day)
        return days * DAY_MILLIS + ((hour * 60L + minute) * 60 + second) * 1000 - OFFSET_MILLIS
    }

    private fun startOfLabeledDay(day: String): Long {
        val year = day.substring(0, 4).toInt()
        val month = day.substring(5, 7).toInt()
        val dayOfMonth = day.substring(8, 10).toInt()
        return at(year, month, dayOfMonth)
    }

    private fun civil(epochDay: Long): Triple<Int, Int, Int> {
        var z = epochDay + 719468
        val era = if (z >= 0) z / 146097 else (z - 146096) / 146097
        val doe = (z - era * 146097).toInt()
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        var year = yoe + era * 400
        val dayOfYear = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val monthPart = (5 * dayOfYear + 2) / 153
        val day = dayOfYear - (153 * monthPart + 2) / 5 + 1
        val month = monthPart + if (monthPart < 10) 3 else -9
        year += if (month <= 2) 1 else 0
        return Triple(year.toInt(), month, day)
    }

    private fun civilToEpochDay(year: Int, month: Int, day: Int): Long {
        val shiftedYear = year - if (month <= 2) 1 else 0
        val era = if (shiftedYear >= 0) shiftedYear / 400 else (shiftedYear - 399) / 400
        val yearOfEra = (shiftedYear - era * 400).toInt()
        val dayOfYear = (153 * (month + if (month > 2) -3 else 9) + 2) / 5 + day - 1
        val dayOfEra = yearOfEra * 365 + yearOfEra / 4 - yearOfEra / 100 + dayOfYear
        return era * 146097L + dayOfEra - 719468
    }
}

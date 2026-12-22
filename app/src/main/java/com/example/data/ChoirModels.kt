package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class VoiceSection(
    val id: String,
    val displayName: String,
    val shortCode: String,
    val registerHint: String,
    val articleName: String
) {
    SOPRANI(
        id = "soprani",
        displayName = "Soprani",
        shortCode = "S",
        registerHint = "Voce acuta femminile",
        articleName = "i Soprani"
    ),
    CONTRALTI(
        id = "contralti",
        displayName = "Contralti",
        shortCode = "C",
        registerHint = "Voce grave femminile",
        articleName = "i Contralti"
    ),
    TENORI(
        id = "tenori",
        displayName = "Tenori",
        shortCode = "T",
        registerHint = "Voce acuta maschile",
        articleName = "i Tenori"
    ),
    BASSI(
        id = "bassi",
        displayName = "Bassi",
        shortCode = "B",
        registerHint = "Voce grave maschile",
        articleName = "i Bassi"
    );

    companion object {
        fun fromId(id: String?): VoiceSection? = entries.firstOrNull { it.id == id }
    }
}

enum class EventKind {
    REGULAR_REHEARSAL,
    EXTRAORDINARY_REHEARSAL,
    JOINT_REHEARSAL,
    CONCERT
}

data class ChoirEvent(
    val id: String,
    val year: Int,
    val month: Int, // 1..12
    val day: Int,
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int?,
    val endMinute: Int?,
    val title: String,
    val location: String,
    val kind: EventKind,
    val note: String? = null
) {
    val startMillis: Long
        get() = ItalyClock.toEpochMillis(year, month, day, startHour, startMinute)

    val endMillis: Long
        get() = if (endHour != null && endMinute != null) {
            ItalyClock.toEpochMillis(year, month, day, endHour, endMinute)
        } else {
            // Default duration: 2h for joint rehearsal, 2h30m for concert
            val extraMinutes = if (kind == EventKind.CONCERT) 150 else 120
            startMillis + extraMinutes * 60_000L
        }

    val formattedTimeRange: String
        get() {
            val startStr = String.format(Locale.ITALIAN, "%02d:%02d", startHour, startMinute)
            return if (endHour != null && endMinute != null) {
                val endStr = String.format(Locale.ITALIAN, "%02d:%02d", endHour, endMinute)
                "$startStr–$endStr"
            } else {
                "ore $startStr"
            }
        }

    val dayOfWeekShort: String
        get() = ItalyClock.formatDayOfWeekShort(year, month, day)

    val monthShortUpper: String
        get() = ItalyClock.formatMonthShort(month).uppercase(Locale.ITALIAN)

    val formattedFullDate: String
        get() = ItalyClock.formatFullDate(year, month, day)
}

enum class RepertoireTag {
    ALL,
    TENORS_BASSES_ONLY,
    SOPRANO_SOLO,
    ALBADA_FINALE
}

data class RepertoirePiece(
    val id: String,
    val title: String,
    val composer: String,
    val whoSingsLabel: String,
    val sections: Set<VoiceSection>,
    val tag: RepertoireTag = RepertoireTag.ALL
) {
    fun appliesTo(section: VoiceSection): Boolean = section in sections
}

data class CountdownParts(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long
)

sealed interface ConcertStatus {
    data class CountingDown(val parts: CountdownParts) : ConcertStatus
    data object InProgress : ConcertStatus
    data object Finished : ConcertStatus
}

data class FakeDatePreset(
    val id: String,
    val label: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int,
    val minute: Int
) {
    val epochMillis: Long
        get() = ItalyClock.toEpochMillis(year, month, day, hour, minute)
}

object ItalyClock {
    val timeZone: TimeZone = TimeZone.getTimeZone("Europe/Rome")
    val locale: Locale = Locale.ITALIAN

    fun toEpochMillis(year: Int, month: Int, day: Int, hour: Int, minute: Int, second: Int = 0): Long {
        val cal = Calendar.getInstance(timeZone, locale)
        cal.clear()
        cal.set(year, month - 1, day, hour, minute, second)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun getParts(epochMillis: Long): Calendar {
        return Calendar.getInstance(timeZone, locale).apply {
            timeInMillis = epochMillis
        }
    }

    fun formatDateTimeCompact(epochMillis: Long): String {
        val sdf = SimpleDateFormat("d MMM yyyy, HH:mm", locale)
        sdf.timeZone = timeZone
        return sdf.format(Date(epochMillis))
    }

    fun formatDateOnly(epochMillis: Long): String {
        val sdf = SimpleDateFormat("EEEE d MMMM yyyy", locale)
        sdf.timeZone = timeZone
        return sdf.format(Date(epochMillis)).replaceFirstChar { it.titlecase(locale) }
    }

    fun formatTimeOnly(epochMillis: Long): String {
        val sdf = SimpleDateFormat("HH:mm", locale)
        sdf.timeZone = timeZone
        return sdf.format(Date(epochMillis))
    }

    fun formatFullDate(year: Int, month: Int, day: Int): String {
        val millis = toEpochMillis(year, month, day, 12, 0)
        val sdf = SimpleDateFormat("EEEE d MMMM yyyy", locale)
        sdf.timeZone = timeZone
        return sdf.format(Date(millis))
    }

    fun formatDayOfWeekShort(year: Int, month: Int, day: Int): String {
        val millis = toEpochMillis(year, month, day, 12, 0)
        val sdf = SimpleDateFormat("EEE", locale)
        sdf.timeZone = timeZone
        return sdf.format(Date(millis)).replace(".", "").replaceFirstChar { it.titlecase(locale) }
    }

    fun formatMonthShort(month: Int): String {
        val names = listOf(
            "gen", "feb", "mar", "apr", "mag", "giu",
            "lug", "ago", "set", "ott", "nov", "dic"
        )
        return names.getOrElse(month - 1) { "" }
    }

    fun computeCountdown(targetMillis: Long, nowMillis: Long): CountdownParts {
        val diffSeconds = ((targetMillis - nowMillis) / 1000L).coerceAtLeast(0L)
        val days = diffSeconds / 86_400L
        val hours = (diffSeconds % 86_400L) / 3_600L
        val minutes = (diffSeconds % 3_600L) / 60L
        val seconds = diffSeconds % 60L
        return CountdownParts(days = days, hours = hours, minutes = minutes, seconds = seconds)
    }

    fun isSameOrAfterCalendarDay(nowMillis: Long, year: Int, month: Int, day: Int): Boolean {
        val dayStart = toEpochMillis(year, month, day, 0, 0, 0)
        return nowMillis >= dayStart
    }
}

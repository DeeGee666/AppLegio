package com.example.data

import android.content.Context
import android.content.SharedPreferences

class LeggioPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSelectedSection(): VoiceSection? {
        val raw = prefs.getString(KEY_SELECTED_SECTION, null)
        return VoiceSection.fromId(raw)
    }

    fun saveSelectedSection(section: VoiceSection) {
        prefs.edit().putString(KEY_SELECTED_SECTION, section.id).apply()
    }

    fun loadStudiedPieceIds(section: VoiceSection): Set<String> {
        return prefs.getStringSet(studiedKey(section), emptySet())?.toSet() ?: emptySet()
    }

    fun loadAllStudiedBySection(): Map<VoiceSection, Set<String>> {
        return VoiceSection.entries.associateWith { loadStudiedPieceIds(it) }
    }

    fun saveStudiedPieceIds(section: VoiceSection, ids: Set<String>) {
        prefs.edit().putStringSet(studiedKey(section), ids.toSet()).apply()
    }

    fun isFakeDateEnabled(): Boolean = prefs.getBoolean(KEY_FAKE_DATE_ENABLED, false)

    fun loadFakeDateMillis(): Long {
        val defaultMillis = ItalyClock.toEpochMillis(2027, 4, 12, 18, 0)
        return prefs.getLong(KEY_FAKE_DATE_MILLIS, defaultMillis)
    }

    fun saveFakeDate(enabled: Boolean, millis: Long) {
        prefs.edit()
            .putBoolean(KEY_FAKE_DATE_ENABLED, enabled)
            .putLong(KEY_FAKE_DATE_MILLIS, millis)
            .apply()
    }

    private fun studiedKey(section: VoiceSection): String = "studied_pieces_${section.id}"

    companion object {
        private const val PREFS_NAME = "leggio_voci_di_ponente_prefs"
        private const val KEY_SELECTED_SECTION = "selected_section"
        private const val KEY_FAKE_DATE_ENABLED = "fake_date_enabled"
        private const val KEY_FAKE_DATE_MILLIS = "fake_date_millis"
    }
}

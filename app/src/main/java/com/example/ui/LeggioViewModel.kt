package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChoirData
import com.example.data.ChoirEvent
import com.example.data.ConcertStatus
import com.example.data.EventKind
import com.example.data.ItalyClock
import com.example.data.LeggioPreferences
import com.example.data.RepertoirePiece
import com.example.data.VoiceSection
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LeggioTab {
    PROVE,
    REPERTORIO
}

data class LeggioUiState(
    val selectedSection: VoiceSection? = null,
    val activeTab: LeggioTab = LeggioTab.PROVE,
    val studiedBySection: Map<VoiceSection, Set<String>> = emptyMap(),
    val fakeDateEnabled: Boolean = false,
    val fakeDateMillis: Long = ItalyClock.toEpochMillis(2027, 4, 12, 18, 0),
    val realNowMillis: Long = System.currentTimeMillis(),
    val showSectionSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showAbsenceSheet: Boolean = false
) {
    val effectiveNowMillis: Long
        get() = if (fakeDateEnabled) fakeDateMillis else realNowMillis

    val concertStatus: ConcertStatus
        get() = when {
            effectiveNowMillis >= ChoirData.postConcertStartMillis -> ConcertStatus.Finished
            effectiveNowMillis >= ChoirData.concertStartMillis -> ConcertStatus.InProgress
            else -> ConcertStatus.CountingDown(
                ItalyClock.computeCountdown(ChoirData.concertStartMillis, effectiveNowMillis)
            )
        }

    /**
     * Next upcoming event in calendar.
     * After the concert day ends (May 23, 2027 00:00+), always null (no "prossima prova").
     * Also returns null while the concert itself is already in progress.
     */
    val nextRehearsalOrEvent: ChoirEvent?
        get() = when (concertStatus) {
            is ConcertStatus.Finished, is ConcertStatus.InProgress -> null
            is ConcertStatus.CountingDown -> {
                ChoirData.schedule.firstOrNull { it.startMillis > effectiveNowMillis }
            }
        }

    /**
     * Next upcoming rehearsal specifically (excluding concert) when preparing absence message for Elena.
     * Falls back to nextRehearsalOrEvent only if it's the concert day before 21:00 and rehearsal at 16:00 already started.
     */
    val nextAbsenceTarget: ChoirEvent?
        get() = when (concertStatus) {
            is ConcertStatus.Finished, is ConcertStatus.InProgress -> null
            is ConcertStatus.CountingDown -> {
                ChoirData.schedule.firstOrNull {
                    it.kind != EventKind.CONCERT && it.startMillis > effectiveNowMillis
                } ?: ChoirData.schedule.firstOrNull { it.startMillis > effectiveNowMillis }
            }
        }

    val ongoingEvent: ChoirEvent?
        get() = ChoirData.schedule.firstOrNull {
            effectiveNowMillis >= it.startMillis && effectiveNowMillis < it.endMillis
        }

    val filteredRepertoire: List<RepertoirePiece>
        get() {
            val section = selectedSection ?: return emptyList()
            return ChoirData.repertoire.filter { it.appliesTo(section) }
        }

    val currentStudiedIds: Set<String>
        get() {
            val section = selectedSection ?: return emptySet()
            return studiedBySection[section] ?: emptySet()
        }

    val studiedCount: Int
        get() = filteredRepertoire.count { it.id in currentStudiedIds }
}

class LeggioViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = LeggioPreferences(application.applicationContext)

    private val _uiState = MutableStateFlow(
        LeggioUiState(
            selectedSection = preferences.loadSelectedSection(),
            studiedBySection = preferences.loadAllStudiedBySection(),
            fakeDateEnabled = preferences.isFakeDateEnabled(),
            fakeDateMillis = preferences.loadFakeDateMillis(),
            realNowMillis = System.currentTimeMillis()
        )
    )
    val uiState: StateFlow<LeggioUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { it.copy(realNowMillis = System.currentTimeMillis()) }
            }
        }
    }

    fun selectTab(tab: LeggioTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectSection(section: VoiceSection) {
        preferences.saveSelectedSection(section)
        _uiState.update {
            it.copy(
                selectedSection = section,
                showSectionSheet = false
            )
        }
    }

    fun togglePieceStudied(pieceId: String) {
        val section = _uiState.value.selectedSection ?: return
        val current = _uiState.value.studiedBySection[section] ?: emptySet()
        val updated = if (pieceId in current) current - pieceId else current + pieceId
        preferences.saveStudiedPieceIds(section, updated)
        _uiState.update { state ->
            state.copy(
                studiedBySection = state.studiedBySection.toMutableMap().apply {
                    put(section, updated)
                }
            )
        }
    }

    fun openSectionSheet() {
        _uiState.update { it.copy(showSectionSheet = true) }
    }

    fun closeSectionSheet() {
        _uiState.update { it.copy(showSectionSheet = false) }
    }

    fun openSettingsSheet() {
        _uiState.update { it.copy(showSettingsSheet = true) }
    }

    fun closeSettingsSheet() {
        _uiState.update { it.copy(showSettingsSheet = false) }
    }

    fun openAbsenceSheet() {
        _uiState.update { it.copy(showAbsenceSheet = true) }
    }

    fun closeAbsenceSheet() {
        _uiState.update { it.copy(showAbsenceSheet = false) }
    }

    fun setFakeDateEnabled(enabled: Boolean) {
        val currentMillis = _uiState.value.fakeDateMillis
        preferences.saveFakeDate(enabled, currentMillis)
        _uiState.update { it.copy(fakeDateEnabled = enabled) }
    }

    fun setFakeDateMillis(millis: Long, enableImmediately: Boolean = true) {
        val enabled = if (enableImmediately) true else _uiState.value.fakeDateEnabled
        preferences.saveFakeDate(enabled, millis)
        _uiState.update {
            it.copy(
                fakeDateEnabled = enabled,
                fakeDateMillis = millis
            )
        }
    }

    fun resetToRealTime() {
        val currentMillis = _uiState.value.fakeDateMillis
        preferences.saveFakeDate(false, currentMillis)
        _uiState.update {
            it.copy(
                fakeDateEnabled = false,
                realNowMillis = System.currentTimeMillis()
            )
        }
    }
}

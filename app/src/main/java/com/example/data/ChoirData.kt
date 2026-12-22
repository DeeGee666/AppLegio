package com.example.data

object ChoirData {
    val allSections = VoiceSection.entries.toSet()
    val maleSections = setOf(VoiceSection.TENORI, VoiceSection.BASSI)

    // Concert: Sabato 22 maggio 2027, ore 21:00 — Chiesa di San Giovanni
    val concertEvent = ChoirEvent(
        id = "concert_2027_05_22",
        year = 2027,
        month = 5,
        day = 22,
        startHour = 21,
        startMinute = 0,
        endHour = null,
        endMinute = null,
        title = "Concerto del 25°",
        location = "Chiesa di San Giovanni",
        kind = EventKind.CONCERT,
        note = "Voci di Ponente (2002–2027) con il Cor Albada"
    )

    // Chronological schedule for April and May 2027
    val schedule: List<ChoirEvent> = listOf(
        ChoirEvent(
            id = "reh_2027_04_13",
            year = 2027, month = 4, day = 13,
            startHour = 21, startMinute = 0, endHour = 23, endMinute = 0,
            title = "Prova settimanale",
            location = "Sala parrocchiale",
            kind = EventKind.REGULAR_REHEARSAL
        ),
        ChoirEvent(
            id = "reh_2027_04_20",
            year = 2027, month = 4, day = 20,
            startHour = 21, startMinute = 0, endHour = 23, endMinute = 0,
            title = "Prova settimanale",
            location = "Sala parrocchiale",
            kind = EventKind.REGULAR_REHEARSAL
        ),
        ChoirEvent(
            id = "reh_2027_04_27",
            year = 2027, month = 4, day = 27,
            startHour = 21, startMinute = 0, endHour = 23, endMinute = 0,
            title = "Prova settimanale",
            location = "Sala parrocchiale",
            kind = EventKind.REGULAR_REHEARSAL
        ),
        ChoirEvent(
            id = "reh_2027_05_04",
            year = 2027, month = 5, day = 4,
            startHour = 21, startMinute = 0, endHour = 23, endMinute = 0,
            title = "Prova settimanale",
            location = "Sala parrocchiale",
            kind = EventKind.REGULAR_REHEARSAL
        ),
        ChoirEvent(
            id = "reh_2027_05_11",
            year = 2027, month = 5, day = 11,
            startHour = 21, startMinute = 0, endHour = 23, endMinute = 0,
            title = "Prova settimanale",
            location = "Sala parrocchiale",
            kind = EventKind.REGULAR_REHEARSAL
        ),
        ChoirEvent(
            id = "reh_2027_05_15",
            year = 2027, month = 5, day = 15,
            startHour = 15, startMinute = 0, endHour = 18, endMinute = 0,
            title = "Prova straordinaria",
            location = "Sala parrocchiale",
            kind = EventKind.EXTRAORDINARY_REHEARSAL
        ),
        ChoirEvent(
            id = "reh_2027_05_18",
            year = 2027, month = 5, day = 18,
            startHour = 21, startMinute = 0, endHour = 23, endMinute = 0,
            title = "Prova settimanale",
            location = "Sala parrocchiale",
            kind = EventKind.REGULAR_REHEARSAL
        ),
        ChoirEvent(
            id = "reh_2027_05_22_albada",
            year = 2027, month = 5, day = 22,
            startHour = 16, startMinute = 0, endHour = null, endMinute = null,
            title = "Prova con il Cor Albada",
            location = "Chiesa di San Giovanni",
            kind = EventKind.JOINT_REHEARSAL
        ),
        concertEvent
    )

    val concertStartMillis: Long = concertEvent.startMillis
    val postConcertStartMillis: Long = ItalyClock.toEpochMillis(2027, 5, 23, 0, 0, 0)

    val repertoire: List<RepertoirePiece> = listOf(
        RepertoirePiece(
            id = "ave_verum",
            title = "Ave verum corpus",
            composer = "W. A. Mozart",
            whoSingsLabel = "tutti",
            sections = allSections,
            tag = RepertoireTag.ALL
        ),
        RepertoirePiece(
            id = "locus_iste",
            title = "Locus iste",
            composer = "A. Bruckner",
            whoSingsLabel = "tutti",
            sections = allSections,
            tag = RepertoireTag.ALL
        ),
        RepertoirePiece(
            id = "sicut_cervus",
            title = "Sicut cervus",
            composer = "G. P. da Palestrina",
            whoSingsLabel = "tutti",
            sections = allSections,
            tag = RepertoireTag.ALL
        ),
        RepertoirePiece(
            id = "bogoroditse",
            title = "Bogoroditse Devo",
            composer = "S. Rachmaninov",
            whoSingsLabel = "tutti",
            sections = allSections,
            tag = RepertoireTag.ALL
        ),
        RepertoirePiece(
            id = "ma_se_ghe_penso",
            title = "Ma se ghe penso",
            composer = "trad. genovese, arr.",
            whoSingsLabel = "solo tenori e bassi",
            sections = maleSections,
            tag = RepertoireTag.TENORS_BASSES_ONLY
        ),
        RepertoirePiece(
            id = "signore_delle_cime",
            title = "Signore delle cime",
            composer = "B. De Marzi",
            whoSingsLabel = "tutti",
            sections = allSections,
            tag = RepertoireTag.ALL
        ),
        RepertoirePiece(
            id = "va_pensiero",
            title = "Va' pensiero",
            composer = "G. Verdi, arr.",
            whoSingsLabel = "tutti",
            sections = allSections,
            tag = RepertoireTag.ALL
        ),
        RepertoirePiece(
            id = "hallelujah",
            title = "Hallelujah",
            composer = "L. Cohen, arr.",
            whoSingsLabel = "tutti, solista soprano",
            sections = allSections,
            tag = RepertoireTag.SOPRANO_SOLO
        ),
        RepertoirePiece(
            id = "gloria",
            title = "Gloria (finale con il Cor Albada)",
            composer = "A. Vivaldi",
            whoSingsLabel = "tutti",
            sections = allSections,
            tag = RepertoireTag.ALBADA_FINALE
        )
    )

    val fakeDatePresets: List<FakeDatePreset> = listOf(
        FakeDatePreset(
            id = "pre_april",
            label = "12 apr · pre-prove",
            year = 2027, month = 4, day = 12, hour = 18, minute = 0
        ),
        FakeDatePreset(
            id = "before_extra",
            label = "14 mag · pre-straord.",
            year = 2027, month = 5, day = 14, hour = 19, minute = 0
        ),
        FakeDatePreset(
            id = "concert_afternoon",
            label = "22 mag · 15:00",
            year = 2027, month = 5, day = 22, hour = 15, minute = 0
        ),
        FakeDatePreset(
            id = "concert_live",
            label = "22 mag · 22:00 (live)",
            year = 2027, month = 5, day = 22, hour = 22, minute = 0
        ),
        FakeDatePreset(
            id = "after_concert",
            label = "23 mag · post-concerto",
            year = 2027, month = 5, day = 23, hour = 10, minute = 0
        )
    )
}

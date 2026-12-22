package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChoirData
import com.example.data.ChoirEvent
import com.example.data.ConcertStatus
import com.example.data.CountdownParts
import com.example.data.EventKind
import com.example.ui.LeggioUiState
import com.example.ui.components.EditorialTagPill
import com.example.ui.components.MusicStaffDivider
import com.example.ui.theme.Avorio
import com.example.ui.theme.BluArdesia
import com.example.ui.theme.BluArdesiaContainer
import com.example.ui.theme.BluArdesiaDeep
import com.example.ui.theme.OroCaldo
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TerracottaContainer
import com.example.ui.theme.TerracottaDeep
import com.example.ui.theme.VerdeSalvia
import com.example.ui.theme.VerdeSalviaContainer
import java.util.Locale

@Composable
fun RehearsalsScreen(
    uiState: LeggioUiState,
    onOpenAbsenceSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val aprilEvents = remember { ChoirData.schedule.filter { it.month == 4 } }
    val mayEvents = remember { ChoirData.schedule.filter { it.month == 5 } }
    val status = uiState.concertStatus
    val nextEvent = uiState.nextRehearsalOrEvent
    val ongoingEvent = uiState.ongoingEvent
    val nowMillis = uiState.effectiveNowMillis

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero countdown / live / thank-you card
            item(key = "hero_concert") {
                ConcertHeroCard(status = status)
            }

            // Highlighted next rehearsal card (strictly hidden after concert finishes or during concert)
            if (status is ConcertStatus.CountingDown) {
                if (ongoingEvent != null && ongoingEvent.kind != EventKind.CONCERT) {
                    item(key = "ongoing_rehearsal") {
                        OngoingRehearsalBanner(event = ongoingEvent)
                    }
                }
                if (nextEvent != null) {
                    item(key = "next_rehearsal") {
                        NextRehearsalCard(
                            event = nextEvent,
                            showAbsenceButton = uiState.nextAbsenceTarget != null,
                            onAbsenceClick = onOpenAbsenceSheet
                        )
                    }
                }
            } else if (status is ConcertStatus.Finished) {
                item(key = "post_concert_notice") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("no_next_rehearsal_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(VerdeSalviaContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = VerdeSalvia,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.concert_over_no_rehearsal),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BluArdesia
                                )
                                Text(
                                    text = "Puoi comunque consultare il repertorio e i brani del 25° anniversario.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Full schedule section header
            item(key = "schedule_header") {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    MusicStaffDivider()
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.all_rehearsals_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = BluArdesia
                            )
                            Text(
                                text = stringResource(R.string.all_rehearsals_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            tint = Terracotta,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // April 2027 group
            item(key = "month_april") {
                MonthSectionLabel(text = stringResource(R.string.month_april))
            }
            items(aprilEvents, key = { it.id }) { event ->
                ScheduleEventRow(
                    event = event,
                    nowMillis = nowMillis,
                    isNext = event.id == nextEvent?.id,
                    isOngoing = event.id == ongoingEvent?.id
                )
            }

            // May 2027 group
            item(key = "month_may") {
                MonthSectionLabel(
                    text = stringResource(R.string.month_may),
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(mayEvents, key = { it.id }) { event ->
                ScheduleEventRow(
                    event = event,
                    nowMillis = nowMillis,
                    isNext = event.id == nextEvent?.id,
                    isOngoing = event.id == ongoingEvent?.id
                )
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun ConcertHeroCard(status: ConcertStatus) {
    val isFinished = status is ConcertStatus.Finished
    val imageRes = if (isFinished) R.drawable.img_concert_finale else R.drawable.img_concert_hero
    val contentDesc = if (isFinished) {
        stringResource(R.string.cd_concert_finale)
    } else {
        stringResource(R.string.cd_concert_hero)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("concert_hero_card"),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 6.dp,
        color = BluArdesiaDeep
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = contentDesc,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                BluArdesiaDeep.copy(alpha = 0.50f),
                                BluArdesiaDeep.copy(alpha = 0.88f),
                                BluArdesiaDeep.copy(alpha = 0.96f)
                            )
                        )
                    )
            )

            AnimatedContent(
                targetState = status::class,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "concertHeroState"
            ) { _ ->
                when (status) {
                    is ConcertStatus.CountingDown -> CountdownHeroContent(parts = status.parts)
                    is ConcertStatus.InProgress -> ConcertLiveHeroContent()
                    is ConcertStatus.Finished -> ConcertFinishedHeroContent()
                }
            }
        }
    }
}

@Composable
private fun CountdownHeroContent(parts: CountdownParts) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = Terracotta,
            shape = RoundedCornerShape(50)
        ) {
            Text(
                text = stringResource(R.string.countdown_label),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.concert_title),
            style = MaterialTheme.typography.headlineLarge,
            color = Avorio,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.concert_date_place),
            style = MaterialTheme.typography.bodySmall,
            color = OroCaldo,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        val summaryText = when {
            parts.days > 1L -> stringResource(R.string.countdown_summary_plural, parts.days.toInt())
            parts.days == 1L -> stringResource(R.string.countdown_summary_singular)
            else -> stringResource(R.string.countdown_summary_today)
        }
        Text(
            text = summaryText,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = Avorio,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("countdown_summary_text")
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("countdown_timer_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CountdownUnitBox(
                value = parts.days.toString(),
                label = stringResource(R.string.countdown_days),
                modifier = Modifier.weight(1.15f)
            )
            CountdownUnitBox(
                value = String.format(Locale.ITALIAN, "%02d", parts.hours),
                label = stringResource(R.string.countdown_hours),
                modifier = Modifier.weight(1f)
            )
            CountdownUnitBox(
                value = String.format(Locale.ITALIAN, "%02d", parts.minutes),
                label = stringResource(R.string.countdown_minutes),
                modifier = Modifier.weight(1f)
            )
            CountdownUnitBox(
                value = String.format(Locale.ITALIAN, "%02d", parts.seconds),
                label = stringResource(R.string.countdown_seconds),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CountdownUnitBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, OroCaldo.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFeatureSettings = "tnum"
                ),
                color = Avorio,
                maxLines = 1
            )
            Text(
                text = label.uppercase(Locale.ITALIAN),
                style = MaterialTheme.typography.labelSmall,
                color = OroCaldo.copy(alpha = 0.92f)
            )
        }
    }
}

@Composable
private fun ConcertLiveHeroContent() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 28.dp)
            .testTag("concert_live_state"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = Terracotta,
            shape = RoundedCornerShape(50)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = stringResource(R.string.concert_live_badge),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.concert_live_title),
            style = MaterialTheme.typography.displayMedium,
            color = Avorio,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.concert_live_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = OroCaldo,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ConcertFinishedHeroContent() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 28.dp)
            .testTag("concert_finished_state"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = OroCaldo.copy(alpha = 0.22f),
            border = BorderStroke(1.dp, OroCaldo.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(50)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = OroCaldo,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = stringResource(R.string.concert_over_badge),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = OroCaldo
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.concert_over_title),
            style = MaterialTheme.typography.displayMedium,
            color = Avorio,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.concert_over_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = Avorio.copy(alpha = 0.88f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun OngoingRehearsalBanner(event: ChoirEvent) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = TerracottaContainer,
        border = BorderStroke(1.dp, Terracotta.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = TerracottaDeep,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.current_rehearsal_label),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = TerracottaDeep
                )
                Text(
                    text = "${event.title} · ${event.formattedTimeRange} · ${event.location}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun NextRehearsalCard(
    event: ChoirEvent,
    showAbsenceButton: Boolean,
    onAbsenceClick: () -> Unit
) {
    val labelText = if (event.kind == EventKind.CONCERT) {
        stringResource(R.string.next_event_concert_label)
    } else {
        stringResource(R.string.next_rehearsal_label)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("next_rehearsal_card"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, Terracotta.copy(alpha = 0.5f)),
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Terracotta)
                    )
                    Text(
                        text = labelText,
                        style = MaterialTheme.typography.labelMedium,
                        color = TerracottaDeep
                    )
                }
                EventKindBadge(kind = event.kind, isHighlighted = true)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Calendar date stamp block
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BluArdesia,
                    modifier = Modifier.width(64.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = event.dayOfWeekShort.uppercase(Locale.ITALIAN),
                            style = MaterialTheme.typography.labelSmall,
                            color = OroCaldo
                        )
                        Text(
                            text = event.day.toString(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Avorio
                        )
                        Text(
                            text = event.monthShortUpper,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Avorio.copy(alpha = 0.85f)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = BluArdesia
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = Terracotta,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = event.formattedTimeRange,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = event.location,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (showAbsenceButton) {
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onAbsenceClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("absence_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Terracotta,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EventBusy,
                        contentDescription = stringResource(R.string.cd_absence_button),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.absence_button_label),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EditNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Prepara il messaggio per Elena",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthSectionLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(Locale.ITALIAN),
        style = MaterialTheme.typography.labelMedium,
        color = TerracottaDeep,
        modifier = modifier.padding(start = 4.dp, top = 4.dp, bottom = 2.dp)
    )
}

@Composable
private fun ScheduleEventRow(
    event: ChoirEvent,
    nowMillis: Long,
    isNext: Boolean,
    isOngoing: Boolean
) {
    val isPast = nowMillis >= event.endMillis
    val isConcert = event.kind == EventKind.CONCERT

    val containerColor = when {
        isConcert && !isPast -> BluArdesia
        isNext -> TerracottaContainer.copy(alpha = 0.42f)
        isOngoing -> TerracottaContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        isConcert && !isPast -> OroCaldo.copy(alpha = 0.55f)
        isNext -> Terracotta.copy(alpha = 0.55f)
        isOngoing -> Terracotta
        else -> MaterialTheme.colorScheme.outline
    }
    val primaryTextColor = if (isConcert && !isPast) Avorio else BluArdesia
    val secondaryTextColor = if (isConcert && !isPast) OroCaldo else MaterialTheme.colorScheme.onSurfaceVariant
    val rowAlpha = if (isPast && !isConcert) 0.58f else if (isPast && isConcert) 0.72f else 1f

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(rowAlpha)
            .testTag("schedule_event_${event.id}"),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(if (isNext || isOngoing || (isConcert && !isPast)) 1.3.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Compact date column
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = when {
                    isConcert && !isPast -> Color.White.copy(alpha = 0.14f)
                    isNext || isOngoing -> Terracotta
                    isPast -> MaterialTheme.colorScheme.surfaceVariant
                    else -> BluArdesiaContainer.copy(alpha = 0.7f)
                },
                modifier = Modifier.width(50.dp)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = event.dayOfWeekShort,
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            isConcert && !isPast -> OroCaldo
                            isNext || isOngoing -> Color.White.copy(alpha = 0.9f)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Text(
                        text = event.day.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = when {
                            isConcert && !isPast -> Avorio
                            isNext || isOngoing -> Color.White
                            else -> BluArdesia
                        }
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = primaryTextColor,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${event.formattedTimeRange} · ${event.location}",
                    style = MaterialTheme.typography.bodySmall,
                    color = secondaryTextColor
                )
            }

            // Status / Kind badge on right
            when {
                isOngoing -> EditorialTagPill(
                    text = stringResource(R.string.badge_ongoing),
                    containerColor = Terracotta,
                    contentColor = Color.White
                )
                isNext && !isConcert -> EditorialTagPill(
                    text = stringResource(R.string.badge_next),
                    containerColor = TerracottaContainer,
                    contentColor = TerracottaDeep
                )
                isPast -> Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = stringResource(R.string.badge_past),
                    tint = if (isConcert) OroCaldo else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                else -> EventKindBadge(kind = event.kind, isHighlighted = isConcert && !isPast)
            }
        }
    }
}

@Composable
private fun EventKindBadge(
    kind: EventKind,
    isHighlighted: Boolean
) {
    when (kind) {
        EventKind.EXTRAORDINARY_REHEARSAL -> EditorialTagPill(
            text = stringResource(R.string.badge_extraordinary),
            containerColor = TerracottaContainer,
            contentColor = TerracottaDeep
        )
        EventKind.JOINT_REHEARSAL -> EditorialTagPill(
            text = stringResource(R.string.badge_albada),
            containerColor = BluArdesiaContainer,
            contentColor = BluArdesia
        )
        EventKind.CONCERT -> EditorialTagPill(
            text = stringResource(R.string.badge_concert),
            containerColor = if (isHighlighted) OroCaldo else Terracotta,
            contentColor = if (isHighlighted) BluArdesiaDeep else Color.White
        )
        EventKind.REGULAR_REHEARSAL -> Unit
    }
}

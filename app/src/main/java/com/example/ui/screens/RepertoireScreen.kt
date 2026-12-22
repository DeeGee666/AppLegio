package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.RepertoirePiece
import com.example.data.RepertoireTag
import com.example.data.VoiceSection
import com.example.ui.LeggioUiState
import com.example.ui.components.EditorialTagPill
import com.example.ui.theme.BluArdesia
import com.example.ui.theme.BluArdesiaContainer
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TerracottaContainer
import com.example.ui.theme.TerracottaDeep
import com.example.ui.theme.VerdeSalvia
import com.example.ui.theme.VerdeSalviaContainer
import java.util.Locale

@Composable
fun RepertoireScreen(
    uiState: LeggioUiState,
    onToggleStudied: (String) -> Unit,
    onOpenSectionSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val section = uiState.selectedSection ?: return
    val pieces = uiState.filteredRepertoire
    val studiedIds = uiState.currentStudiedIds
    val studiedCount = uiState.studiedCount
    val totalCount = pieces.size
    val progress = if (totalCount > 0) studiedCount.toFloat() / totalCount else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(stiffness = 280f),
        label = "studyProgress"
    )
    val allDone = totalCount > 0 && studiedCount == totalCount

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "repertoire_header") {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.repertoire_title, section.displayName),
                                style = MaterialTheme.typography.headlineLarge,
                                color = BluArdesia
                            )
                            Text(
                                text = stringResource(R.string.repertoire_filter_note, section.displayName),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            onClick = onOpenSectionSheet,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.testTag("repertoire_change_section_button")
                        ) {
                            Text(
                                text = "Cambia",
                                style = MaterialTheme.typography.labelLarge,
                                color = BluArdesia,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Study progress card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("repertoire_progress_card"),
                        shape = RoundedCornerShape(20.dp),
                        color = if (allDone) VerdeSalviaContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (allDone) VerdeSalvia.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
                        ),
                        shadowElevation = 2.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (allDone) Icons.Rounded.CheckCircle else Icons.Rounded.LibraryMusic,
                                        contentDescription = null,
                                        tint = if (allDone) VerdeSalvia else Terracotta,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.repertoire_progress, studiedCount, totalCount),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (allDone) VerdeSalvia else BluArdesia
                                    )
                                }
                                Text(
                                    text = "${(progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = if (allDone) VerdeSalvia else Terracotta
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = if (allDone) VerdeSalvia else Terracotta,
                                trackColor = if (allDone) {
                                    VerdeSalvia.copy(alpha = 0.2f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                strokeCap = StrokeCap.Round
                            )

                            if (allDone) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.repertoire_all_done),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VerdeSalvia
                                )
                            }
                        }
                    }
                }
            }

            itemsIndexed(pieces, key = { _, piece -> piece.id }) { index, piece ->
                val isStudied = piece.id in studiedIds
                RepertoirePieceCard(
                    index = index + 1,
                    piece = piece,
                    activeSection = section,
                    isStudied = isStudied,
                    onToggle = { onToggleStudied(piece.id) }
                )
            }

            item(key = "rep_footer") {
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun RepertoirePieceCard(
    index: Int,
    piece: RepertoirePiece,
    activeSection: VoiceSection,
    isStudied: Boolean,
    onToggle: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (isStudied) VerdeSalviaContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
        label = "pieceCardBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isStudied) VerdeSalvia.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline,
        label = "pieceCardBorder"
    )
    val checkBg by animateColorAsState(
        targetValue = if (isStudied) VerdeSalvia else Color.Transparent,
        label = "checkBg"
    )
    val checkBorder by animateColorAsState(
        targetValue = if (isStudied) VerdeSalvia else BluArdesia.copy(alpha = 0.35f),
        label = "checkBorder"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onToggle)
            .testTag("piece_card_${piece.id}"),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(if (isStudied) 1.3.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Order number like a concert program
            Text(
                text = String.format(Locale.ITALIAN, "%02d", index),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFeatureSettings = "tnum"
                ),
                color = if (isStudied) VerdeSalvia else Terracotta.copy(alpha = 0.72f)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = piece.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = BluArdesia
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = piece.composer,
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (piece.tag) {
                        RepertoireTag.TENORS_BASSES_ONLY -> EditorialTagPill(
                            text = stringResource(R.string.repertoire_tag_tb),
                            containerColor = BluArdesiaContainer,
                            contentColor = BluArdesia
                        )
                        RepertoireTag.SOPRANO_SOLO -> EditorialTagPill(
                            text = stringResource(R.string.repertoire_tag_soprano_solo),
                            containerColor = if (activeSection == VoiceSection.SOPRANI) {
                                TerracottaContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = if (activeSection == VoiceSection.SOPRANI) {
                                TerracottaDeep
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        RepertoireTag.ALBADA_FINALE -> EditorialTagPill(
                            text = stringResource(R.string.repertoire_tag_albada),
                            containerColor = BluArdesiaContainer,
                            contentColor = BluArdesia
                        )
                        RepertoireTag.ALL -> Text(
                            text = stringResource(R.string.repertoire_tag_all),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }

                    if (isStudied) {
                        EditorialTagPill(
                            text = stringResource(R.string.repertoire_studied),
                            containerColor = VerdeSalviaContainer,
                            contentColor = VerdeSalvia
                        )
                    }
                }
            }

            // Accessible 48dp touch area for studied checkbox
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .testTag("piece_check_${piece.id}"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.size(28.dp),
                    shape = CircleShape,
                    color = if (isStudied) checkBg else Color.White.copy(alpha = 0.7f),
                    border = BorderStroke(1.8.dp, checkBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isStudied) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = stringResource(R.string.cd_uncheck_studied),
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

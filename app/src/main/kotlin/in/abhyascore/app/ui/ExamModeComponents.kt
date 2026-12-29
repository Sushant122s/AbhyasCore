package `in`.abhyascore.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import `in`.abhyascore.core.designsystem.*

/**
 * Exam-format-specific UI components distinguishing:
 * - SSC CBT locked sectional timing strip
 * - NEET-style OMR bubble-sheet response widget
 */
@Composable
fun CbtSectionLockBar(
    sectionNames: List<String>,
    activeSectionIndex: Int,
    lockedSectionIndices: Set<Int>,
    onSelectSection: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)
    ) {
        items(sectionNames.indices.toList()) { idx ->
            val isActive = idx == activeSectionIndex
            val isLocked = idx in lockedSectionIndices
            Surface(
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .clickable(enabled = !isLocked) { onSelectSection(idx) },
                shape = RoundedCornerShape(AbhyasRadius.chip),
                color = when {
                    isActive -> MaterialTheme.colorScheme.primary
                    isLocked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    else -> MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isLocked) {
                        Icon(
                            Icons.Outlined.Lock,
                            contentDescription = "Locked section",
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        sectionNames[idx],
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun OmrBubbleSheetCard(
    questionNumber: Int,
    optionIds: List<String>,
    selectedOptionId: String?,
    onSelectOption: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AbhyasRadius.card),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(AbhyasSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)
        ) {
            Text(
                "OMR Answer Sheet — Q$questionNumber",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                optionIds.forEach { optId ->
                    val filled = selectedOptionId == optId
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background)
                            .border(
                                width = if (filled) 2.dp else 1.5.dp,
                                color = if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                shape = CircleShape
                            )
                            .clickable { onSelectOption(optId) }
                            .semantics { contentDescription = "OMR bubble $optId" },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            optId,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (filled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Text(
                if (selectedOptionId != null) "Marked bubble: $selectedOptionId" else "Tap a circle to darken your OMR response",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

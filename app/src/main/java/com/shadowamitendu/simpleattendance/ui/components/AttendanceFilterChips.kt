package com.shadowamitendu.simpleattendance.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.shadowamitendu.simpleattendance.AttendanceFilter

@Composable
fun AttendanceFilterChips(
    selectedFilter: AttendanceFilter,
    onFilterSelected: (AttendanceFilter) -> Unit,
    threshold: Float = 75f,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ── 1. ACTIVE STUDENTS (Default Primary) ───────────────────────────
        val isActive = selectedFilter == AttendanceFilter.ALL
        FilterChip(
            selected = isActive,
            onClick = { onFilterSelected(AttendanceFilter.ALL) },
            label = { Text("Active") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.People,
                    contentDescription = "Active Students",
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )

        // ── 2. DEFAULTERS (Warning) ───────────────────────────────────────
        val isDefaulters = selectedFilter == AttendanceFilter.DEFAULTERS
        FilterChip(
            selected = isDefaulters,
            onClick = { onFilterSelected(AttendanceFilter.DEFAULTERS) },
            label = { Text("Defaulters (<${threshold.toInt()}%)") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Defaulters",
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer,
                selectedLeadingIconColor = MaterialTheme.colorScheme.onErrorContainer
            )
        )

        // ── 3. PRESENT TODAY (Emerald) ────────────────────────────────────
        val isPresent = selectedFilter == AttendanceFilter.PRESENT_TODAY
        FilterChip(
            selected = isPresent,
            onClick = { onFilterSelected(AttendanceFilter.PRESENT_TODAY) },
            label = { Text("Present") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Present Today",
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFFDCFCE7),
                selectedLabelColor = Color(0xFF15803D),
                selectedLeadingIconColor = Color(0xFF15803D)
            )
        )

        // ── 4. ABSENT TODAY (Rose) ────────────────────────────────────────
        val isAbsent = selectedFilter == AttendanceFilter.ABSENT_TODAY
        FilterChip(
            selected = isAbsent,
            onClick = { onFilterSelected(AttendanceFilter.ABSENT_TODAY) },
            label = { Text("Absent") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Absent Today",
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFFFFDAD6),
                selectedLabelColor = Color(0xFF93000A),
                selectedLeadingIconColor = Color(0xFF93000A)
            )
        )

        // ── 5. LEFT EARLY (Amber) ─────────────────────────────────────────
        val isLeftEarly = selectedFilter == AttendanceFilter.LEFT_EARLY
        FilterChip(
            selected = isLeftEarly,
            onClick = { onFilterSelected(AttendanceFilter.LEFT_EARLY) },
            label = { Text("Left Early") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Left Early Today",
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFFFEF3C7),
                selectedLabelColor = Color(0xFFB45309),
                selectedLeadingIconColor = Color(0xFFB45309)
            )
        )

        // ── 6. LEFT COLLEGE (Slate) ───────────────────────────────────────
        val isLeftCollege = selectedFilter == AttendanceFilter.LEFT_COLLEGE
        FilterChip(
            selected = isLeftCollege,
            onClick = { onFilterSelected(AttendanceFilter.LEFT_COLLEGE) },
            label = { Text("Left College") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.PersonOff,
                    contentDescription = "Left College (Withdrawn)",
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                selectedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                selectedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

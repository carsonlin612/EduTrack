package com.edutrack.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.edutrack.app.data.entity.Subject
import com.edutrack.app.data.model.SessionWithSubject
import com.edutrack.app.ui.components.EduTrackTopAppBar
import com.edutrack.app.ui.components.EmptyState
import com.edutrack.app.ui.components.SubjectAvatar
import com.edutrack.app.util.formatFullDate
import com.edutrack.app.util.toEpochMillis
import com.edutrack.app.util.toLocalDate
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Add / Edit Study Session form.
 *
 * All validation is performed before the save callback is invoked, and each
 * field shows an inline error message. The date picker works in UTC (as
 * Material 3 expects) and is converted back to a local day before saving.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionFormScreen(
    sessionId: Long,
    existing: SessionWithSubject?,
    subjects: List<Subject>,
    isLoading: Boolean,
    onBack: () -> Unit,
    onSave: (Long, Long, Int, Long, String) -> Unit,
    onManageSubjects: () -> Unit
) {
    val isEditing = sessionId != 0L

    var selectedSubjectId by rememberSaveable(sessionId) { mutableStateOf<Long?>(null) }
    var durationText by rememberSaveable(sessionId) { mutableStateOf("") }
    var notes by rememberSaveable(sessionId) { mutableStateOf("") }
    var dateMillis by rememberSaveable(sessionId) {
        mutableStateOf(LocalDate.now().toEpochMillis())
    }
    var subjectError by rememberSaveable(sessionId) { mutableStateOf<String?>(null) }
    var durationError by rememberSaveable(sessionId) { mutableStateOf<String?>(null) }
    var submitted by rememberSaveable(sessionId) { mutableStateOf(false) }
    var prefilled by rememberSaveable(sessionId) { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(existing) {
        if (!prefilled && existing != null) {
            selectedSubjectId = existing.session.subjectId
            durationText = existing.session.durationMinutes.toString()
            notes = existing.session.notes
            dateMillis = existing.session.date
            prefilled = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            EduTrackTopAppBar(
                title = if (isEditing) "Edit Session" else "Log Study Session",
                onBack = onBack
            )
        }
    ) { padding ->
        when {
            isEditing && existing == null && isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            isEditing && existing == null -> {
                EmptyState(
                    icon = Icons.Filled.DateRange,
                    title = "Session not found",
                    message = "It may have been deleted. Go back to your history.",
                    actionLabel = "Go back",
                    onAction = onBack,
                    modifier = Modifier.padding(padding)
                )
            }

            subjects.isEmpty() -> {
                EmptyState(
                    icon = Icons.Filled.Add,
                    title = "Add a subject first",
                    message = "Every study session belongs to a subject. Create one to get started.",
                    actionLabel = "Go to Subjects",
                    onAction = onManageSubjects,
                    modifier = Modifier.padding(padding)
                )
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isEditing) "Update the details of this study session."
                        else "Record what you studied, for how long, and add a note.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(20.dp))

                    SubjectSelector(
                        subjects = subjects,
                        selectedSubjectId = selectedSubjectId,
                        error = subjectError,
                        onSubjectSelected = { id ->
                            selectedSubjectId = id
                            subjectError = null
                        }
                    )

                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { input ->
                            val filtered = input.filter { it.isDigit() }.take(3)
                            durationText = filtered
                            if (submitted) durationError = validateDuration(filtered)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Duration") },
                        placeholder = { Text("e.g. 45") },
                        suffix = { Text("minutes") },
                        singleLine = true,
                        isError = durationError != null,
                        supportingText = {
                            Text(
                                text = durationError ?: "Minutes spent studying (1–720).",
                                color = if (durationError != null)
                                    MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(15, 30, 45, 60, 90, 120).forEach { minutes ->
                            FilterChip(
                                selected = durationText == minutes.toString(),
                                onClick = {
                                    durationText = minutes.toString()
                                    if (submitted) durationError = validateDuration(durationText)
                                },
                                label = { Text("${minutes}m") }
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    DateField(
                        dateMillis = dateMillis,
                        onClick = { showDatePicker = true }
                    )

                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { if (it.length <= 300) notes = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Notes (optional)") },
                        placeholder = { Text("What did you work on?") },
                        minLines = 3,
                        maxLines = 5,
                        supportingText = {
                            Text(
                                text = "${notes.length}/300",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.End
                            )
                        }
                    )

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = {
                            submitted = true
                            subjectError = if (selectedSubjectId == null)
                                "Please choose a subject" else null
                            durationError = validateDuration(durationText)

                            val subjectId = selectedSubjectId
                            val minutes = durationText.toIntOrNull()
                            if (subjectError == null && durationError == null &&
                                subjectId != null && minutes != null
                            ) {
                                onSave(sessionId, subjectId, minutes, dateMillis, notes)
                                onBack()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (isEditing) "Save changes" else "Save session",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (showDatePicker) {
        val initialUtcMillis = dateMillis.toLocalDate()
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialUtcMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { utcMillis ->
                            dateMillis = Instant.ofEpochMilli(utcMillis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toEpochMillis()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubjectSelector(
    subjects: List<Subject>,
    selectedSubjectId: Long?,
    error: String?,
    onSubjectSelected: (Long) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = subjects.firstOrNull { it.id == selectedSubjectId }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selected?.name.orEmpty(),
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
            label = { Text("Subject") },
            placeholder = { Text("Select a subject") },
            leadingIcon = {
                if (selected != null) {
                    SubjectAvatar(
                        name = selected.name,
                        colorArgb = selected.colorArgb,
                        size = 26.dp
                    )
                }
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            isError = error != null,
            supportingText = error?.let { message ->
                { Text(message, color = MaterialTheme.colorScheme.error) }
            }
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            subjects.forEach { subject ->
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SubjectAvatar(
                                name = subject.name,
                                colorArgb = subject.colorArgb,
                                size = 28.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(subject.name)
                        }
                    },
                    onClick = {
                        onSubjectSelected(subject.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun DateField(
    dateMillis: Long,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Date",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = formatFullDate(dateMillis),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Icon(
                imageVector = Icons.Filled.DateRange,
                contentDescription = "Choose date",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/** Returns the error text for the duration field, or null when it is valid. */
private fun validateDuration(input: String): String? {
    if (input.isBlank()) return "Duration is required"
    val value = input.toIntOrNull() ?: return "Enter a whole number of minutes"
    if (value <= 0) return "Duration must be greater than 0"
    if (value > 720) return "A session cannot exceed 720 minutes (12 hours)"
    return null
}

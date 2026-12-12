package com.edutrack.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import com.edutrack.app.data.entity.Subject
import com.edutrack.app.ui.components.EduTrackTopAppBar
import com.edutrack.app.ui.components.EmptyState
import com.edutrack.app.ui.components.ProgressBar
import com.edutrack.app.ui.components.StatTile
import com.edutrack.app.ui.components.SubjectAvatar
import com.edutrack.app.ui.model.SubjectProgress
import com.edutrack.app.ui.theme.SubjectColorOptions
import com.edutrack.app.util.formatDuration
import com.edutrack.app.util.formatGoalHours
import com.edutrack.app.util.hoursToMinutes
import com.edutrack.app.util.minutesToHoursInput
import kotlinx.coroutines.launch

/**
 * Subject Manager: full CRUD over subjects (name, colour tag, weekly goal).
 * Add and edit share one dialog; deletion is confirmed because it also removes
 * the subject's sessions.
 */
@Composable
fun SubjectManagerScreen(
    subjects: List<Subject>,
    progress: List<SubjectProgress>,
    isNameTaken: suspend (String, Long) -> Boolean,
    onSaveSubject: (Long, String, Long, Int) -> Unit,
    onDeleteSubject: (Subject) -> Unit
) {
    var showFormDialog by remember { mutableStateOf(false) }
    var editingSubject by remember { mutableStateOf<Subject?>(null) }
    var deletingSubject by remember { mutableStateOf<Subject?>(null) }

    val weeklyGoalTotal = subjects.sumOf { it.weeklyGoalMinutes }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            EduTrackTopAppBar(
                title = "Subject Manager",
                actions = {
                    IconButton(
                        onClick = {
                            editingSubject = null
                            showFormDialog = true
                        }
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add subject")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Organise your study by subject. Each subject has its own colour tag and a weekly time goal.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (subjects.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatTile(
                            label = "Subjects",
                            value = "${subjects.size}",
                            icon = Icons.AutoMirrored.Filled.List,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            label = "Weekly target",
                            value = formatGoalHours(weeklyGoalTotal),
                            icon = Icons.Filled.DateRange,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (subjects.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.AutoMirrored.Filled.List,
                        title = "No subjects yet",
                        message = "Add your first subject to begin tracking study time.",
                        actionLabel = "Add subject",
                        onAction = {
                            editingSubject = null
                            showFormDialog = true
                        }
                    )
                }
            } else {
                items(subjects, key = { "subject-${it.id}" }) { subject ->
                    val subjectProgress = progress.firstOrNull { it.subject.id == subject.id }
                    SubjectRow(
                        subject = subject,
                        progress = subjectProgress,
                        onEdit = {
                            editingSubject = subject
                            showFormDialog = true
                        },
                        onDelete = { deletingSubject = subject }
                    )
                }
            }
        }
    }

    if (showFormDialog) {
        SubjectFormDialog(
            initial = editingSubject,
            isNameTaken = isNameTaken,
            onDismiss = { showFormDialog = false },
            onSave = { id, name, color, goalMinutes ->
                onSaveSubject(id, name, color, goalMinutes)
                showFormDialog = false
            }
        )
    }

    deletingSubject?.let { subject ->
        val sessionCount = progress.firstOrNull { it.subject.id == subject.id }?.sessionCount ?: 0
        AlertDialog(
            onDismissRequest = { deletingSubject = null },
            title = { Text("Delete “${subject.name}”?") },
            text = {
                Text(
                    if (sessionCount > 0)
                        "This will also delete $sessionCount logged session${if (sessionCount == 1) "" else "s"}. This action cannot be undone."
                    else
                        "This subject has no sessions. This action cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteSubject(subject)
                        deletingSubject = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingSubject = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SubjectRow(
    subject: Subject,
    progress: SubjectProgress?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val color = Color(subject.colorArgb)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SubjectAvatar(name = subject.name, colorArgb = subject.colorArgb, size = 46.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Goal ${formatGoalHours(subject.weeklyGoalMinutes)} per week",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit ${subject.name}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete ${subject.name}",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            ProgressBar(
                progress = progress?.weeklyProgress ?: 0f,
                color = color,
                modifier = Modifier.padding(end = 8.dp)
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${formatDuration(progress?.minutesThisWeek ?: 0)} this week",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${progress?.sessionCount ?: 0} sessions · ${formatDuration(progress?.totalMinutes ?: 0)} total",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SubjectFormDialog(
    initial: Subject?,
    isNameTaken: suspend (String, Long) -> Boolean,
    onDismiss: () -> Unit,
    onSave: (Long, String, Long, Int) -> Unit
) {
    var name by rememberSaveable(initial?.id) { mutableStateOf(initial?.name.orEmpty()) }
    var goalHours by rememberSaveable(initial?.id) {
        mutableStateOf(initial?.let { minutesToHoursInput(it.weeklyGoalMinutes) }.orEmpty())
    }
    var selectedColor by rememberSaveable(initial?.id) {
        mutableStateOf(initial?.colorArgb ?: SubjectColorOptions.first())
    }
    var nameError by rememberSaveable(initial?.id) { mutableStateOf<String?>(null) }
    var goalError by rememberSaveable(initial?.id) { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun validateName(): String? = when {
        name.isBlank() -> "Subject name is required"
        name.trim().length < 2 -> "Use at least 2 characters"
        name.trim().length > 30 -> "Keep the name under 30 characters"
        else -> null
    }

    fun validateGoal(): String? {
        if (goalHours.isBlank()) return "Weekly goal is required"
        val minutes = hoursToMinutes(goalHours) ?: return "Enter a number, e.g. 5 or 2.5"
        return when {
            minutes <= 0 -> "Goal must be greater than 0"
            minutes > 40 * 60 -> "Keep the weekly goal at 40 hours or less"
            else -> null
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initial == null) "New subject" else "Edit subject")
        },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        if (it.length <= 30) {
                            name = it
                            nameError = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Subject name") },
                    placeholder = { Text("e.g. Database Systems") },
                    singleLine = true,
                    isError = nameError != null,
                    supportingText = nameError?.let { message ->
                        { Text(message, color = MaterialTheme.colorScheme.error) }
                    }
                )

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "Colour tag",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SubjectColorOptions.forEach { argb ->
                        val selected = argb == selectedColor
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(argb))
                                .border(
                                    width = if (selected) 3.dp else 0.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface
                                    else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = argb },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected colour",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = goalHours,
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() || it == '.' }.take(4)
                        goalHours = filtered
                        goalError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Weekly goal") },
                    placeholder = { Text("e.g. 5") },
                    suffix = { Text("hours / week") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = goalError != null,
                    supportingText = goalError?.let { message ->
                        { Text(message, color = MaterialTheme.colorScheme.error) }
                    }
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving,
                onClick = {
                    nameError = validateName()
                    goalError = validateGoal()
                    if (nameError == null && goalError == null) {
                        val minutes = hoursToMinutes(goalHours) ?: return@TextButton
                        saving = true
                        scope.launch {
                            val taken = isNameTaken(name.trim(), initial?.id ?: 0L)
                            if (taken) {
                                nameError = "A subject with this name already exists"
                                saving = false
                            } else {
                                onSave(
                                    initial?.id ?: 0L,
                                    name.trim(),
                                    selectedColor,
                                    minutes
                                )
                            }
                        }
                    }
                }
            ) {
                Text(if (saving) "Saving…" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

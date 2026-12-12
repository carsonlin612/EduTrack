package com.edutrack.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A subject that the student is studying (for example "Database Systems").
 *
 * [colorArgb] stores the colour tag as a packed ARGB value so the same colour
 * can be rendered on every screen without keeping a separate colour table.
 * [weeklyGoalMinutes] is stored in minutes to keep all duration arithmetic in
 * one unit; the UI converts it to hours for display and input.
 */
@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val colorArgb: Long,
    val weeklyGoalMinutes: Int
)

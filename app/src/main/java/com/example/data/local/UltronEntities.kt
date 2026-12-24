package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val content: String,
    val category: String,
    val pinned: Boolean = false,
    val source: String = "USER",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "command_logs")
data class CommandLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val rawCommand: String,
    val detectedLanguage: String,
    val actionType: String,
    val executionMode: String,
    val targetApp: String,
    val status: String,
    val resultSummary: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "creator_projects")
data class CreatorProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val topic: String,
    val format: String,
    val language: String,
    val hook: String,
    val script: String,
    val scenes: String,
    val thumbnailPrompt: String,
    val title: String,
    val description: String,
    val tags: String,
    val scheduledTime: String,
    val status: String = "SAMPLE_BLUEPRINT",
    val isPlaceholder: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

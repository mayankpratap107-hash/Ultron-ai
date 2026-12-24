package com.example.data.repository

import com.example.data.local.CommandLogEntity
import com.example.data.local.CreatorProjectEntity
import com.example.data.local.MemoryEntity
import com.example.data.local.UltronDao
import com.example.data.model.MemoryCategory
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class UltronRepository(private val dao: UltronDao) {

    val memories: Flow<List<MemoryEntity>> = dao.observeAllMemories()
    val recentCommands: Flow<List<CommandLogEntity>> = dao.observeRecentCommands()
    val creatorProjects: Flow<List<CreatorProjectEntity>> = dao.observeCreatorProjects()

    suspend fun saveMemory(
        title: String,
        content: String,
        category: MemoryCategory,
        pinned: Boolean = false,
        source: String = "USER"
    ): Long {
        val now = System.currentTimeMillis()
        return dao.insertMemory(
            MemoryEntity(
                title = title.trim(),
                content = content.trim(),
                category = category.name,
                pinned = pinned,
                source = source,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateMemory(memory: MemoryEntity) {
        dao.updateMemory(memory.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteMemory(id: Long) = dao.deleteMemoryById(id)

    suspend fun searchMemories(query: String): List<MemoryEntity> = dao.searchMemories(query)

    suspend fun exportMemoriesJson(): String {
        val list = dao.getAllMemoriesOnce()
        val array = JSONArray()
        list.forEach { m ->
            array.put(JSONObject().apply {
                put("title", m.title)
                put("content", m.content)
                put("category", m.category)
                put("pinned", m.pinned)
                put("source", m.source)
                put("createdAt", m.createdAt)
                put("updatedAt", m.updatedAt)
            })
        }
        return JSONObject().apply {
            put("app", "ULTRON")
            put("exportedAt", System.currentTimeMillis())
            put("count", list.size)
            put("memories", array)
        }.toString(2)
    }

    suspend fun restoreMemoriesJson(rawJson: String): Result<Int> = runCatching {
        val root = JSONObject(rawJson)
        val array = root.getJSONArray("memories")
        val imported = mutableListOf<MemoryEntity>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val now = System.currentTimeMillis()
            imported.add(
                MemoryEntity(
                    title = obj.getString("title").trim(),
                    content = obj.getString("content").trim(),
                    category = MemoryCategory.fromName(obj.optString("category")).name,
                    pinned = obj.optBoolean("pinned", false),
                    source = obj.optString("source", "RESTORED"),
                    createdAt = obj.optLong("createdAt", now),
                    updatedAt = now
                )
            )
        }
        dao.insertMemories(imported)
        imported.size
    }

    suspend fun logCommand(
        rawCommand: String,
        detectedLanguage: String,
        actionType: String,
        executionMode: String,
        targetApp: String,
        status: String,
        resultSummary: String
    ) {
        dao.insertCommandLog(
            CommandLogEntity(
                rawCommand = rawCommand,
                detectedLanguage = detectedLanguage,
                actionType = actionType,
                executionMode = executionMode,
                targetApp = targetApp,
                status = status,
                resultSummary = resultSummary
            )
        )
    }

    suspend fun clearCommandLogs() = dao.clearCommandLogs()

    suspend fun clearAllMemories() = dao.clearAllMemories()

    suspend fun saveCreatorProject(project: CreatorProjectEntity): Long = dao.insertCreatorProject(project)

    suspend fun deleteCreatorProject(id: Long) = dao.deleteCreatorProject(id)
}

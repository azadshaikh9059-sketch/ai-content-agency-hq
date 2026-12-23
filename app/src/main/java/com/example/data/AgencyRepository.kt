package com.example.data

import com.example.data.ai.AgencyAiService
import com.example.data.ai.RefreshedDepartment
import com.example.data.local.AgencyDao
import com.example.data.local.BriefEntity
import com.example.data.local.CastCharacterEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AgencyRepository(
    private val dao: AgencyDao,
    private val aiService: AgencyAiService,
) {
    val allBriefs: Flow<List<AgencyBrief>> = dao.observeAllBriefs().map { list ->
        list.mapNotNull { it.toDomainOrNull() }
    }

    val castCharacters: Flow<List<CastCharacter>> = dao.observeCastCharacters().map { list ->
        list.map { it.toDomain() }
    }

    fun observeBrief(id: Long): Flow<AgencyBrief?> = dao.observeBriefById(id).map { entity ->
        entity?.toDomainOrNull()
    }

    suspend fun generateAndSaveBrief(
        taskInput: String,
        selectedCharacters: List<CastCharacter>,
        initialStatus: PipelineStatus = PipelineStatus.SCRIPT_READY,
        onProgress: (stageIndex: Int, label: String, streamedChars: Int) -> Unit,
    ): AgencyBrief {
        val parsed = aiService.generateFullBrief(
            taskInput = taskInput,
            selectedCharacters = selectedCharacters,
            onProgress = onProgress,
        )
        val now = System.currentTimeMillis()
        val payloadJson = AgencyJsonCodec.briefPayloadToJson(
            title = parsed.title,
            deptA = parsed.deptA,
            deptB = parsed.deptB,
            deptD = parsed.deptD,
            deptC = parsed.deptC,
            status = initialStatus,
        )
        val entity = BriefEntity(
            taskInput = taskInput,
            title = parsed.title,
            createdAtMillis = now,
            isFavorite = false,
            payloadJson = payloadJson,
        )
        val newId = dao.insertBrief(entity)
        return AgencyBrief(
            id = newId,
            taskInput = taskInput,
            title = parsed.title,
            createdAtMillis = now,
            isFavorite = false,
            status = initialStatus,
            deptA = parsed.deptA,
            deptB = parsed.deptB,
            deptD = parsed.deptD,
            deptC = parsed.deptC,
        )
    }

    suspend fun createTrackerBrief(
        title: String,
        taskInput: String,
        status: PipelineStatus,
        deptA: DeptAResearch = DeptAResearch(title, "", "", ""),
        deptB: DeptBEditing = DeptBEditing("", emptyList(), "", ""),
        deptD: DeptDCartoon = DeptDCartoon(title, emptyList(), emptyList()),
        deptC: DeptCUpload = defaultEmptyDeptC(),
    ): AgencyBrief {
        val now = System.currentTimeMillis()
        val safeTitle = title.trim().ifBlank { "New Reel Idea" }
        val payloadJson = AgencyJsonCodec.briefPayloadToJson(
            title = safeTitle,
            deptA = deptA,
            deptB = deptB,
            deptD = deptD,
            deptC = deptC,
            status = status,
        )
        val entity = BriefEntity(
            taskInput = taskInput,
            title = safeTitle,
            createdAtMillis = now,
            isFavorite = false,
            payloadJson = payloadJson,
        )
        val newId = dao.insertBrief(entity)
        return AgencyBrief(
            id = newId,
            taskInput = taskInput,
            title = safeTitle,
            createdAtMillis = now,
            isFavorite = false,
            status = status,
            deptA = deptA,
            deptB = deptB,
            deptD = deptD,
            deptC = deptC,
        )
    }

    suspend fun saveUpdatedBrief(brief: AgencyBrief) {
        val payloadJson = AgencyJsonCodec.briefPayloadToJson(
            title = brief.title,
            deptA = brief.deptA,
            deptB = brief.deptB,
            deptD = brief.deptD,
            deptC = brief.deptC,
            status = brief.status,
        )
        dao.updatePayload(brief.id, payloadJson)
    }

    suspend fun updateBriefStatus(brief: AgencyBrief, newStatus: PipelineStatus): AgencyBrief {
        val updated = brief.copy(status = newStatus)
        saveUpdatedBrief(updated)
        return updated
    }

    suspend fun regenerateSingleDepartment(
        brief: AgencyBrief,
        department: DepartmentTab,
        selectedCharacters: List<CastCharacter>,
        extraDirection: String = "",
    ): AgencyBrief {
        val refreshed = aiService.regenerateDepartment(
            department = department,
            taskInput = brief.taskInput,
            briefTitle = brief.title,
            selectedCharacters = selectedCharacters,
            extraDirection = extraDirection,
        )
        val updatedBrief = when (refreshed) {
            is RefreshedDepartment.DeptA -> brief.copy(deptA = refreshed.value)
            is RefreshedDepartment.DeptB -> brief.copy(deptB = refreshed.value)
            is RefreshedDepartment.DeptD -> brief.copy(deptD = refreshed.value)
            is RefreshedDepartment.DeptC -> brief.copy(deptC = refreshed.value)
        }
        saveUpdatedBrief(updatedBrief)
        return updatedBrief
    }

    suspend fun toggleChecklistItem(brief: AgencyBrief, index: Int) {
        val updatedList = brief.deptC.dailyChecklist.mapIndexed { i, item ->
            if (i == index) item.copy(isChecked = !item.isChecked) else item
        }
        val updated = brief.copy(deptC = brief.deptC.copy(dailyChecklist = updatedList))
        saveUpdatedBrief(updated)
    }

    suspend fun toggleFavorite(id: Long, current: Boolean) {
        dao.updateFavorite(id, !current)
    }

    suspend fun deleteBrief(id: Long) {
        dao.deleteBrief(id)
    }

    suspend fun addCustomCharacter(
        name: String,
        roleTag: String,
        catchphrase: String,
        visualPromptSpec: String,
    ) {
        dao.insertCharacter(
            CastCharacterEntity(
                name = name.trim(),
                roleTag = roleTag.trim().ifBlank { "Mohalla Wildcard" },
                catchphrase = catchphrase.trim().ifBlank { "Abhi maja aayega!" },
                visualPromptSpec = visualPromptSpec.trim(),
                avatarKey = "custom",
                isBuiltIn = false,
            )
        )
    }

    suspend fun deleteCustomCharacter(id: Long) {
        dao.deleteCustomCharacter(id)
    }

    private fun BriefEntity.toDomainOrNull(): AgencyBrief? = runCatching {
        val parsed = AgencyJsonCodec.parseFullBriefJson(payloadJson)
        AgencyBrief(
            id = id,
            taskInput = taskInput,
            title = title,
            createdAtMillis = createdAtMillis,
            isFavorite = isFavorite,
            status = parsed.status,
            deptA = parsed.deptA,
            deptB = parsed.deptB,
            deptD = parsed.deptD,
            deptC = parsed.deptC,
        )
    }.getOrNull()

    private fun CastCharacterEntity.toDomain(): CastCharacter = CastCharacter(
        id = id,
        name = name,
        roleTag = roleTag,
        catchphrase = catchphrase,
        visualPromptSpec = visualPromptSpec,
        avatarKey = avatarKey,
        isBuiltIn = isBuiltIn,
    )

    companion object {
        fun defaultEmptyDeptC(): DeptCUpload = DeptCUpload(
            thumbnailCoverText = "",
            catchyCaptionHinglish = "",
            hashtags = emptyList(),
            searchableKeywords = emptyList(),
            commentReplies = emptyList(),
            dailyChecklist = listOf(
                ChecklistItem("Retention Rate check (target >70%)"),
                ChecklistItem("Swipe-Away Ratio check (target <25%)"),
                ChecklistItem("Best Posting Time (7–9 PM IST)"),
                ChecklistItem("Reply to top comments (first 1 hour)"),
            ),
        )
    }
}

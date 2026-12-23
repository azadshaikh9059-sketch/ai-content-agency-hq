package com.example.data

import org.json.JSONArray
import org.json.JSONObject

enum class DepartmentTab(val code: String, val shortLabel: String) {
    DEPT_A("A", "Trends"),
    DEPT_B("B", "Edit"),
    DEPT_D("D", "3D Toon"),
    DEPT_C("C", "SEO"),
}

enum class PipelineStatus(val label: String) {
    NEW_TREND("New Trend"),
    SCRIPT_READY("Script Ready"),
    READY_TO_POST("Ready to Post"),
    PUBLISHED("Published"),
    ;

    companion object {
        fun fromStored(value: String?): PipelineStatus =
            entries.firstOrNull { it.name == value || it.label.equals(value, ignoreCase = true) }
                ?: SCRIPT_READY
    }
}

data class DeptATrendIdea(
    val title: String,
    val viralAngle: String,
    val bestTimestamp: String,
    val funnyTwist: String,
)

data class HqSettings(
    val webhookUrl: String = "",
    val telegramChatId: String = "",
    val youtubeApiKey: String = "",
    val opusClipApiKey: String = "",
    val elevenLabsApiKey: String = "",
)

data class DeptAResearch(
    val trendingTopicIdea: String,
    val whyViralOneLine: String,
    val bestTimestampMoment: String,
    val deptDTwistIdea: String,
)

data class DeptBEditing(
    val strongHook: String,
    val cutAndPacingGuide: List<String>,
    val cliffhangerStoppingPoint: String,
    val captionStyle: String,
)

data class CartoonCharacterSpec(
    val name: String,
    val exactOutfitAndLook: String,
)

data class CartoonScene(
    val sceneNumber: Int,
    val roleLabel: String,
    val visualPromptEn: String,
    val hindiDialogue: String,
    val sfx: String,
)

data class DeptDCartoon(
    val title: String,
    val consistentCharacters: List<CartoonCharacterSpec>,
    val scenes: List<CartoonScene>,
)

data class ChecklistItem(
    val text: String,
    val isChecked: Boolean = false,
)

data class DeptCUpload(
    val thumbnailCoverText: String,
    val catchyCaptionHinglish: String,
    val hashtags: List<String>,
    val searchableKeywords: List<String>,
    val commentReplies: List<String>,
    val dailyChecklist: List<ChecklistItem>,
)

data class AgencyBrief(
    val id: Long = 0L,
    val taskInput: String,
    val title: String,
    val createdAtMillis: Long,
    val isFavorite: Boolean = false,
    val status: PipelineStatus = PipelineStatus.SCRIPT_READY,
    val deptA: DeptAResearch,
    val deptB: DeptBEditing,
    val deptD: DeptDCartoon,
    val deptC: DeptCUpload,
) {
    val completedChecksCount: Int
        get() = deptC.dailyChecklist.count { it.isChecked }

    val totalChecksCount: Int
        get() = deptC.dailyChecklist.size

    fun toShareableText(): String = buildString {
        appendLine("AI CONTENT AGENCY HQ • 4-DEPARTMENT BRIEF")
        appendLine("Title: $title")
        appendLine("Status: ${status.label}")
        appendLine("Task: $taskInput")
        appendLine()
        appendLine("=== DEPARTMENT A: RESEARCH & TREND HUNTING ===")
        appendLine("1. Trending Topic / Video Concept: ${deptA.trendingTopicIdea}")
        appendLine("2. Viral Angle: ${deptA.whyViralOneLine}")
        appendLine("3. Best Timestamp / Moment (Dept B): ${deptA.bestTimestampMoment}")
        appendLine("4. Funny Cartoon Twist (Dept D): ${deptA.deptDTwistIdea}")
        appendLine()
        appendLine("=== DEPARTMENT B: EDITING & HOOK SPECIALIST (CAPCUT READY) ===")
        appendLine("1. Strong Hook (0-3s): ${deptB.strongHook}")
        appendLine("2. Cut & Pacing Guide:")
        deptB.cutAndPacingGuide.forEachIndexed { idx, step -> appendLine("   ${idx + 1}. $step") }
        appendLine("3. Stopping Point / Cliffhanger: ${deptB.cliffhangerStoppingPoint}")
        appendLine("4. On-screen Captions Style (Color/Placement): ${deptB.captionStyle}")
        appendLine()
        appendLine("=== DEPARTMENT D: AI CARTOON COMEDY CREATOR (${deptD.title}) ===")
        appendLine("Consistent Characters:")
        deptD.consistentCharacters.forEach { c ->
            appendLine("- ${c.name}: ${c.exactOutfitAndLook}")
        }
        deptD.scenes.forEach { scene ->
            appendLine()
            appendLine("Scene ${scene.sceneNumber} (${scene.roleLabel}):")
            appendLine("Visual Prompt (9:16, 4K, Pixar 3D): ${scene.visualPromptEn}")
            appendLine("Hindi Dialogue: ${scene.hindiDialogue}")
            appendLine("SFX / Background Music Cue: ${scene.sfx}")
        }
        appendLine()
        appendLine("=== DEPARTMENT C: UPLOAD, SEO & ACCOUNT MANAGEMENT ===")
        appendLine("1. Thumbnail / Cover Text: ${deptC.thumbnailCoverText}")
        appendLine("2. Scroll-stopping Caption: ${deptC.catchyCaptionHinglish}")
        appendLine("3. Hashtags: ${deptC.hashtags.joinToString(" ")}")
        appendLine("   Searchable Keywords: ${deptC.searchableKeywords.joinToString(", ")}")
        appendLine("4. Comment Auto-Reply Templates (First 1 hr):")
        deptC.commentReplies.forEachIndexed { idx, reply -> appendLine("   ${idx + 1}. $reply") }
        appendLine("5. Daily Account Check (3 Metrics):")
        deptC.dailyChecklist.forEach { item ->
            val mark = if (item.isChecked) "[x]" else "[ ]"
            appendLine("   $mark ${item.text}")
        }
    }
}

data class CastCharacter(
    val id: Long = 0L,
    val name: String,
    val roleTag: String,
    val catchphrase: String,
    val visualPromptSpec: String,
    val avatarKey: String,
    val isBuiltIn: Boolean = false,
)

sealed interface GenerateUiState {
    data object Idle : GenerateUiState
    data class Loading(val stageIndex: Int, val statusLabel: String, val streamedChars: Int) : GenerateUiState
    data class Error(val message: String) : GenerateUiState
}

data class SampleScriptScene(
    val id: Int,
    val name: String,
    val visual: String,
    val dialogue: String,
    val camera: String,
)

data class SampleCartoonScript(
    val title: String,
    val hookLine: String,
    val scenes: List<SampleScriptScene>,
    val caption: String,
    val hashtags: List<String>,
    val keywords: List<String>,
    val rawPrettyJson: String,
)

sealed interface SampleScriptUiState {
    data object Idle : SampleScriptUiState
    data class Loading(val streamedChars: Int) : SampleScriptUiState
    data class Success(val script: SampleCartoonScript) : SampleScriptUiState
    data class Error(val message: String) : SampleScriptUiState
}

object AgencyJsonCodec {
    fun briefPayloadToJson(
        title: String,
        deptA: DeptAResearch,
        deptB: DeptBEditing,
        deptD: DeptDCartoon,
        deptC: DeptCUpload,
        status: PipelineStatus = PipelineStatus.SCRIPT_READY,
    ): String {
        val root = JSONObject()
        root.put("title", title)
        root.put("status", status.name)
        root.put("deptA", deptAToJson(deptA))
        root.put("deptB", deptBToJson(deptB))
        root.put("deptD", deptDToJson(deptD))
        root.put("deptC", deptCToJson(deptC))
        return root.toString()
    }

    fun parseFullBriefJson(rawJson: String): ParsedBriefPayload {
        val root = JSONObject(rawJson)
        val title = root.optString("title", "Viral Reel Brief").ifBlank { "Viral Reel Brief" }
        val status = PipelineStatus.fromStored(root.optString("status", null))
        val deptA = parseDeptA(root.getJSONObject("deptA"))
        val deptB = parseDeptB(root.getJSONObject("deptB"))
        val deptD = parseDeptD(root.getJSONObject("deptD"))
        val deptC = parseDeptC(root.getJSONObject("deptC"))
        return ParsedBriefPayload(
            title = title,
            status = status,
            deptA = deptA,
            deptB = deptB,
            deptD = deptD,
            deptC = deptC,
        )
    }

    fun deptAToJson(deptA: DeptAResearch): JSONObject = JSONObject().apply {
        put("trendingTopicIdea", deptA.trendingTopicIdea)
        put("whyViralOneLine", deptA.whyViralOneLine)
        put("bestTimestampMoment", deptA.bestTimestampMoment)
        put("deptDTwistIdea", deptA.deptDTwistIdea)
    }

    fun parseDeptA(obj: JSONObject): DeptAResearch = DeptAResearch(
        trendingTopicIdea = obj.optString("trendingTopicIdea"),
        whyViralOneLine = obj.optString("whyViralOneLine"),
        bestTimestampMoment = obj.optString("bestTimestampMoment"),
        deptDTwistIdea = obj.optString("deptDTwistIdea"),
    )

    fun deptBToJson(deptB: DeptBEditing): JSONObject = JSONObject().apply {
        put("strongHook", deptB.strongHook)
        put("cutAndPacingGuide", JSONArray(deptB.cutAndPacingGuide))
        put("cliffhangerStoppingPoint", deptB.cliffhangerStoppingPoint)
        put("captionStyle", deptB.captionStyle)
    }

    fun parseDeptB(obj: JSONObject): DeptBEditing = DeptBEditing(
        strongHook = obj.optString("strongHook"),
        cutAndPacingGuide = obj.optJSONArray("cutAndPacingGuide").toStringList(),
        cliffhangerStoppingPoint = obj.optString("cliffhangerStoppingPoint"),
        captionStyle = obj.optString("captionStyle"),
    )

    fun deptDToJson(deptD: DeptDCartoon): JSONObject = JSONObject().apply {
        put("title", deptD.title)
        put(
            "consistentCharacters",
            JSONArray().apply {
                deptD.consistentCharacters.forEach { c ->
                    put(
                        JSONObject().apply {
                            put("name", c.name)
                            put("exactOutfitAndLook", c.exactOutfitAndLook)
                        }
                    )
                }
            }
        )
        put(
            "scenes",
            JSONArray().apply {
                deptD.scenes.forEach { s ->
                    put(
                        JSONObject().apply {
                            put("sceneNumber", s.sceneNumber)
                            put("roleLabel", s.roleLabel)
                            put("visualPromptEn", s.visualPromptEn)
                            put("hindiDialogue", s.hindiDialogue)
                            put("sfx", s.sfx)
                        }
                    )
                }
            }
        )
    }

    fun parseDeptD(obj: JSONObject): DeptDCartoon {
        val charsArr = obj.optJSONArray("consistentCharacters")
        val chars = buildList {
            if (charsArr != null) {
                for (i in 0 until charsArr.length()) {
                    val item = charsArr.getJSONObject(i)
                    add(
                        CartoonCharacterSpec(
                            name = item.optString("name"),
                            exactOutfitAndLook = item.optString("exactOutfitAndLook"),
                        )
                    )
                }
            }
        }
        val scenesArr = obj.optJSONArray("scenes")
        val scenes = buildList {
            if (scenesArr != null) {
                for (i in 0 until scenesArr.length()) {
                    val item = scenesArr.getJSONObject(i)
                    add(
                        CartoonScene(
                            sceneNumber = item.optInt("sceneNumber", i + 1),
                            roleLabel = item.optString("roleLabel", defaultSceneRole(i + 1)),
                            visualPromptEn = item.optString("visualPromptEn"),
                            hindiDialogue = item.optString("hindiDialogue"),
                            sfx = item.optString("sfx"),
                        )
                    )
                }
            }
        }
        return DeptDCartoon(
            title = obj.optString("title", "3D Comedy Reel"),
            consistentCharacters = chars,
            scenes = scenes,
        )
    }

    fun deptCToJson(deptC: DeptCUpload): JSONObject = JSONObject().apply {
        put("thumbnailCoverText", deptC.thumbnailCoverText)
        put("catchyCaptionHinglish", deptC.catchyCaptionHinglish)
        put("hashtags", JSONArray(deptC.hashtags))
        put("searchableKeywords", JSONArray(deptC.searchableKeywords))
        put("commentReplies", JSONArray(deptC.commentReplies))
        put(
            "dailyChecklist",
            JSONArray().apply {
                deptC.dailyChecklist.forEach { item ->
                    put(
                        JSONObject().apply {
                            put("text", item.text)
                            put("isChecked", item.isChecked)
                        }
                    )
                }
            }
        )
    }

    fun parseDeptC(obj: JSONObject): DeptCUpload {
        val rawChecklist = obj.optJSONArray("dailyChecklist")
        val checklist = buildList {
            if (rawChecklist != null) {
                for (i in 0 until rawChecklist.length()) {
                    val entry = rawChecklist.opt(i)
                    when (entry) {
                        is JSONObject -> add(
                            ChecklistItem(
                                text = entry.optString("text"),
                                isChecked = entry.optBoolean("isChecked", false),
                            )
                        )
                        is String -> add(ChecklistItem(text = entry, isChecked = false))
                    }
                }
            }
        }
        return DeptCUpload(
            thumbnailCoverText = obj.optString("thumbnailCoverText"),
            catchyCaptionHinglish = obj.optString("catchyCaptionHinglish"),
            hashtags = obj.optJSONArray("hashtags").toStringList(),
            searchableKeywords = obj.optJSONArray("searchableKeywords").toStringList(),
            commentReplies = obj.optJSONArray("commentReplies").toStringList(),
            dailyChecklist = checklist,
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return List(length()) { i -> optString(i) }.filter { it.isNotBlank() }
    }

    private fun defaultSceneRole(number: Int): String = when (number) {
        1 -> "Hook"
        2 -> "Comedy Build-up"
        3 -> "Funny Twist"
        else -> "Punchline / Cliffhanger"
    }
}

data class ParsedBriefPayload(
    val title: String,
    val status: PipelineStatus = PipelineStatus.SCRIPT_READY,
    val deptA: DeptAResearch,
    val deptB: DeptBEditing,
    val deptD: DeptDCartoon,
    val deptC: DeptCUpload,
)

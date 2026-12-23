package com.example.data.ai

import android.util.Log
import com.example.data.AgencyJsonCodec
import com.example.data.CastCharacter
import com.example.data.DepartmentTab
import com.example.data.DeptAResearch
import com.example.data.DeptATrendIdea
import com.example.data.DeptBEditing
import com.example.data.DeptCUpload
import com.example.data.DeptDCartoon
import com.example.data.ParsedBriefPayload
import com.example.data.SampleCartoonScript
import com.example.data.SampleScriptScene
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AgencyAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val MANAGER_SYSTEM_INSTRUCTION = """
Tum ek 4-Department Automated AI Content Agency ke Manager ho.
Goal: Hindi/Hinglish audience ke liye high-retention 9:16 vertical Reels aur YouTube Shorts banana.
Tone: Direct, actionable, zero fluff. Strictly Hindi/Hinglish (Roman script) mein likho — sirf Department D ke AI visual prompts English mein rakho.

Output Rules:
- Department A (Research & Trend Hunting): YouTube/Instagram ke viral long videos aur trending comedy/mystery topics dhoondho.
  1. Trending Topic / Video Concept
  2. Viral Angle (1 line mein kyun chalega)
  3. Department B ke liye best Timestamp/Moment
  4. Department D ke liye is trend par based 1 funny cartoon twist
- Department B (Editing & Hook Specialist - CapCut Ready):
  1. Strong Hook (Pehle 3 seconds ki shocking line/visual taki user scroll na kare)
  2. Cut & Pacing Guide (4-5 crisp beats: kahan zoom, meme, ya sound effect lagana hai)
  3. Stopping Point / Cliffhanger (suspense jahan log comment karein ya Part 2 maangein)
  4. On-screen Captions Style (exact color aur placement batao)
- Department D (AI Cartoon Comedy Creator - 3D Pixar-Style):
  - Original 30-second vertical 9:16 3D Pixar-style Hindi comedy reel.
  - Consistent recurring characters with fixed outfit & look across ALL 4 scenes.
  - EXACTLY 4 Scenes in order: Scene 1 (Hook), Scene 2 (Build-up), Scene 3 (Twist), Scene 4 (Punchline/Cliffhanger).
  - Har scene mein: Visual Prompt (English, 9:16 vertical, 4K, Pixar-style 3D animation, cinematic lighting), Hindi Dialogue (natural, funny tone), aur SFX / Background music cue.
- Department C (Upload, SEO & Account Management):
  1. Thumbnail / Cover Text (2-3 punchy words)
  2. Scroll-stopping Caption (Hinglish, short & engaging)
  3. Hashtags (5-8 niche relevant, starting with #) + Searchable Keywords (5-7 comma-separated phrases)
  4. Comment Auto-Reply Templates (exactly 3 funny/engaging replies pehle 1 ghante ke liye)
  5. Daily Account Check (EXACTLY 3 metrics in order: Retention Rate target/check, Swipe-Away Ratio target/check, Best Posting Time).
"""

sealed interface RefreshedDepartment {
    data class DeptA(val value: DeptAResearch) : RefreshedDepartment
    data class DeptB(val value: DeptBEditing) : RefreshedDepartment
    data class DeptD(val value: DeptDCartoon) : RefreshedDepartment
    data class DeptC(val value: DeptCUpload) : RefreshedDepartment
}

class AgencyAiService {

    private val deptASchema = Schema.obj(
        properties = mapOf(
            "trendingTopicIdea" to Schema.string(description = "Trending comedy/mystery video concept from YouTube/Instagram in Hinglish"),
            "whyViralOneLine" to Schema.string(description = "Viral Angle: strictly 1 crisp line explaining why it will go viral"),
            "bestTimestampMoment" to Schema.string(description = "Best timestamp/moment range and description for Department B"),
            "deptDTwistIdea" to Schema.string(description = "1 funny cartoon twist idea inspired by this trend for Department D"),
        )
    )

    private val deptBSchema = Schema.obj(
        properties = mapOf(
            "strongHook" to Schema.string(description = "First 3 seconds shocking line/visual so user does not scroll"),
            "cutAndPacingGuide" to Schema.array(
                items = Schema.string(),
                description = "4 to 5 CapCut-ready beats specifying zoom, meme, and sound effect timing"
            ),
            "cliffhangerStoppingPoint" to Schema.string(description = "Suspense stopping point where viewers comment or ask for Part 2"),
            "captionStyle" to Schema.string(description = "On-screen captions style specifying exact text color, highlight color, font vibe, and screen placement"),
        )
    )

    private val deptDSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short punchy title for this 30-second 3D Pixar-style Hindi comedy reel"),
            "consistentCharacters" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string(description = "Recurring character name"),
                        "exactOutfitAndLook" to Schema.string(description = "Fixed outfit, face, colors, and look description in English"),
                    )
                ),
                description = "1 to 3 consistent recurring characters used across all 4 scenes"
            ),
            "scenes" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "sceneNumber" to Schema.integer(description = "Scene index 1 to 4"),
                        "roleLabel" to Schema.string(description = "Hook, Build-up, Twist, or Punchline/Cliffhanger"),
                        "visualPromptEn" to Schema.string(description = "Copy-paste English video prompt including 9:16 vertical, 4K, Pixar-style 3D animation, cinematic lighting, and exact character outfits"),
                        "hindiDialogue" to Schema.string(description = "Natural, funny Hindi/Hinglish dialogue in Roman script with speaker tag"),
                        "sfx" to Schema.string(description = "SFX and background music cue for this scene"),
                    )
                ),
                description = "Exactly 4 scenes: 1 Hook, 2 Build-up, 3 Twist, 4 Punchline/Cliffhanger"
            ),
        )
    )

    private val deptCSchema = Schema.obj(
        properties = mapOf(
            "thumbnailCoverText" to Schema.string(description = "2-3 punchy words for scroll-stopping thumbnail/cover"),
            "catchyCaptionHinglish" to Schema.string(description = "Short, engaging, scroll-stopping Hinglish caption"),
            "hashtags" to Schema.array(
                items = Schema.string(),
                description = "5 to 8 niche relevant hashtags starting with #"
            ),
            "searchableKeywords" to Schema.array(
                items = Schema.string(),
                description = "5 to 7 concise SEO searchable keyword phrases"
            ),
            "commentReplies" to Schema.array(
                items = Schema.string(),
                description = "Exactly 3 funny/engaging comment auto-reply templates for the first 1 hour"
            ),
            "dailyChecklist" to Schema.array(
                items = Schema.string(),
                description = "EXACTLY 3 Daily Account Check metrics: 1) Retention rate target, 2) Swipe-away ratio target, 3) Best posting time"
            ),
        )
    )

    private val fullBriefSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short punchy 4-6 word campaign title"),
            "deptA" to deptASchema,
            "deptB" to deptBSchema,
            "deptD" to deptDSchema,
            "deptC" to deptCSchema,
        )
    )

    private val deptATrendsSchema = Schema.obj(
        properties = mapOf(
            "ideas" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Short punchy trending video concept title in Hinglish"),
                        "viralAngle" to Schema.string(description = "Strictly 1 crisp line explaining why it goes viral"),
                        "bestTimestamp" to Schema.string(description = "Best timestamp/moment range for Dept B clipping or hook"),
                        "funnyTwist" to Schema.string(description = "1 funny cartoon twist idea for Dept D 3D reel"),
                    )
                ),
                description = "Exactly 3 distinct trending video ideas"
            )
        )
    )

    private val sampleD1Schema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Catchy short title for the 30-second reel"),
            "hook_line" to Schema.string(description = "First 3 seconds punchy Hindi/Hinglish hook line"),
            "scenes" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "id" to Schema.integer(description = "Scene number 1 to 4"),
                        "name" to Schema.string(description = "Hook, Build-up, Twist, or Punchline"),
                        "visual" to Schema.string(description = "9:16 vertical, 4K, Pixar-style 3D visual prompt in English with fixed character outfits"),
                        "dialogue" to Schema.string(description = "Natural Hinglish dialogue strictly under 25 words"),
                        "camera" to Schema.string(description = "Camera angle and movement in English"),
                    )
                ),
                description = "Exactly 4 scenes: 1 Hook, 2 Build-up, 3 Twist, 4 Punchline (6-8 seconds each)"
            ),
            "caption" to Schema.string(description = "Short Hinglish caption max 100 characters, no clickbait"),
            "hashtags" to Schema.array(
                items = Schema.string(),
                description = "5 to 8 relevant hashtags including #Shorts"
            ),
            "keywords" to Schema.array(
                items = Schema.string(),
                description = "5 concise SEO keywords"
            ),
        )
    )

    private val primarySampleD1Model by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            systemInstruction = content {
                text(
                    "Tum Hindi/Hinglish comedy script writer ho. Pixar-style 3D cartoon ke liye 30 second ki reel likho. Har scene 6-8 second ka ho. Sirf valid JSON return karo. Dialogue natural Hinglish (Roman script) mein ho, strictly 25 words se kam per scene. Kisi real insaan ya brand ka naam mat lo. Violence, gali, ya political content bilkul mat likho. Visual aur camera fields English mein likho aur 9:16 vertical, 4K, Pixar-style 3D animation, cinematic lighting include karo."
                )
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = sampleD1Schema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            },
        )
    }

    private val fallbackSampleD1Model by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            systemInstruction = content {
                text(
                    "Tum Hindi/Hinglish comedy script writer ho. Pixar-style 3D cartoon ke liye 30 second ki reel likho. Har scene 6-8 second ka ho. Sirf valid JSON return karo. Dialogue natural Hinglish (Roman script) mein ho, strictly 25 words se kam per scene. Kisi real insaan ya brand ka naam mat lo. Violence, gali, ya political content bilkul mat likho. Visual aur camera fields English mein likho aur 9:16 vertical, 4K, Pixar-style 3D animation, cinematic lighting include karo."
                )
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = sampleD1Schema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
        )
    }

    private fun buildModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int,
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = content { text(MANAGER_SYSTEM_INSTRUCTION) },
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
    )

    private val primaryFullModel by lazy {
        buildModel(PRIMARY_MODEL, ThinkingLevel.LOW, fullBriefSchema, maxTokens = 8192)
    }

    private val fallbackFullModel by lazy {
        buildModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, fullBriefSchema, maxTokens = 8192)
    }

    private val primaryDeptAModel by lazy {
        buildModel(PRIMARY_MODEL, ThinkingLevel.LOW, deptASchema, maxTokens = 2048)
    }
    private val fallbackDeptAModel by lazy {
        buildModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, deptASchema, maxTokens = 2048)
    }

    private val primaryDeptBModel by lazy {
        buildModel(PRIMARY_MODEL, ThinkingLevel.LOW, deptBSchema, maxTokens = 2560)
    }
    private val fallbackDeptBModel by lazy {
        buildModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, deptBSchema, maxTokens = 2560)
    }

    private val primaryDeptDModel by lazy {
        buildModel(PRIMARY_MODEL, ThinkingLevel.LOW, deptDSchema, maxTokens = 4096)
    }
    private val fallbackDeptDModel by lazy {
        buildModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, deptDSchema, maxTokens = 4096)
    }

    private val primaryDeptCModel by lazy {
        buildModel(PRIMARY_MODEL, ThinkingLevel.LOW, deptCSchema, maxTokens = 2560)
    }
    private val fallbackDeptCModel by lazy {
        buildModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, deptCSchema, maxTokens = 2560)
    }

    private val primaryDeptATrendsModel by lazy {
        buildModel(PRIMARY_MODEL, ThinkingLevel.LOW, deptATrendsSchema, maxTokens = 2560)
    }
    private val fallbackDeptATrendsModel by lazy {
        buildModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, deptATrendsSchema, maxTokens = 2560)
    }

    suspend fun generateFullBrief(
        taskInput: String,
        selectedCharacters: List<CastCharacter>,
        onProgress: (stageIndex: Int, label: String, streamedChars: Int) -> Unit,
    ): ParsedBriefPayload {
        val castContext = if (selectedCharacters.isNotEmpty()) {
            selectedCharacters.joinToString("\n") {
                "- ${it.name} (${it.roleTag}): ${it.visualPromptSpec}. Catchphrase: \"${it.catchphrase}\""
            }
        } else {
            "- Use Sheru Bhai and Samosa Ninja or invent 2 hilarious Indian mohalla 3D characters with exact outfits."
        }

        val prompt = """
Aaj ka task: $taskInput

Selected Department D 3D Characters (keep their exact outfit & look consistent across ALL 4 scene prompts!):
$castContext

Deliver complete, ultra-sharp, high-retention step-by-step outputs for all 4 departments:
1. deptA (Research & Trend Hunting)
2. deptB (Editing & Hook Specialist - CapCut)
3. deptD (30-second 9:16 3D Pixar-style Hindi comedy cartoon reel with EXACTLY 4 scenes)
4. deptC (Upload, SEO & Account Management)
""".trimIndent()

        val rawJson = streamWithFallback(
            primary = primaryFullModel,
            fallback = fallbackFullModel,
            prompt = prompt,
            onProgress = onProgress,
        )
        return AgencyJsonCodec.parseFullBriefJson(rawJson)
    }

    suspend fun regenerateDepartment(
        department: DepartmentTab,
        taskInput: String,
        briefTitle: String,
        selectedCharacters: List<CastCharacter>,
        extraDirection: String = "",
    ): RefreshedDepartment {
        val castLine = selectedCharacters.joinToString("\n") {
            "- ${it.name}: ${it.visualPromptSpec}"
        }
        val tweak = if (extraDirection.isNotBlank()) "\nCreator feedback: $extraDirection" else ""

        return when (department) {
            DepartmentTab.DEPT_A -> {
                val prompt = "Fresh take for Department A (Research & Trend Hunting) on topic/brief: \"$briefTitle\" ($taskInput). Give a new viral angle, 1-line reason, best timestamp moment, and fresh Dept D twist.$tweak"
                val json = streamWithFallback(primaryDeptAModel, fallbackDeptAModel, prompt) { _, _, _ -> }
                RefreshedDepartment.DeptA(AgencyJsonCodec.parseDeptA(JSONObject(json)))
            }
            DepartmentTab.DEPT_B -> {
                val prompt = "Fresh take for Department B (CapCut Editing & Hook Specialist) on topic/brief: \"$briefTitle\" ($taskInput). Give a sharper 0-3s hook, dynamic zoom/SFX/meme cut cues, stronger cliffhanger, and viral caption style.$tweak"
                val json = streamWithFallback(primaryDeptBModel, fallbackDeptBModel, prompt) { _, _, _ -> }
                RefreshedDepartment.DeptB(AgencyJsonCodec.parseDeptB(JSONObject(json)))
            }
            DepartmentTab.DEPT_D -> {
                val prompt = """
Fresh 30-second 9:16 3D Pixar-style Hindi comedy cartoon reel for Department D on topic/brief: "$briefTitle" ($taskInput).
Keep these exact characters & outfits consistent across all 4 scenes:
$castLine
Provide EXACTLY 4 scenes (Hook, Comedy build-up, Funny twist, Punchline/Cliffhanger) with 4K cinematic English prompts, hilarious Hindi/Hinglish dialogue, and SFX.$tweak
""".trimIndent()
                val json = streamWithFallback(primaryDeptDModel, fallbackDeptDModel, prompt) { _, _, _ -> }
                RefreshedDepartment.DeptD(AgencyJsonCodec.parseDeptD(JSONObject(json)))
            }
            DepartmentTab.DEPT_C -> {
                val prompt = "Fresh Upload, SEO & Account Management package (Department C) for brief: \"$briefTitle\" ($taskInput). Direct, zero-fluff Hinglish. Give 2-3 word cover text, short scroll-stopping Hinglish caption, 5-8 niche hashtags, 5-7 comma-separated searchable keywords, 3 funny first-hour comment auto-replies, and EXACTLY 4 daily account check metrics (Retention Rate, Swipe-away Ratio, Best Posting Time, Reply to top comments).$tweak"
                val json = streamWithFallback(primaryDeptCModel, fallbackDeptCModel, prompt) { _, _, _ -> }
                RefreshedDepartment.DeptC(AgencyJsonCodec.parseDeptC(JSONObject(json)))
            }
        }
    }

    suspend fun findViralTopics(
        niche: String,
        youtubeUrl: String,
        onCharsStreamed: (Int) -> Unit = {},
    ): List<DeptATrendIdea> {
        val urlNote = if (youtubeUrl.isNotBlank()) "\nOptional reference URL/context: $youtubeUrl" else ""
        val prompt = """
Department A (Research & Trend Hunting) task.
Niche: $niche$urlNote
Return EXACTLY 3 viral Hindi/Hinglish 9:16 Reels / YouTube Shorts concepts tailored to this niche.
For each idea provide:
1. title (punchy concept)
2. viralAngle (strictly 1 crisp line)
3. bestTimestamp (best moment/timestamp idea for Department B)
4. funnyTwist (1 funny cartoon twist idea for Department D)
Keep tone direct, Hinglish, zero fluff.
""".trimIndent()
        val rawJson = streamWithFallback(primaryDeptATrendsModel, fallbackDeptATrendsModel, prompt) { _, _, chars ->
            onCharsStreamed(chars)
        }
        val arr = JSONObject(rawJson).optJSONArray("ideas")
        return buildList {
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        DeptATrendIdea(
                            title = obj.optString("title", "Viral Idea ${i + 1}"),
                            viralAngle = obj.optString("viralAngle"),
                            bestTimestamp = obj.optString("bestTimestamp"),
                            funnyTwist = obj.optString("funnyTwist"),
                        )
                    )
                }
            }
        }.ifEmpty {
            throw IllegalStateException("AI returned zero trend ideas. Please retry.")
        }
    }

    suspend fun generateEditGuide(
        topicOrUrl: String,
        onCharsStreamed: (Int) -> Unit = {},
    ): DeptBEditing {
        val prompt = """
Department B (CapCut Editing & Hook Specialist) task.
Input topic/script/URL: $topicOrUrl
Return a CapCut-ready 9:16 vertical short blueprint:
1. strongHook (0-3 sec visual + spoken shocking hook)
2. cutAndPacingGuide (4-5 crisp timestamp beats mentioning zoom, SFX, meme)
3. cliffhangerStoppingPoint (suspense ending so viewers comment Part 2)
4. captionStyle (exact color, highlight color, font vibe, screen placement)
Direct Hinglish, zero fluff.
""".trimIndent()
        val rawJson = streamWithFallback(primaryDeptBModel, fallbackDeptBModel, prompt) { _, _, chars ->
            onCharsStreamed(chars)
        }
        return AgencyJsonCodec.parseDeptB(JSONObject(rawJson))
    }

    suspend fun generateCartoonScript(
        situation: String,
        selectedCharacters: List<CastCharacter>,
        onCharsStreamed: (Int) -> Unit = {},
    ): DeptDCartoon {
        val castDesc = if (selectedCharacters.isNotEmpty()) {
            selectedCharacters.joinToString("\n") {
                "- ${it.name} (${it.roleTag}): ${it.visualPromptSpec}. Catchphrase: \"${it.catchphrase}\""
            }
        } else {
            "- Sheru Bhai (Lion): 3D Pixar-style charismatic lion running a chai stall, saffron kurta + cream apron.\n- Samosa Ninja (Panda): 3D Pixar-style cute chubby panda ninja, red headband + samosa pouch."
        }
        val prompt = """
Department D (3D Pixar-Style Hindi Comedy Cartoon Reel, 30s, 9:16 vertical).
Comedy situation / topic: $situation
Consistent Characters (keep EXACT outfit & look in ALL 4 scene prompts!):
$castDesc
Generate EXACTLY 4 Scenes in order:
1. Hook
2. Build-up
3. Twist
4. Punchline / Cliffhanger
For each scene: visualPromptEn (English, 9:16 vertical, 4K, Pixar-style 3D, cinematic lighting), hindiDialogue (natural funny Hinglish), sfx (SFX/BGM cue).
""".trimIndent()
        val rawJson = streamWithFallback(primaryDeptDModel, fallbackDeptDModel, prompt) { _, _, chars ->
            onCharsStreamed(chars)
        }
        return AgencyJsonCodec.parseDeptD(JSONObject(rawJson))
    }

    suspend fun generateSeoPackage(
        title: String,
        hookOrTopic: String,
        onCharsStreamed: (Int) -> Unit = {},
    ): DeptCUpload {
        val prompt = """
Department C (Upload, SEO & Account Management) task.
Reel Title: $title
Hook / Topic context: $hookOrTopic
Return:
1. thumbnailCoverText (2-3 punchy words)
2. catchyCaptionHinglish (engaging short Hinglish caption)
3. hashtags (5-8 relevant hashtags starting with #)
4. searchableKeywords (5-7 concise SEO keyword phrases)
5. commentReplies (EXACTLY 3 funny/engaging first-hour reply templates)
6. dailyChecklist (EXACTLY 4 items: Retention Rate check, Swipe-away Ratio check, Best Posting Time, Reply to top comments)
""".trimIndent()
        val rawJson = streamWithFallback(primaryDeptCModel, fallbackDeptCModel, prompt) { _, _, chars ->
            onCharsStreamed(chars)
        }
        return AgencyJsonCodec.parseDeptC(JSONObject(rawJson))
    }

    suspend fun generateDeptDSampleScript(
        viralReason: String,
        hookIdea: String,
        selectedCharacters: List<CastCharacter>,
        onCharsStreamed: (Int) -> Unit,
    ): SampleCartoonScript {
        val castDesc = if (selectedCharacters.isNotEmpty()) {
            selectedCharacters.joinToString("\n") { "- ${it.name}: ${it.visualPromptSpec}" }
        } else {
            "- Sheru Bhai (sher, chai stall, saffron kurta + cream apron)\n- Samosa Ninja (panda, red ninja headband + samosa pouch)"
        }

        val prompt = """
Characters (keep outfits & look identical across ALL 4 scenes):
$castDesc

Trend idea / Viral_Reason: $viralReason
Hook idea / Hook_Line: $hookIdea

Return exact JSON with title, hook_line, exactly 4 scenes (Hook, Build-up, Twist, Punchline), caption (max 100 chars), 5-8 hashtags (#Shorts included), and 5 keywords.
""".trimIndent()

        val rawJson = streamWithFallback(
            primary = primarySampleD1Model,
            fallback = fallbackSampleD1Model,
            prompt = prompt,
            onProgress = { _, _, chars -> onCharsStreamed(chars) },
        )

        val obj = JSONObject(rawJson)
        val scenesArr = obj.optJSONArray("scenes")
        val scenes = buildList {
            if (scenesArr != null) {
                for (i in 0 until scenesArr.length()) {
                    val s = scenesArr.getJSONObject(i)
                    add(
                        SampleScriptScene(
                            id = s.optInt("id", i + 1),
                            name = s.optString("name", "Scene ${i + 1}"),
                            visual = s.optString("visual"),
                            dialogue = s.optString("dialogue"),
                            camera = s.optString("camera"),
                        )
                    )
                }
            }
        }
        val hashtagsArr = obj.optJSONArray("hashtags")
        val hashtags = if (hashtagsArr != null) {
            List(hashtagsArr.length()) { i -> hashtagsArr.optString(i) }.filter { it.isNotBlank() }
        } else emptyList()
        val keywordsArr = obj.optJSONArray("keywords")
        val keywords = if (keywordsArr != null) {
            List(keywordsArr.length()) { i -> keywordsArr.optString(i) }.filter { it.isNotBlank() }
        } else emptyList()

        return SampleCartoonScript(
            title = obj.optString("title", "3D Comedy Reel"),
            hookLine = obj.optString("hook_line"),
            scenes = scenes,
            caption = obj.optString("caption"),
            hashtags = hashtags,
            keywords = keywords,
            rawPrettyJson = obj.toString(2),
        )
    }

    private suspend fun streamWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String,
        onProgress: (stageIndex: Int, label: String, streamedChars: Int) -> Unit,
    ): String {
        val result = runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            onProgress(0, "Dept A hunting viral trends...", 0)
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    val len = buffer.length
                    val current = buffer.toString()
                    val (stage, label) = when {
                        current.contains("\"deptC\"") -> 3 to "Dept C packaging SEO & hooks..."
                        current.contains("\"deptD\"") -> 2 to "Dept D directing 3D cartoon..."
                        current.contains("\"deptB\"") -> 1 to "Dept B crafting CapCut hook..."
                        else -> 0 to "Dept A hunting viral trends..."
                    }
                    onProgress(stage, label, len)
                }
            }
            buffer.toString()
        }
        if (result.isBlank()) {
            throw IllegalStateException("AI returned an empty response. Please try again.")
        }
        return result
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }
}

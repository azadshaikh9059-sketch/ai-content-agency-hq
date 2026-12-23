package com.example.data

enum class AutomationPlatform(val label: String, val badge: String) {
    N8N("n8n (Recommended)", "Self-host cheapest"),
    MAKE("Make.com", "Visual No-Code"),
}

enum class BlueprintSection(val shortLabel: String) {
    SHEET("1. Sheet"),
    FLOW("2. Flow"),
    HTTP("3. HTTP"),
    KEYS("4. Keys"),
    TEST("5. Test"),
}

data class SafetyGuardrailSpec(
    val title: String,
    val detail: String,
)

data class SheetColumnSpec(
    val column: String,
    val headerName: String,
    val ownerDept: String,
    val purpose: String,
)

data class StatusStepSpec(
    val status: String,
    val setBy: String,
    val nextAction: String,
    val isManualGate: Boolean = false,
    val isErrorState: Boolean = false,
)

data class WorkflowNodeSpec(
    val deptCode: String,
    val phaseLabel: String,
    val deptTitle: String,
    val triggerLabel: String,
    val isPhaseOne: Boolean,
    val steps: List<String>,
)

data class HttpEndpointSpec(
    val id: String,
    val deptCode: String,
    val phaseTag: String,
    val title: String,
    val method: String,
    val url: String,
    val headersText: String,
    val bodyJson: String,
    val note: String,
    val isPhaseOne: Boolean,
)

data class ApiKeyChecklistItem(
    val id: String,
    val name: String,
    val deptTag: String,
    val tierInfo: String,
    val purpose: String,
    val isOptionalPaid: Boolean = false,
)

object AutomationBlueprintData {

    val sheetName = "Content_Pipeline"

    val safetyGuardrails: List<SafetyGuardrailSpec> = listOf(
        SafetyGuardrailSpec(
            title = "Human Approval Gate Zaroori Hai",
            detail = "Off-brand AI video reach kharab kar sakta hai. Sheet mein manually Status = Ready_to_Post karein (sirf 2 min/din).",
        ),
        SafetyGuardrailSpec(
            title = "Dept B: Reused Content Policy Safe Rakhein",
            detail = "Dusron ke long videos clip karke upload na karein. Sirf idea source banayein, clip apna ya licensed footage karein.",
        ),
        SafetyGuardrailSpec(
            title = "Instagram Reels & Drive Sharing",
            detail = "IG Professional (Business/Creator) account Facebook Page se linked ho, aur Drive MP4 'Anyone with the link' par shared ho.",
        ),
        SafetyGuardrailSpec(
            title = "YouTube Upload Default: Private",
            detail = "Naye API project ke uploads default private rehte hain jab tak Google audit approve na kare. Shuru mein private hi rakhein.",
        ),
        SafetyGuardrailSpec(
            title = "AI Disclosure Required",
            detail = "YouTube upload payload mein containsSyntheticMedia: true aur selfDeclaredMadeForKids: false zaroori hai.",
        ),
    )

    val sheetColumns: List<SheetColumnSpec> = listOf(
        SheetColumnSpec("A", "ID", "System", "Unique ID (e.g. BNT-20261223-001)"),
        SheetColumnSpec("B", "Created_At", "System", "Row banne ka time (ISO)"),
        SheetColumnSpec("C", "Source_Dept", "Dept A/D/B", "A_Trend, D_AI_Cartoon, ya B_Clip"),
        SheetColumnSpec("D", "Source_Title", "Dept A", "Original video/trend title"),
        SheetColumnSpec("E", "Source_URL", "Dept A", "Original YouTube URL (idea source)"),
        SheetColumnSpec("F", "Source_Views", "Dept A", "Original views count"),
        SheetColumnSpec("G", "Viral_Reason", "Dept A", "Gemini ka 2-line viral summary"),
        SheetColumnSpec("H", "Hook_Line", "Dept A/D", "Pehle 3 second ka hook"),
        SheetColumnSpec("I", "Script_JSON", "Dept D", "4 scenes JSON (Hook, Build-up, Twist, Punchline)"),
        SheetColumnSpec("J", "Voice_Audio_URL", "Dept D", "ElevenLabs audio (Drive link)"),
        SheetColumnSpec("K", "Video_Drive_URL", "Dept D/B", "Final MP4 ka public Drive link"),
        SheetColumnSpec("L", "Caption", "Dept C/D", "Gemini ka Hinglish caption (max 100 chars)"),
        SheetColumnSpec("M", "Hashtags", "Dept C/D", "5–8 hashtags (#Shorts zaroor)"),
        SheetColumnSpec("N", "Keywords", "Dept C/D", "Comma-separated SEO keywords"),
        SheetColumnSpec("O", "YT_Video_ID", "Dept C", "YouTube upload ke baad saved ID"),
        SheetColumnSpec("P", "IG_Media_ID", "Dept C", "Instagram publish ke baad saved ID"),
        SheetColumnSpec("Q", "Status", "All", "Workflow state machine column"),
        SheetColumnSpec("R", "Approved_By", "Manual", "Aap ka naam/initials (human gate)"),
        SheetColumnSpec("S", "Error_Log", "System", "Kisi failed HTTP call ka error message"),
        SheetColumnSpec("T", "Posted_At", "Dept C", "Publish timestamp"),
        SheetColumnSpec("U", "Yesterday_Views", "Dept C", "Daily 10 PM IST report ke liye views"),
    )

    val csvHeaderRow: String = sheetColumns.joinToString(",") { it.headerName }

    val statusFlow: List<StatusStepSpec> = listOf(
        StatusStepSpec("Idea_New", "Dept A / Manual", "New trend or twist seed ready for script"),
        StatusStepSpec("Script_Ready", "Dept D (D1)", "4-scene Script_JSON saved via Gemini"),
        StatusStepSpec("Voice_Ready", "Dept D (D2)", "ElevenLabs Hindi audio uploaded to Drive"),
        StatusStepSpec("Video_Rendering", "Dept D (D3–D4)", "Scene clips + Creatomate render running"),
        StatusStepSpec("Video_Ready", "Dept D / B", "Final 9:16 MP4 saved at Video_Drive_URL"),
        StatusStepSpec("Awaiting_Approval", "System Gate", "Pause here — aap video aur caption review karein"),
        StatusStepSpec("Ready_to_Post", "MANUAL (You)", "Aap khud Approved_By + Ready_to_Post set karein", isManualGate = true),
        StatusStepSpec("Posting", "Dept C", "Locked while uploading to YT Shorts & IG Reels"),
        StatusStepSpec("Posted", "Dept C", "YT_Video_ID, IG_Media_ID & Posted_At saved"),
        StatusStepSpec("Error", "Error Trigger", "Status = Error, Error_Log updated + Telegram alert", isErrorState = true),
    )

    val n8nWorkflow: List<WorkflowNodeSpec> = listOf(
        WorkflowNodeSpec(
            deptCode = "D",
            phaseLabel = "PHASE 1 • START HERE",
            deptTitle = "Scenario D: AI Cartoon Creator",
            triggerLabel = "Schedule 09:00 IST (ya Idea_New row)",
            isPhaseOne = true,
            steps = listOf(
                "Sheets: Read 1 row where Status = Idea_New",
                "HTTP D1: Gemini 4-scene script JSON -> Script_Ready",
                "HTTP D2: ElevenLabs TTS (Hindi per-character VOICE_ID)",
                "Google Drive: Upload MP3 -> Voice_Audio_URL (Voice_Ready)",
                "HTTP D3: Video Gen API (4 scene clips + character reference img)",
                "Wait/poll loop until scene clips ready",
                "HTTP D4: Creatomate render (1080x1920 MP4) + poll done",
                "Drive upload -> Video_Drive_URL -> Video_Ready -> Awaiting_Approval",
                "Error Trigger -> Sheet Error_Log + Telegram alert",
            ),
        ),
        WorkflowNodeSpec(
            deptCode = "C",
            phaseLabel = "PHASE 1 • START HERE",
            deptTitle = "Scenario C: Upload, Replies & 10 PM Report",
            triggerLabel = "Watch Status = Ready_to_Post + Cron 22:00 IST",
            isPhaseOne = true,
            steps = listOf(
                "Filter ONLY manual Status = Ready_to_Post -> Set Posting",
                "HTTP C1: Gemini SEO (<=100 char caption, 5–8 hashtags, keywords)",
                "HTTP C2: YouTube resumable upload (private, synthetic=true)",
                "HTTP C3: IG Reels create -> poll 30s FINISHED -> media_publish",
                "Sheets: Save YT_Video_ID, IG_Media_ID, Posted_At, Status = Posted",
                "HTTP C4: Positive-only YT comment auto-reply (skip spam/gali)",
                "Cron 22:00 IST: HTTP C5 YT Analytics -> Yesterday_Views + Telegram HTML",
                "Error Trigger -> Status = Error, Error_Log + Telegram alert",
            ),
        ),
        WorkflowNodeSpec(
            deptCode = "A",
            phaseLabel = "PHASE 2 • ADD LATER",
            deptTitle = "Scenario A: Trend Hunting (Ideas Only)",
            triggerLabel = "Schedule Trigger: Daily 08:00 AM IST",
            isPhaseOne = false,
            steps = listOf(
                "HTTP A1: YouTube Search (hindi comedy cartoon shorts, 14 days)",
                "HTTP A2: YouTube Videos stats (views + snippet)",
                "Filter: views > 500k AND published < 14 days",
                "Loop per video -> HTTP A3: Gemini 'Why viral' + hook_idea JSON",
                "Google Sheets: Append row (Source_Dept=A_Trend, Status=Idea_New)",
                "Error Trigger -> Sheet Error_Log + Telegram alert",
            ),
        ),
        WorkflowNodeSpec(
            deptCode = "B",
            phaseLabel = "PHASE 2 • OWN/LICENSED ONLY",
            deptTitle = "Scenario B: Clipping (Own/Licensed Footage)",
            triggerLabel = "Watch Source_Dept = B_Clip AND Status = Idea_New",
            isPhaseOne = false,
            steps = listOf(
                "Verify footage is own/licensed (never clip other creators)",
                "HTTP: Vizard.ai / Klap create job (9:16, captions, hook)",
                "Poll GET job status until DONE",
                "Google Drive: Upload MP4 -> Video_Drive_URL (public link)",
                "Google Sheets: Status = Awaiting_Approval",
                "Error Trigger -> Sheet Error_Log + Telegram alert",
            ),
        ),
    )

    val makeWorkflow: List<WorkflowNodeSpec> = listOf(
        WorkflowNodeSpec(
            deptCode = "D",
            phaseLabel = "PHASE 1 • START HERE",
            deptTitle = "Scenario D — AI Cartoon (09:00 IST)",
            triggerLabel = "Schedule: Daily 09:00 Asia/Kolkata",
            isPhaseOne = true,
            steps = listOf(
                "Sheets > Search Rows (Status = Idea_New, Limit 1)",
                "HTTP D1 > Gemini 4-scene JSON -> Update Script_Ready",
                "HTTP D2 > ElevenLabs TTS -> Drive Upload (Voice_Ready)",
                "Iterator (4 scenes) > Video Gen API (Runway/Kling/Higgsfield)",
                "Array Aggregator > HTTP D4 Creatomate Render + Sleep/Poll",
                "Drive Upload -> Set Status = Awaiting_Approval (+ Error Directive)",
            ),
        ),
        WorkflowNodeSpec(
            deptCode = "C",
            phaseLabel = "PHASE 1 • START HERE",
            deptTitle = "Scenario C — Upload & 10 PM Report",
            triggerLabel = "Watch Rows (Ready_to_Post) + 22:00 IST Cron",
            isPhaseOne = true,
            steps = listOf(
                "Filter Status = Ready_to_Post -> Update Status = Posting",
                "HTTP C1 > Gemini SEO pack -> HTTP C2 YT Upload (private)",
                "HTTP C3 > IG container -> Sleep 45s -> Check FINISHED -> Publish",
                "Update Sheet: YT_Video_ID, IG_Media_ID, Posted_At, Posted",
                "22:00 IST: HTTP C5 YT Analytics -> Telegram HTML Digest",
            ),
        ),
        WorkflowNodeSpec(
            deptCode = "A",
            phaseLabel = "PHASE 2 • ADD LATER",
            deptTitle = "Scenario A — Trend Hunting (08:00 IST)",
            triggerLabel = "Schedule: Daily 08:00 Asia/Kolkata",
            isPhaseOne = false,
            steps = listOf(
                "HTTP A1 > YouTube Search -> Iterator -> HTTP A2 Videos Stats",
                "Filter: views > 500k & age < 14 days",
                "HTTP A3 > Gemini Viral Summary -> Add Row (Idea_New)",
            ),
        ),
        WorkflowNodeSpec(
            deptCode = "B",
            phaseLabel = "PHASE 2 • OWN/LICENSED ONLY",
            deptTitle = "Scenario B — Clipping (Safe Footage)",
            triggerLabel = "Watch Rows (B_Clip & Idea_New)",
            isPhaseOne = false,
            steps = listOf(
                "HTTP > Klap / Vizard create job (own/licensed URL only)",
                "Sleep/Poll loop -> Drive Upload -> Status = Awaiting_Approval",
            ),
        ),
    )

    val httpEndpoints: List<HttpEndpointSpec> = listOf(
        HttpEndpointSpec(
            id = "d1_gemini_script",
            deptCode = "D",
            phaseTag = "PHASE 1",
            title = "Module D1: Gemini 4-Scene Script JSON",
            method = "POST",
            url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key={{GEMINI_API_KEY}}",
            headersText = "Content-Type: application/json",
            bodyJson = """
{
  "system_instruction": {
    "parts": [{
      "text": "Tum Hindi/Hinglish comedy script writer ho. Pixar-style 3D cartoon ke liye 30 second ki reel likho. Characters: Sheru Bhai (sher, chai stall), Samosa Ninja (panda). Har scene 6-8 second ka. Sirf JSON return karo. Schema: {\"title\":\"\",\"hook_line\":\"\",\"scenes\":[{\"id\":1,\"name\":\"Hook\",\"visual\":\"\",\"dialogue\":\"\",\"camera\":\"\"},{\"id\":2,\"name\":\"Build-up\",\"visual\":\"\",\"dialogue\":\"\",\"camera\":\"\"},{\"id\":3,\"name\":\"Twist\",\"visual\":\"\",\"dialogue\":\"\",\"camera\":\"\"},{\"id\":4,\"name\":\"Punchline\",\"visual\":\"\",\"dialogue\":\"\",\"camera\":\"\"}],\"caption\":\"\",\"hashtags\":[],\"keywords\":[]}. Dialogue natural Hinglish mein ho, 25 words se kam per scene. Kisi real insaan ya brand ka naam mat lo. Violence, gali ya political content mat likho."
    }]
  },
  "contents": [
    {"parts": [{"text": "Trend idea: {{Viral_Reason}}\nHook idea: {{Hook_Line}}"}]}
  ],
  "generationConfig": {"responseMimeType": "application/json", "temperature": 0.9}
}
            """.trimIndent(),
            note = "Try this exact contract live inside the 5. Test tab!",
            isPhaseOne = true,
        ),
        HttpEndpointSpec(
            id = "d2_elevenlabs",
            deptCode = "D",
            phaseTag = "PHASE 1",
            title = "Module D2: ElevenLabs TTS (Hindi)",
            method = "POST",
            url = "https://api.elevenlabs.io/v1/text-to-speech/{{VOICE_ID}}",
            headersText = "xi-api-key: {{ELEVENLABS_API_KEY}}\nContent-Type: application/json\nAccept: audio/mpeg",
            bodyJson = """
{
  "text": "{{scene_dialogue_combined}}",
  "model_id": "eleven_multilingual_v2",
  "voice_settings": {"stability": 0.5, "similarity_boost": 0.75}
}
            """.trimIndent(),
            note = "Consistency ke liye har character ke liye alag VOICE_ID rakhein.",
            isPhaseOne = true,
        ),
        HttpEndpointSpec(
            id = "d3_video_gen_docs",
            deptCode = "D",
            phaseTag = "PHASE 1",
            title = "Module D3: Video Gen API (Check Docs)",
            method = "POST",
            url = "https://docs.dev.runwayml.com",
            headersText = "Authorization: Bearer {{PROVIDER_API_KEY}}\nContent-Type: application/json",
            bodyJson = """
// Provider endpoints & payloads change often — copy latest from docs:
// • Runway: https://docs.dev.runwayml.com
// • Kling:  https://app.klingai.com/global/dev/document-api
// • Higgsfield: check developer docs
//
// Pass each scene's `visual` + `camera` fields + character reference image URL for consistency.
            """.trimIndent(),
            note = "Always pass character reference image for identical look across scenes.",
            isPhaseOne = true,
        ),
        HttpEndpointSpec(
            id = "d4_creatomate",
            deptCode = "D",
            phaseTag = "PHASE 1",
            title = "Module D4: Creatomate Render",
            method = "POST",
            url = "https://api.creatomate.com/v1/renders",
            headersText = "Authorization: Bearer {{CREATOMATE_API_KEY}}\nContent-Type: application/json",
            bodyJson = """
{
  "template_id": "{{CREATOMATE_TEMPLATE_ID}}",
  "modifications": {
    "Scene1-Video": "{{scene1_clip_url}}",
    "Scene2-Video": "{{scene2_clip_url}}",
    "Scene3-Video": "{{scene3_clip_url}}",
    "Scene4-Video": "{{scene4_clip_url}}",
    "Voice-Audio": "{{voice_audio_url}}",
    "Hook-Text": "{{hook_line}}",
    "Caption-Text": "{{caption}}"
  },
  "output_format": "mp4",
  "width": 1080,
  "height": 1920
}
            """.trimIndent(),
            note = "Layer names must match Creatomate editor layers exactly.",
            isPhaseOne = true,
        ),
        HttpEndpointSpec(
            id = "c1_gemini_seo",
            deptCode = "C",
            phaseTag = "PHASE 1",
            title = "Module C1: Gemini Caption + Hashtags",
            method = "POST",
            url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key={{GEMINI_API_KEY}}",
            headersText = "Content-Type: application/json",
            bodyJson = """
{
  "system_instruction": {
    "parts": [{
      "text": "Tum YouTube Shorts SEO expert ho. Hindi/Hinglish mein caption (max 100 chars), 5-8 hashtags (#Shorts zaroor), aur 5 keywords do. Sirf JSON: {\"caption\":\"\",\"hashtags\":[],\"keywords\":[]}. Clickbait ya misleading claim mat karo."
    }]
  },
  "contents": [
    {"parts": [{"text": "Title: {{title}}\nHook: {{hook_line}}"}]}
  ],
  "generationConfig": {"responseMimeType": "application/json"}
}
            """.trimIndent(),
            note = "Max 100 chars caption, no clickbait claims.",
            isPhaseOne = true,
        ),
        HttpEndpointSpec(
            id = "c2_yt_upload",
            deptCode = "C",
            phaseTag = "PHASE 1",
            title = "Module C2: YouTube Upload (Resumable)",
            method = "POST",
            url = "https://www.googleapis.com/upload/youtube/v3/videos?uploadType=resumable&part=snippet,status&key={{YOUTUBE_API_KEY}}",
            headersText = "Authorization: Bearer {{GOOGLE_OAUTH_TOKEN}}\nContent-Type: application/json; charset=UTF-8\nX-Upload-Content-Type: video/mp4\nX-Upload-Content-Length: {{file_size}}",
            bodyJson = """
{
  "snippet": {
    "title": "{{title}} #Shorts",
    "description": "{{caption}}\n\n{{hashtags}}",
    "tags": ["{{keyword1}}", "{{keyword2}}"],
    "categoryId": "23",
    "defaultLanguage": "hi"
  },
  "status": {
    "privacyStatus": "private",
    "selfDeclaredMadeForKids": false,
    "containsSyntheticMedia": true
  }
}
            """.trimIndent(),
            note = "Step 2: PUT MP4 binary to Step 1 `Location` header URL. Keep privacyStatus=private initially.",
            isPhaseOne = true,
        ),
        HttpEndpointSpec(
            id = "c3_ig_reels",
            deptCode = "C",
            phaseTag = "PHASE 1",
            title = "Module C3: Instagram Reels (3-Step)",
            method = "POST",
            url = "https://graph.facebook.com/v21.0/{{IG_USER_ID}}/media",
            headersText = "Content-Type: application/x-www-form-urlencoded",
            bodyJson = """
// Step 1 (Create Container):
media_type=REELS&video_url={{public_drive_url}}&caption={{caption}} {{hashtags}}&access_token={{META_ACCESS_TOKEN}}

// Step 2 (Poll every 30s until status_code = FINISHED):
GET https://graph.facebook.com/v21.0/{{creation_id}}?fields=status_code&access_token={{META_ACCESS_TOKEN}}

// Step 3 (Publish):
POST https://graph.facebook.com/v21.0/{{IG_USER_ID}}/media_publish
Body: creation_id={{creation_id}}&access_token={{META_ACCESS_TOKEN}}
            """.trimIndent(),
            note = "Requires IG Professional account linked to FB Page + public Drive link.",
            isPhaseOne = true,
        ),
        HttpEndpointSpec(
            id = "c4_yt_reply",
            deptCode = "C",
            phaseTag = "PHASE 1",
            title = "Module C4: YouTube Comment Auto-Reply",
            method = "POST",
            url = "https://www.googleapis.com/youtube/v3/comments?part=snippet",
            headersText = "Authorization: Bearer {{GOOGLE_OAUTH_TOKEN}}\nContent-Type: application/json",
            bodyJson = """
{
  "snippet": {
    "parentId": "{{comment_id}}",
    "textOriginal": "{{reply_text}}"
  }
}
            """.trimIndent(),
            note = "Sirf positive comments par auto-reply karein; spam/gali skip aur moderate manual rakhein.",
            isPhaseOne = true,
        ),
        HttpEndpointSpec(
            id = "c5_analytics_tg",
            deptCode = "C",
            phaseTag = "PHASE 1",
            title = "Module C5: Daily Analytics + Telegram (10 PM)",
            method = "POST",
            url = "https://api.telegram.org/bot{{TELEGRAM_BOT_TOKEN}}/sendMessage",
            headersText = "Content-Type: application/json",
            bodyJson = """
// First GET YouTube Analytics:
// https://youtubeanalytics.googleapis.com/v2/reports?ids=channel==MINE&startDate={{yesterday}}&endDate={{yesterday}}&metrics=views,averageViewPercentage,likes&dimensions=video&sort=-views&maxResults=5

// Then POST Telegram:
{
  "chat_id": "{{TELEGRAM_CHAT_ID}}",
  "text": "Daily Report ({{date}})\nTotal views: {{total_views}}\nTop video: {{top_title}} ({{top_views}} views)\nAvg retention: {{avg_retention}}%",
  "parse_mode": "HTML"
}
            """.trimIndent(),
            note = "Runs daily at 10:00 PM IST and also receives Error Trigger alerts.",
            isPhaseOne = true,
        ),
        HttpEndpointSpec(
            id = "a1_yt_search",
            deptCode = "A",
            phaseTag = "PHASE 2",
            title = "Module A1: YouTube Search",
            method = "GET",
            url = "https://www.googleapis.com/youtube/v3/search?part=snippet&type=video&q=hindi+comedy+cartoon+shorts&order=viewCount&publishedAfter={{ISO_14_DAYS_AGO}}&maxResults=10&regionCode=IN&key={{YOUTUBE_API_KEY}}",
            headersText = "Accept: application/json",
            bodyJson = "// GET request — filter views > 500k and age < 14 days after Module A2.",
            note = "Costs 100 units from your 10,000 daily free quota.",
            isPhaseOne = false,
        ),
        HttpEndpointSpec(
            id = "a2_yt_stats",
            deptCode = "A",
            phaseTag = "PHASE 2",
            title = "Module A2: YouTube Videos (Stats)",
            method = "GET",
            url = "https://www.googleapis.com/youtube/v3/videos?part=statistics,snippet&id={{video_ids_comma_separated}}&key={{YOUTUBE_API_KEY}}",
            headersText = "Accept: application/json",
            bodyJson = "// GET request — extract viewCount, title, description for Module A3.",
            note = "Batches up to 50 video IDs per single unit call.",
            isPhaseOne = false,
        ),
        HttpEndpointSpec(
            id = "a3_gemini_viral",
            deptCode = "A",
            phaseTag = "PHASE 2",
            title = "Module A3: Gemini 'Why Viral'",
            method = "POST",
            url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key={{GEMINI_API_KEY}}",
            headersText = "Content-Type: application/json",
            bodyJson = """
{
  "system_instruction": {
    "parts": [{"text": "Tum ek YouTube viral content analyst ho. Sirf JSON return karo, koi extra text nahi. Format: {\"viral_reason\": \"...\", \"hook_idea\": \"...\"}. Reason 2 lines mein Hinglish mein likho."}]
  },
  "contents": [
    {"parts": [{"text": "Title: {{title}}\nViews: {{views}}\nDescription: {{description}}\nKyun viral hua?"}]}
  ],
  "generationConfig": {"responseMimeType": "application/json", "temperature": 0.7}
}
            """.trimIndent(),
            note = "Appends output into Content_Pipeline with Status = Idea_New.",
            isPhaseOne = false,
        ),
        HttpEndpointSpec(
            id = "b_clip_pattern",
            deptCode = "B",
            phaseTag = "PHASE 2",
            title = "Dept B: Clipping API (Own Content Only)",
            method = "POST",
            url = "https://docs.vizard.ai",
            headersText = "Content-Type: application/json\nAuthorization: Bearer {{CLIPPER_API_KEY}}",
            bodyJson = """
// OpusClip public API is limited. Check Vizard.ai or Klap current developer docs.
// Structure:
// 1. POST create clip job (own/licensed video URL, 9:16, captions, hook)
// 2. GET job status (poll until ready)
// 3. GET clip download MP4 -> Upload to Google Drive -> Status = Awaiting_Approval
            """.trimIndent(),
            note = "NEVER clip third-party creators' videos (reused content / copyright risk).",
            isPhaseOne = false,
        ),
    )

    val apiKeysChecklist: List<ApiKeyChecklistItem> = listOf(
        ApiKeyChecklistItem("gcp", "Google Cloud Project (YT Data + Analytics)", "Phase 1 • Core", "Free quota", "OAuth client in Testing mode; add your Gmail as test user"),
        ApiKeyChecklistItem("gemini", "Gemini API Key (Google AI Studio)", "Phase 1 • D/C/A", "Free tier", "gemini-2.5-flash script, SEO, replies & trend analysis"),
        ApiKeyChecklistItem("eleven", "ElevenLabs API", "Phase 1 • Dept D", "Free plan", "Hindi voice via eleven_multilingual_v2 (monthly char limit)"),
        ApiKeyChecklistItem("creatomate", "Creatomate", "Phase 1 • Dept D", "Free trial", "Auto-assembles 4 scenes + voice + text into 1080x1920 MP4"),
        ApiKeyChecklistItem("meta", "Meta Developer App (IG Graph API)", "Phase 1 • Dept C", "Free", "Long-lived token + Professional IG linked to FB Page"),
        ApiKeyChecklistItem("telegram", "Telegram Bot (@BotFather)", "Phase 1 • Dept C", "100% Free", "Bot token + chat ID for 10 PM IST report & error alerts"),
        ApiKeyChecklistItem("n8n", "n8n Self-Hosted / Make.com Free", "Core", "Budget / Free", "Railway/Hostinger VPS self-host n8n recommended"),
        ApiKeyChecklistItem("drive", "Google Drive Folders (Raw / Final)", "Core", "Free", "Create Bunteeo_Content/Raw & Final with 'Anyone with link'"),
        ApiKeyChecklistItem("video_gen", "Runway / Kling / Higgsfield API", "Dept D • Paid", "Optional paid", "Highest cost item — start with 5 test videos first", isOptionalPaid = true),
        ApiKeyChecklistItem("clipper", "Vizard.ai / Klap API", "Phase 2 • Dept B", "Optional paid", "Only needed when clipping your own/licensed long videos", isOptionalPaid = true),
    )
}

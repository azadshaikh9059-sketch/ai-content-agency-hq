package com.example.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AgencyBrief
import com.example.data.AgencyRepository
import com.example.data.CastCharacter
import com.example.data.DepartmentTab
import com.example.data.DeptAResearch
import com.example.data.DeptATrendIdea
import com.example.data.DeptBEditing
import com.example.data.DeptCUpload
import com.example.data.DeptDCartoon
import com.example.data.GenerateUiState
import com.example.data.GrowthWorksheetRow
import com.example.data.HqSettings
import com.example.data.PipelineStatus
import com.example.data.SampleScriptUiState
import com.example.data.WebhookClient
import com.example.data.ai.AgencyAiService
import com.example.data.local.AgencyDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "AgencyViewModel"

enum class NavTab {
    HOME,
    DEPT_A,
    DEPT_B,
    DEPT_D,
    DEPT_C,
}

enum class OverlayScreen {
    NONE,
    CAST,
    VAULT,
    AUTOPILOT,
}

data class BriefReaderUiState(
    val briefId: Long? = null,
    val activeDepartment: DepartmentTab = DepartmentTab.DEPT_A,
    val regeneratingDept: DepartmentTab? = null,
    val regenError: String? = null,
)

data class DeptAWorkState(
    val selectedNiche: String = "Comedy",
    val customNiche: String = "",
    val youtubeUrl: String = "",
    val ideas: List<DeptATrendIdea> = emptyList(),
    val isLoading: Boolean = false,
    val streamedChars: Int = 0,
    val error: String? = null,
)

data class DeptBWorkState(
    val topicOrUrl: String = "",
    val linkedBriefId: Long? = null,
    val guide: DeptBEditing? = null,
    val isLoading: Boolean = false,
    val streamedChars: Int = 0,
    val error: String? = null,
)

data class DeptDWorkState(
    val situation: String = "",
    val linkedBriefId: Long? = null,
    val script: DeptDCartoon? = null,
    val isLoading: Boolean = false,
    val streamedChars: Int = 0,
    val error: String? = null,
)

data class DeptCWorkState(
    val selectedBriefId: Long? = null,
    val isLoading: Boolean = false,
    val streamedChars: Int = 0,
    val error: String? = null,
)

class AgencyViewModel(application: Application) : AndroidViewModel(application) {
    private val aiService: AgencyAiService by lazy { AgencyAiService() }

    private val repository: AgencyRepository by lazy {
        val db = AgencyDatabase.getInstance(application)
        AgencyRepository(db.agencyDao(), aiService)
    }

    private val keyPrefs by lazy {
        application.getSharedPreferences("reeldesk_autopilot_keys", Context.MODE_PRIVATE)
    }
    private val settingsPrefs by lazy {
        application.getSharedPreferences("hq_settings", Context.MODE_PRIVATE)
    }
    private val growthPrefs by lazy {
        application.getSharedPreferences("hq_growth_system", Context.MODE_PRIVATE)
    }

    val allBriefs: StateFlow<List<AgencyBrief>> = repository.allBriefs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val castCharacters: StateFlow<List<CastCharacter>> = repository.castCharacters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _currentTab = MutableStateFlow(NavTab.HOME)
    val currentTab: StateFlow<NavTab> = _currentTab.asStateFlow()

    private val _overlayScreen = MutableStateFlow(OverlayScreen.NONE)
    val overlayScreen: StateFlow<OverlayScreen> = _overlayScreen.asStateFlow()

    private val _showSettingsSheet = MutableStateFlow(false)
    val showSettingsSheet: StateFlow<Boolean> = _showSettingsSheet.asStateFlow()

    private val _showPlaybookSheet = MutableStateFlow(false)
    val showPlaybookSheet: StateFlow<Boolean> = _showPlaybookSheet.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _taskInput = MutableStateFlow("")
    val taskInput: StateFlow<String> = _taskInput.asStateFlow()

    private val _selectedCharacterIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedCharacterIds: StateFlow<Set<Long>> = _selectedCharacterIds.asStateFlow()

    private val _generateState = MutableStateFlow<GenerateUiState>(GenerateUiState.Idle)
    val generateState: StateFlow<GenerateUiState> = _generateState.asStateFlow()

    private val _sampleScriptState = MutableStateFlow<SampleScriptUiState>(SampleScriptUiState.Idle)
    val sampleScriptState: StateFlow<SampleScriptUiState> = _sampleScriptState.asStateFlow()

    private val _readerState = MutableStateFlow(BriefReaderUiState())
    val readerState: StateFlow<BriefReaderUiState> = _readerState.asStateFlow()

    private val _deptAState = MutableStateFlow(DeptAWorkState())
    val deptAState: StateFlow<DeptAWorkState> = _deptAState.asStateFlow()

    private val _deptBState = MutableStateFlow(DeptBWorkState())
    val deptBState: StateFlow<DeptBWorkState> = _deptBState.asStateFlow()

    private val _deptDState = MutableStateFlow(DeptDWorkState())
    val deptDState: StateFlow<DeptDWorkState> = _deptDState.asStateFlow()

    private val _deptCState = MutableStateFlow(DeptCWorkState())
    val deptCState: StateFlow<DeptCWorkState> = _deptCState.asStateFlow()

    private val _hqSettings = MutableStateFlow(loadSettings())
    val hqSettings: StateFlow<HqSettings> = _hqSettings.asStateFlow()

    private val _weeklyChecklistChecked = MutableStateFlow<Set<String>>(
        application.getSharedPreferences("hq_growth_system", Context.MODE_PRIVATE)
            .getStringSet("weekly_checked", emptySet())?.toSet().orEmpty()
    )
    val weeklyChecklistChecked: StateFlow<Set<String>> = _weeklyChecklistChecked.asStateFlow()

    private val _worksheetRows = MutableStateFlow(loadWorksheetRows())
    val worksheetRows: StateFlow<List<GrowthWorksheetRow>> = _worksheetRows.asStateFlow()

    private val _webhookBusy = MutableStateFlow(false)
    val webhookBusy: StateFlow<Boolean> = _webhookBusy.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _checkedApiKeyIds = MutableStateFlow<Set<String>>(
        application.getSharedPreferences("reeldesk_autopilot_keys", Context.MODE_PRIVATE)
            .getStringSet("checked_ids", emptySet())?.toSet().orEmpty()
    )
    val checkedApiKeyIds: StateFlow<Set<String>> = _checkedApiKeyIds.asStateFlow()

    private val _vaultQuery = MutableStateFlow("")
    val vaultQuery: StateFlow<String> = _vaultQuery.asStateFlow()

    private val _vaultFavoritesOnly = MutableStateFlow(false)
    val vaultFavoritesOnly: StateFlow<Boolean> = _vaultFavoritesOnly.asStateFlow()

    val filteredBriefs: StateFlow<List<AgencyBrief>> = combine(
        allBriefs,
        _vaultQuery,
        _vaultFavoritesOnly,
    ) { briefs, query, favOnly ->
        val trimmed = query.trim().lowercase()
        briefs.filter { brief ->
            val matchesFav = !favOnly || brief.isFavorite
            val matchesQuery = trimmed.isEmpty() ||
                brief.title.lowercase().contains(trimmed) ||
                brief.taskInput.lowercase().contains(trimmed) ||
                brief.deptA.trendingTopicIdea.lowercase().contains(trimmed)
            matchesFav && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val activeBrief: StateFlow<AgencyBrief?> = combine(
        allBriefs,
        _readerState,
    ) { briefs, reader ->
        val id = reader.briefId ?: return@combine null
        briefs.firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        viewModelScope.launch {
            castCharacters.collect { list ->
                if (list.isNotEmpty() && _selectedCharacterIds.value.isEmpty()) {
                    _selectedCharacterIds.value = list.take(2).map { it.id }.toSet()
                }
            }
        }
    }

    private fun emitToast(message: String) {
        _toastMessage.tryEmit(message)
    }

    fun selectTab(tab: NavTab) {
        _overlayScreen.value = OverlayScreen.NONE
        _currentTab.value = tab
    }

    fun openOverlay(screen: OverlayScreen) {
        _overlayScreen.value = screen
    }

    fun closeOverlay() {
        _overlayScreen.value = OverlayScreen.NONE
    }

    fun setSettingsSheetVisible(visible: Boolean) {
        _showSettingsSheet.value = visible
    }

    fun setPlaybookSheetVisible(visible: Boolean) {
        _showPlaybookSheet.value = visible
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun updateTaskInput(value: String) {
        _taskInput.value = value
        if (_generateState.value is GenerateUiState.Error) {
            _generateState.value = GenerateUiState.Idle
        }
    }

    fun toggleCharacterSelection(id: Long) {
        val current = _selectedCharacterIds.value
        _selectedCharacterIds.value = if (id in current) {
            current - id
        } else {
            if (current.size >= 3) current.drop(1).toSet() + id else current + id
        }
    }

    fun toggleApiKeyChecked(id: String) {
        val updated = _checkedApiKeyIds.value.let { if (id in it) it - id else it + id }
        _checkedApiKeyIds.value = updated
        keyPrefs.edit().putStringSet("checked_ids", updated).apply()
    }

    fun saveSettings(settings: HqSettings) {
        _hqSettings.value = settings
        settingsPrefs.edit()
            .putString("webhook_url", settings.webhookUrl.trim())
            .putString("telegram_chat_id", settings.telegramChatId.trim())
            .putString("yt_api_key", settings.youtubeApiKey.trim())
            .putString("opus_api_key", settings.opusClipApiKey.trim())
            .putString("eleven_api_key", settings.elevenLabsApiKey.trim())
            .apply()
        emitToast("Settings saved locally")
    }

    fun toggleWeeklyCheck(id: String) {
        val updated = _weeklyChecklistChecked.value.let { if (id in it) it - id else it + id }
        _weeklyChecklistChecked.value = updated
        growthPrefs.edit().putStringSet("weekly_checked", updated).apply()
    }

    fun updateWorksheetRow(index: Int, row: GrowthWorksheetRow) {
        val updated = _worksheetRows.value.mapIndexed { i, existing ->
            if (i == index) row else existing
        }
        _worksheetRows.value = updated
        val arr = JSONArray()
        updated.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("phase", r.phase)
                    put("mainGoal", r.mainGoal)
                    put("contentPillars", r.contentPillars)
                    put("reviewDate", r.reviewDate)
                }
            )
        }
        growthPrefs.edit().putString("worksheet_json", arr.toString()).apply()
    }

    // --- Dept A: Trend Hunter ---
    fun updateDeptANiche(niche: String) {
        _deptAState.value = _deptAState.value.copy(selectedNiche = niche, error = null)
    }

    fun updateDeptACustomNiche(value: String) {
        _deptAState.value = _deptAState.value.copy(customNiche = value, error = null)
    }

    fun updateDeptAYoutubeUrl(url: String) {
        _deptAState.value = _deptAState.value.copy(youtubeUrl = url, error = null)
    }

    fun findViralTopics() {
        val st = _deptAState.value
        if (st.isLoading) return
        val effectiveNiche = if (st.selectedNiche == "Custom") {
            st.customNiche.trim().ifBlank { "Hindi Comedy & Relatable Shorts" }
        } else {
            st.selectedNiche
        }
        viewModelScope.launch {
            _deptAState.value = st.copy(isLoading = true, streamedChars = 0, error = null)
            try {
                val ideas = aiService.findViralTopics(
                    niche = effectiveNiche,
                    youtubeUrl = st.youtubeUrl.trim(),
                    onCharsStreamed = { chars ->
                        _deptAState.value = _deptAState.value.copy(streamedChars = chars)
                    },
                )
                _deptAState.value = _deptAState.value.copy(isLoading = false, ideas = ideas)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Dept A timed out", e)
                _deptAState.value = _deptAState.value.copy(isLoading = false, error = "Trend hunt timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Dept A failed", e)
                _deptAState.value = _deptAState.value.copy(
                    isLoading = false,
                    error = e.localizedMessage ?: "Failed to find viral topics.",
                )
            }
        }
    }

    fun sendTrendToBAndD(idea: DeptATrendIdea) {
        viewModelScope.launch {
            val saved = repository.createTrackerBrief(
                title = idea.title,
                taskInput = "Trend: ${idea.title}",
                status = PipelineStatus.NEW_TREND,
                deptA = DeptAResearch(
                    trendingTopicIdea = idea.title,
                    whyViralOneLine = idea.viralAngle,
                    bestTimestampMoment = idea.bestTimestamp,
                    deptDTwistIdea = idea.funnyTwist,
                ),
            )
            _deptBState.value = _deptBState.value.copy(
                topicOrUrl = "${idea.title}\nBest Moment: ${idea.bestTimestamp}",
                linkedBriefId = saved.id,
                guide = null,
                error = null,
            )
            _deptDState.value = _deptDState.value.copy(
                situation = "${idea.title} — Twist: ${idea.funnyTwist}",
                linkedBriefId = saved.id,
                script = null,
                error = null,
            )
            _currentTab.value = NavTab.DEPT_B
            emitToast("Saved as New Trend & loaded into Dept B & D")
        }
    }

    // --- Dept B: CapCut Editor & Hook ---
    fun updateDeptBInput(value: String) {
        _deptBState.value = _deptBState.value.copy(topicOrUrl = value, error = null)
    }

    fun generateDeptBGuide() {
        val st = _deptBState.value
        if (st.isLoading) return
        val input = st.topicOrUrl.trim().ifBlank { "Aaj ka viral Hindi comedy short" }
        viewModelScope.launch {
            _deptBState.value = st.copy(isLoading = true, streamedChars = 0, error = null)
            try {
                val guide = aiService.generateEditGuide(
                    topicOrUrl = input,
                    onCharsStreamed = { chars ->
                        _deptBState.value = _deptBState.value.copy(streamedChars = chars)
                    },
                )
                val briefId = st.linkedBriefId
                val updatedId = if (briefId != null) {
                    val existing = allBriefs.value.firstOrNull { it.id == briefId }
                    if (existing != null) {
                        val updated = existing.copy(
                            deptB = guide,
                            status = if (existing.status == PipelineStatus.NEW_TREND) PipelineStatus.SCRIPT_READY else existing.status,
                        )
                        repository.saveUpdatedBrief(updated)
                        existing.id
                    } else null
                } else {
                    repository.createTrackerBrief(
                        title = input.lineSequence().firstOrNull()?.take(48).orEmpty().ifBlank { "CapCut Edit Brief" },
                        taskInput = input,
                        status = PipelineStatus.SCRIPT_READY,
                        deptB = guide,
                    ).id
                }
                _deptBState.value = _deptBState.value.copy(
                    isLoading = false,
                    guide = guide,
                    linkedBriefId = updatedId,
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Dept B timed out", e)
                _deptBState.value = _deptBState.value.copy(isLoading = false, error = "Edit guide timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Dept B failed", e)
                _deptBState.value = _deptBState.value.copy(
                    isLoading = false,
                    error = e.localizedMessage ?: "Failed to generate edit guide.",
                )
            }
        }
    }

    fun markDeptBReadyToPost() {
        val st = _deptBState.value
        val guide = st.guide ?: return
        viewModelScope.launch {
            val existing = st.linkedBriefId?.let { id -> allBriefs.value.firstOrNull { it.id == id } }
            val target = if (existing != null) {
                val updated = existing.copy(deptB = guide, status = PipelineStatus.READY_TO_POST)
                repository.saveUpdatedBrief(updated)
                updated
            } else {
                repository.createTrackerBrief(
                    title = st.topicOrUrl.lineSequence().firstOrNull()?.take(48).orEmpty().ifBlank { "Edited Short" },
                    taskInput = st.topicOrUrl,
                    status = PipelineStatus.READY_TO_POST,
                    deptB = guide,
                )
            }
            _deptBState.value = st.copy(linkedBriefId = target.id)
            _deptCState.value = _deptCState.value.copy(selectedBriefId = target.id)
            _currentTab.value = NavTab.DEPT_C
            emitToast("Marked Ready to Post — sent to Dept C")
        }
    }

    // --- Dept D: 3D Cartoon Creator ---
    fun updateDeptDSituation(value: String) {
        _deptDState.value = _deptDState.value.copy(situation = value, error = null)
    }

    fun generateDeptDScript() {
        val st = _deptDState.value
        if (st.isLoading) return
        val situation = st.situation.trim().ifBlank { "Chai stall par Samosa Ninja ne Sheru Bhai ka bill chura liya" }
        val chosenCast = castCharacters.value.filter { it.id in _selectedCharacterIds.value }
        viewModelScope.launch {
            _deptDState.value = st.copy(isLoading = true, streamedChars = 0, error = null)
            try {
                val script = aiService.generateCartoonScript(
                    situation = situation,
                    selectedCharacters = chosenCast,
                    onCharsStreamed = { chars ->
                        _deptDState.value = _deptDState.value.copy(streamedChars = chars)
                    },
                )
                val existing = st.linkedBriefId?.let { id -> allBriefs.value.firstOrNull { it.id == id } }
                val updatedId = if (existing != null) {
                    val updated = existing.copy(
                        deptD = script,
                        status = if (existing.status == PipelineStatus.NEW_TREND) PipelineStatus.SCRIPT_READY else existing.status,
                    )
                    repository.saveUpdatedBrief(updated)
                    existing.id
                } else {
                    repository.createTrackerBrief(
                        title = script.title.ifBlank { situation.take(44) },
                        taskInput = situation,
                        status = PipelineStatus.SCRIPT_READY,
                        deptD = script,
                    ).id
                }
                _deptDState.value = _deptDState.value.copy(
                    isLoading = false,
                    script = script,
                    linkedBriefId = updatedId,
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Dept D timed out", e)
                _deptDState.value = _deptDState.value.copy(isLoading = false, error = "3D script timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Dept D failed", e)
                _deptDState.value = _deptDState.value.copy(
                    isLoading = false,
                    error = e.localizedMessage ?: "Failed to generate 3D cartoon script.",
                )
            }
        }
    }

    fun sendDeptDToDeptC() {
        val st = _deptDState.value
        val script = st.script ?: return
        viewModelScope.launch {
            val existing = st.linkedBriefId?.let { id -> allBriefs.value.firstOrNull { it.id == id } }
            val target = if (existing != null) {
                val updated = existing.copy(deptD = script, status = PipelineStatus.READY_TO_POST)
                repository.saveUpdatedBrief(updated)
                updated
            } else {
                repository.createTrackerBrief(
                    title = script.title.ifBlank { "3D Comedy Reel" },
                    taskInput = st.situation,
                    status = PipelineStatus.READY_TO_POST,
                    deptD = script,
                )
            }
            _deptDState.value = st.copy(linkedBriefId = target.id)
            _deptCState.value = _deptCState.value.copy(selectedBriefId = target.id)
            _currentTab.value = NavTab.DEPT_C
            emitToast("3D Reel ready — sent to Dept C for SEO")
        }
    }

    // --- Dept C: Upload & SEO ---
    fun selectDeptCBrief(id: Long) {
        _deptCState.value = _deptCState.value.copy(selectedBriefId = id, error = null)
    }

    fun generateSeoForSelectedBrief(brief: AgencyBrief) {
        val st = _deptCState.value
        if (st.isLoading) return
        val hookContext = brief.deptB.strongHook.ifBlank {
            brief.deptD.scenes.firstOrNull()?.hindiDialogue.orEmpty().ifBlank { brief.taskInput }
        }
        viewModelScope.launch {
            _deptCState.value = st.copy(isLoading = true, streamedChars = 0, error = null, selectedBriefId = brief.id)
            try {
                val seo: DeptCUpload = aiService.generateSeoPackage(
                    title = brief.title,
                    hookOrTopic = hookContext,
                    onCharsStreamed = { chars ->
                        _deptCState.value = _deptCState.value.copy(streamedChars = chars)
                    },
                )
                repository.saveUpdatedBrief(brief.copy(deptC = seo))
                _deptCState.value = _deptCState.value.copy(isLoading = false)
                emitToast("SEO package updated")
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Dept C timed out", e)
                _deptCState.value = _deptCState.value.copy(isLoading = false, error = "SEO generation timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Dept C failed", e)
                _deptCState.value = _deptCState.value.copy(
                    isLoading = false,
                    error = e.localizedMessage ?: "Failed to generate SEO package.",
                )
            }
        }
    }

    fun updateBriefStatus(brief: AgencyBrief, status: PipelineStatus) {
        viewModelScope.launch {
            repository.updateBriefStatus(brief, status)
            emitToast("Status: ${status.label}")
        }
    }

    // --- Full Auto Pipeline (Dashboard) ---
    fun generateBrief(customPrompt: String? = null) {
        val effectiveTask = (customPrompt ?: _taskInput.value).trim()
            .ifBlank { "Aaj ka task do — Hindi comedy 9:16 viral reel" }
        if (customPrompt != null) _taskInput.value = customPrompt
        if (_generateState.value is GenerateUiState.Loading) return

        val chosenCast = castCharacters.value.filter { it.id in _selectedCharacterIds.value }
        viewModelScope.launch {
            _generateState.value = GenerateUiState.Loading(0, "Dept A hunting viral trends...", 0)
            try {
                val createdBrief = repository.generateAndSaveBrief(
                    taskInput = effectiveTask,
                    selectedCharacters = chosenCast,
                    initialStatus = PipelineStatus.READY_TO_POST,
                    onProgress = { stageIndex, label, streamedChars ->
                        _generateState.value = GenerateUiState.Loading(stageIndex, label, streamedChars)
                    },
                )
                _generateState.value = GenerateUiState.Idle
                _deptBState.value = _deptBState.value.copy(
                    topicOrUrl = createdBrief.deptA.trendingTopicIdea,
                    linkedBriefId = createdBrief.id,
                    guide = createdBrief.deptB,
                )
                _deptDState.value = _deptDState.value.copy(
                    situation = createdBrief.deptA.deptDTwistIdea,
                    linkedBriefId = createdBrief.id,
                    script = createdBrief.deptD,
                )
                _deptCState.value = _deptCState.value.copy(selectedBriefId = createdBrief.id)
                openBrief(createdBrief.id, DepartmentTab.DEPT_A)
                emitToast("Full 4-Dept pipeline saved as Ready to Post")
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Brief generation timed out", e)
                _generateState.value = GenerateUiState.Error("Pipeline timed out. Check connection and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Brief generation failed", e)
                _generateState.value = GenerateUiState.Error(
                    e.localizedMessage ?: "Failed to run full auto pipeline."
                )
            }
        }
    }

    fun sendToWebhook(brief: AgencyBrief? = null) {
        val settings = _hqSettings.value
        if (settings.webhookUrl.isBlank()) {
            emitToast("Add your Webhook / Telegram URL in Settings first")
            _showSettingsSheet.value = true
            return
        }
        if (_webhookBusy.value) return
        val summary = if (brief != null) {
            brief.toShareableText()
        } else {
            val rows = allBriefs.value
            "AI Content Agency HQ • ${rows.size} items\n" +
                rows.take(10).joinToString("\n") { "- [${it.status.label}] ${it.title}" }
        }
        val payloadJson = if (brief != null) {
            JSONObject().apply {
                put("event", "brief_export")
                put("id", brief.id)
                put("title", brief.title)
                put("status", brief.status.label)
                put("caption", brief.deptC.catchyCaptionHinglish)
                put("hashtags", JSONArray(brief.deptC.hashtags))
                put("text", brief.toShareableText())
            }.toString()
        } else {
            exportAllAsJson()
        }
        viewModelScope.launch {
            _webhookBusy.value = true
            val result = WebhookClient.sendPayload(
                webhookUrl = settings.webhookUrl,
                telegramChatId = settings.telegramChatId,
                summaryTitle = summary,
                payloadJson = payloadJson,
            )
            _webhookBusy.value = false
            result.onSuccess { msg -> emitToast(msg) }
                .onFailure { err -> emitToast(err.localizedMessage ?: "Webhook send failed") }
        }
    }

    fun exportAllAsJson(): String {
        val arr = JSONArray()
        allBriefs.value.forEach { b ->
            arr.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("date", formatCsvDate(b.createdAtMillis))
                    put("title", b.title)
                    put("status", b.status.label)
                    put("topic", b.taskInput)
                    put("hook", b.deptB.strongHook)
                    put("coverText", b.deptC.thumbnailCoverText)
                    put("caption", b.deptC.catchyCaptionHinglish)
                    put("hashtags", b.deptC.hashtags.joinToString(" "))
                }
            )
        }
        return arr.toString(2)
    }

    fun exportAllAsCsv(): String = buildString {
        appendLine("ID,Date,Title,Status,Hook,CoverText,Hashtags")
        allBriefs.value.forEach { b ->
            fun esc(s: String) = "\"" + s.replace("\"", "\"\"").replace("\n", " ") + "\""
            appendLine(
                listOf(
                    b.id.toString(),
                    esc(formatCsvDate(b.createdAtMillis)),
                    esc(b.title),
                    esc(b.status.label),
                    esc(b.deptB.strongHook),
                    esc(b.deptC.thumbnailCoverText),
                    esc(b.deptC.hashtags.joinToString(" ")),
                ).joinToString(",")
            )
        }
    }

    // --- Existing Autopilot Tester / Reader / Cast / Vault ---
    fun generateSampleScript(viralReason: String, hookIdea: String, characterIds: Set<Long>) {
        if (_sampleScriptState.value is SampleScriptUiState.Loading) return
        val chosenCast = castCharacters.value.filter { it.id in characterIds }
        val safeViral = viralReason.trim().ifBlank { "Chai stall par achanak suspense twist jo sabko relatable lage" }
        val safeHook = hookIdea.trim().ifBlank { "Ruko! Is samosa mein bill nahi, ek secret note tha!" }
        viewModelScope.launch {
            _sampleScriptState.value = SampleScriptUiState.Loading(0)
            try {
                val result = aiService.generateDeptDSampleScript(
                    viralReason = safeViral,
                    hookIdea = safeHook,
                    selectedCharacters = chosenCast,
                    onCharsStreamed = { chars -> _sampleScriptState.value = SampleScriptUiState.Loading(chars) },
                )
                _sampleScriptState.value = SampleScriptUiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Sample script timed out", e)
                _sampleScriptState.value = SampleScriptUiState.Error("Sample script timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Sample script failed", e)
                _sampleScriptState.value = SampleScriptUiState.Error(e.localizedMessage ?: "Failed to generate sample JSON.")
            }
        }
    }

    fun dismissSampleScriptError() {
        if (_sampleScriptState.value is SampleScriptUiState.Error) _sampleScriptState.value = SampleScriptUiState.Idle
    }

    fun updateVaultQuery(query: String) {
        _vaultQuery.value = query
    }

    fun toggleVaultFavoritesOnly() {
        _vaultFavoritesOnly.value = !_vaultFavoritesOnly.value
    }

    fun openBrief(id: Long, initialDepartment: DepartmentTab = DepartmentTab.DEPT_A) {
        _readerState.value = BriefReaderUiState(briefId = id, activeDepartment = initialDepartment)
    }

    fun closeBrief() {
        _readerState.value = BriefReaderUiState()
    }

    fun selectDepartment(department: DepartmentTab) {
        _readerState.value = _readerState.value.copy(activeDepartment = department, regenError = null)
    }

    fun dismissGenerateError() {
        if (_generateState.value is GenerateUiState.Error) _generateState.value = GenerateUiState.Idle
    }

    fun regenerateActiveDepartment(extraDirection: String = "") {
        val brief = activeBrief.value ?: return
        val dept = _readerState.value.activeDepartment
        if (_readerState.value.regeneratingDept != null) return
        val chosenCast = castCharacters.value.filter { it.id in _selectedCharacterIds.value }
        viewModelScope.launch {
            _readerState.value = _readerState.value.copy(regeneratingDept = dept, regenError = null)
            try {
                repository.regenerateSingleDepartment(brief, dept, chosenCast, extraDirection)
                _readerState.value = _readerState.value.copy(regeneratingDept = null)
            } catch (e: TimeoutCancellationException) {
                _readerState.value = _readerState.value.copy(regeneratingDept = null, regenError = "Update timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _readerState.value = _readerState.value.copy(
                    regeneratingDept = null,
                    regenError = e.localizedMessage ?: "Could not regenerate department.",
                )
            }
        }
    }

    fun dismissRegenError() {
        _readerState.value = _readerState.value.copy(regenError = null)
    }

    fun toggleChecklistItem(brief: AgencyBrief, index: Int) {
        viewModelScope.launch { repository.toggleChecklistItem(brief, index) }
    }

    fun toggleFavorite(brief: AgencyBrief) {
        viewModelScope.launch { repository.toggleFavorite(brief.id, brief.isFavorite) }
    }

    fun deleteBrief(id: Long) {
        viewModelScope.launch {
            if (_readerState.value.briefId == id) closeBrief()
            repository.deleteBrief(id)
        }
    }

    fun addCustomCharacter(name: String, roleTag: String, catchphrase: String, visualPromptSpec: String) {
        if (name.isBlank() || visualPromptSpec.isBlank()) return
        viewModelScope.launch {
            repository.addCustomCharacter(name, roleTag, catchphrase, visualPromptSpec)
            emitToast("Added $name to 3D Cast")
        }
    }

    fun deleteCustomCharacter(id: Long) {
        viewModelScope.launch {
            _selectedCharacterIds.value = _selectedCharacterIds.value - id
            repository.deleteCustomCharacter(id)
        }
    }

    private fun loadSettings(): HqSettings = HqSettings(
        webhookUrl = settingsPrefs.getString("webhook_url", "").orEmpty(),
        telegramChatId = settingsPrefs.getString("telegram_chat_id", "").orEmpty(),
        youtubeApiKey = settingsPrefs.getString("yt_api_key", "").orEmpty(),
        opusClipApiKey = settingsPrefs.getString("opus_api_key", "").orEmpty(),
        elevenLabsApiKey = settingsPrefs.getString("eleven_api_key", "").orEmpty(),
    )

    private fun loadWorksheetRows(): List<GrowthWorksheetRow> {
        val raw = growthPrefs.getString("worksheet_json", null)
        if (!raw.isNullOrBlank()) {
            runCatching {
                val arr = JSONArray(raw)
                val rows = List(arr.length()) { i ->
                    val o = arr.getJSONObject(i)
                    GrowthWorksheetRow(
                        phase = o.optString("phase"),
                        mainGoal = o.optString("mainGoal"),
                        contentPillars = o.optString("contentPillars"),
                        reviewDate = o.optString("reviewDate"),
                    )
                }
                if (rows.size == 3) return rows
            }
        }
        return listOf(
            GrowthWorksheetRow(phase = "Day 0–30"),
            GrowthWorksheetRow(phase = "Day 31–60"),
            GrowthWorksheetRow(phase = "Day 61–90"),
        )
    }

    private fun formatCsvDate(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
}

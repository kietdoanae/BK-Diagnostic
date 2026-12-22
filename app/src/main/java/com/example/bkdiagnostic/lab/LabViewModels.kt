package com.example.bkdiagnostic.lab

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bkdiagnostic.ActivityLogger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

private fun Throwable.code(phase: String? = null) = LabRules.mapError(message ?: toString(), phase)

// ═════════════════════════════════════════════════════════════════════════════
//  Lab home: danh sách buổi đang mở + mở buổi mới
// ═════════════════════════════════════════════════════════════════════════════

data class LabHomeUi(
    val loading: Boolean = true,
    val sessions: List<ClassSession> = emptyList(),
    val error: LabErrorCode? = null,
    val classes: List<ClassInfo> = emptyList(),
    val labs: List<LabInfo> = emptyList(),
    val pickersLoading: Boolean = false,
    val opening: Boolean = false,
)

class LabHomeViewModel : ViewModel() {
    private val _ui = MutableStateFlow(LabHomeUi())
    val ui: StateFlow<LabHomeUi> = _ui.asStateFlow()

    fun refresh() {
        _ui.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            runCatching { LabRepository.openSessions() }
                .onSuccess { s -> _ui.update { it.copy(loading = false, sessions = s) } }
                .onFailure { e -> _ui.update { it.copy(loading = false, error = e.code()) } }
        }
    }

    fun loadPickers() {
        _ui.update { it.copy(pickersLoading = true, error = null) }
        viewModelScope.launch {
            runCatching { LabRepository.classes() to LabRepository.labs() }
                .onSuccess { (c, l) -> _ui.update { it.copy(pickersLoading = false, classes = c, labs = l) } }
                .onFailure { e -> _ui.update { it.copy(pickersLoading = false, error = e.code()) } }
        }
    }

    fun openSession(classId: String, lab: LabInfo, onOpened: (String) -> Unit) {
        _ui.update { it.copy(opening = true, error = null) }
        viewModelScope.launch {
            runCatching { LabRepository.openSession(classId, lab) }
                .onSuccess { s ->
                    ActivityLogger.event("lab", "LAB_SESSION_OPEN",
                        mapOf("session" to s.id, "class" to s.classes?.code, "lab" to lab.code))
                    _ui.update { it.copy(opening = false) }
                    onOpened(s.id)
                }
                .onFailure { e -> _ui.update { it.copy(opening = false, error = e.code()) } }
        }
    }

    fun clearError() = _ui.update { it.copy(error = null) }
}

// ═════════════════════════════════════════════════════════════════════════════
//  Buổi học: nhóm, SV, quiz, lượt thực hành
// ═════════════════════════════════════════════════════════════════════════════

data class SessionUi(
    val loading: Boolean = true,
    val error: LabErrorCode? = null,
    val session: ClassSession? = null,
    val lab: LabInfo? = null,
    val cls: ClassInfo? = null,
    val students: List<ClassStudent> = emptyList(),
    val attempts: List<QuizAttempt> = emptyList(),
    val runs: List<GroupRun> = emptyList(),
    val steps: List<LabStep> = emptyList(),
    val preQuestionCount: Int = 0,
    val busy: Boolean = false,
) {
    val groupNos: List<Int>
        get() {
            val maxNo = maxOf(cls?.groupCount ?: 0, students.mapNotNull { it.groupNo }.maxOrNull() ?: 0)
            return (1..maxNo).toList()
        }
    fun members(groupNo: Int) = students.filter { it.groupNo == groupNo }
    val ungrouped get() = students.filter { it.groupNo == null }
    fun run(groupNo: Int) = runs.firstOrNull { it.groupNo == groupNo }
    val classLabel: String get() = listOfNotNull(cls?.code, cls?.name).joinToString(" · ")
    /** Có cần đạt pre-quiz mới được thực hành không (lab có câu pre-quiz). */
    val preQuizRequired: Boolean get() = preQuestionCount > 0
    fun canPractice(studentId: String) = !preQuizRequired || LabRules.prePassed(attempts, studentId)
}

class LabSessionViewModel(private val sessionId: String) : ViewModel() {
    private val _ui = MutableStateFlow(SessionUi())
    val ui: StateFlow<SessionUi> = _ui.asStateFlow()

    init { refresh() }

    private var shownOnce = false
    /** Gọi mỗi lần màn hình hiện lại (vd quay về từ quiz / thực hành) — lần đầu đã tải trong init. */
    fun onShown() {
        if (!shownOnce) { shownOnce = true; return }
        refresh()
        // Lệnh tạm dừng/kết thúc nhóm có thể ghi lên server chậm hơn lúc quay lại màn này: tải lại thêm một lần.
        viewModelScope.launch { kotlinx.coroutines.delay(1500); refresh() }
    }

    fun refresh() {
        _ui.update { it.copy(loading = it.session == null, error = null) }
        viewModelScope.launch {
            runCatching {
                val s = LabRepository.session(sessionId) ?: error("Not allowed")
                val lab = LabRepository.lab(s.labId)
                val cls = LabRepository.classInfo(s.classId)
                val students = LabRepository.students(s.classId)
                val attempts = LabRepository.attempts(s.id)
                val runs = LabRepository.runs(s.id)
                val steps = LabRepository.steps(s.labId)
                val preQ = LabRepository.questions(s.labId, "pre_lab").count { it.questionType == "multiple_choice" }
                SessionUi(false, null, s, lab, cls, students, attempts, runs, steps, preQ)
            }.onSuccess { st -> _ui.value = st }
                .onFailure { e -> _ui.update { it.copy(loading = false, error = e.code()) } }
        }
    }

    fun setQuizOpen(phase: String, open: Boolean) {
        val col = if (phase == "pre") "pre_quiz_open" else "post_quiz_open"
        _ui.update { it.copy(busy = true) }
        viewModelScope.launch {
            runCatching { LabRepository.updateSession(sessionId, buildJsonObject { put(col, open) }) }
                .onSuccess {
                    ActivityLogger.event("lab", "QUIZ_OPEN_TOGGLE",
                        mapOf("session" to sessionId, "phase" to phase, "open" to open))
                    _ui.update { it.copy(busy = false) }
                    refresh()
                }
                .onFailure { e -> _ui.update { it.copy(busy = false, error = e.code()) } }
        }
    }

    fun closeSession(onClosed: () -> Unit) {
        _ui.update { it.copy(busy = true) }
        viewModelScope.launch {
            if (LabStation.active.value?.session?.id == sessionId) LabStation.pause()
            runCatching { LabRepository.closeSession(sessionId) }
                .onSuccess {
                    ActivityLogger.event("lab", "LAB_SESSION_CLOSE", mapOf("session" to sessionId))
                    _ui.update { it.copy(busy = false) }
                    onClosed()
                }
                .onFailure { e -> _ui.update { it.copy(busy = false, error = e.code()) } }
        }
    }

    /** Bắt đầu / tiếp tục lượt nhóm. */
    fun startRun(groupNo: Int, presentIds: List<String>, onStarted: () -> Unit) {
        val st = _ui.value
        val s = st.session ?: return
        val lab = st.lab ?: return
        _ui.update { it.copy(busy = true) }
        viewModelScope.launch {
            // Lấy trạng thái run mới nhất (nếu có mạng) để không ghi đè tiến độ.
            val existing = runCatching { LabRepository.runs(s.id).firstOrNull { it.groupNo == groupNo } }
                .getOrElse { st.run(groupNo) }
            val names = st.students.filter { it.id in presentIds }.map { it.fullName }
            LabStation.startOrResume(s, lab, st.classLabel, st.steps, existing, groupNo, presentIds, names)
            _ui.update { it.copy(busy = false) }
            onStarted()
        }
    }

    fun clearError() = _ui.update { it.copy(error = null) }

    class Factory(private val sessionId: String) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = LabSessionViewModel(sessionId) as T
    }
}

// ═════════════════════════════════════════════════════════════════════════════
//  Quiz kiosk (từng SV lần lượt trên tablet)
// ═════════════════════════════════════════════════════════════════════════════

enum class QuizStage { PICK_GROUP, PICK_NAME, CONFIRM, QUESTIONS, RESULT }

data class QuizUi(
    val loading: Boolean = true,
    val loadError: LabErrorCode? = null,
    val session: ClassSession? = null,
    val lab: LabInfo? = null,
    val cls: ClassInfo? = null,
    val students: List<ClassStudent> = emptyList(),
    val attempts: List<QuizAttempt> = emptyList(),
    val questions: List<LabQuestion> = emptyList(),   // ngân hàng câu active của lab (chỉ để biết có câu hay không)
    val drawId: String? = null,
    val drawn: List<LabQuestion> = emptyList(),       // đề bốc cho lượt hiện tại
    val drawnOptions: Map<String, List<Pair<String, String>>> = emptyMap(), // qid -> (chữ gốc, nội dung) đã trộn
    val starting: Boolean = false,
    val startError: LabErrorCode? = null,
    val stage: QuizStage = QuizStage.PICK_GROUP,
    val groupNo: Int? = null,          // 0 = chưa xếp nhóm
    val student: ClassStudent? = null,
    val confirmError: Boolean = false,
    val answers: Map<String, String> = emptyMap(),
    val index: Int = 0,
    val submitting: Boolean = false,
    val submitError: LabErrorCode? = null,
    val result: QuizAttempt? = null,
) {
    val maxAttempts get() = lab?.maxQuizAttempts ?: 3
    val groupNos: List<Int>
        get() {
            val maxNo = maxOf(cls?.groupCount ?: 0, students.mapNotNull { it.groupNo }.maxOrNull() ?: 0)
            return (1..maxNo).toList()
        }
}

class LabQuizViewModel(private val sessionId: String, val phase: String) : ViewModel() {
    private val _ui = MutableStateFlow(QuizUi())
    val ui: StateFlow<QuizUi> = _ui.asStateFlow()

    init { load() }

    fun load() {
        _ui.update { it.copy(loading = true, loadError = null) }
        viewModelScope.launch {
            runCatching {
                val s = LabRepository.session(sessionId) ?: error("Not allowed")
                val lab = LabRepository.lab(s.labId)
                val cls = LabRepository.classInfo(s.classId)
                val students = LabRepository.students(s.classId)
                val attempts = LabRepository.attempts(s.id)
                val qs = LabRepository.questions(s.labId, if (phase == "pre") "pre_lab" else "post_lab")
                    .filter { it.questionType == "multiple_choice" }
                _ui.update {
                    it.copy(loading = false, session = s, lab = lab, cls = cls, students = students,
                        attempts = attempts, questions = qs)
                }
            }.onFailure { e -> _ui.update { it.copy(loading = false, loadError = e.code(phase)) } }
        }
    }

    private suspend fun reloadAttempts() {
        runCatching { LabRepository.attempts(sessionId) }.onSuccess { a -> _ui.update { it.copy(attempts = a) } }
    }

    fun pickGroup(no: Int) = _ui.update { it.copy(stage = QuizStage.PICK_NAME, groupNo = no) }
    fun pickStudent(s: ClassStudent) = _ui.update { it.copy(stage = QuizStage.CONFIRM, student = s, confirmError = false) }

    fun confirm(last3: String) {
        val s = _ui.value.student ?: return
        if (!LabRules.mssvSuffixMatches(s.mssv, last3)) {
            _ui.update { it.copy(confirmError = true) }
            return
        }
        if (_ui.value.starting) return
        _ui.update { it.copy(starting = true, startError = null, confirmError = false) }
        viewModelScope.launch {
            runCatching { LabRepository.startQuiz(sessionId, s.id, phase) }
                .onSuccess { d ->
                    val seed = d.drawId.hashCode().toLong()
                    val opts = d.questions.associate { q -> q.id to LabRules.shuffledOptions(q.options, seed + q.id.hashCode()) }
                    _ui.update {
                        it.copy(starting = false, stage = QuizStage.QUESTIONS, drawId = d.drawId, drawn = d.questions,
                            drawnOptions = opts, answers = emptyMap(), index = 0, submitError = null)
                    }
                }
                .onFailure { e -> _ui.update { it.copy(starting = false, startError = e.code(phase)) } }
        }
    }

    fun answer(questionId: String, key: String) = _ui.update { it.copy(answers = it.answers + (questionId to key)) }
    fun goTo(i: Int) = _ui.update { it.copy(index = i.coerceIn(0, (it.drawn.size - 1).coerceAtLeast(0))) }

    fun submit() {
        val st = _ui.value
        val s = st.student ?: return
        val drawId = st.drawId ?: return
        _ui.update { it.copy(submitting = true, submitError = null) }
        viewModelScope.launch {
            runCatching { LabRepository.submitQuiz(sessionId, s.id, phase, st.answers, drawId) }
                .onSuccess { r ->
                    ActivityLogger.event("lab", "QUIZ_SUBMIT",
                        mapOf("session" to sessionId, "student_mssv" to s.mssv, "phase" to phase,
                            "score" to r.scorePercent, "passed" to r.passed, "attempt_no" to r.attemptNo))
                    _ui.update { it.copy(submitting = false, result = r, stage = QuizStage.RESULT) }
                    reloadAttempts()
                }
                .onFailure { e ->
                    val code = e.code(phase)
                    ActivityLogger.event("lab", "QUIZ_SUBMIT_FAILED",
                        mapOf("session" to sessionId, "student_mssv" to s.mssv, "phase" to phase,
                            "error" to (e.message ?: "").take(200)),
                        level = ActivityLogger.Level.WARN)
                    _ui.update { it.copy(submitting = false, submitError = code) }
                }
        }
    }

    /** "Xong — chuyển máy cho bạn tiếp theo": về danh sách tên của nhóm. */
    fun nextStudent() = _ui.update {
        it.copy(stage = QuizStage.PICK_NAME, student = null, answers = emptyMap(), index = 0,
            result = null, submitError = null, confirmError = false, startError = null,
            drawId = null, drawn = emptyList(), drawnOptions = emptyMap())
    }

    fun back() = _ui.update {
        when (it.stage) {
            QuizStage.PICK_NAME -> it.copy(stage = QuizStage.PICK_GROUP, groupNo = null)
            QuizStage.CONFIRM -> it.copy(stage = QuizStage.PICK_NAME, student = null, confirmError = false, startError = null)
            QuizStage.QUESTIONS -> it.copy(stage = QuizStage.PICK_NAME, student = null, answers = emptyMap(),
                drawId = null, drawn = emptyList(), drawnOptions = emptyMap())
            QuizStage.RESULT -> it.copy(stage = QuizStage.PICK_NAME, student = null, result = null)
            QuizStage.PICK_GROUP -> it
        }
    }

    class Factory(private val sessionId: String, private val phase: String) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = LabQuizViewModel(sessionId, phase) as T
    }
}

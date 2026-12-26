package com.lianword.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lianword.app.data.DashboardSnapshot
import com.lianword.app.data.LianWordRepository
import com.lianword.app.data.WordEntity
import com.lianword.app.domain.SelfRating
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class SessionPhase { REVIEW, NEW_SELF, MNEMONIC, QUIZ, RESULT }

data class AnswerFeedback(
    val selected: String,
    val correct: Boolean,
    val correctAnswer: String
)

data class SessionUiState(
    val phase: SessionPhase,
    val reviews: List<WordEntity>,
    val newWords: List<WordEntity>,
    val index: Int = 0,
    val options: List<String> = emptyList(),
    val feedback: AnswerFeedback? = null,
    val showBack: Boolean = false,
    val correctCount: Int = 0,
    val answerCount: Int = 0,
    val startedAt: Long = System.currentTimeMillis(),
    val questionStartedAt: Long = System.currentTimeMillis()
) {
    val currentWord: WordEntity?
        get() = when (phase) {
            SessionPhase.REVIEW -> reviews.getOrNull(index)
            SessionPhase.NEW_SELF, SessionPhase.MNEMONIC -> newWords.getOrNull(index)
            SessionPhase.QUIZ -> newWords.getOrNull(index)
            SessionPhase.RESULT -> null
        }

    val progressLabel: String
        get() = when (phase) {
            SessionPhase.REVIEW -> "复习 ${index + 1}/${reviews.size}"
            SessionPhase.NEW_SELF, SessionPhase.MNEMONIC -> "新词 ${index + 1}/${newWords.size}"
            SessionPhase.QUIZ -> "小组测试 ${index + 1}/${newWords.size}"
            SessionPhase.RESULT -> "学习完成"
        }
}

data class AppUiState(
    val loading: Boolean = true,
    val hasPlan: Boolean = false,
    val dashboard: DashboardSnapshot? = null,
    val session: SessionUiState? = null,
    val error: String? = null
)

@HiltViewModel
class AppViewModel @Inject constructor(
    private val repository: LianWordRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()
    private var allWords: List<WordEntity> = emptyList()

    init {
        viewModelScope.launch {
            runCatching {
                repository.bootstrap()
                allWords = repository.allWords()
                val hasPlan = repository.hasPlan()
                _uiState.value = AppUiState(
                    loading = false,
                    hasPlan = hasPlan,
                    dashboard = if (hasPlan) repository.dashboard() else null
                )
            }.onFailure { throwable ->
                _uiState.value = AppUiState(loading = false, error = throwable.message ?: "初始化失败")
            }
        }
    }

    fun createPlan(examType: String, daysUntilExam: Int, dailyMinutes: Int, accent: String) {
        viewModelScope.launch {
            repository.createPlan(
                examType = examType,
                examDateEpochDay = LocalDate.now().plusDays(daysUntilExam.toLong()).toEpochDay(),
                dailyMinutes = dailyMinutes,
                accent = accent
            )
            _uiState.update { it.copy(hasPlan = true, dashboard = repository.dashboard()) }
        }
    }

    fun startDailySession() {
        viewModelScope.launch {
            val pack = repository.dailyPack()
            val phase = when {
                pack.reviews.isNotEmpty() -> SessionPhase.REVIEW
                pack.newWords.isNotEmpty() -> SessionPhase.NEW_SELF
                else -> SessionPhase.RESULT
            }
            val base = SessionUiState(phase = phase, reviews = pack.reviews, newWords = pack.newWords)
            _uiState.update { it.copy(session = withOptions(base)) }
        }
    }

    fun startPractice() {
        viewModelScope.launch {
            val practice = allWords.shuffled().take(8)
            val state = SessionUiState(phase = SessionPhase.REVIEW, reviews = practice, newWords = emptyList())
            _uiState.update { it.copy(session = withOptions(state)) }
        }
    }

    fun rateCurrentWord(rating: SelfRating) {
        val session = _uiState.value.session ?: return
        val word = session.currentWord ?: return
        viewModelScope.launch {
            repository.rateWord(word.id, rating)
            if (rating == SelfRating.KNOW) moveAfterNewWord() else {
                _uiState.update { it.copy(session = session.copy(phase = SessionPhase.MNEMONIC, showBack = false)) }
            }
        }
    }

    fun flipMnemonic() {
        _uiState.update { state ->
            state.copy(session = state.session?.copy(showBack = state.session.showBack.not()))
        }
    }

    fun continueFromMnemonic() = moveAfterNewWord()

    fun answer(option: String) {
        val session = _uiState.value.session ?: return
        val word = session.currentWord ?: return
        if (session.feedback != null) return
        val correct = option == word.meaning
        val elapsed = (System.currentTimeMillis() - session.questionStartedAt).coerceAtLeast(100)
        viewModelScope.launch {
            repository.answerWord(
                wordId = word.id,
                correct = correct,
                responseMs = elapsed,
                eventType = if (session.phase == SessionPhase.QUIZ) "GROUP_TEST" else "REVIEW"
            )
            _uiState.update {
                it.copy(
                    session = session.copy(
                        feedback = AnswerFeedback(option, correct, word.meaning),
                        correctCount = session.correctCount + if (correct) 1 else 0,
                        answerCount = session.answerCount + 1
                    )
                )
            }
            if (correct) {
                delay(650)
                nextQuestion()
            }
        }
    }

    fun nextQuestion() {
        val session = _uiState.value.session ?: return
        when (session.phase) {
            SessionPhase.REVIEW -> {
                if (session.index + 1 < session.reviews.size) {
                    setSession(withOptions(session.copy(index = session.index + 1, feedback = null, questionStartedAt = System.currentTimeMillis())))
                } else if (session.newWords.isNotEmpty()) {
                    setSession(session.copy(phase = SessionPhase.NEW_SELF, index = 0, feedback = null))
                } else finishSession(session)
            }
            SessionPhase.QUIZ -> {
                if (session.index + 1 < session.newWords.size) {
                    setSession(withOptions(session.copy(index = session.index + 1, feedback = null, questionStartedAt = System.currentTimeMillis())))
                } else finishSession(session)
            }
            else -> Unit
        }
    }

    fun closeSession() {
        viewModelScope.launch {
            _uiState.update { it.copy(session = null, dashboard = repository.dashboard()) }
        }
    }

    fun clearError() = _uiState.update { it.copy(error = null) }

    private fun moveAfterNewWord() {
        val session = _uiState.value.session ?: return
        if (session.index + 1 < session.newWords.size) {
            setSession(session.copy(phase = SessionPhase.NEW_SELF, index = session.index + 1, showBack = false))
        } else if (session.newWords.isNotEmpty()) {
            setSession(withOptions(session.copy(phase = SessionPhase.QUIZ, index = 0, showBack = false, questionStartedAt = System.currentTimeMillis())))
        } else finishSession(session)
    }

    private fun finishSession(session: SessionUiState) {
        setSession(session.copy(phase = SessionPhase.RESULT, feedback = null))
        viewModelScope.launch {
            _uiState.update { it.copy(dashboard = repository.dashboard()) }
        }
    }

    private fun setSession(session: SessionUiState) = _uiState.update { it.copy(session = session) }

    private fun withOptions(session: SessionUiState): SessionUiState {
        val word = session.currentWord ?: return session
        val distractors = allWords.asSequence()
            .filter { it.id != word.id }
            .map { it.meaning }
            .distinct()
            .shuffled()
            .take(3)
            .toList()
        return session.copy(options = (distractors + word.meaning).shuffled())
    }
}

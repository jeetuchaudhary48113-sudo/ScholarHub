package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiApiClient
import com.example.data.database.*
import com.example.data.repository.ScholarHubRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(private val repository: ScholarHubRepository) : ViewModel() {

    // 1. DATA STATES (FROM ROOM)
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allTasks: StateFlow<List<StudyTask>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizRecords: StateFlow<List<QuizRecord>> = repository.allQuizRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val communityPosts: StateFlow<List<CommunityPost>> = repository.allCommunityPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedItems: StateFlow<List<SavedItem>> = repository.allSavedItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pomodoroLogs: StateFlow<List<PomodoroLog>> = repository.allPomodoroLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 2. POMODORO TIMER STATES
    private val _pomodoroTimeLeftSeconds = MutableStateFlow(1500) // Default: 25 mins
    val pomodoroTimeLeftSeconds: StateFlow<Int> = _pomodoroTimeLeftSeconds.asStateFlow()

    private val _isPomodoroRunning = MutableStateFlow(false)
    val isPomodoroRunning: StateFlow<Boolean> = _isPomodoroRunning.asStateFlow()

    private var pomodoroJob: Job? = null
    var activePomodoroTag = "General Study"

    // 3. NOTICE BOARD STATE (Seeded list with ability for Admin or Teacher to add)
    private val _notices = MutableStateFlow<List<NoticeItem>>(emptyList())
    val notices: StateFlow<List<NoticeItem>> = _notices.asStateFlow()

    // 4. AI CHAT TUTOR STATES
    private val _chatHistory = MutableStateFlow<List<Pair<String, Boolean>>>(emptyList()) // Pair of rawText -> isUser
    val chatHistory: StateFlow<List<Pair<String, Boolean>>> = _chatHistory.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _solvedDoubtAnswer = MutableStateFlow<String?>(null)
    val solvedDoubtAnswer: StateFlow<String?> = _solvedDoubtAnswer.asStateFlow()

    private val _isDoubtLoading = MutableStateFlow(false)
    val isDoubtLoading: StateFlow<Boolean> = _isDoubtLoading.asStateFlow()

    // 5. ACTIVE SCREEN STACK
    private val _currentScreen = MutableStateFlow("home") // Screens: "home", "study", "ai_chat", "community", "tools", "analytics", "monetization"
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // Seeding static text indexes
    val staticTextbooks = listOf(
        TextbookBook("Mathematics Part I", "SSC Class 10", "Maths", 4.8f, "https://images.unsplash.com/photo-1543002588-bfa74002ed7e?q=80&w=200&auto=format&fit=crop"),
        TextbookBook("Mathematics Part II", "SSC Class 10", "Maths", 4.7f, "https://images.unsplash.com/photo-1509062522246-3755977927d7?q=80&w=200&auto=format&fit=crop"),
        TextbookBook("Science and Technology P1", "SSC Class 10", "Science", 4.9f, "https://images.unsplash.com/photo-1532094349884-543bc11b234d?q=80&w=200&auto=format&fit=crop"),
        TextbookBook("Science and Technology P2", "SSC Class 10", "Science", 4.6f, "https://images.unsplash.com/photo-1507679799987-c73779587ccf?q=80&w=200&auto=format&fit=crop"),
        TextbookBook("History and Political Science", "SSC Class 10", "Social Sciences", 4.5f, "https://images.unsplash.com/photo-1461360370896-922624d12aa1?q=80&w=200&auto=format&fit=crop"),
        TextbookBook("Geography", "SSC Class 10", "Social Sciences", 4.4f, "https://images.unsplash.com/photo-1524661135-423995f22d0b?q=80&w=200&auto=format&fit=crop"),
        TextbookBook("Physics", "HSC Class 12", "Science", 4.8f, "https://images.unsplash.com/photo-1517462964-21fdcec3f25b?q=80&w=200&auto=format&fit=crop"),
        TextbookBook("Chemistry", "HSC Class 12", "Science", 4.7f, "https://images.unsplash.com/photo-1518156677180-95a2893f3e9f?q=80&w=200&auto=format&fit=crop")
    )

    val staticPYQs = listOf(
        PaperPYQ("Maths I - March 2025", "Class 10 SSC", "Maths", "5 Years", "SSC2025_M1.pdf"),
        PaperPYQ("Maths II - July 2024", "Class 10 SSC", "Maths", "5 Years", "SSC2024_M2.pdf"),
        PaperPYQ("Science P1 - March 2025", "Class 10 SSC", "Science", "10 Years", "SSC2025_S1.pdf"),
        PaperPYQ("History - March 2024", "Class 10 SSC", "Social Sciences", "5 Years", "SSC2024_H.pdf"),
        PaperPYQ("Physics HSC - Board 2025", "Class 12 HSC", "Science", "5 Years", "HSC2025_P.pdf"),
        PaperPYQ("Chemistry HSC - Board 2024", "Class 12 HSC", "Science", "10 Years", "HSC2024_C.pdf")
    )

    init {
        viewModelScope.launch {
            // Seed a default profile if empty
            userProfile.collect { profile ->
                if (profile == null) {
                    repository.saveProfile(
                        UserProfile(
                            id = 1,
                            name = "Atharva Patil",
                            role = "Student",
                            board = "Maharashtra Board SSC",
                            grade = "Class 10",
                            streak = 6,
                            xp = 350,
                            lastActiveDate = "2026-06-22",
                            language = "English",
                            isPremium = false
                        )
                    )
                }
            }
        }
        
        // Seed default notices
        _notices.value = listOf(
            NoticeItem(1, "Board Exam dates announced for Feb-March 2027 sessions.", "State Board Office", "Board Updates", "2026-06-21", true),
            NoticeItem(2, "National Merit Scholarship Application opens tomorrow. Up to ₹50,000 yearly.", "District Education Authority", "Scholarships", "2026-06-20", false),
            NoticeItem(3, "Subodh School Notice: Science Exhibition on July 10th. Enrollments close soon.", "Vice Principal Office", "School Notices", "2026-06-18", false),
            NoticeItem(4, "State Level Chess & Coding Championship registration is free.", "Sports & Tech Council", "Competitions", "2026-06-15", false)
        )

        // Seed default community posts
        viewModelScope.launch {
            repository.allCommunityPosts.take(1).collect { posts ->
                if (posts.isEmpty()) {
                    repository.addCommunityPost(CommunityPost(1, "Snehal Gadgil", "Student", "How are you guys preparing for the Mathematics 1 Geometry chapter? The coordinate proofs are tricky!", 4, System.currentTimeMillis() - 7200000, "Maths"))
                    repository.addCommunityPost(CommunityPost(2, "Teacher Rane", "Teacher", "Remember students: previous year board papers account for almost 40% of standard questions types. Keep practicing mock tests!", 12, System.currentTimeMillis() - 14400000, "Board Exams"))
                    repository.addCommunityPost(CommunityPost(3, "Pranav J", "Student", "Are Maharashtra state board revised textbooks updated for class 10? Yes, download them in the textbooks section!", 1, System.currentTimeMillis() - 28800000, "General"))
                }
            }
        }

        // Seed standard daily study planner tasks/homeworks
        viewModelScope.launch {
            repository.allTasks.take(1).collect { tasks ->
                if (tasks.isEmpty()) {
                    repository.addTask(StudyTask(1, "Complete Geometry Exercise 3.2", "Focus on circle chords and secants properties.", false, "Today", "Homework"))
                    repository.addTask(StudyTask(2, "Read Chapter 4 History", "Rise of Indian Democracy", false, "Tomorrow", "Schedule"))
                    repository.addTask(StudyTask(3, "Attempt Physics Mock Paper", "Solve first 2 chapters styled questions.", true, "Completed Today", "Goal"))
                }
            }
        }
    }

    // Navigation Helper
    fun navigateTo(screen: String) {
        _currentScreen.value = screen
    }

    // Role-Setting helper
    fun switchRole(role: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            repository.saveProfile(current.copy(role = role))
        }
    }

    // Language switcher details
    fun setLanguage(lang: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            repository.saveProfile(current.copy(language = lang))
        }
    }

    // Board Selector details
    fun setBoardAndGrade(board: String, grade: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            repository.saveProfile(current.copy(board = board, grade = grade))
        }
    }

    // Upgrade Premium status
    fun verifyPremiumUpgrade(coupon: String): Boolean {
        val success = coupon.equals("SCHOLAR50", ignoreCase = true) || coupon.isEmpty() // Any coupon or empty standard mock payment
        viewModelScope.launch {
            repository.setPremium(true)
            repository.addXp(150) // Greet user with some bonus XP!
        }
        return true
    }

    // 1. CHAT TUTOR METHODS
    fun sendChatMessage(text: String) {
        if (text.trim().isEmpty()) return

        // 1. Append user message to state
        val updatedList = _chatHistory.value.toMutableList()
        updatedList.add(Pair(text, true))
        _chatHistory.value = updatedList

        _isChatLoading.value = true

        viewModelScope.launch {
            val boardContext = userProfile.value?.board ?: "Maharashtra Board SSC"
            val gradeContext = userProfile.value?.grade ?: "Class 10"
            val prompt = "You are 'ScholarHub AI Chat Tutor', a friendly local SSC/HSC exam and career mentor. Board: $boardContext, Grade: $gradeContext. Answer this question concisely using bullet points: $text"
            
            val response = GeminiApiClient.generateSolution(prompt)
            
            val finalList = _chatHistory.value.toMutableList()
            finalList.add(Pair(response, false))
            _chatHistory.value = finalList
            
            _isChatLoading.value = false
            
            // Gain XP for studying with AI!
            repository.addXp(15)
        }
    }

    fun clearChat() {
        _chatHistory.value = emptyList()
    }

    // 2. DOUBT SOLVER (OCR/Text details)
    fun askDoubtSolver(rawQuestion: String, subject: String) {
        if (rawQuestion.trim().isEmpty()) return
        _solvedDoubtAnswer.value = null
        _isDoubtLoading.value = true

        viewModelScope.launch {
            val boardContext = userProfile.value?.board ?: "Maharashtra Board SSC"
            val gradeContext = userProfile.value?.grade ?: "Class 10"
            val prompt = "Solve and explain this $subject educational question for $boardContext ($gradeContext) comprehensively. Format with structured bullet steps: $rawQuestion"
            
            val response = GeminiApiClient.generateSolution(prompt)
            _solvedDoubtAnswer.value = response
            _isDoubtLoading.value = false
            repository.addXp(20)
        }
    }

    // OCR simulation with standard high quality pre-uploaded textbook visual snippets
    fun solveInteractiveOCRQuestion(ocrPresetName: String) {
        _solvedDoubtAnswer.value = null
        _isDoubtLoading.value = true
        viewModelScope.launch {
            val prompt = when (ocrPresetName) {
                "math" -> "In triangle ABC, side AB is 5cm, BC is 12cm. If angle B is 90 degrees, find side AC and name the theorem applied."
                "science" -> "Explain the differences between exothermic and endothermic chemical reactions with typical SSC state board equations."
                else -> "Draft a perfect 5 marks scoring board answer format explaining the dynamic soil layers under agricultural geography."
            }
            
            // Simulate processing
            delay(1500)
            val answer = GeminiApiClient.generateSolution(prompt)
            _solvedDoubtAnswer.value = answer
            _isDoubtLoading.value = false
            repository.addXp(25)
        }
    }

    // AI Study Planner planner note generator
    fun generateAIPlannerStudyGuide(planTopic: String) {
        _solvedDoubtAnswer.value = null
        _isDoubtLoading.value = true
        navigateTo("ai_chat")
        
        viewModelScope.launch {
            val board = userProfile.value?.board ?: "Maharashtra Board SSC"
            val grade = userProfile.value?.grade ?: "Class 10"
            val prompt = "Generate a customized Study Target Timetable and Revision Planner for the topic '$planTopic' aligned to $board $grade. Break it down into Day 1, Day 2, Day 3 and list 3 expected core index questions."
            
            val response = GeminiApiClient.generateSolution(prompt)
            _solvedDoubtAnswer.value = response
            _isDoubtLoading.value = false
            repository.addXp(30)
        }
    }

    // 3. POMODORO SESSIONS CONTROLLER
    fun togglePomodoro() {
        if (_isPomodoroRunning.value) {
            stopPomodoro()
        } else {
            startPomodoro()
        }
    }

    private fun startPomodoro() {
        _isPomodoroRunning.value = true
        pomodoroJob = viewModelScope.launch {
            while (_isPomodoroRunning.value && _pomodoroTimeLeftSeconds.value > 0) {
                delay(1000)
                _pomodoroTimeLeftSeconds.value -= 1
            }
            if (_pomodoroTimeLeftSeconds.value == 0) {
                // Completed!
                _isPomodoroRunning.value = false
                repository.addPomodoroLog(PomodoroLog(durationMinutes = 25, tag = activePomodoroTag))
                repository.addXp(100) // Huge XP boost!
                repository.incrementStreak() // Increase student streak!
                // Reset to default
                _pomodoroTimeLeftSeconds.value = 1500
            }
        }
    }

    fun stopPomodoro() {
        _isPomodoroRunning.value = false
        pomodoroJob?.cancel()
    }

    fun resetPomodoro() {
        stopPomodoro()
        _pomodoroTimeLeftSeconds.value = 1500
    }

    fun setPomodoroTopic(topic: String) {
        activePomodoroTag = topic
    }

    // 4. MOCK DATA MANIPULATIONS (Tasks, Saved Bookmarks, Quiz Records)
    fun addNewStudyTask(title: String, description: String, category: String, dueDate: String = "Today") {
        if (title.isEmpty()) return
        viewModelScope.launch {
            repository.addTask(StudyTask(title = title, description = description, category = category, dueDate = dueDate))
        }
    }

    fun toggleTaskComplete(task: StudyTask) {
        viewModelScope.launch {
            repository.updateTaskStatus(task.id, !task.isCompleted)
            if (!task.isCompleted) {
                repository.addXp(10) // Gain 10 XP per homework completed!
            }
        }
    }

    fun deleteTask(id: Int) {
        viewModelScope.launch {
            repository.deleteTask(id)
        }
    }

    // Simulated download / bookmark text book
    fun toggleSaveBookmarkedItem(title: String, type: String, subject: String, chapter: String = "") {
        viewModelScope.launch {
            val isSaved = repository.isItemSaved(title, type).first()
            if (isSaved) {
                // Remove
                val items = repository.allSavedItems.first()
                val target = items.find { it.title == title && it.type == type }
                if (target != null) {
                    repository.deleteSavedItem(target.id)
                }
            } else {
                // Add Bookmark
                repository.saveItem(SavedItem(title = title, type = type, subject = subject, chapter = chapter, filePath = "/downloads/simulated_${title.lowercase().replace(" ", "_")}.pdf"))
                repository.addXp(5) // Gain some small XP points
            }
        }
    }

    fun getSavedItemState(title: String, type: String): Flow<Boolean> {
        return repository.isItemSaved(title, type)
    }

    // Insert Quiz Record (Daily Quiz result logs)
    fun logQuizAttempt(title: String, score: Int, total: Int, subject: String) {
        viewModelScope.launch {
            repository.insertQuizRecord(QuizRecord(title = title, score = score, total = total, subject = subject))
            repository.addXp(score * 15) // Gain XP per correct answer!
        }
    }

    // Create Community Posts
    fun publishCommunityPost(content: String, subject: String) {
        if (content.isEmpty()) return
        viewModelScope.launch {
            val currentProfile = userProfile.value
            repository.addCommunityPost(
                CommunityPost(
                    author = currentProfile?.name ?: "Anonymous Scholar",
                    authorRole = currentProfile?.role ?: "Student",
                    content = content,
                    subject = subject
                )
            )
            repository.addXp(15)
        }
    }

    fun upvotePost(id: Int) {
        viewModelScope.launch {
            repository.likeCommunityPost(id)
        }
    }

    // NOTICE BOARD CONTROLS (For UserRole Admin/Teacher to push announcements)
    fun createBoardNotice(title: String, author: String, category: String, isImportant: Boolean) {
        if (title.isEmpty()) return
        val updated = _notices.value.toMutableList()
        val nextId = (updated.maxOfOrNull { it.id } ?: 0) + 1
        updated.add(0, NoticeItem(nextId, title, author, category, "Today", isImportant))
        _notices.value = updated
    }
}

// --- VIEWMODEL COMPANION FACTORY ---

class MainViewModelFactory(private val repository: ScholarHubRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

// --- DATA STRUCTS ---

data class TextbookBook(
    val title: String,
    val grade: String,
    val subject: String,
    val rating: Float,
    val imageUrl: String
)

data class PaperPYQ(
    val title: String,
    val grade: String,
    val subject: String,
    val group: String,
    val fileMock: String
)

data class NoticeItem(
    val id: Int,
    val title: String,
    val publisher: String,
    val category: String, // "Board Updates", "Scholarships", "School Notices", "Competitions"
    val dateString: String,
    val isImportant: Boolean = false
)

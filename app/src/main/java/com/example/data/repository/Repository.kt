package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.flow.Flow

class ScholarHubRepository(private val db: AppDatabase) {

    // DAOs
    private val profileDao = db.userProfileDao()
    private val taskDao = db.studyTaskDao()
    private val quizDao = db.quizRecordDao()
    private val communityDao = db.communityPostDao()
    private val savedDao = db.savedItemDao()
    private val pomodoroDao = db.pomodoroLogDao()

    // 1. PROFILE
    val userProfile: Flow<UserProfile?> = profileDao.getUserProfile()

    suspend fun saveProfile(profile: UserProfile) {
        profileDao.insertOrUpdateProfile(profile)
    }

    suspend fun addXp(amount: Int) {
        profileDao.increaseXp(amount)
    }

    suspend fun incrementStreak() {
        profileDao.incrementStreak()
    }

    suspend fun setPremium(isPremium: Boolean) {
        profileDao.setPremiumStatus(isPremium)
    }

    // 2. STUDY TASKS / PLANNER / HOMEWORK
    val allTasks: Flow<List<StudyTask>> = taskDao.getAllTasks()

    suspend fun addTask(task: StudyTask) {
        taskDao.insertTask(task)
    }

    suspend fun updateTaskStatus(id: Int, isCompleted: Boolean) {
        taskDao.updateTaskStatus(id, isCompleted)
    }

    suspend fun deleteTask(id: Int) {
        taskDao.deleteTask(id)
    }

    // 3. QUIZ RECORDS
    val allQuizRecords: Flow<List<QuizRecord>> = quizDao.getAllRecords()

    suspend fun insertQuizRecord(record: QuizRecord) {
        quizDao.insertRecord(record)
    }

    // 4. COMMUNITY DISCUSSION FORUM
    val allCommunityPosts: Flow<List<CommunityPost>> = communityDao.getAllPosts()

    suspend fun addCommunityPost(post: CommunityPost) {
        communityDao.insertPost(post)
    }

    suspend fun likeCommunityPost(postId: Int) {
        communityDao.likePost(postId)
    }

    // 5. BOOKMARKS AND DOWNLOADED CONTENT
    val allSavedItems: Flow<List<SavedItem>> = savedDao.getAllSavedItems()

    suspend fun saveItem(item: SavedItem) {
        savedDao.saveItem(item)
    }

    suspend fun deleteSavedItem(itemId: Int) {
        savedDao.deleteSavedItem(itemId)
    }

    fun isItemSaved(title: String, type: String): Flow<Boolean> {
        return savedDao.isItemSaved(title, type)
    }

    // 6. POMODORO STUDY SESSIONS
    val allPomodoroLogs: Flow<List<PomodoroLog>> = pomodoroDao.getAllLogs()

    suspend fun addPomodoroLog(log: PomodoroLog) {
        pomodoroDao.insertLog(log)
    }
}

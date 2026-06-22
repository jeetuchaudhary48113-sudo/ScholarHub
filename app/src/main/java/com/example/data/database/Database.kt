package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- 1. ENTITIES ---

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Atharva Patil",
    val role: String = "Student", // "Student", "Teacher", "Parent", "Admin"
    val board: String = "Maharashtra Board SSC", // "Maharashtra Board SSC", "Maharashtra Board HSC", "CBSE", "ICSE"
    val grade: String = "Class 10",
    val streak: Int = 5,
    val xp: Int = 420,
    val lastActiveDate: String = "2026-06-22",
    val language: String = "English", // "English", "Hindi", "Marathi"
    val isPremium: Boolean = false
)

@Entity(tableName = "study_tasks")
data class StudyTask(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val dueDate: String = "",
    val category: String = "General" // "Homework", "Schedule", "Goal", "Attendance"
)

@Entity(tableName = "quiz_records")
data class QuizRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val score: Int,
    val total: Int,
    val subject: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "community_posts")
data class CommunityPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val author: String,
    val authorRole: String = "Student",
    val content: String,
    val likes: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val subject: String = "General Discussion"
)

@Entity(tableName = "saved_items")
data class SavedItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val type: String, // "Note", "Video", "Book", "PYQ"
    val subject: String,
    val chapter: String = "",
    val filePath: String = "", // Holds simulated download path
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "pomodoro_logs")
data class PomodoroLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val durationMinutes: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val tag: String = "General Study"
)

// --- 2. DATA ACCESS OBJECTS (DAOs) ---

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfile)

    @Query("UPDATE user_profile SET xp = xp + :gainedXp WHERE id = 1")
    suspend fun increaseXp(gainedXp: Int)

    @Query("UPDATE user_profile SET streak = streak + 1 WHERE id = 1")
    suspend fun incrementStreak()

    @Query("UPDATE user_profile SET isPremium = :premium WHERE id = 1")
    suspend fun setPremiumStatus(premium: Boolean)
}

@Dao
interface StudyTaskDao {
    @Query("SELECT * FROM study_tasks ORDER BY isCompleted ASC, id DESC")
    fun getAllTasks(): Flow<List<StudyTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: StudyTask)

    @Query("UPDATE study_tasks SET isCompleted = :completed WHERE id = :taskId")
    suspend fun updateTaskStatus(taskId: Int, completed: Boolean)

    @Query("DELETE FROM study_tasks WHERE id = :taskId")
    suspend fun deleteTask(taskId: Int)
}

@Dao
interface QuizRecordDao {
    @Query("SELECT * FROM quiz_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<QuizRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: QuizRecord)
}

@Dao
interface CommunityPostDao {
    @Query("SELECT * FROM community_posts ORDER BY timestamp DESC")
    fun getAllPosts(): Flow<List<CommunityPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: CommunityPost)

    @Query("UPDATE community_posts SET likes = likes + 1 WHERE id = :postId")
    suspend fun likePost(postId: Int)
}

@Dao
interface SavedItemDao {
    @Query("SELECT * FROM saved_items ORDER BY timestamp DESC")
    fun getAllSavedItems(): Flow<List<SavedItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveItem(item: SavedItem)

    @Query("DELETE FROM saved_items WHERE id = :itemId")
    suspend fun deleteSavedItem(itemId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM saved_items WHERE title = :title AND type = :type LIMIT 1)")
    fun isItemSaved(title: String, type: String): Flow<Boolean>
}

@Dao
interface PomodoroLogDao {
    @Query("SELECT * FROM pomodoro_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<PomodoroLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: PomodoroLog)
}

// --- 3. DATABASE ---

@Database(
    entities = [
        UserProfile::class,
        StudyTask::class,
        QuizRecord::class,
        CommunityPost::class,
        SavedItem::class,
        PomodoroLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun studyTaskDao(): StudyTaskDao
    abstract fun quizRecordDao(): QuizRecordDao
    abstract fun communityPostDao(): CommunityPostDao
    abstract fun savedItemDao(): SavedItemDao
    abstract fun pomodoroLogDao(): PomodoroLogDao
}

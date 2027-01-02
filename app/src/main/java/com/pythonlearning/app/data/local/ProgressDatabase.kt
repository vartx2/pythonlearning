package com.pythonlearning.app.data.local
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String, val completed: Boolean = false, val bestScore: Int = 0,
    val attempts: Int = 0, val lastOpenedAtEpochMillis: Long? = null, val completedAtEpochMillis: Long? = null
)
@Entity(tableName = "exercise_attempts")
data class ExerciseAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0, val exerciseId: String, val lessonId: String,
    val answer: String, val correct: Boolean, val createdAtEpochMillis: Long
)
@Dao
interface ProgressDao {
    @Query("SELECT * FROM lesson_progress ORDER BY lessonId")
    fun observeAllLessonProgress(): Flow<List<LessonProgressEntity>>
    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId LIMIT 1")
    fun observeLessonProgress(lessonId: String): Flow<LessonProgressEntity?>
    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId LIMIT 1")
    suspend fun getLessonProgressOnce(lessonId: String): LessonProgressEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveLessonProgress(progress: LessonProgressEntity)
    @Insert
    suspend fun insertAttempt(attempt: ExerciseAttemptEntity)
    @Query("SELECT * FROM exercise_attempts WHERE lessonId = :lessonId ORDER BY createdAtEpochMillis DESC")
    fun observeAttempts(lessonId: String): Flow<List<ExerciseAttemptEntity>>
    @Query("SELECT COUNT(*) FROM lesson_progress WHERE completed = 1")
    fun observeCompletedLessonCount(): Flow<Int>
}
@Database(entities = [LessonProgressEntity::class, ExerciseAttemptEntity::class], version = 1, exportSchema = true)
abstract class ProgressDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao
}

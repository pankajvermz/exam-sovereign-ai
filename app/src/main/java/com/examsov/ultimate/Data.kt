package com.examsov.ultimate

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val examName: String,
    val syllabus: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sources", indices = [Index("projectId")])
data class Source(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val name: String,
    val kind: String,
    val origin: String,
    val text: String,
    val status: String,
    val note: String = "",
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "questions", indices = [Index("projectId"), Index("sourceId")])
data class Question(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val sourceId: Long,
    val sourceName: String,
    val number: String,
    val text: String,
    /** options joined by newline, each "A. text" */
    val options: String,
    val answer: String?,
    val answerSource: String,
    val explanation: String?,
    val page: Int,
    val label: String,
    val duplicate: Boolean = false,
    val bookmarked: Boolean = false,
    val attempts: Int = 0,
    val wrong: Int = 0,
    val lastCorrect: Boolean? = null
)

@Entity(tableName = "attempts", indices = [Index("projectId")])
data class Attempt(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val total: Int,
    val correct: Int,
    val skipped: Int,
    val durationSec: Int,
    val ts: Long = System.currentTimeMillis()
)

@Dao
interface ExamDao {
    @Query("SELECT * FROM projects ORDER BY id DESC") fun projects(): Flow<List<Project>>
    @Query("SELECT * FROM projects WHERE id=:id") suspend fun projectNow(id: Long): Project?
    @Insert suspend fun insertProject(p: Project): Long
    @Update suspend fun updateProject(p: Project)
    @Query("DELETE FROM projects WHERE id=:id") suspend fun deleteProject(id: Long)
    @Query("DELETE FROM sources WHERE projectId=:id") suspend fun deleteProjectSources(id: Long)
    @Query("DELETE FROM questions WHERE projectId=:id") suspend fun deleteProjectQuestions(id: Long)
    @Query("DELETE FROM attempts WHERE projectId=:id") suspend fun deleteProjectAttempts(id: Long)

    @Query("SELECT * FROM sources WHERE projectId=:pid ORDER BY id DESC") fun sources(pid: Long): Flow<List<Source>>
    @Query("SELECT * FROM sources WHERE projectId=:pid") suspend fun sourcesNow(pid: Long): List<Source>
    @Insert suspend fun insertSource(s: Source): Long
    @Update suspend fun updateSource(s: Source)
    @Query("DELETE FROM sources WHERE id=:id") suspend fun deleteSource(id: Long)
    @Query("DELETE FROM questions WHERE sourceId=:id") suspend fun deleteSourceQuestions(id: Long)

    @Insert suspend fun insertQuestions(q: List<Question>)
    @Update suspend fun updateQuestion(q: Question)
    @Query("SELECT * FROM questions WHERE projectId=:pid ORDER BY sourceId, id") fun questions(pid: Long): Flow<List<Question>>
    @Query("SELECT * FROM questions WHERE projectId=:pid") suspend fun questionsNow(pid: Long): List<Question>

    @Insert suspend fun insertAttempt(a: Attempt)
    @Query("SELECT * FROM attempts WHERE projectId=:pid ORDER BY ts DESC") fun attempts(pid: Long): Flow<List<Attempt>>
    @Query("SELECT * FROM attempts WHERE projectId=:pid") suspend fun attemptsNow(pid: Long): List<Attempt>
}

@Database(entities = [Project::class, Source::class, Question::class, Attempt::class], version = 1, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun dao(): ExamDao

    companion object {
        const val NAME = "exam.db"
        @Volatile private var inst: AppDb? = null
        fun get(ctx: Context): AppDb = inst ?: synchronized(this) {
            inst ?: Room.databaseBuilder(ctx.applicationContext, AppDb::class.java, NAME).build().also { inst = it }
        }
    }
}

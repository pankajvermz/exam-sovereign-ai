package com.examsov.ultimate

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

fun tr(hi: Boolean, en: String, h: String) = if (hi) h else en

@OptIn(ExperimentalCoroutinesApi::class)
class AppVM(private val app: Application) : AndroidViewModel(app) {
    private val db = AppDb.get(app)
    private val dao = db.dao()
    private val prefs = app.getSharedPreferences("exam_prefs", Context.MODE_PRIVATE)
    val speaker = Speaker(app)

    val projects = dao.projects().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val currentId = MutableStateFlow(prefs.getLong("current", 0L))
    val current = combine(projects, currentId) { ps, id -> ps.firstOrNull { it.id == id } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val sources = currentId.flatMapLatest { dao.sources(it) }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val questions = currentId.flatMapLatest { dao.questions(it) }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val attempts = currentId.flatMapLatest { dao.attempts(it) }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val hindi = MutableStateFlow(prefs.getBoolean("hi", false))
    val backendUrl = MutableStateFlow(prefs.getString("backend", "") ?: "")
    val backendStatus = MutableStateFlow("Not configured")
    val busy = MutableStateFlow<String?>(null)

    fun setHindi(v: Boolean) { hindi.value = v; prefs.edit().putBoolean("hi", v).apply() }
    fun saveBackend(u: String) { backendUrl.value = u.trim(); prefs.edit().putString("backend", u.trim()).apply() }

    fun createProject(name: String) = viewModelScope.launch(Dispatchers.IO) {
        val id = dao.insertProject(Project(examName = name))
        select(id)
    }

    fun select(id: Long) { currentId.value = id; prefs.edit().putLong("current", id).apply() }

    fun deleteProject(id: Long) = viewModelScope.launch(Dispatchers.IO) {
        dao.deleteProjectQuestions(id); dao.deleteProjectSources(id); dao.deleteProjectAttempts(id); dao.deleteProject(id)
        if (currentId.value == id) select(0)
    }

    fun saveSyllabus(text: String) = viewModelScope.launch(Dispatchers.IO) {
        val p = dao.projectNow(currentId.value) ?: return@launch
        dao.updateProject(p.copy(syllabus = text))
    }

    private fun norm(s: String) = s.lowercase().replace(Regex("[^\\p{L}\\p{N}]+"), " ").trim()

    private suspend fun ingest(pid: Long, name: String, r: ReadResult, origin: String, label: String) {
        val parsed = QuestionExtractor.extract(r.text)
        val withAns = parsed.count { it.answer != null }
        val note = listOf(r.note, "${parsed.size} questions extracted, $withAns with an answer found in the source.").filter { it.isNotBlank() }.joinToString(" ")
        val srcId = dao.insertSource(Source(projectId = pid, name = name, kind = r.kind, origin = origin, text = r.text, status = "Extracted", note = note))
        val seen = dao.questionsNow(pid).map { norm(it.text) }.toMutableSet()
        dao.insertQuestions(parsed.map {
            Question(
                projectId = pid, sourceId = srcId, sourceName = name, number = it.number, text = it.text,
                options = it.options.joinToString("\n"), answer = it.answer, answerSource = it.answerSource,
                explanation = it.explanation, page = it.page, label = label, duplicate = !seen.add(norm(it.text))
            )
        })
    }

    private suspend fun fail(pid: Long, name: String, origin: String, e: Throwable) {
        dao.insertSource(Source(projectId = pid, name = name, kind = "?", origin = origin, text = "", status = "Failed", note = e.message ?: e.javaClass.simpleName))
    }

    fun importUris(uris: List<Uri>) = viewModelScope.launch(Dispatchers.IO) {
        val pid = currentId.value
        if (pid == 0L) { busy.value = "Create or select a project first"; return@launch }
        for (u in uris) {
            val name = try { DocReader.displayName(app, u) } catch (e: Throwable) { "document" }
            busy.value = "Reading $name ..."
            try {
                ingest(pid, name, DocReader.read(app, u, name), "file", "B · Extracted from uploaded material")
            } catch (e: Throwable) { fail(pid, name, "file", e) }
        }
        busy.value = null
    }

    fun addUrl(url: String) = viewModelScope.launch(Dispatchers.IO) {
        val pid = currentId.value
        if (pid == 0L) { busy.value = "Create or select a project first"; return@launch }
        busy.value = "Fetching $url ..."
        try { ingest(pid, url, DocReader.fetchUrl(url.trim()), "url", "B · Extracted from URL source") }
        catch (e: Throwable) { fail(pid, url, "url", e) }
        busy.value = null
    }

    fun addPasted(name: String, text: String) = viewModelScope.launch(Dispatchers.IO) {
        val pid = currentId.value
        if (pid == 0L) { busy.value = "Create or select a project first"; return@launch }
        ingest(pid, name.ifBlank { "Pasted text" }, ReadResult("TXT", text, ""), "paste", "B · Extracted from uploaded material")
    }

    fun deleteSource(id: Long) = viewModelScope.launch(Dispatchers.IO) { dao.deleteSourceQuestions(id); dao.deleteSource(id) }

    fun toggleBookmark(q: Question) = viewModelScope.launch(Dispatchers.IO) { dao.updateQuestion(q.copy(bookmarked = !q.bookmarked)) }

    /** results: question to chosen letter (null = skipped) */
    fun recordResults(results: List<Pair<Question, String?>>, durationSec: Int) = viewModelScope.launch(Dispatchers.IO) {
        var correct = 0; var skipped = 0
        for ((q, ch) in results) {
            if (ch == null) { skipped++; continue }
            val ok = ch == q.answer
            if (ok) correct++
            dao.updateQuestion(q.copy(attempts = q.attempts + 1, wrong = q.wrong + if (ok) 0 else 1, lastCorrect = ok))
        }
        dao.insertAttempt(Attempt(projectId = currentId.value, total = results.size, correct = correct, skipped = skipped, durationSec = durationSec))
    }

    fun checkBackend() = viewModelScope.launch(Dispatchers.IO) {
        val u = backendUrl.value
        if (u.isBlank()) { backendStatus.value = "Not configured"; return@launch }
        backendStatus.value = "Checking ..."
        backendStatus.value = try {
            val c = URL(u.trimEnd('/') + "/health").openConnection() as HttpURLConnection
            c.connectTimeout = 6000; c.readTimeout = 6000
            if (c.responseCode in 200..299) "Online (HTTP ${c.responseCode})" else "Offline / error (HTTP ${c.responseCode})"
        } catch (e: Throwable) { "Offline: ${e.message ?: e.javaClass.simpleName}" }
    }

    fun storageBytes(): Long {
        val f = app.getDatabasePath(AppDb.NAME)
        return listOf(f, java.io.File(f.path + "-wal"), java.io.File(f.path + "-shm")).sumOf { if (it.exists()) it.length() else 0L }
    }

    fun exportProject(uri: Uri) = viewModelScope.launch(Dispatchers.IO) {
        val pid = currentId.value
        val p = dao.projectNow(pid) ?: return@launch
        val root = JSONObject()
        root.put("exam", p.examName).put("syllabus", p.syllabus).put("exportedAt", System.currentTimeMillis()).put("format", "exam-sovereign-ai/1")
        root.put("sources", JSONArray(dao.sourcesNow(pid).map {
            JSONObject().put("name", it.name).put("kind", it.kind).put("origin", it.origin).put("status", it.status).put("note", it.note).put("text", it.text)
        }))
        root.put("questions", JSONArray(dao.questionsNow(pid).map {
            JSONObject().put("number", it.number).put("text", it.text).put("options", it.options).put("answer", it.answer ?: JSONObject.NULL)
                .put("answerSource", it.answerSource).put("explanation", it.explanation ?: JSONObject.NULL).put("source", it.sourceName)
                .put("page", it.page).put("label", it.label).put("duplicate", it.duplicate).put("bookmarked", it.bookmarked)
        }))
        root.put("attempts", JSONArray(dao.attemptsNow(pid).map {
            JSONObject().put("total", it.total).put("correct", it.correct).put("skipped", it.skipped).put("durationSec", it.durationSec).put("ts", it.ts)
        }))
        app.contentResolver.openOutputStream(uri)?.use { it.write(root.toString(2).toByteArray()) }
        busy.value = "Exported"
    }

    override fun onCleared() { speaker.shutdown() }
}

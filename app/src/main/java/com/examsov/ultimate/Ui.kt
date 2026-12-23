@file:OptIn(ExperimentalMaterial3Api::class)

package com.examsov.ultimate

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay

private data class Tab(val route: String, val icon: ImageVector, val en: String, val hi: String)

@Composable
fun AppRoot(vm: AppVM = viewModel()) {
    val hi by vm.hindi.collectAsState()
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val tabs = listOf(
        Tab("home", Icons.Default.Home, "Home", "होम"),
        Tab("sources", Icons.Default.Menu, "Sources", "स्रोत"),
        Tab("bank", Icons.Default.Search, "Questions", "प्रश्न"),
        Tab("mock", Icons.Default.Check, "Mock", "मॉक"),
        Tab("listen", Icons.Default.PlayArrow, "Listen", "सुनें"),
        Tab("settings", Icons.Default.Settings, "Settings", "सेटिंग")
    )
    Scaffold(bottomBar = {
        NavigationBar {
            tabs.forEach { t ->
                NavigationBarItem(
                    selected = route == t.route,
                    onClick = {
                        nav.navigate(t.route) {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(t.icon, contentDescription = null) },
                    label = { Text(tr(hi, t.en, t.hi), fontSize = 10.sp, maxLines = 1) }
                )
            }
        }
    }) { pad ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(pad)) {
            composable("home") { HomeScreen(vm) }
            composable("sources") { SourcesScreen(vm) }
            composable("bank") { BankScreen(vm) }
            composable("mock") { MockScreen(vm) }
            composable("listen") { ListenScreen(vm) }
            composable("settings") { SettingsScreen(vm) }
        }
    }
}

private val pageMod = Modifier.fillMaxSize().padding(16.dp)

private fun topicMatches(topic: String, q: Question): Boolean {
    val hay = (q.text + " " + q.options).lowercase()
    val words = Regex("\\p{L}{4,}").findAll(topic.lowercase()).map { it.value }.toList()
    if (words.isEmpty()) return hay.contains(topic.lowercase().trim())
    val m = words.count { hay.contains(it) }
    return m >= 1 && m * 2 >= words.size
}

@Composable
fun HomeScreen(vm: AppVM) {
    val hi by vm.hindi.collectAsState()
    val projects by vm.projects.collectAsState()
    val cur by vm.current.collectAsState()
    val qs by vm.questions.collectAsState()
    val srcs by vm.sources.collectAsState()
    val atts by vm.attempts.collectAsState()
    val backend by vm.backendStatus.collectAsState()
    val ctx = LocalContext.current
    var name by rememberSaveable { mutableStateOf("") }

    LazyColumn(pageMod, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("EXAM SOVEREIGN AI", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(tr(hi, "Backend: $backend", "बैकएंड: $backend"), style = MaterialTheme.typography.bodySmall)
        }
        item {
            OutlinedTextField(
                name, { name = it }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text(tr(hi, "Examination name (e.g. RPSC RAS)", "परीक्षा का नाम (जैसे RPSC RAS)")) }
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { if (name.isNotBlank()) { vm.createProject(name.trim()); name = "" } }) {
                    Text(tr(hi, "Start Full Preparation", "पूर्ण तैयारी शुरू करें"), fontSize = 12.sp)
                }
                OutlinedButton(onClick = {
                    val q = Uri.encode((name.ifBlank { cur?.examName ?: "" }) + " official syllabus notification")
                    ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=$q")))
                }) { Text(tr(hi, "Find official sources", "आधिकारिक स्रोत खोजें"), fontSize = 12.sp) }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Text(
                    tr(
                        hi,
                        "Version 0.1: automatic syllabus/source discovery, AI explanations, translation and question generation need the Python backend, which is not built yet. Today the app extracts questions from your PDF/TXT/DOCX/PPTX/HTML/CSV files and URLs, runs mock tests, tracks weak questions and reads text aloud. Coverage below is computed only from your own data.",
                        "संस्करण 0.1: स्वचालित सिलेबस/स्रोत खोज, AI व्याख्या, अनुवाद और प्रश्न निर्माण के लिए Python बैकएंड चाहिए, जो अभी नहीं बना है। अभी ऐप आपकी फ़ाइलों और URL से प्रश्न निकालता है, मॉक टेस्ट चलाता है, कमज़ोर प्रश्न ट्रैक करता है और पाठ सुनाता है। नीचे कवरेज केवल आपके डेटा से निकाला गया है।"
                    ),
                    Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall
                )
            }
        }
        item { Text(tr(hi, "My projects", "मेरे प्रोजेक्ट"), style = MaterialTheme.typography.titleMedium) }
        if (projects.isEmpty()) item { Text(tr(hi, "No project yet. Enter an exam name above.", "अभी कोई प्रोजेक्ट नहीं। ऊपर परीक्षा का नाम लिखें।")) }
        items(projects, key = { it.id }) { p ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = p.id == cur?.id, onClick = { vm.select(p.id) })
                    Text(p.examName, Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    IconButton(onClick = { vm.deleteProject(p.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
                }
            }
        }
        val c = cur
        if (c != null) item {
            val topics = c.syllabus.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val covered = topics.count { t -> qs.any { topicMatches(t, it) } }
            val answered = qs.count { it.answer != null }
            val ok = srcs.count { it.status == "Extracted" }
            val wrong = qs.count { it.lastCorrect == false }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(tr(hi, "Dashboard: ${c.examName}", "डैशबोर्ड: ${c.examName}"), style = MaterialTheme.typography.titleMedium)
                    Text(tr(hi, "Sources processed: $ok / ${srcs.size}", "स्रोत प्रोसेस हुए: $ok / ${srcs.size}"))
                    Text(tr(hi, "Questions extracted: ${qs.size} (duplicates flagged: ${qs.count { it.duplicate }})", "निकाले गए प्रश्न: ${qs.size} (डुप्लिकेट चिह्नित: ${qs.count { it.duplicate }})"))
                    Text(tr(hi, "Questions with an answer found in source: $answered / ${qs.size}", "स्रोत में उत्तर वाले प्रश्न: $answered / ${qs.size}"))
                    Text(
                        if (topics.isEmpty()) tr(hi, "Syllabus topics: none entered (add them in Sources)", "सिलेबस विषय: कोई नहीं (स्रोत टैब में जोड़ें)")
                        else tr(hi, "Topics with at least one keyword-matched question: $covered / ${topics.size} (heuristic, not verified)", "कम से कम एक कीवर्ड-मिलान प्रश्न वाले विषय: $covered / ${topics.size} (अनुमानित, सत्यापित नहीं)")
                    )
                    Text(tr(hi, "Mock tests taken: ${atts.size}; questions to revise (last answer wrong): $wrong", "दिए गए मॉक टेस्ट: ${atts.size}; दोहराने योग्य प्रश्न: $wrong"))
                    Text(tr(hi, "Source-verified answers: 0 (verification needs the backend)", "स्रोत-सत्यापित उत्तर: 0 (सत्यापन के लिए बैकएंड चाहिए)"), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun SourcesScreen(vm: AppVM) {
    val hi by vm.hindi.collectAsState()
    val cur by vm.current.collectAsState()
    val srcs by vm.sources.collectAsState()
    val busy by vm.busy.collectAsState()
    var url by rememberSaveable { mutableStateOf("") }
    var pasteName by rememberSaveable { mutableStateOf("") }
    var pasteText by rememberSaveable { mutableStateOf("") }
    var syl by remember(cur?.id, cur?.syllabus) { mutableStateOf(cur?.syllabus ?: "") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { vm.importUris(it) }

    if (cur == null) {
        Box(pageMod, contentAlignment = Alignment.Center) { Text(tr(hi, "Create or select a project on Home first.", "पहले होम पर प्रोजेक्ट बनाएँ या चुनें।")) }
        return
    }
    LazyColumn(pageMod, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text(cur!!.examName, style = MaterialTheme.typography.titleLarge) }
        busy?.let { item { Text(it, color = MaterialTheme.colorScheme.primary) } }
        item {
            Button(onClick = { picker.launch(arrayOf("*/*")) }) { Text(tr(hi, "Add files (PDF, TXT, DOCX, PPTX, HTML, CSV)", "फ़ाइलें जोड़ें (PDF, TXT, DOCX, PPTX, HTML, CSV)"), fontSize = 12.sp) }
        }
        item {
            OutlinedTextField(url, { url = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("URL (https://...)") })
            Button(onClick = { if (url.isNotBlank()) { vm.addUrl(url); url = "" } }) { Text(tr(hi, "Fetch URL", "URL लाएँ")) }
        }
        item {
            OutlinedTextField(pasteName, { pasteName = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(tr(hi, "Note title", "नोट शीर्षक")) })
            OutlinedTextField(pasteText, { pasteText = it }, Modifier.fillMaxWidth().heightIn(min = 100.dp), label = { Text(tr(hi, "Paste text / questions", "पाठ / प्रश्न पेस्ट करें")) })
            Button(onClick = { if (pasteText.isNotBlank()) { vm.addPasted(pasteName, pasteText); pasteText = ""; pasteName = "" } }) { Text(tr(hi, "Add text", "पाठ जोड़ें")) }
        }
        item {
            OutlinedTextField(syl, { syl = it }, Modifier.fillMaxWidth().heightIn(min = 100.dp), label = { Text(tr(hi, "Syllabus topics (one per line)", "सिलेबस विषय (प्रति पंक्ति एक)")) })
            Button(onClick = { vm.saveSyllabus(syl) }) { Text(tr(hi, "Save syllabus", "सिलेबस सहेजें")) }
        }
        item { Text(tr(hi, "Sources (${srcs.size})", "स्रोत (${srcs.size})"), style = MaterialTheme.typography.titleMedium) }
        items(srcs, key = { it.id }) { s ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(s.name, fontWeight = FontWeight.Medium, maxLines = 2)
                        Text("${s.kind} · ${s.status} · ${s.text.length} chars", style = MaterialTheme.typography.bodySmall)
                        if (s.note.isNotBlank()) Text(s.note, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { vm.deleteSource(s.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
                }
            }
        }
    }
}

@Composable
fun QuestionCard(q: Question, hi: Boolean, onBookmark: () -> Unit, onListen: () -> Unit) {
    var show by rememberSaveable(q.id) { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(q.label + if (q.duplicate) " · duplicate" else "", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            Text("Q${q.number} · ${q.sourceName}" + if (q.page > 0) " · p.${q.page}" else "", style = MaterialTheme.typography.labelSmall)
            Text(q.text)
            q.options.lines().filter { it.isNotBlank() }.forEach { Text(it, Modifier.padding(start = 8.dp)) }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { show = !show }) { Text(tr(hi, if (show) "Hide answer" else "Show answer", if (show) "उत्तर छुपाएँ" else "उत्तर दिखाएँ")) }
                TextButton(onClick = onBookmark) { Text(if (q.bookmarked) "★" else "☆") }
                TextButton(onClick = onListen) { Text(tr(hi, "Listen", "सुनें")) }
            }
            if (show) {
                Text(
                    if (q.answer != null) tr(hi, "Answer: ${q.answer} (${q.answerSource})", "उत्तर: ${q.answer} (${q.answerSource})")
                    else tr(hi, "No answer in the source: unverified.", "स्रोत में उत्तर नहीं: असत्यापित।"),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    q.explanation ?: tr(hi, "No explanation in the source. Generated explanations need the AI backend (not built yet).", "स्रोत में व्याख्या नहीं। AI व्याख्या के लिए बैकएंड चाहिए (अभी नहीं बना)।"),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun BankScreen(vm: AppVM) {
    val hi by vm.hindi.collectAsState()
    val qs by vm.questions.collectAsState()
    var filter by rememberSaveable { mutableStateOf("all") }
    var search by rememberSaveable { mutableStateOf("") }
    val shown = qs.filter {
        (when (filter) { "bm" -> it.bookmarked; "wrong" -> it.lastCorrect == false; "noans" -> it.answer == null; else -> true }) &&
            (search.isBlank() || it.text.contains(search, true))
    }
    Column(pageMod) {
        OutlinedTextField(search, { search = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(tr(hi, "Search questions", "प्रश्न खोजें")) })
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(filter == "all", { filter = "all" }, label = { Text(tr(hi, "All", "सभी"), fontSize = 11.sp) })
            FilterChip(filter == "bm", { filter = "bm" }, label = { Text(tr(hi, "Saved", "सहेजे"), fontSize = 11.sp) })
            FilterChip(filter == "wrong", { filter = "wrong" }, label = { Text(tr(hi, "Wrong", "गलत"), fontSize = 11.sp) })
            FilterChip(filter == "noans", { filter = "noans" }, label = { Text(tr(hi, "No answer", "उत्तर नहीं"), fontSize = 11.sp) })
        }
        Text("${shown.size} / ${qs.size}", style = MaterialTheme.typography.bodySmall)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(shown, key = { it.id }) { q ->
                QuestionCard(q, hi, { vm.toggleBookmark(q) }) {
                    vm.speaker.load(listOf(q.text, q.options, q.answer?.let { "Answer $it" } ?: "", q.explanation ?: "").joinToString(". \n"))
                    vm.speaker.play()
                }
            }
        }
    }
}

@Composable
fun MockScreen(vm: AppVM) {
    val hi by vm.hindi.collectAsState()
    val qs by vm.questions.collectAsState()
    val eligible = qs.filter { it.answer != null && it.options.isNotBlank() && !it.duplicate }
    var phase by remember { mutableIntStateOf(0) }
    var count by remember { mutableIntStateOf(10) }
    var minutes by remember { mutableIntStateOf(0) }
    var pool by remember { mutableStateOf("all") }
    var test by remember { mutableStateOf(listOf<Question>()) }
    val chosen = remember { mutableStateMapOf<Long, String>() }
    var idx by remember { mutableIntStateOf(0) }
    var left by remember { mutableIntStateOf(0) }
    var startedAt by remember { mutableLongStateOf(0L) }
    var result by remember { mutableStateOf(listOf<Pair<Question, String?>>()) }

    fun finish() {
        val r = test.map { it to chosen[it.id] }
        result = r
        vm.recordResults(r, ((System.currentTimeMillis() - startedAt) / 1000).toInt())
        phase = 2
    }
    LaunchedEffect(phase) {
        if (phase == 1 && minutes > 0) {
            left = minutes * 60
            while (left > 0 && phase == 1) { delay(1000); left-- }
            if (phase == 1) finish()
        }
    }

    Column(pageMod.then(Modifier), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when (phase) {
            0 -> {
                Text(tr(hi, "Mock test", "मॉक टेस्ट"), style = MaterialTheme.typography.titleLarge)
                Text(tr(hi, "Eligible questions (with an answer from the source, not duplicates): ${eligible.size}", "योग्य प्रश्न (स्रोत से उत्तर सहित, डुप्लिकेट नहीं): ${eligible.size}"))
                Text(tr(hi, "Questions", "प्रश्न"))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(10, 20, 50, 0).forEach { n -> FilterChip(count == n, { count = n }, label = { Text(if (n == 0) tr(hi, "All", "सभी") else "$n") }) }
                }
                Text(tr(hi, "Time limit (minutes, 0 = untimed)", "समय सीमा (मिनट, 0 = बिना समय)"))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0, 10, 30, 60).forEach { n -> FilterChip(minutes == n, { minutes = n }, label = { Text("$n") }) }
                }
                Text(tr(hi, "Pool", "प्रश्न समूह"))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(pool == "all", { pool = "all" }, label = { Text(tr(hi, "All", "सभी")) })
                    FilterChip(pool == "wrong", { pool = "wrong" }, label = { Text(tr(hi, "Revision (wrong)", "रिवीज़न (गलत)")) })
                    FilterChip(pool == "bm", { pool = "bm" }, label = { Text(tr(hi, "Saved", "सहेजे")) })
                }
                val candidates = eligible.filter { when (pool) { "wrong" -> it.lastCorrect == false; "bm" -> it.bookmarked; else -> true } }
                Button(enabled = candidates.isNotEmpty(), onClick = {
                    val s = candidates.shuffled()
                    test = if (count == 0) s else s.take(count)
                    chosen.clear(); idx = 0; startedAt = System.currentTimeMillis(); phase = 1
                }) { Text(tr(hi, "Start (${candidates.size} available)", "शुरू करें (${candidates.size} उपलब्ध)")) }
            }
            1 -> {
                val q = test[idx]
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${idx + 1} / ${test.size}", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    if (minutes > 0) Text("%02d:%02d".format(left / 60, left % 60))
                }
                Text(q.text)
                q.options.lines().filter { it.isNotBlank() }.forEach { o ->
                    val letter = o.take(1)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(chosen[q.id] == letter, { chosen[q.id] = letter })
                        Text(o, Modifier.weight(1f))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(enabled = idx > 0, onClick = { idx-- }) { Text(tr(hi, "Previous", "पिछला")) }
                    OutlinedButton(enabled = idx < test.size - 1, onClick = { idx++ }) { Text(tr(hi, "Next", "अगला")) }
                    Button(onClick = { finish() }) { Text(tr(hi, "Submit", "जमा करें")) }
                }
            }
            else -> {
                val correct = result.count { it.second == it.first.answer }
                val skipped = result.count { it.second == null }
                Text(tr(hi, "Result: $correct / ${result.size} correct, $skipped skipped", "परिणाम: $correct / ${result.size} सही, $skipped छोड़े"), style = MaterialTheme.typography.titleLarge)
                Button(onClick = { phase = 0 }) { Text(tr(hi, "New test", "नया टेस्ट")) }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(result, key = { it.first.id }) { (q, ch) ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(q.text)
                                Text(
                                    tr(hi, "Your answer: ${ch ?: "-"} · Correct: ${q.answer} (${q.answerSource})", "आपका उत्तर: ${ch ?: "-"} · सही: ${q.answer} (${q.answerSource})"),
                                    fontWeight = FontWeight.Bold,
                                    color = if (ch == q.answer) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                )
                                Text(q.explanation ?: tr(hi, "No explanation in the source.", "स्रोत में व्याख्या नहीं।"), style = MaterialTheme.typography.bodySmall)
                                Text("${q.sourceName}" + if (q.page > 0) " · p.${q.page}" else "", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ListenScreen(vm: AppVM) {
    val hi by vm.hindi.collectAsState()
    val srcs by vm.sources.collectAsState()
    val sp = vm.speaker
    val state by sp.state.collectAsState()
    val msg by sp.message.collectAsState()
    val idx by sp.index.collectAsState()
    val total by sp.total.collectAsState()
    val rate by sp.rate.collectAsState()
    val ready by sp.ready.collectAsState()
    var text by rememberSaveable { mutableStateOf("") }
    var lang by rememberSaveable { mutableStateOf("auto") }

    LazyColumn(pageMod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text(tr(hi, "Listen", "सुनें"), style = MaterialTheme.typography.titleLarge) }
        item {
            OutlinedTextField(text, { text = it }, Modifier.fillMaxWidth().heightIn(min = 140.dp), label = { Text(tr(hi, "Text to read aloud", "सुनाने के लिए पाठ")) })
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("auto" to "Auto", "en" to "English", "hi" to "हिन्दी").forEach { (k, v) -> FilterChip(lang == k, { lang = k }, label = { Text(v) }) }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f).forEach { r -> FilterChip(rate == r, { sp.setRate(r) }, label = { Text("${r}x", fontSize = 11.sp) }) }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(enabled = ready && text.isNotBlank(), onClick = { sp.load(text, lang); sp.play() }, contentPadding = PaddingValues(horizontal = 10.dp)) { Text(tr(hi, "Play", "चलाएँ"), fontSize = 12.sp) }
                OutlinedButton(onClick = { if (state == "paused") sp.resume() else sp.pause() }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text(if (state == "paused") tr(hi, "Resume", "जारी") else tr(hi, "Pause", "रोकें"), fontSize = 12.sp) }
                OutlinedButton(onClick = { sp.stop() }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text(tr(hi, "Stop", "बंद"), fontSize = 12.sp) }
                OutlinedButton(onClick = { sp.replay() }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text(tr(hi, "Replay", "दोबारा"), fontSize = 12.sp) }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { sp.previous() }) { Text(tr(hi, "Previous", "पिछला"), fontSize = 12.sp) }
                OutlinedButton(onClick = { sp.next() }) { Text(tr(hi, "Next", "अगला"), fontSize = 12.sp) }
                Text("${if (total == 0) 0 else idx + 1}/$total · $state", style = MaterialTheme.typography.bodySmall)
            }
        }
        if (msg.isNotBlank()) item { Text(msg, color = MaterialTheme.colorScheme.error) }
        item { Text(tr(hi, "Load a source", "स्रोत लोड करें"), style = MaterialTheme.typography.titleMedium) }
        items(srcs.filter { it.text.isNotBlank() }, key = { it.id }) { s ->
            OutlinedButton(onClick = { text = s.text.replace('\u000c', '\n') }, Modifier.fillMaxWidth()) { Text(s.name, maxLines = 1) }
        }
    }
}

@Composable
fun SettingsScreen(vm: AppVM) {
    val hi by vm.hindi.collectAsState()
    val url by vm.backendUrl.collectAsState()
    val status by vm.backendStatus.collectAsState()
    val busy by vm.busy.collectAsState()
    val cur by vm.current.collectAsState()
    var u by remember(url) { mutableStateOf(url) }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri -> if (uri != null) vm.exportProject(uri) }

    LazyColumn(pageMod, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text(tr(hi, "Settings", "सेटिंग"), style = MaterialTheme.typography.titleLarge) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("हिन्दी", Modifier.weight(1f))
                Switch(hi, { vm.setHindi(it) })
            }
        }
        item {
            OutlinedTextField(u, { u = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(tr(hi, "Backend URL (optional)", "बैकएंड URL (वैकल्पिक)")) })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.saveBackend(u); vm.checkBackend() }) { Text(tr(hi, "Save & check", "सहेजें और जाँचें")) }
            }
            Text(tr(hi, "Status: $status", "स्थिति: $status"))
        }
        item {
            Text(tr(hi, "Storage used by library: %.2f MB".format(vm.storageBytes() / 1048576.0), "लाइब्रेरी का स्टोरेज: %.2f MB".format(vm.storageBytes() / 1048576.0)))
            Button(enabled = cur != null, onClick = { exporter.launch("exam-project-${cur?.id}.json") }) { Text(tr(hi, "Export current project (JSON)", "वर्तमान प्रोजेक्ट निर्यात (JSON)")) }
            busy?.let { Text(it) }
        }
        item {
            Text(
                tr(
                    hi,
                    "Not available in v0.1: exam/syllabus auto-discovery, AI answers and explanations, translation, question generation, OCR for scanned pages, cloud backup, import. These need the Python backend / n8n workflows (planned phases).",
                    "v0.1 में उपलब्ध नहीं: परीक्षा/सिलेबस स्वतः खोज, AI उत्तर व व्याख्या, अनुवाद, प्रश्न निर्माण, स्कैन पेज के लिए OCR, क्लाउड बैकअप, इम्पोर्ट। इनके लिए Python बैकएंड / n8n वर्कफ़्लो चाहिए (आगामी चरण)।"
                ),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

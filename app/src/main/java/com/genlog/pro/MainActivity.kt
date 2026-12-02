package com.genlog.pro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.transformable
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Dark = Color(0xFF080F1D)
private val Panel = Color(0xFF121E30)
private val Panel2 = Color(0xFF19283C)
private val Emerald = Color(0xFF56DCC3)
private val White = Color(0xFFF5F7FC)
private val Muted = Color(0xFFB0BED1)
private val Green = Color(0xFF54C9A0)

data class Job(val id: String, val title: String, val customer: String, val equipment: String, val date: String, val status: String, val description: String = "", val parts: String = "")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("genlog_jobs", MODE_PRIVATE)
        val saved = runCatching {
            val a = JSONArray(prefs.getString("jobs", "[]") ?: "[]")
            (0 until a.length()).map { i ->
                val j = a.getJSONObject(i)
                Job(j.getString("id"), j.getString("title"), j.getString("customer"), j.getString("equipment"), j.getString("date"), j.getString("status"), j.optString("description"), j.optString("parts"))
            }
        }.getOrDefault(emptyList())
        setContent {
            var jobs by remember { mutableStateOf(saved) }
            var page by remember { mutableStateOf("welcome") }
            var expandedJob by remember { mutableStateOf<String?>(null) }
            fun save(next: List<Job>) {
                val a = JSONArray()
                next.forEach { j -> a.put(JSONObject().put("id",j.id).put("title",j.title).put("customer",j.customer).put("equipment",j.equipment).put("date",j.date).put("status",j.status).put("description",j.description).put("parts",j.parts)) }
                prefs.edit().putString("jobs",a.toString()).apply()
                jobs = next
            }
            MaterialTheme(colorScheme = darkColorScheme(primary = Emerald, onPrimary = Dark, secondary = Green, background = Dark, onBackground = White, surface = Panel, onSurface = White, surfaceVariant = Panel2, onSurfaceVariant = Muted, outline = Color(0xFF53647E), outlineVariant = Color(0xFF35445C)), shapes = Shapes(small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(22.dp))) {
                Surface(Modifier.fillMaxSize(), color = Dark) {
                    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                        when (page) {
                            "welcome" -> WelcomeScreen { page = "home" }
                            "camera" -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
                                PageHeader("GENLOG Camera", "QUICK CAPTURE", { page = "home" })
                                EvidenceCapture(Job("quick-camera", "Quick capture", "", "", "", "In Progress"), autoOpen = true)
                            }
                            "home" -> Home(jobs, { page = "new" }, { page = "jobs" }, { page = "ai" }, openModule = { page = it })
                            "new" -> {
                                var title by remember { mutableStateOf("") }
                                var customer by remember { mutableStateOf("") }
                                var equipment by remember { mutableStateOf("") }
                                var description by remember { mutableStateOf("") }
                                var parts by remember { mutableStateOf("") }
                                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    PageHeader("New job", "SERVICE RECORD", { page = "home" })
                                    OutlinedTextField(title, { title = it }, label = { Text("Job title") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(customer, { customer = it }, label = { Text("Customer") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(equipment, { equipment = it }, label = { Text("Equipment") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(description, { description = it }, label = { Text("Work description") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                                    OutlinedTextField(parts, { parts = it }, label = { Text("Parts and materials used") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                                    Button(enabled = title.isNotBlank(), onClick = {
                                        save(listOf(Job(UUID.randomUUID().toString(), title.trim(), customer, equipment, java.time.LocalDate.now().toString(), "In Progress", description, parts)) + jobs)
                                        page = "jobs"
                                    }) { Text("Save job") }
                                }
                            }
                            "jobs" -> LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                item { PageHeader("Service records", "SAVED ON DEVICE", { page = "home" }) }
                                item { Button(onClick = { page = "new" }) { Text("New job") } }
                                items(jobs, key = { it.id }) { job ->
                                    JobCard(job) { expandedJob = if (expandedJob == job.id) null else job.id }
                                    if (expandedJob == job.id) {
                                    JobEditor(job) { updated -> save(jobs.map { if (it.id == updated.id) updated else it }) }
                                    JobCosting(job)
                                    MaintenanceSchedule(job)
                                    CustomerApproval(job)
                                    TeamAssignment(job)
                                    if (job.description.isNotBlank()) Text(job.description, color = White)
                                    if (job.parts.isNotBlank()) Text("Parts: " + job.parts, color = Muted)
                                    LocationCapture(job)
                                    EvidenceCapture(job)
                                    ReportExport(job)
                                    OutlinedButton(onClick = { save(jobs.map { if (it.id == job.id) it.copy(status = if (it.status == "Completed") "In Progress" else "Completed") else it }) }) { Text(if (job.status == "Completed") "Reopen job" else "Complete job") }
                                    }
                                }
                            }
                            "assets" -> LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                item { PageHeader("Assets", "EQUIPMENT SERVICE HISTORY", { page = "home" }) }
                                val groups = jobs.filter { it.equipment.isNotBlank() }.groupBy { it.equipment.trim() }
                                if (groups.isEmpty()) item { EmptyState("No equipment recorded", "Add equipment to a service job to begin its service history.") }
                                items(groups.entries.toList(), key = { it.key }) { asset ->
                                    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(asset.key, color = Emerald, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                            Text(asset.value.size.toString() + " service records", color = Muted)
                                            asset.value.forEach { record -> JobCard(record) { page = "jobs" } }
                                        }
                                    }
                                }
                            }
                            "evidence", "reports", "maintenance", "workforce", "finance" -> LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                item { PageHeader(page.replaceFirstChar { it.uppercase() }, "FIELD WORKSPACE", { page = "home" }) }
                                if (page == "finance") item { BusinessOverview(jobs) }
                                if (jobs.isEmpty()) item { EmptyState("No jobs yet", "Create a job to begin."); Button(onClick = { page = "new" }) { Text("New job") } }
                                items(jobs, key = { it.id }) { job ->
                                    JobCard(job) { expandedJob = if (expandedJob == job.id) null else job.id }
                                    if (expandedJob == job.id) {
                                        when (page) {
                                            "evidence" -> { LocationCapture(job); EvidenceCapture(job) }
                                            "reports" -> ReportExport(job)
                                            "maintenance" -> MaintenanceSchedule(job)
                                            "workforce" -> TeamAssignment(job)
                                            "finance" -> JobCosting(job)
                                        }
                                    }
                                }
                            }
                            "inventory" -> LocalRegister("Parts & inventory", listOf("Part name", "Part number", "Quantity", "Supplier"), { page = "home" })
                            "customers" -> LocalRegister("Customers", listOf("Customer name", "Phone", "Email", "Address"), { page = "more" })
                            "suppliers" -> LocalRegister("Suppliers", listOf("Supplier name", "Contact", "Parts supplied", "Notes"), { page = "more" })
                            "projects" -> LocalRegister("Projects", listOf("Project name", "Customer", "Deadline", "Notes"), { page = "more" })
                            "more" -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                PageHeader("Operations", "BUSINESS WORKSPACE", { page = "home" })
                                listOf("customers" to "Customers", "suppliers" to "Suppliers", "projects" to "Projects", "finance" to "Finance", "inventory" to "Inventory").forEach { option ->
                                    OutlinedButton(onClick = { page = option.first }, modifier = Modifier.fillMaxWidth()) { Text(option.second) }
                                }
                            }
                            else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
                                PageHeader("NEXUS AI", "TECHNICAL INTELLIGENCE", { page = "home" })
                                NexusChat()
                            }
                        }
                        }
                        if (page != "welcome") NavigationBar(containerColor = Panel, contentColor = White) {
                            listOf(Triple("home", "Home", Icons.Default.Home), Triple("jobs", "Jobs", Icons.Default.Build), Triple("more", "More", Icons.Default.MoreHoriz), Triple("assets", "Assets", Icons.Default.Inventory2)).forEach { tab ->
                                NavigationBarItem(selected = page == tab.first || (page == "new" && tab.first == "jobs"), onClick = { page = tab.first }, icon = { Icon(tab.third, contentDescription = tab.second) }, label = { Text(tab.second) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Emerald, selectedTextColor = Emerald, indicatorColor = Color(0xFF204C50), unselectedIconColor = Muted, unselectedTextColor = Muted))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTitle(title: String, subtitle: String) {
    Column {
        Text(title, color = White, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun EmptyState(title: String, subtitle: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, color = White, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
    }
}


@Composable
fun BrandHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(color = Emerald, shape = RoundedCornerShape(13.dp)) {
            Image(painter = androidx.compose.ui.res.painterResource(R.drawable.genlog_brand), contentDescription = "GENLOG", modifier = Modifier.size(45.dp))
        }
        Spacer(Modifier.width(11.dp))
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                "GENLOG",
                color = White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp
            )
            Text(
                "FIELD INTELLIGENCE",
                color = Muted,
                fontSize = 9.sp,
                letterSpacing = 2.1.sp
            )
        }
        Spacer(Modifier.weight(1f))
        Surface(color = Panel2, shape = RoundedCornerShape(9.dp)) {
            Text(
                "PRO",
                color = Emerald,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
fun Home(
    jobs: List<Job>,
    newJob: () -> Unit,
    openJobs: () -> Unit,
    openAI: () -> Unit,
    openModule: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val active = jobs.count { it.status != "Completed" }
    val completed = jobs.count { it.status == "Completed" }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 20.dp,
            bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        item { BrandHeader() }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    "OPERATIONS / OVERVIEW",
                    color = Emerald,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Text(
                    "Your field workspace",
                    color = White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "Your workspace • Field intelligence",
                    color = Muted,
                    fontSize = 12.sp
                )
            }
        }

        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Color(0xFF145B62), Color(0xFF152B43)))).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("FIELD OPERATIONS", color = Color(0xFFC5D9FF), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("Command your fieldwork", color = White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("Jobs, verified field evidence and professional service reports in one workspace.", color = White, fontSize = 13.sp)
                    Button(onClick = newJob, colors = ButtonDefaults.buttonColors(containerColor = White, contentColor = Dark)) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("Create job") }
                }
            }
        }
        item {
            val shortcuts = listOf(
                Triple("New job", Icons.Default.Add, "new"),
                Triple("Jobs", Icons.Default.Build, "jobs"),
                Triple("Assets", Icons.Default.Inventory2, "assets"),
                Triple("Camera", Icons.Default.CameraAlt, "camera"),
                Triple("Evidence", Icons.Default.PhotoLibrary, "evidence"),
                Triple("Parts", Icons.Default.Inventory2, "inventory"),
                Triple("Reports", Icons.Default.Article, "reports"),
                Triple("Maintenance", Icons.Default.CheckCircle, "maintenance"),
                Triple("Workforce", Icons.Default.Person, "workforce"),
                Triple("Finance", Icons.Default.Assessment, "finance")
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                shortcuts.chunked(3).forEach { group ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        group.forEach { shortcut ->
                            Card(onClick = { openModule(shortcut.third) }, modifier = Modifier.weight(1f).height(94.dp), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Color(0xFF35445C))) {
                                Column(Modifier.fillMaxSize().padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                    Surface(color = Color(0xFF20464C), shape = RoundedCornerShape(12.dp)) { Icon(shortcut.second, null, tint = Emerald, modifier = Modifier.padding(9.dp).size(23.dp)) }
                                    Spacer(Modifier.height(7.dp))
                                    Text(shortcut.first, color = White, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "LIVE WORKSPACE",
                    color = White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "ON THIS DEVICE",
                    color = Muted,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                StatCard(
                    "ALL JOBS",
                    jobs.size.toString(),
                    Icons.Default.Assessment,
                    Modifier.weight(1f)
                )
                StatCard(
                    "ACTIVE",
                    active.toString(),
                    Icons.Default.Timelapse,
                    Modifier.weight(1f)
                )
                StatCard(
                    "DONE",
                    completed.toString(),
                    Icons.Default.CheckCircle,
                    Modifier.weight(1f)
                )
            }
        }

        item { BusinessOverview(jobs) }
        item { SectionTitle("YOUR WORKSPACE", "Tools for the next job") }

        item {
            WorkspaceCard(
                "Job management",
                "Create, update and track field work",
                Icons.Default.Build,
                "01",
                openJobs
            )
        }

        item {
            WorkspaceCard(
                "Business operations",
                "Customers, suppliers, projects and finance",
                Icons.Default.Psychology,
                "02",
                { openModule("more") }
            )
        }

        item {
            WorkspaceCard(
                "Service records",
                "Review saved jobs and work history",
                Icons.Default.Article,
                "03",
                openJobs
            )
        }

        item { SectionTitle("RECENT ACTIVITY", "Your latest service records") }

        if (jobs.isEmpty()) {
            item {
                EmptyState(
                    "Workspace ready",
                    "Your first service job will appear here. Start a job to begin building your field history."
                )
            }
        } else {
            items(jobs.take(3), key = { it.id }) { job ->
                JobCard(job) { openJobs() }
            }
        }

        item {
            Text(
                "GENLOG PRO  •  BUILT FOR THE FIELD",
                color = Muted,
                fontSize = 9.sp,
                letterSpacing = 1.2.sp,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
            )
        }
    }
}

@Composable
fun StatCard(
    label: String,
    count: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(116.dp),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(
            Modifier.fillMaxSize().padding(13.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = Emerald,
                modifier = Modifier.size(19.dp)
            )
            Text(
                count,
                color = White,
                fontSize = 27.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                label,
                color = Muted,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun WorkspaceCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    number: String,
    action: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { action() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Panel2,
                shape = RoundedCornerShape(13.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = Emerald,
                    modifier = Modifier.padding(13.dp).size(24.dp)
                )
            }

            Spacer(Modifier.width(13.dp))

            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    title,
                    color = White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }

            Text(
                number,
                color = Emerald,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.Default.ArrowForward,
                contentDescription = null,
                tint = Muted,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
fun JobCard(job: Job, action: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { action() },
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    job.title,
                    color = White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(job.status)
            }

            Text(
                job.customer.ifBlank { "CUSTOMER NOT SPECIFIED" },
                color = Muted,
                fontSize = 10.sp,
                letterSpacing = 0.5.sp
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Build,
                    contentDescription = null,
                    tint = Emerald,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    job.equipment.ifBlank { "General service" },
                    color = Muted,
                    fontSize = 10.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(job.date, color = Muted, fontSize = 9.sp)
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val color = when (status) {
        "Completed" -> Green
        "In Progress" -> Emerald
        else -> Color(0xFF79A9FF)
    }

    Surface(
        color = color.copy(alpha = 0.13f),
        shape = RoundedCornerShape(50.dp)
    ) {
        Text(
            status.uppercase(),
            color = color,
            fontSize = 8.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun PageHeader(
    title: String,
    subtitle: String,
    back: (() -> Unit)? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (back != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = back) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Emerald
                    )
                }
                Column {
                    Text(
                        title,
                        color = White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        subtitle,
                        color = Muted,
                        fontSize = 9.sp,
                        letterSpacing = 1.2.sp
                    )
                }
            }
        } else {
            Text(
                title,
                color = White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp
            )
            Text(
                subtitle,
                color = Emerald,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}





@Composable
fun ReportExport(job: Job) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var result by remember { mutableStateOf("") }
    var exported by remember(job.id) { mutableStateOf<android.net.Uri?>(null) }
    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
    ) { uri ->
        if (uri != null) {
            result = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    java.util.zip.ZipOutputStream(output).use { zip ->
                        fun entry(name: String, content: String) {
                            zip.putNextEntry(java.util.zip.ZipEntry(name))
                            zip.write(content.toByteArray(Charsets.UTF_8))
                            zip.closeEntry()
                        }
                        fun escape(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                        entry("[Content_Types].xml", """<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Default Extension="jpg" ContentType="image/jpeg"/><Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/></Types>""")
                        entry("_rels/.rels", """<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/></Relationships>""")
                        val team = context.getSharedPreferences("genlog_teams", android.content.Context.MODE_PRIVATE)
                        val approval = context.getSharedPreferences("genlog_approval", android.content.Context.MODE_PRIVATE)
                        val lines = listOf("GENLOG PRO | SERVICE REPORT", "Technician: " + team.getString(job.id + "_technician", "Not assigned"), "Trade: " + team.getString(job.id + "_trade", "General technician"), "Customer approval: " + approval.getString(job.id + "_name", "Not recorded"), "Approval time: " + approval.getString(job.id + "_time", "Not recorded"), "Customer comments: " + approval.getString(job.id + "_notes", ""), "Job: " + job.title, "Reference: " + job.id, "Date: " + job.date, "Customer: " + job.customer, "Equipment: " + job.equipment, "Status: " + job.status, "Location: " + (context.getSharedPreferences("genlog_location", android.content.Context.MODE_PRIVATE).getString(job.id, "Not captured") ?: "Not captured"), "Work description", job.description, "Parts and materials", job.parts, "Next service due: " + maintenanceInterval(context, job), "Maintenance requirements", context.getSharedPreferences("genlog_maintenance", android.content.Context.MODE_PRIVATE).getString(job.id + "_notes", "").orEmpty())
                        var body = lines.flatMap { it.lines() }.joinToString("") { "<w:p><w:r><w:t xml:space=\"preserve\">" + escape(it) + "</w:t></w:r></w:p>" }
                        val photos = java.io.File(context.filesDir, "evidence/" + job.id).listFiles()?.filter { it.isFile && it.extension == "jpg" }?.sortedWith(compareBy<java.io.File> { listOf("Arrival", "Before", "During", "After", "Parts", "Departure").indexOf(it.name.substringBefore("-")).let { n -> if (n < 0) 99 else n } }.thenBy { it.lastModified() }) ?: emptyList()
                        val rels = StringBuilder()
                        var previousStage = ""
                        photos.forEachIndexed { index, photo ->
                            val stage = photo.name.substringBefore("-")
                            if (stage != previousStage) {
                                body += "<w:p><w:r><w:rPr><w:b/><w:sz w:val=\"30\"/></w:rPr><w:t>" + escape(stage.uppercase() + " EVIDENCE") + "</w:t></w:r></w:p>"
                                previousStage = stage
                            }
                            val id = index + 1
                            val name = "photo" + id + ".jpg"
                            zip.putNextEntry(java.util.zip.ZipEntry("word/media/" + name))
                            photo.inputStream().use { it.copyTo(zip) }
                            zip.closeEntry()
                            rels.append("""<Relationship Id="rId$id" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/image" Target="media/$name"/>""")
                            val opts = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                            android.graphics.BitmapFactory.decodeFile(photo.absolutePath, opts)
                            val ratio = opts.outHeight.coerceAtLeast(1).toDouble() / opts.outWidth.coerceAtLeast(1)
                            val width = minOf(4572000L, (5486400L / ratio).toLong()).coerceAtLeast(1L)
                            val height = (width * ratio).toLong().coerceAtLeast(1L)
                            body += "<w:p><w:r><w:t>" + escape(context.getSharedPreferences("genlog_evidence", android.content.Context.MODE_PRIVATE).getStringSet(job.id, emptySet<String>())?.firstOrNull { it.endsWith(" | " + photo.name) }?.substringBeforeLast(" | ") ?: photo.nameWithoutExtension) + "</w:t></w:r></w:p>"
                            body += """<w:p><w:r><w:drawing><wp:inline><wp:extent cx="$width" cy="$height"/><wp:docPr id="$id" name="Evidence $id"/><a:graphic><a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/picture"><pic:pic><pic:nvPicPr><pic:cNvPr id="$id" name="$name"/><pic:cNvPicPr/></pic:nvPicPr><pic:blipFill><a:blip r:embed="rId$id"/><a:stretch><a:fillRect/></a:stretch></pic:blipFill><pic:spPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="$width" cy="$height"/></a:xfrm><a:prstGeom prst="rect"><a:avLst/></a:prstGeom></pic:spPr></pic:pic></a:graphicData></a:graphic></wp:inline></w:drawing></w:r></w:p>"""
                        }
                        entry("word/_rels/document.xml.rels", """<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""" + rels.toString() + "</Relationships>")
                        entry("word/document.xml", """<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:wp="http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing" xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:pic="http://schemas.openxmlformats.org/drawingml/2006/picture"><w:body>""" + body + "</w:body></w:document>")
                    }
                } ?: error("Cannot open destination")
                exported = uri
                "Word report saved — ready to open or share"
            }.getOrElse { "Export failed: " + (it.message ?: "Unknown error") }
        }
    }
    OutlinedButton(onClick = { launcher.launch("GENLOG-" + job.id.take(8) + ".docx") }) { Text("Export Word report") }
    exported?.let { uri ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                runCatching { context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.openxmlformats-officedocument.wordprocessingml.document").addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)) }.onFailure { result = "Install Microsoft Word or another DOCX viewer, or share the file." }
            }) { Text("Open Word") }
            OutlinedButton(onClick = {
                val intent = android.content.Intent(android.content.Intent.ACTION_SEND).setType("application/vnd.openxmlformats-officedocument.wordprocessingml.document").putExtra(android.content.Intent.EXTRA_STREAM, uri).addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                runCatching { context.startActivity(android.content.Intent.createChooser(intent, "Share Word report")) }.onFailure { result = "Unable to share report" }
            }) { Text("Share report") }
        }
    }
    if (result.isNotBlank()) Text(result, color = Muted, fontSize = 12.sp)
}

@Composable
fun EvidenceCapture(job: Job, autoOpen: Boolean = false) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = context.getSharedPreferences("genlog_evidence", android.content.Context.MODE_PRIVATE)
    val stages = listOf("Arrival", "Before", "During", "After", "Parts", "Departure")
    var stage by remember(job.id) { mutableStateOf("Before") }
    var message by remember { mutableStateOf("") }
    var open by remember { mutableStateOf(false) }
    var records by remember(job.id) { mutableStateOf<List<String>>(prefs.getStringSet(job.id, emptySet<String>())?.toList()?.sortedDescending() ?: emptyList<String>()) }
    val permission = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        open = grants[android.Manifest.permission.CAMERA] == true || context.checkSelfPermission(android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (!open) message = "Camera permission denied"
    }
    LaunchedEffect(autoOpen) { if (autoOpen) permission.launch(arrayOf(android.Manifest.permission.CAMERA, android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION)) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("PHOTO EVIDENCE", color = Emerald, fontWeight = FontWeight.Bold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            stages.forEach { option -> FilterChip(selected = stage == option, onClick = { stage = option }, label = { Text(option) }) }
        }
        Button(onClick = { permission.launch(arrayOf(android.Manifest.permission.CAMERA, android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION)) }) { Text("Open " + stage + " camera") }
        Text("${records.size} evidence photos saved", color = Muted)
        var inspect by remember(job.id) { mutableStateOf<String?>(null) }
        var remove by remember(job.id) { mutableStateOf<String?>(null) }
        records.forEach { record ->
            val file = java.io.File(context.filesDir, "evidence/" + job.id + "/" + record.substringAfterLast(" | "))
            val bitmap = remember(record) { android.graphics.BitmapFactory.Options().let { opts -> opts.inSampleSize = 8; android.graphics.BitmapFactory.decodeFile(file.absolutePath, opts) } }
            if (bitmap != null) Image(bitmap.asImageBitmap(), contentDescription = "Inspect saved evidence", modifier = Modifier.fillMaxWidth().height(140.dp).clickable { inspect = record })
            Text(record.substringBeforeLast(" | "), color = Muted, fontSize = 11.sp)
            Row(Modifier.horizontalScroll(rememberScrollState())) {
                TextButton(onClick = { inspect = record }) { Text("Inspect") }
                TextButton(onClick = {
                    message = runCatching {
                        val values = android.content.ContentValues().apply {
                            put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, "GENLOG-" + file.name)
                            put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                            if (android.os.Build.VERSION.SDK_INT >= 29) {
                                put(android.provider.MediaStore.Images.Media.RELATIVE_PATH, "Pictures/GENLOG")
                                put(android.provider.MediaStore.Images.Media.IS_PENDING, 1)
                            }
                        }
                        if (android.os.Build.VERSION.SDK_INT < 29) error("Use Save as on older Android")
                        val resolver = context.contentResolver
                        val uri = resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: error("Cannot create gallery image")
                        try {
                            resolver.openOutputStream(uri)?.use { out -> file.inputStream().use { it.copyTo(out) } } ?: error("Cannot write image")
                            resolver.update(uri, android.content.ContentValues().apply { put(android.provider.MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
                        } catch (e: Exception) { resolver.delete(uri, null, null); throw e }
                        "Saved to Pictures/GENLOG"
                    }.getOrElse { "Save failed: " + it.message }
                }) { Text("Save to phone") }
                TextButton(onClick = {
                    message = runCatching {
                        val shareDir = java.io.File(context.cacheDir, "shared_evidence").apply { mkdirs() }
                        val copy = java.io.File(shareDir, file.name)
                        file.copyTo(copy, overwrite = true)
                        val uri = androidx.core.content.FileProvider.getUriForFile(context, context.packageName + ".evidence", copy)
                        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).setType("image/jpeg")
                            .putExtra(android.content.Intent.EXTRA_STREAM, uri)
                            .addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        intent.clipData = android.content.ClipData.newRawUri("GENLOG evidence", uri)
                        context.startActivity(android.content.Intent.createChooser(intent, "Share GENLOG photo"))
                        "Photo ready to share"
                    }.getOrElse { "Share failed: " + it.message }
                }) { Text("Share") }
                TextButton(onClick = { remove = record }) { Text("Delete", color = Color(0xFFFF8888)) }
            }
        }
        remove?.let { record ->
            AlertDialog(onDismissRequest = { remove = null }, title = { Text("Delete evidence photo?") }, text = { Text("This removes the photo from this job and future reports. Copies saved to your phone remain.") }, confirmButton = {
                TextButton(onClick = {
                    val file = java.io.File(context.filesDir, "evidence/" + job.id + "/" + record.substringAfterLast(" | "))
                    if (!file.exists() || file.delete()) {
                        java.io.File(file.parentFile, "originals/" + file.name).delete()
                        records = records.filterNot { it == record }
                        prefs.edit().putStringSet(job.id, records.toSet()).apply()
                        message = "Photo deleted"
                    } else message = "Could not delete photo"
                    remove = null
                }) { Text("Delete") }
            }, dismissButton = { TextButton(onClick = { remove = null }) { Text("Cancel") } })
        }
        inspect?.let { record ->
            androidx.compose.ui.window.Dialog(onDismissRequest = { inspect = null }, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
                val file = java.io.File(context.filesDir, "evidence/" + job.id + "/" + record.substringAfterLast(" | "))
                val image = remember(record) { android.graphics.BitmapFactory.decodeFile(file.absolutePath) }
                var zoom by remember(record) { mutableStateOf(1f) }
                var x by remember(record) { mutableStateOf(0f) }
                var y by remember(record) { mutableStateOf(0f) }
                val transform = androidx.compose.foundation.gestures.rememberTransformableState { scale, pan, _ ->
                    zoom = (zoom * scale).coerceIn(1f, 5f)
                    if (zoom > 1f) { x += pan.x; y += pan.y } else { x = 0f; y = 0f }
                }
                Column(Modifier.fillMaxSize().background(Dark).safeDrawingPadding().padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Inspect evidence", modifier = Modifier.weight(1f), color = White)
                        TextButton(onClick = { inspect = null }) { Text("Close") }
                    }
                    Box(Modifier.weight(1f).fillMaxWidth().clipToBounds().transformable(transform), contentAlignment = Alignment.Center) {
                        if (image != null) Image(image.asImageBitmap(), contentDescription = "Full evidence photo", modifier = Modifier.fillMaxSize().graphicsLayer(scaleX = zoom, scaleY = zoom, translationX = x, translationY = y))
                        else Text("Image unavailable")
                    }
                    Text(record.substringBeforeLast(" | "), color = Muted)
                    TextButton(onClick = { zoom = 1f; x = 0f; y = 0f }) { Text("Reset zoom") }
                }
            }
        }
        if (message.isNotBlank()) Text(message, color = White)
    }
    if (open) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { open = false }, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
            var camera by remember { mutableStateOf<androidx.camera.core.Camera?>(null) }
            var capture by remember { mutableStateOf<androidx.camera.core.ImageCapture?>(null) }
            var front by remember { mutableStateOf(false) }
            val owner = context as androidx.lifecycle.LifecycleOwner
            val previewView = remember { androidx.camera.view.PreviewView(context).apply { scaleType = androidx.camera.view.PreviewView.ScaleType.FIT_CENTER } }
            DisposableEffect(front) {
                val future = androidx.camera.lifecycle.ProcessCameraProvider.getInstance(context)
                var active = true
                var preview: androidx.camera.core.Preview? = null
                var image: androidx.camera.core.ImageCapture? = null
                future.addListener({
                    if (active) runCatching {
                        val provider = future.get()
                        val pv = androidx.camera.core.Preview.Builder().build()
                        val ic = androidx.camera.core.ImageCapture.Builder()
                            .setCaptureMode(androidx.camera.core.ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                            .setJpegQuality(100)
                            .setResolutionSelector(androidx.camera.core.resolutionselector.ResolutionSelector.Builder()
                                .setResolutionStrategy(androidx.camera.core.resolutionselector.ResolutionStrategy.HIGHEST_AVAILABLE_STRATEGY).build())
                            .build()
                        preview = pv; image = ic
                        pv.setSurfaceProvider(previewView.surfaceProvider)
                        camera = provider.bindToLifecycle(owner, if (front) androidx.camera.core.CameraSelector.DEFAULT_FRONT_CAMERA else androidx.camera.core.CameraSelector.DEFAULT_BACK_CAMERA, pv, ic)
                        capture = ic
                    }.onFailure { message = "Camera unavailable: " + it.message }
                }, androidx.core.content.ContextCompat.getMainExecutor(context))
                onDispose {
                    active = false
                    if (future.isDone) runCatching { preview?.let { future.get().unbind(it) }; image?.let { future.get().unbind(it) } }
                    camera = null; capture = null
                }
            }
            var busy by remember { mutableStateOf(false) }
            var flash by remember { mutableStateOf(false) }
            var tick by remember { mutableStateOf(java.time.ZonedDateTime.now()) }
            LaunchedEffect(Unit) { while (true) { tick = java.time.ZonedDateTime.now(); kotlinx.coroutines.delay(1000) } }
            var point by remember { mutableStateOf<android.location.Location?>(null) }
            var address by remember { mutableStateOf("") }
            var addressFix by remember { mutableStateOf<android.location.Location?>(null) }
            var note by remember { mutableStateOf("") }
            var showAltitude by remember { mutableStateOf(true) }
            val watermarkPrefs = context.getSharedPreferences("genlog_watermark", android.content.Context.MODE_PRIVATE)
            var topPosition by remember { mutableStateOf(watermarkPrefs.getBoolean("top", false)) }
            var opacity by remember { mutableStateOf(watermarkPrefs.getFloat("opacity", 0.86f)) }
            var fontScale by remember { mutableStateOf(watermarkPrefs.getFloat("scale", 1f)) }
            var accent by remember { mutableStateOf(watermarkPrefs.getString("accent", "Green") ?: "Green") }
            var customize by remember { mutableStateOf(false) }
            var showAddress by remember { mutableStateOf(true) }
            LaunchedEffect(Unit) {
                while (true) {
                    val fix = point
                    if (fix != null && (addressFix == null || fix.distanceTo(addressFix!!) > 50f)) {
                        address = ""
                        val resolved = withContext(Dispatchers.IO) {
                            runCatching { android.location.Geocoder(context, java.util.Locale.getDefault()).getFromLocation(fix.latitude, fix.longitude, 1)?.firstOrNull()?.getAddressLine(0).orEmpty() }.getOrDefault("")
                        }
                        address = resolved
                        addressFix = fix
                    }
                    kotlinx.coroutines.delay(5000)
                }
            }
            val manager = context.getSystemService(android.content.Context.LOCATION_SERVICE) as android.location.LocationManager
            DisposableEffect(Unit) {
                val listener = object : android.location.LocationListener {
                    override fun onLocationChanged(location: android.location.Location) { point = location }
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                    override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
                }
                listOf(android.location.LocationManager.GPS_PROVIDER, android.location.LocationManager.NETWORK_PROVIDER).forEach { provider ->
                    runCatching { manager.requestLocationUpdates(provider, 1000L, 0f, listener, android.os.Looper.getMainLooper()) }
                }
                onDispose { runCatching { manager.removeUpdates(listener) };  }
            }
            Column(Modifier.fillMaxSize().background(Dark).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("GENLOG CAMERA | " + stage, color = Emerald, fontWeight = FontWeight.Bold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) { stages.forEach { option -> FilterChip(selected = stage == option, enabled = !busy, onClick = { stage = option }, label = { Text(option) }) } }
                Text(tick.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss  •  dd MMM yyyy")), color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(point?.let { String.format(java.util.Locale.US, "%.6f, %.6f", it.latitude, it.longitude) } ?: "GPS unavailable", color = Muted)
                OutlinedButton(enabled = !busy && camera != null, onClick = {
                    runCatching { val c = checkNotNull(camera); check(c.cameraInfo.hasFlashUnit()) { "Flash unavailable" }; c.cameraControl.enableTorch(!flash); flash = !flash }.onFailure { message = it.message ?: "Flash unavailable" }
                }) { Text(if (flash) "Torch on" else "Torch off") }
                Row {
                    TextButton(enabled = !busy, onClick = { front = !front; flash = false }) { Text("Switch camera") }
                    TextButton(onClick = { camera?.cameraControl?.setZoomRatio(1f) }) { Text("1×") }
                    TextButton(onClick = { camera?.let { c -> c.cameraControl.setZoomRatio(2f.coerceAtMost(c.cameraInfo.zoomState.value?.maxZoomRatio ?: 1f)) } }) { Text("2×") }
                }
                androidx.compose.ui.viewinterop.AndroidView(factory = { previewView }, modifier = Modifier.weight(1f).fillMaxWidth())
                Text(if (point == null) "Waiting for GPS / location permission" else "GPS accuracy: ${point?.accuracy} m", color = White)
                Text(address.ifBlank { "Street address unavailable" }, color = Muted, maxLines = 2)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = showAddress, onClick = { showAddress = !showAddress }, label = { Text("Address") })
                    FilterChip(selected = showAltitude, onClick = { showAltitude = !showAltitude }, label = { Text("Altitude") })
                    TextButton(enabled = point != null, onClick = {
                        point?.let { fix ->
                            runCatching { context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("geo:${fix.latitude},${fix.longitude}?q=${fix.latitude},${fix.longitude}"))) }.onFailure { message = "No map app available" }
                        }
                    }) { Text("Map") }
                }
                TextButton(onClick = { customize = true }) { Text("Customize watermark") }
                if (customize) AlertDialog(onDismissRequest = { customize = false }, title = { Text("Watermark style") }, text = {
                    Column {
                        Row { Text("Position: " + if (topPosition) "Top" else "Bottom"); Switch(checked = topPosition, onCheckedChange = { topPosition = it }) }
                        Text("Background opacity"); Slider(value = opacity, onValueChange = { opacity = it }, valueRange = 0f..1f)
                        Text("Text size"); Slider(value = fontScale, onValueChange = { fontScale = it }, valueRange = 0.65f..1.2f)
                        Row { listOf("Green", "White", "Amber").forEach { c -> FilterChip(selected = accent == c, onClick = { accent = c }, label = { Text(c) }) } }
                    }
                }, confirmButton = { TextButton(onClick = { watermarkPrefs.edit().putBoolean("top", topPosition).putFloat("opacity", opacity).putFloat("scale", fontScale).putString("accent", accent).apply(); customize = false }) { Text("Save style") } })
                OutlinedTextField(note, { note = it }, label = { Text("Photo note") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("${records.size} photos saved", color = Emerald)
                if (message.isNotBlank()) Text(message, color = White)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(enabled = !busy && camera != null, onClick = {
                        val c = capture
                        val now = java.time.ZonedDateTime.now()
                        val fix = point?.takeIf { kotlin.math.abs(System.currentTimeMillis() - it.time) < 30000L }
                        val coords = fix?.let { "${it.latitude}, ${it.longitude} | accuracy ${it.accuracy} m" } ?: "GPS unavailable"
                        busy = true
                        runCatching {
                            val temp = java.io.File.createTempFile("capture-", ".jpg", context.cacheDir)
                            checkNotNull(c).targetRotation = previewView.display?.rotation ?: android.view.Surface.ROTATION_0
                            c.takePicture(androidx.camera.core.ImageCapture.OutputFileOptions.Builder(temp).build(), androidx.core.content.ContextCompat.getMainExecutor(context), object : androidx.camera.core.ImageCapture.OnImageSavedCallback {
                            override fun onError(exception: androidx.camera.core.ImageCaptureException) { temp.delete(); busy = false; message = "Capture failed: " + exception.message }
                            override fun onImageSaved(output: androidx.camera.core.ImageCapture.OutputFileResults) {
                                val data = try { temp.readBytes() } catch (e: Exception) { busy = false; message = "Capture failed: " + e.message; temp.delete(); return }
                                temp.delete()
                                message = runCatching {
                                    val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = 1; inMutable = true; inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888 }
                                    val original = android.graphics.BitmapFactory.decodeByteArray(data, 0, data.size, opts) ?: error("Invalid image")
                                    val marked = original
                                    val canvas = android.graphics.Canvas(marked)
                                    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
                                    val size = minOf(marked.width / 43f, marked.height / 18f) * fontScale
                                    val id = UUID.randomUUID().toString()
                                    val technician = context.getSharedPreferences("genlog_teams", android.content.Context.MODE_PRIVATE).getString(job.id + "_technician", "").orEmpty()
                                    val company = context.getSharedPreferences("genlog_brand", android.content.Context.MODE_PRIVATE).getString("company", "").orEmpty()
                                    val green = when (accent) { "White" -> android.graphics.Color.WHITE; "Amber" -> android.graphics.Color.rgb(255, 193, 7); else -> android.graphics.Color.rgb(32, 239, 131) }
                                    val navy = android.graphics.Color.argb((opacity * 255).toInt(), 7, 16, 25)
                                    val left = size
                                    val top = if (topPosition) size else marked.height - size * 15
                                    val bottom = top + size * 14
                                    paint.color = navy
                                    canvas.drawRoundRect(left, top, marked.width - size, bottom, size / 2, size / 2, paint)
                                    fun line(value: String, y: Float, font: Float, color: Int, bold: Boolean = false) {
                                        paint.color = color
                                        paint.textSize = font
                                        paint.typeface = if (bold) android.graphics.Typeface.DEFAULT_BOLD else android.graphics.Typeface.DEFAULT
                                        val text = android.text.TextUtils.ellipsize(value, android.text.TextPaint(paint), marked.width - size * 4, android.text.TextUtils.TruncateAt.END).toString()
                                        canvas.drawText(text, left + size, y, paint)
                                    }
                                    line("GENLOG PRO  /  FIELD EVIDENCE", top + size * 1.4f, size, green, true)
                                    line(company.ifBlank { "GENLOG PRO" }, top + size * 2.7f, size, android.graphics.Color.WHITE, true)
                                    paint.color = green
                                    canvas.drawRect(left, top + size * 3, marked.width - size, top + size * 3.12f, paint)
                                    line(now.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")), top + size * 5.4f, size * 2.2f, green, true)
                                    line(now.format(java.time.format.DateTimeFormatter.ofPattern("EEE, dd MMM yyyy XXX")), top + size * 6.6f, size, android.graphics.Color.WHITE)
                                    line(coords, top + size * 7.8f, size * 0.85f, android.graphics.Color.WHITE)
                                    if (showAltitude) line(fix?.takeIf { it.hasAltitude() }?.let { "GPS altitude: " + String.format(java.util.Locale.US, "%.0f m", it.altitude) } ?: "Altitude unavailable", top + size * 8.9f, size * 0.85f, android.graphics.Color.WHITE)
                                    line(stage + "  |  " + job.title, top + size * 10f, size, green, true)
                                    line("Technician: " + technician.ifBlank { "Not assigned" } + "  |  ID " + id.take(8), top + size * 11.2f, size * 0.8f, android.graphics.Color.WHITE)
                                    if (showAddress) line(if (fix != null && addressFix?.let { fix.distanceTo(it) <= 50f } == true) address.ifBlank { "Address unavailable" } else "Address unavailable", top + size * 12.3f, size * 0.8f, android.graphics.Color.WHITE)
                                    if (note.isNotBlank()) line(note, top + size * 13.4f, size * 0.8f, android.graphics.Color.WHITE)
                                    val dir = java.io.File(context.filesDir, "evidence/" + job.id).apply { mkdirs() }
                                    val originals = java.io.File(dir, "originals").apply { mkdirs() }
                                    java.io.File(originals, stage + "-" + id + ".jpg").writeBytes(data)
                                    val file = java.io.File(dir, stage + "-" + id + ".jpg")
                                    file.outputStream().use { check(marked.compress(android.graphics.Bitmap.CompressFormat.JPEG, 100, it)) }
                                    marked.recycle()
                                    records = (records + (now.toString() + " | " + stage + " | " + coords + " | " + file.name)).sortedDescending()
                                    prefs.edit().putStringSet(job.id, records.toSet()).apply()
                                    if (fix != null) context.getSharedPreferences("genlog_location", android.content.Context.MODE_PRIVATE).edit().putString(job.id, coords).apply()
                                    "Photo saved"
                                }.getOrElse { "Capture failed: " + it.message }
                                busy = false
                            }
                            })
                        }.onFailure { busy = false; message = "Capture failed: " + it.message }
                    }) { Text("Take photo") }
                    OutlinedButton(enabled = !busy, onClick = { open = false }) { Text("Done") }
                }
            }
        }
    }
}

@Composable
fun LocationCapture(job: Job) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = context.getSharedPreferences("genlog_location", android.content.Context.MODE_PRIVATE)
    var location by remember(job.id) { mutableStateOf(prefs.getString(job.id, "") ?: "") }
    DisposableEffect(job.id) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { p, key -> if (key == job.id) location = p.getString(job.id, "") ?: "" }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    var message by remember { mutableStateOf("") }
    var requestId by remember(job.id) { mutableStateOf(0) }
    var locating by remember(job.id) { mutableStateOf(false) }
    fun capture() { locating = true; message = "Requesting location..."; requestId++ }
    LaunchedEffect(requestId) {
        if (requestId == 0) return@LaunchedEffect
        val manager = context.getSystemService(android.content.Context.LOCATION_SERVICE) as android.location.LocationManager
        val listener = object : android.location.LocationListener {
            override fun onLocationChanged(point: android.location.Location) {
                if (!locating) return
                location = "${point.latitude}, ${point.longitude} | accuracy ${point.accuracy} m | ${java.time.Instant.ofEpochMilli(point.time)}"
                prefs.edit().putString(job.id, location).apply()
                message = "Location saved"
                locating = false
            }
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
            override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
        }
        try {
            val providers = listOf(android.location.LocationManager.GPS_PROVIDER, android.location.LocationManager.NETWORK_PROVIDER).filter { provider ->
                runCatching { manager.isProviderEnabled(provider) && (provider != android.location.LocationManager.GPS_PROVIDER || context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) }.getOrDefault(false)
            }
            if (providers.isEmpty()) { message = "Enable location services and retry"; locating = false }
            else {
                val registered = providers.count { provider -> runCatching { manager.requestLocationUpdates(provider, 1000L, 0f, listener, android.os.Looper.getMainLooper()) }.isSuccess }
                if (registered == 0) { message = "Location permission or provider unavailable"; locating = false }
                else {
                    repeat(30) { if (locating) kotlinx.coroutines.delay(1000) }
                    if (locating) { message = "No GPS fix yet. Move outdoors and retry."; locating = false }
                }
            }
        } finally { runCatching { manager.removeUpdates(listener) } }
    }
    val permission = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants.values.any { it }) capture() else message = "Location permission denied"
    }
    OutlinedButton(enabled = !locating, onClick = {
        if (context.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED || context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) capture()
        else permission.launch(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION))
    }) { Text(if (locating) "Locating..." else "Capture job location") }
    if (location.isNotBlank()) {
        Text(location, color = Muted, fontSize = 12.sp)
        OutlinedButton(onClick = {
            val coordinates = location.substringBefore(" | ").replace(" ", "")
            runCatching { context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("geo:" + coordinates + "?q=" + coordinates))) }.onFailure { runCatching { context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com/maps/search/?api=1&query=" + coordinates))) }.onFailure { message = "No map application or browser available" } }
        }) { Text("Open location on map") }
    }
    if (message.isNotBlank()) Text(message, color = Muted, fontSize = 12.sp)
}

@Composable
fun NexusChat() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var imageData by remember { mutableStateOf<String?>(null) }
    var imageStatus by remember { mutableStateOf("") }
    val picker = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            imageData = null
            imageStatus = runCatching {
                val mime = context.contentResolver.getType(uri) ?: error("Unknown image type")
                require(mime in listOf("image/jpeg", "image/png", "image/webp")) { "Choose JPEG, PNG or WebP" }
                val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                    val output = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    while (true) {
                        val n = stream.read(buffer)
                        if (n < 0) break
                        require(output.size() + n <= 4000000) { "Choose an image under 4 MB" }
                        output.write(buffer, 0, n)
                    }
                    output.toByteArray()
                } ?: error("Cannot read image")
                imageData = "data:" + mime + ";base64," + android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
                "Image attached"
            }.getOrElse { it.message ?: "Image could not be attached" }
        }
    }
    var question by remember { mutableStateOf("") }
    var accessToken by remember { mutableStateOf("") }
    var specialty by remember { mutableStateOf("General") }
    val specialties = listOf("General", "Electrical", "Mechanical", "Generators", "HVAC", "Welding", "Plumbing", "Industrial", "Parts")
    var answer by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Text("NEXUS | TECHNICAL ASSISTANT", color = Emerald, fontWeight = FontWeight.Bold)
    Text("Describe the equipment, model, symptoms and measurements. Verify technical advice against approved documentation.", color = Muted, fontSize = 12.sp)
    OutlinedTextField(accessToken, { accessToken = it }, label = { Text("NEXUS access token") }, visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        specialties.forEach { option -> FilterChip(selected = specialty == option, onClick = { specialty = option }, label = { Text(option) }) }
    }
    OutlinedTextField(question, { question = it }, label = { Text("Ask NEXUS") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(enabled = !busy, onClick = { picker.launch("image/*") }) { Text("Attach equipment photo") }
        if (imageData != null) TextButton(onClick = { imageData = null; imageStatus = "" }) { Text("Remove") }
    }
    if (imageStatus.isNotBlank()) Text(imageStatus, color = Muted, fontSize = 12.sp)
    Button(enabled = !busy && question.isNotBlank() && accessToken.isNotBlank(), onClick = {
        val prompt = "Requested specialty: " + specialty + "\n" + question.trim()
        val token = accessToken.trim()
        val attached = imageData
        busy = true
        answer = ""
        scope.launch {
            try {
                answer = withContext(Dispatchers.IO) {
                    val connection = java.net.URL("https://genlog-backend.jp17enslin.workers.dev/api/ai").openConnection() as java.net.HttpURLConnection
                    try {
                        connection.requestMethod = "POST"
                        connection.connectTimeout = 15000
                        connection.readTimeout = 90000
                        connection.doOutput = true
                        connection.setRequestProperty("Content-Type", "application/json")
                        connection.setRequestProperty("Authorization", "Bearer " + token)
                        connection.outputStream.use { it.write(JSONObject().put("message", prompt).apply { if (attached != null) put("image", attached) }.toString().toByteArray(Charsets.UTF_8)) }
                        val status = connection.responseCode
                        val raw = (if (status in 200..299) connection.inputStream else connection.errorStream)?.bufferedReader()?.use { it.readText() }.orEmpty()
                        if (status !in 200..299) error("Backend HTTP " + status + ": " + raw.take(250))
                        val json = JSONObject(raw)
                        listOf("answer", "response", "reply", "text", "output_text").map { json.optString(it) }.firstOrNull { it.isNotBlank() && it != "null" } ?: error("Unexpected backend response")
                    } finally { connection.disconnect() }
                }
            } catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (e: Exception) { answer = "NEXUS unavailable: " + (e.message ?: "Connection failed") }
            finally { busy = false }
        }
    }) { Text(if (busy) "Analysing..." else "Ask NEXUS") }
    if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (answer.isNotBlank()) {
        Card(colors = CardDefaults.cardColors(containerColor = Panel2)) {
            Text(answer, color = White, modifier = Modifier.padding(16.dp))
        }
    }
}

@Composable
fun JobEditor(job: Job, onSave: (Job) -> Unit) {
    var title by remember(job.id) { mutableStateOf(job.title) }
    var customer by remember(job.id) { mutableStateOf(job.customer) }
    var equipment by remember(job.id) { mutableStateOf(job.equipment) }
    var description by remember(job.id) { mutableStateOf(job.description) }
    var parts by remember(job.id) { mutableStateOf(job.parts) }
    Card(colors = CardDefaults.cardColors(containerColor = Panel2), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("SERVICE WORK PACK", color = Emerald, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("REF " + job.id.take(8).uppercase(), color = Muted, fontSize = 11.sp)
            OutlinedTextField(title, { title = it }, label = { Text("Job title") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(customer, { customer = it }, label = { Text("Customer") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(equipment, { equipment = it }, label = { Text("Equipment") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(description, { description = it }, label = { Text("Work performed") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            OutlinedTextField(parts, { parts = it }, label = { Text("Parts and materials") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            Button(enabled = title.isNotBlank(), onClick = { onSave(job.copy(title = title.trim(), customer = customer, equipment = equipment, description = description, parts = parts)) }, modifier = Modifier.fillMaxWidth()) { Text("Save changes") }
        }
    }
}

@Composable
fun JobCosting(job: Job) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = context.getSharedPreferences("genlog_costing", android.content.Context.MODE_PRIVATE)
    var revenue by remember(job.id) { mutableStateOf(prefs.getString(job.id + "_revenue", "") ?: "") }
    var hours by remember(job.id) { mutableStateOf(prefs.getString(job.id + "_hours", "") ?: "") }
    var rate by remember(job.id) { mutableStateOf(prefs.getString(job.id + "_rate", "") ?: "") }
    var materials by remember(job.id) { mutableStateOf(prefs.getString(job.id + "_materials", "") ?: "") }
    var travel by remember(job.id) { mutableStateOf(prefs.getString(job.id + "_travel", "") ?: "") }
    var estimateSaved by remember(job.id) { mutableStateOf(false) }
    val values = listOf(hours, rate, materials, travel).map { if (it.isBlank()) 0.0 else it.trim().replace(',', '.').toDoubleOrNull() }
    val valid = values.all { it != null && it.isFinite() && it >= 0 }
    val total = if (valid) (values[0] ?: 0.0) * (values[1] ?: 0.0) + (values[2] ?: 0.0) + (values[3] ?: 0.0) else 0.0
    Card(colors = CardDefaults.cardColors(containerColor = Panel2)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("JOB PROFIT ESTIMATE", color = Emerald, fontWeight = FontWeight.Bold)
            OutlinedTextField(revenue, { revenue = it; estimateSaved = false }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), label = { Text("Customer charge / revenue (ZAR)") }, modifier = Modifier.fillMaxWidth())
            val income = revenue.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
            if (valid && total.isFinite() && income != null) {
                Text("Estimated profit: R " + String.format(java.util.Locale.US, "%,.2f", income - total), color = if (income >= total) Green else Color.Red, fontWeight = FontWeight.Bold)
                Text(if (income > 0) "Profit margin: " + String.format(java.util.Locale.US, "%.1f%%", (income-total)/income*100) else "Profit margin: not applicable", color = White)
            }
            OutlinedTextField(hours, { hours = it; estimateSaved = false }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), label = { Text("Labour hours") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(rate, { rate = it; estimateSaved = false }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), label = { Text("Hourly rate (ZAR)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(materials, { materials = it; estimateSaved = false }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), label = { Text("Materials (ZAR)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(travel, { travel = it; estimateSaved = false }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), label = { Text("Travel and other costs (ZAR)") }, modifier = Modifier.fillMaxWidth())
            Text(if (valid && total.isFinite()) "R " + String.format(java.util.Locale.US, "%,.2f", total) else "Enter valid non-negative amounts", color = Emerald, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Estimate only • excludes tax unless included in entered costs", color = Muted, fontSize = 11.sp)
            OutlinedButton(enabled = valid && total.isFinite() && income != null, onClick = {
                prefs.edit().putString(job.id + "_revenue", revenue).putString(job.id + "_hours", hours).putString(job.id + "_rate", rate).putString(job.id + "_materials", materials).putString(job.id + "_travel", travel).apply()
                estimateSaved = true
            }) { Text(if (estimateSaved) "Estimate saved" else "Save estimate") }
        }
    }
}

@Composable
fun BusinessOverview(jobs: List<Job>) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = context.getSharedPreferences("genlog_costing", android.content.Context.MODE_PRIVATE)
    fun amount(id: String, field: String): Double = prefs.getString(id + "_" + field, "")?.trim()?.replace(',', '.')?.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 } ?: 0.0
    val estimated = jobs.sumOf { job -> amount(job.id, "hours") * amount(job.id, "rate") + amount(job.id, "materials") + amount(job.id, "travel") }
    val completed = jobs.count { it.status == "Completed" }
    val ratio = if (jobs.isEmpty()) 0f else completed.toFloat() / jobs.size
    Card(colors = CardDefaults.cardColors(containerColor = Panel2), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("BUSINESS INTELLIGENCE", color = Emerald, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("R " + String.format(java.util.Locale.US, "%,.2f", estimated), color = White, fontSize = 26.sp, fontWeight = FontWeight.Black)
            Text("Total saved job costs", color = Muted, fontSize = 11.sp)
            val quoted = jobs.filter { prefs.contains(it.id + "_revenue") }
            val revenue = quoted.sumOf { amount(it.id, "revenue") }
            val costs = quoted.sumOf { amount(it.id, "hours") * amount(it.id, "rate") + amount(it.id, "materials") + amount(it.id, "travel") }
            Text("Estimated revenue: R " + String.format(java.util.Locale.US, "%,.2f", revenue), color = White)
            Text("Estimated profit: R " + String.format(java.util.Locale.US, "%,.2f", revenue - costs), color = Emerald)
            Text("Based on ${quoted.size} jobs with saved revenue", color = Muted, fontSize = 11.sp)
            LinearProgressIndicator(progress = { ratio }, modifier = Modifier.fillMaxWidth(), color = Emerald, trackColor = Panel)
            Text("$completed of ${jobs.size} jobs completed", color = Muted)
            Text("${jobs.map { it.equipment.trim() }.filter { it.isNotBlank() }.distinct().size} equipment names recorded", color = Muted)
        }
    }
}

@Composable
fun MaintenanceSchedule(job: Job) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = context.getSharedPreferences("genlog_maintenance", android.content.Context.MODE_PRIVATE)
    val types = listOf("Running hours", "Kilometres", "Calendar date", "Operating cycles", "Custom interval", "Not applicable")
    var type by remember(job.id) { mutableStateOf(prefs.getString(job.id + "_interval_type", null) ?: if (!prefs.getString(job.id + "_due_hours", "").isNullOrBlank()) "Running hours" else if (!prefs.getString(job.id + "_due", "").isNullOrBlank()) "Calendar date" else "Running hours") }
    var due by remember(job.id) { mutableStateOf(prefs.getString(job.id + "_interval_value", null) ?: prefs.getString(job.id + "_due_hours", "")?.takeIf { it.isNotBlank() } ?: prefs.getString(job.id + "_due", "").orEmpty()) }
    var notes by remember(job.id) { mutableStateOf(prefs.getString(job.id + "_notes", "").orEmpty()) }
    var saved by remember(job.id) { mutableStateOf(false) }
    var expanded by remember(job.id) { mutableStateOf(false) }
    val numeric = type in listOf("Running hours", "Kilometres", "Operating cycles")
    val unit = when (type) { "Running hours" -> "h"; "Kilometres" -> "km"; "Operating cycles" -> "cycles"; else -> "" }
    val valid = when {
        numeric -> due.toLongOrNull()?.let { it >= 0 } == true
        type == "Calendar date" -> runCatching { java.time.LocalDate.parse(due) }.isSuccess
        type == "Not applicable" -> true
        else -> due.isNotBlank()
    }
    Card(colors = CardDefaults.cardColors(containerColor = Panel2)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("PREVENTIVE MAINTENANCE", color = Emerald, fontWeight = FontWeight.Bold)
            Text("Maintenance interval type", color = Muted)
            Box(Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(type, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Choose interval type")
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    types.forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = {
                            if (type != option) { type = option; due = ""; saved = false }
                            expanded = false
                        })
                    }
                }
            }
            if (type != "Not applicable") {
                OutlinedTextField(due, { if (!numeric || it.all { c -> c in '0'..'9' }) { due = it; saved = false } },
                    label = { Text(when (type) { "Calendar date" -> "Next service date (YYYY-MM-DD)"; "Custom interval" -> "Describe next service interval"; else -> "Next service due (" + type.lowercase() + ")" }) },
                    suffix = { if (unit.isNotEmpty()) Text(unit) },
                    keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Number else KeyboardType.Text),
                    singleLine = true, modifier = Modifier.fillMaxWidth())
            }
            OutlinedTextField(notes, { notes = it; saved = false }, label = { Text("Maintenance requirements") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            OutlinedButton(enabled = valid, onClick = {
                prefs.edit().putString(job.id + "_interval_type", type).putString(job.id + "_interval_value", if (type == "Not applicable") "" else due).putString(job.id + "_notes", notes).apply()
                saved = true
            }) { Text(if (saved) "Schedule saved" else "Save maintenance schedule") }
        }
    }
}

private fun maintenanceInterval(context: android.content.Context, job: Job): String {
    val prefs = context.getSharedPreferences("genlog_maintenance", android.content.Context.MODE_PRIVATE)
    val oldHours = prefs.getString(job.id + "_due_hours", "").orEmpty()
    val oldDate = prefs.getString(job.id + "_due", "").orEmpty()
    val type = prefs.getString(job.id + "_interval_type", null) ?: if (oldHours.isNotBlank()) "Running hours" else if (oldDate.isNotBlank()) "Calendar date" else return "Not recorded"
    val value = prefs.getString(job.id + "_interval_value", null) ?: oldHours.ifBlank { oldDate }
    if (type == "Not applicable") return type
    if (value.isBlank()) return "Not recorded"
    val unit = when (type) { "Running hours" -> " h"; "Kilometres" -> " km"; "Operating cycles" -> " cycles"; else -> "" }
    return type + ": " + value + unit
}

@Composable
fun CustomerApproval(job: Job) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = context.getSharedPreferences("genlog_approval", android.content.Context.MODE_PRIVATE)
    var name by remember(job.id) { mutableStateOf(prefs.getString(job.id + "_name", "") ?: "") }
    var notes by remember(job.id) { mutableStateOf(prefs.getString(job.id + "_notes", "") ?: "") }
    var accepted by remember(job.id) { mutableStateOf(false) }
    var recorded by remember(job.id) { mutableStateOf(prefs.getString(job.id + "_time", "") ?: "") }
    Card(colors = CardDefaults.cardColors(containerColor = Panel2)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("CUSTOMER SERVICE APPROVAL", color = Emerald, fontWeight = FontWeight.Bold)
            if (recorded.isNotBlank()) {
                Text("Approval recorded: " + recorded, color = Emerald)
                Text("Accepted by: " + (prefs.getString(job.id + "_name", "") ?: ""), color = White)
                Text(prefs.getString(job.id + "_notes", "") ?: "", color = Muted)
            } else {
                OutlinedTextField(name, { name = it }, label = { Text("Customer or authorised representative") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(notes, { notes = it }, label = { Text("Outstanding concerns / comments") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(checked = accepted, onCheckedChange = { accepted = it })
                    Text("I confirm the recorded work has been reviewed and accepted.", modifier = Modifier.weight(1f))
                }
                Button(enabled = accepted && name.isNotBlank() && job.status == "Completed", onClick = {
                    val time = java.time.Instant.now().toString()
                    prefs.edit().putString(job.id + "_name", name.trim()).putString(job.id + "_notes", notes).putString(job.id + "_time", time).apply()
                    recorded = time
                }, modifier = Modifier.fillMaxWidth()) { Text("Record customer approval") }
                if (job.status != "Completed") Text("Complete the job before recording approval.", color = Muted)
                Text("Local acknowledgement only; identity is not independently verified.", color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun TeamAssignment(job: Job) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = context.getSharedPreferences("genlog_teams", android.content.Context.MODE_PRIVATE)
    var technician by remember(job.id) { mutableStateOf(prefs.getString(job.id + "_technician", "") ?: "") }
    var trade by remember(job.id) { mutableStateOf(prefs.getString(job.id + "_trade", "General technician") ?: "General technician") }
    var tradeMenu by remember(job.id) { mutableStateOf(false) }
    var priority by remember(job.id) { mutableStateOf(prefs.getString(job.id + "_priority", "Normal") ?: "Normal") }
    var saved by remember(job.id) { mutableStateOf(false) }
    Card(colors = CardDefaults.cardColors(containerColor = Panel2)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("TEAM ASSIGNMENT", color = Emerald, fontWeight = FontWeight.Bold)
            OutlinedTextField(technician, { technician = it; saved = false }, label = { Text("Assigned technician") }, modifier = Modifier.fillMaxWidth())
            Box(Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { tradeMenu = true }, modifier = Modifier.fillMaxWidth()) { Text(trade, modifier = Modifier.weight(1f)); Icon(Icons.Default.ArrowDropDown, null) }
                DropdownMenu(expanded = tradeMenu, onDismissRequest = { tradeMenu = false }) {
                    listOf("General technician", "Generator technician", "Electrician", "Mechanic", "Welder", "Plumber", "HVAC / refrigeration", "Industrial maintenance", "Other").forEach { option -> DropdownMenuItem(text = { Text(option) }, onClick = { trade = option; tradeMenu = false; saved = false }) }
                }
            }
            Text("Job priority", color = Muted)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Normal", "High", "Urgent").forEach { level ->
                    FilterChip(selected = priority == level, onClick = { priority = level; saved = false }, label = { Text(level) })
                }
            }
            OutlinedButton(onClick = {
                prefs.edit().putString(job.id + "_technician", technician.trim()).putString(job.id + "_priority", priority).putString(job.id + "_trade", trade).apply()
                saved = true
            }) { Text(if (saved) "Assignment saved" else "Save assignment") }
            Text("Local assignment only. Team account synchronisation is not connected.", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
fun LocalRegister(title: String, fields: List<String>, back: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = context.getSharedPreferences("genlog_registers", android.content.Context.MODE_PRIVATE)
    var entries by remember(title) { mutableStateOf<List<String>>(runCatching {
        val array = JSONArray(prefs.getString(title, "[]") ?: "[]")
        (0 until array.length()).map { array.getString(it) }
    }.getOrDefault(emptyList())) }
    val values = remember(title) { mutableStateListOf<String>().apply { repeat(fields.size) { add("") } } }
    fun persist(next: List<String>) {
        val array = JSONArray()
        next.forEach { array.put(it) }
        prefs.edit().putString(title, array.toString()).apply()
        entries = next
    }
    LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { PageHeader(title, "SAVED ON DEVICE", back) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                fields.forEachIndexed { index, field ->
                    OutlinedTextField(values[index], { values[index] = it }, label = { Text(field) }, modifier = Modifier.fillMaxWidth())
                }
                Button(enabled = values.first().isNotBlank(), onClick = {
                    persist(listOf(fields.mapIndexed { index, field -> field + ": " + values[index].trim() }.joinToString("\n")) + entries)
                    values.indices.forEach { values[it] = "" }
                }) { Text("Save record") }
            }
        }
        items(entries.size) { index ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(entries[index], color = White)
                    TextButton(onClick = { persist(entries.filterIndexed { i, _ -> i != index }) }) { Text("Remove") }
                }
            }
        }
    }
}

@Composable
fun WelcomeScreen(onEnter: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF16434B), Dark, Dark))).verticalScroll(rememberScrollState()).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(Modifier.height(48.dp))
        Image(painter = androidx.compose.ui.res.painterResource(R.drawable.genlog_brand), contentDescription = "GENLOG PRO logo", modifier = Modifier.size(148.dp))
        Spacer(Modifier.height(24.dp))
        Text("GENLOG PRO", color = White, fontSize = 30.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
        Text("FIELD INTELLIGENCE", color = Emerald, fontSize = 12.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(40.dp))
        Text("Built for the real world.", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text("Every job. Every asset. Every detail.", color = Muted, fontSize = 15.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(Modifier.height(40.dp))
        Button(onClick = onEnter, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text("Enter workspace", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(28.dp))
        Text("PROFESSIONAL FIELD OPERATIONS", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(32.dp))
    }
}

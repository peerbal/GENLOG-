
package com.genlog.pro

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Dark = Color(0xFF090E14)
private val Panel = Color(0xFF151F2B)
private val Panel2 = Color(0xFF1D2A38)
private val Gold = Color(0xFFFFB900)
private val White = Color(0xFFF4F6FA)
private val Muted = Color(0xFF8998A9)
private val Green = Color(0xFF35C98A)

data class Job(
    val id: String,
    val title: String,
    val customer: String,
    val equipment: String,
    val location: String,
    val description: String,
    val parts: String,
    val notes: String,
    val status: String,
    val date: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GenlogApp(this) }
    }
}

private fun loadJobs(context: Context): List<Job> {
    return try {
        val raw = context.getSharedPreferences("genlog", 0)
            .getString("jobs", "[]") ?: "[]"
        val array = JSONArray(raw)
        (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            Job(
                o.getString("id"),
                o.getString("title"),
                o.optString("customer"),
                o.optString("equipment"),
                o.optString("location"),
                o.optString("description"),
                o.optString("parts"),
                o.optString("notes"),
                o.optString("status"),
                o.optString("date")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveJobs(context: Context, jobs: List<Job>) {
    val array = JSONArray()
    jobs.forEach { j ->
        array.put(JSONObject().apply {
            put("id", j.id)
            put("title", j.title)
            put("customer", j.customer)
            put("equipment", j.equipment)
            put("location", j.location)
            put("description", j.description)
            put("parts", j.parts)
            put("notes", j.notes)
            put("status", j.status)
            put("date", j.date)
        })
    }
    context.getSharedPreferences("genlog", 0)
        .edit().putString("jobs", array.toString()).apply()
}

@Composable
fun GenlogApp(context: Context) {
    var jobs by remember { mutableStateOf(loadJobs(context)) }
    var page by remember { mutableStateOf("Home") }
    var selectedId by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }

    fun update(list: List<Job>) {
        jobs = list
        saveJobs(context, list)
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold,
            background = Dark,
            surface = Panel,
            onBackground = White,
            onSurface = White
        )
    ) {
        Scaffold(
            containerColor = Dark,
            bottomBar = {
                if (page != "New Job" && page != "Job Details") {
                    NavigationBar(
                        containerColor = Panel,
                        tonalElevation = 0.dp
                    ) {
                        val tabs = listOf(
                            Triple("Home", Icons.Default.Home, "Home"),
                            Triple("Jobs", Icons.Default.Work, "Jobs"),
                            Triple("NEXUS", Icons.Default.Psychology, "NEXUS"),
                            Triple("Reports", Icons.Default.Article, "Reports")
                        )

                        tabs.forEach { (name, icon, label) ->
                            NavigationBarItem(
                                selected = page == name,
                                onClick = { page = name },
                                icon = {
                                    Icon(icon, null)
                                },
                                label = {
                                    Text(label, fontWeight = FontWeight.SemiBold)
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Gold,
                                    selectedTextColor = Gold,
                                    indicatorColor = Dark,
                                    unselectedIconColor = Muted,
                                    unselectedTextColor = Muted
                                )
                            )
                        }
                    }
                }
            }
        ) { padding ->

            when (page) {
                "Home" -> Home(
                    jobs,
                    { page = "New Job" },
                    { page = "Jobs" },
                    { page = "NEXUS" },
                    Modifier.padding(padding)
                )

                "Jobs" -> JobList(
                    jobs, search, { search = it },
                    { page = "New Job" },
                    { selectedId = it.id; page = "Job Details" },
                    Modifier.padding(padding)
                )

                "New Job" -> JobForm(
                    null,
                    { page = "Jobs" },
                    {
                        update(listOf(it) + jobs)
                        selectedId = it.id
                        page = "Job Details"
                    }
                )

                "Job Details" -> {
                    val job = jobs.find { it.id == selectedId }
                    if (job != null) {
                        JobDetails(
                            job,
                            { page = "Jobs" },
                            { changed ->
                                update(jobs.map {
                                    if (it.id == changed.id) changed else it
                                })
                            },
                            {
                                update(jobs.filterNot {
                                    it.id == selectedId
                                })
                                page = "Jobs"
                            }
                        )
                    } else {
                        page = "Jobs"
                    }
                }

                "NEXUS" -> Nexus(Modifier.padding(padding))
                "Reports" -> Reports(jobs, Modifier.padding(padding))
            }
        }
    }
}

@Composable
fun BrandHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(5.dp, 30.dp)
                    .background(Gold, RoundedCornerShape(4.dp))
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    "GENLOG",
                    fontSize = 29.sp,
                    fontWeight = FontWeight.Black,
                    color = Gold,
                    letterSpacing = 1.sp
                )
                Text(
                    "FIELD SERVICE INTELLIGENCE",
                    fontSize = 10.sp,
                    color = Muted,
                    letterSpacing = 2.sp
                )
            }
            Spacer(Modifier.weight(1f))
            Surface(
                color = Panel2,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "PRO",
                    color = Gold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(
                        horizontal = 13.dp,
                        vertical = 8.dp
                    )
                )
            }
        }
    }
}

@Composable
fun SectionTitle(title: String, subtitle: String = "") {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            title,
            color = White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
        if (subtitle.isNotBlank()) {
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
fun Home(
    jobs: List<Job>,
    newJob: () -> Unit,
    openJobs: () -> Unit,
    openAI: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 22.dp,
            bottom = 25.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            BrandHeader()
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "COMMAND CENTRE",
                        color = Gold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        "Your operations.",
                        color = White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Surface(
                    color = Panel,
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Row(
                        Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .background(Green, RoundedCornerShape(50.dp))
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("LOCAL", color = Muted, fontSize = 10.sp)
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                ),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Panel)
                        .padding(21.dp)
                ) {
                    Text(
                        "GENLOG PRO",
                        color = Gold,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "One workspace. Every service operation.",
                        color = White,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = newJob,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(55.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = Dark
                        )
                    ) {
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "CREATE NEW JOB",
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        "FIELD SERVICE MANAGEMENT",
                        color = Muted,
                        fontSize = 9.sp,
                        letterSpacing = 2.sp
                    )
                }
            }
        }

        item {
            SectionTitle("OPERATIONS OVERVIEW", "Your service activity")
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                StatCard(
                    "TOTAL",
                    jobs.size.toString(),
                    Icons.Default.Assessment,
                    Modifier.weight(1f)
                )
                StatCard(
                    "ACTIVE",
                    jobs.count { it.status != "Completed" }.toString(),
                    Icons.Default.Timelapse,
                    Modifier.weight(1f)
                )
                StatCard(
                    "DONE",
                    jobs.count { it.status == "Completed" }.toString(),
                    Icons.Default.CheckCircle,
                    Modifier.weight(1f)
                )
            }
        }

        item {
            SectionTitle("WORKSPACE", "Access your tools")
        }

        item {
            WorkspaceCard(
                "Job management",
                "Create, track and manage service work",
                Icons.Default.Work,
                "01",
                openJobs
            )
        }

        item {
            WorkspaceCard(
                "NEXUS intelligence",
                "Technical troubleshooting workspace",
                Icons.Default.Psychology,
                "02",
                openAI
            )
        }

        item {
            WorkspaceCard(
                "Service records",
                "Review your saved job history",
                Icons.Default.Article,
                "03",
                openJobs
            )
        }

        item {
            SectionTitle("RECENT ACTIVITY", "Latest service records")
        }

        if (jobs.isEmpty()) {
            item {
                EmptyState(
                    "No activity yet",
                    "Create your first job to start building your service history."
                )
            }
        } else {
            items(jobs.take(3), key = { it.id }) { job ->
                JobCard(job) {}
            }
        }

        item {
            Text(
                "GENLOG PRO  •  FIELD SERVICE INTELLIGENCE",
                color = Muted,
                fontSize = 9.sp,
                letterSpacing = 1.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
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
        modifier = modifier.height(112.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, null, tint = Gold, modifier = Modifier.size(19.dp))
            Text(
                count,
                color = White,
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                label,
                color = Muted,
                fontSize = 9.sp,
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
        modifier = Modifier
            .fillMaxWidth()
            .clickable { action() },
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Row(
            Modifier.padding(17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Panel2,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    icon,
                    null,
                    tint = Gold,
                    modifier = Modifier
                        .padding(13.dp)
                        .size(25.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }
            Text(number, color = Gold, fontSize = 11.sp)
            Spacer(Modifier.width(5.dp))
            Icon(
                Icons.Default.ChevronRight,
                null,
                tint = Muted
            )
        }
    }
}

@Composable
fun EmptyState(title: String, subtitle: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.Inventory2,
                null,
                tint = Gold,
                modifier = Modifier.size(30.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(title, color = White, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text(
                subtitle,
                color = Muted,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun JobCard(job: Job, action: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { action() },
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    job.title,
                    color = White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(job.status)
            }
            Spacer(Modifier.height(7.dp))
            Text(
                job.customer.ifBlank { "No customer specified" },
                color = Muted,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(5.dp))
            Text(
                "${job.equipment}  •  ${job.date}",
                color = Muted,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val color = if (status == "Completed") Green else Gold
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(50.dp)
    ) {
        Text(
            status.uppercase(),
            color = color,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun PageHeader(title: String, subtitle: String, back: (() -> Unit)? = null) {
    Column {
        if (back != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = back) {
                    Icon(Icons.Default.ArrowBack, null, tint = White)
                }
                Text(title, color = Gold, fontWeight = FontWeight.Bold)
            }
        } else {
            Text(
                title,
                color = Gold,
                fontSize = 25.sp,
                fontWeight = FontWeight.Black
            )
        }
        Text(subtitle, color = Muted, fontSize = 11.sp)
        Spacer(Modifier.height(15.dp))
    }
}

@Composable
fun JobList(
    jobs: List<Job>,
    search: String,
    onSearch: (String) -> Unit,
    newJob: () -> Unit,
    openJob: (Job) -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = jobs.filter {
        "${it.title} ${it.customer} ${it.equipment}"
            .contains(search, true)
    }

    Column(
        modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
            .padding(top = 20.dp)
    ) {
        PageHeader("JOB REGISTER", "SERVICE OPERATIONS")

        OutlinedTextField(
            value = search,
            onValueChange = onSearch,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search service records") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = newJob,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Gold,
                contentColor = Dark
            ),
            shape = RoundedCornerShape(13.dp)
        ) {
            Icon(Icons.Default.Add, null)
            Text("  CREATE SERVICE JOB", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(15.dp))

        if (filtered.isEmpty()) {
            EmptyState(
                "No service jobs found",
                "Create a job or change your search."
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 25.dp)
            ) {
                items(filtered, key = { it.id }) { job ->
                    JobCard(job) { openJob(job) }
                }
            }
        }
    }
}

@Composable
fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    multi: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        minLines = if (multi) 3 else 1,
        maxLines = if (multi) 5 else 1
    )
}

@Composable
fun JobForm(
    existing: Job?,
    back: () -> Unit,
    save: (Job) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var customer by remember { mutableStateOf(existing?.customer ?: "") }
    var equipment by remember { mutableStateOf(existing?.equipment ?: "") }
    var location by remember { mutableStateOf(existing?.location ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var parts by remember { mutableStateOf(existing?.parts ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }

    Column(Modifier.fillMaxSize().padding(18.dp)) {
        PageHeader("NEW SERVICE JOB", "CREATE A WORK RECORD", back)

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(11.dp),
            contentPadding = PaddingValues(bottom = 25.dp)
        ) {
            item { Field("Job title *", title, { title = it }) }
            item { Field("Customer / company", customer, { customer = it }) }
            item { Field("Equipment / asset", equipment, { equipment = it }) }
            item { Field("Work location", location, { location = it }) }
            item { Field("Project description", description, { description = it }, true) }
            item { Field("Parts and materials used", parts, { parts = it }, true) }
            item { Field("Technician notes", notes, { notes = it }, true) }

            item {
                Button(
                    onClick = {
                        val date = SimpleDateFormat(
                            "yyyy-MM-dd HH:mm",
                            Locale.getDefault()
                        ).format(Date())

                        save(
                            Job(
                                existing?.id ?: System.currentTimeMillis().toString(),
                                title.trim(),
                                customer,
                                equipment,
                                location,
                                description,
                                parts,
                                notes,
                                existing?.status ?: "Open",
                                existing?.date ?: date
                            )
                        )
                    },
                    enabled = title.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold,
                        contentColor = Dark
                    )
                ) {
                    Icon(Icons.Default.Save, null)
                    Text("  SAVE SERVICE JOB", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun JobDetails(
    job: Job,
    back: () -> Unit,
    save: (Job) -> Unit,
    delete: () -> Unit
) {
    var title by remember(job.id) { mutableStateOf(job.title) }
    var customer by remember(job.id) { mutableStateOf(job.customer) }
    var equipment by remember(job.id) { mutableStateOf(job.equipment) }
    var location by remember(job.id) { mutableStateOf(job.location) }
    var description by remember(job.id) { mutableStateOf(job.description) }
    var parts by remember(job.id) { mutableStateOf(job.parts) }
    var notes by remember(job.id) { mutableStateOf(job.notes) }
    var status by remember(job.id) { mutableStateOf(job.status) }
    var confirmDelete by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(18.dp)) {
        PageHeader("JOB DETAILS", "EDIT SERVICE RECORD", back)

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 25.dp)
        ) {
            item { Field("Job title", title, { title = it }) }
            item { Field("Customer", customer, { customer = it }) }
            item { Field("Equipment", equipment, { equipment = it }) }
            item { Field("Location", location, { location = it }) }
            item { Field("Description", description, { description = it }, true) }
            item { Field("Parts used", parts, { parts = it }, true) }
            item { Field("Technician notes", notes, { notes = it }, true) }

            item {
                Text("JOB STATUS", color = Gold, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("Open", "In Progress", "Completed").forEach {
                        FilterChip(
                            selected = status == it,
                            onClick = { status = it },
                            label = { Text(it, fontSize = 10.sp) }
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        save(
                            job.copy(
                                title = title,
                                customer = customer,
                                equipment = equipment,
                                location = location,
                                description = description,
                                parts = parts,
                                notes = notes,
                                status = status
                            )
                        )
                        back()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold,
                        contentColor = Dark
                    )
                ) {
                    Icon(Icons.Default.Save, null)
                    Text(" SAVE CHANGES")
                }
            }

            item {
                OutlinedButton(
                    onClick = { confirmDelete = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Delete, null)
                    Text(" DELETE JOB")
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete job?") },
            text = { Text("This permanently deletes this local record.") },
            confirmButton = {
                TextButton(onClick = delete) { Text("DELETE") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("CANCEL")
                }
            }
        )
    }
}

@Composable
fun Nexus(modifier: Modifier = Modifier) {
    var equipment by remember { mutableStateOf("") }
    var fault by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    Column(
        modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        PageHeader("NEXUS", "GENLOG TECHNICAL INTELLIGENCE")

        Card(
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Icon(
                    Icons.Default.Psychology,
                    null,
                    tint = Gold,
                    modifier = Modifier.size(35.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Technical assistant",
                    color = White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Describe equipment and reported symptoms.",
                    color = Muted,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Field("Equipment / make / model", equipment, { equipment = it })
        Spacer(Modifier.height(10.dp))
        Field("Fault code or symptoms", fault, { fault = it }, true)

        Spacer(Modifier.height(13.dp))

        Button(
            onClick = {
                result = if (fault.isBlank()) {
                    "Please enter the reported fault first."
                } else {
                    """
                    SAFETY-FIRST TROUBLESHOOTING CHECKLIST

                    EQUIPMENT:
                    ${equipment.ifBlank { "Not specified" }}

                    REPORTED FAULT:
                    $fault

                    1. Follow approved isolation and lockout procedures.
                    2. Confirm the exact make and model.
                    3. Record all alarms and fault codes.
                    4. Consult the manufacturer's service manual.
                    5. Take measurements using correctly rated equipment.
                    6. Compare results with manufacturer specifications.
                    7. Document findings before replacing components.

                    SAFETY:
                    Follow approved procedures and use qualified personnel.

                    NOTE:
                    This is a basic offline checklist, not an AI diagnosis.
                    """.trimIndent()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Gold,
                contentColor = Dark
            )
        ) {
            Text("GENERATE TROUBLESHOOTING CHECKLIST")
        }

        if (result.isNotBlank()) {
            Spacer(Modifier.height(15.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    result,
                    color = White,
                    modifier = Modifier.padding(17.dp),
                    lineHeight = 22.sp
                )
            }
        }
    }
}

@Composable
fun Reports(jobs: List<Job>, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
            .padding(top = 20.dp)
    ) {
        PageHeader("REPORT CENTRE", "SERVICE HISTORY AND RECORDS")

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("SAVED JOB PACKS", color = Gold, fontWeight = FontWeight.Bold)
            Text("${jobs.size} RECORDS", color = Muted, fontSize = 10.sp)
        }

        Spacer(Modifier.height(14.dp))

        if (jobs.isEmpty()) {
            EmptyState(
                "No reports available",
                "Saved service jobs will appear here."
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 25.dp)
            ) {
                items(jobs, key = { it.id }) { job ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(17.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    job.title,
                                    color = Gold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusBadge(job.status)
                            }

                            Spacer(Modifier.height(10.dp))
                            ReportLine("CUSTOMER", job.customer)
                            ReportLine("EQUIPMENT", job.equipment)
                            ReportLine("LOCATION", job.location)
                            ReportLine("DATE", job.date)

                            HorizontalDivider(
                                color = Panel2,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )

                            ReportLine("DESCRIPTION", job.description)
                            ReportLine("PARTS USED", job.parts)
                            ReportLine("NOTES", job.notes)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportLine(label: String, value: String) {
    if (value.isNotBlank()) {
        Column(Modifier.padding(vertical = 4.dp)) {
            Text(
                label,
                color = Gold,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(value, color = White, fontSize = 12.sp)
        }
    }
}



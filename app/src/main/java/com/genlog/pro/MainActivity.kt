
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

private val Dark = Color(0xFF101820)
private val Panel = Color(0xFF1C2935)
private val Gold = Color(0xFFFFB800)
private val White = Color(0xFFF5F7FA)
private val Muted = Color(0xFF9EABB7)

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
                o.getString("id"), o.getString("title"),
                o.optString("customer"), o.optString("equipment"),
                o.optString("location"), o.optString("description"),
                o.optString("parts"), o.optString("notes"),
                o.optString("status"), o.optString("date")
            )
        }
    } catch (_: Exception) { emptyList() }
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
    context.getSharedPreferences("genlog", 0).edit()
        .putString("jobs", array.toString()).apply()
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

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Gold,
        background = Dark,
        surface = Panel,
        onBackground = White,
        onSurface = White
    )) {
        Scaffold(
            containerColor = Dark,
            bottomBar = {
                if (page != "New Job" && page != "Job Details") {
                    NavigationBar(containerColor = Panel) {
                        listOf(
                            "Home" to Icons.Default.Home,
                            "Jobs" to Icons.Default.Work,
                            "NEXUS" to Icons.Default.Psychology,
                            "Reports" to Icons.Default.Article
                        ).forEach { (name, icon) ->
                            NavigationBarItem(
                                selected = page == name,
                                onClick = { page = name },
                                icon = { Icon(icon, null) },
                                label = { Text(name) },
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
                    jobs, { page = "New Job" },
                    { page = "Jobs" }, { page = "NEXUS" },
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
                                update(jobs.filterNot { it.id == selectedId })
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
fun Header(title: String, subtitle: String = "") {
    Text(title, color = Gold, fontSize = 27.sp,
        fontWeight = FontWeight.Black)
    Text(subtitle, color = Muted, fontSize = 11.sp)
    Spacer(Modifier.height(20.dp))
}

@Composable
fun Home(
    jobs: List<Job>,
    newJob: () -> Unit,
    openJobs: () -> Unit,
    openAI: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().padding(18.dp)) {
        Header("GENLOG", "FIELD SERVICE INTELLIGENCE")

        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.padding(20.dp)) {
                Text("GENLOG PRO", color = Gold,
                    fontWeight = FontWeight.Bold, fontSize = 21.sp)
                Text("Your field service workspace",
                    color = White)
                Spacer(Modifier.height(15.dp))
                Button(
                    onClick = newJob,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold,
                        contentColor = Dark
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, null)
                    Text(" CREATE NEW JOB")
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Stat("TOTAL", jobs.size, Modifier.weight(1f))
            Stat("OPEN", jobs.count { it.status != "Completed" },
                Modifier.weight(1f))
            Stat("DONE", jobs.count { it.status == "Completed" },
                Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))
        Text("WORKSPACE", color = Gold, fontWeight = FontWeight.Bold)

        MenuItem("Job register", "Manage service jobs",
            Icons.Default.Work, openJobs)

        MenuItem("NEXUS assistant", "Technical troubleshooting",
            Icons.Default.Psychology, openAI)

        MenuItem("Service records", "Review saved work",
            Icons.Default.Article, openJobs)
    }
}

@Composable
fun Stat(label: String, count: Int, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.padding(12.dp)) {
            Text("$count", color = Gold, fontSize = 25.sp,
                fontWeight = FontWeight.Bold)
            Text(label, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
fun MenuItem(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    action: () -> Unit
) {
    Card(
        Modifier.fillMaxWidth().padding(vertical = 5.dp)
            .clickable { action() },
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Row(Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Gold,
                modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = White,
                    fontWeight = FontWeight.Bold)
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Muted)
        }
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
    Column(modifier.fillMaxSize().padding(18.dp)) {
        Header("JOB REGISTER", "SERVICE HISTORY")

        OutlinedTextField(
            value = search,
            onValueChange = onSearch,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search jobs or customers") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = newJob,
            colors = ButtonDefaults.buttonColors(
                containerColor = Gold, contentColor = Dark
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, null)
            Text(" NEW SERVICE JOB")
        }

        Spacer(Modifier.height(12.dp))

        val filtered = jobs.filter {
            "${it.title} ${it.customer} ${it.equipment}"
                .contains(search, true)
        }

        if (filtered.isEmpty()) {
            Text("No jobs found. Create your first service job.",
                color = Muted)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered, key = { it.id }) { job ->
                    Card(
                        Modifier.fillMaxWidth().clickable {
                            openJob(job)
                        },
                        colors = CardDefaults.cardColors(
                            containerColor = Panel
                        )
                    ) {
                        Column(Modifier.padding(15.dp)) {
                            Text(job.title, color = Gold,
                                fontWeight = FontWeight.Bold)
                            Text(job.customer.ifBlank { "No customer" },
                                color = White)
                            Text(job.equipment, color = Muted)
                            Text("${job.status} • ${job.date}",
                                color = Muted, fontSize = 11.sp)
                        }
                    }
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = back) {
                Icon(Icons.Default.ArrowBack, null, tint = White)
            }
            Text("CREATE SERVICE JOB", color = Gold,
                fontWeight = FontWeight.Bold)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            "yyyy-MM-dd HH:mm", Locale.getDefault()
                        ).format(Date())

                        save(Job(
                            existing?.id ?: System.currentTimeMillis().toString(),
                            title.trim(), customer, equipment, location,
                            description, parts, notes,
                            existing?.status ?: "Open",
                            existing?.date ?: date
                        ))
                    },
                    enabled = title.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold, contentColor = Dark
                    )
                ) {
                    Icon(Icons.Default.Save, null)
                    Text(" SAVE JOB")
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = back) {
                Icon(Icons.Default.ArrowBack, null, tint = White)
            }
            Text("EDIT SERVICE JOB", color = Gold,
                fontWeight = FontWeight.Bold)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Field("Job title", title, { title = it }) }
            item { Field("Customer", customer, { customer = it }) }
            item { Field("Equipment", equipment, { equipment = it }) }
            item { Field("Location", location, { location = it }) }
            item { Field("Description", description, { description = it }, true) }
            item { Field("Parts used", parts, { parts = it }, true) }
            item { Field("Technician notes", notes, { notes = it }, true) }

            item {
                Text("JOB STATUS", color = Gold,
                    fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("Open", "In Progress", "Completed").forEach {
                        FilterChip(
                            selected = status == it,
                            onClick = { status = it },
                            label = { Text(it) }
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        save(job.copy(
                            title = title,
                            customer = customer,
                            equipment = equipment,
                            location = location,
                            description = description,
                            parts = parts,
                            notes = notes,
                            status = status
                        ))
                        back()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold, contentColor = Dark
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
            text = { Text("This will permanently delete this record from this device.") },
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

    Column(modifier.fillMaxSize().padding(18.dp)) {
        Header("GENLOG NEXUS", "TECHNICAL ASSISTANT")

        Text("Describe the equipment and reported fault.",
            color = Muted)

        Spacer(Modifier.height(15.dp))

        Field("Equipment / make / model", equipment, { equipment = it })
        Spacer(Modifier.height(10.dp))
        Field("Fault or alarm code", fault, { fault = it }, true)

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                result = if (fault.isBlank()) {
                    "Enter a fault or symptom first."
                } else {
                    """
                    SAFETY-FIRST CHECKLIST

                    Equipment: ${equipment.ifBlank { "Not specified" }}

                    Reported fault: $fault

                    1. Follow isolation and lock-out procedures.
                    2. Confirm the exact equipment model.
                    3. Record alarm and fault codes.
                    4. Consult the manufacturer's service manual.
                    5. Take correctly rated measurements.
                    6. Compare readings with manufacturer specifications.
                    7. Record findings before replacing components.

                    Always follow approved site procedures.
                    This is a basic checklist, not an AI diagnosis.
                    """.trimIndent()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Gold, contentColor = Dark
            )
        ) {
            Text("GENERATE CHECKLIST")
        }

        if (result.isNotBlank()) {
            Spacer(Modifier.height(15.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                Text(result, color = White,
                    modifier = Modifier.padding(16.dp))
            }
        }
    }
}

@Composable
fun Reports(jobs: List<Job>, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(18.dp)) {
        Header("SERVICE REPORTS", "SAVED JOB RECORDS")

        if (jobs.isEmpty()) {
            Text("No service records available yet.", color = Muted)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(jobs) { job ->
                    Card(colors = CardDefaults.cardColors(
                        containerColor = Panel
                    )) {
                        Column(Modifier.padding(15.dp)) {
                            Text(job.title, color = Gold,
                                fontWeight = FontWeight.Bold)
                            Text("Customer: ${job.customer}", color = White)
                            Text("Equipment: ${job.equipment}", color = White)
                            Text("Location: ${job.location}", color = White)
                            Text("Status: ${job.status}", color = White)
                            Text("Date: ${job.date}", color = Muted)
                            Text("Description: ${job.description}", color = White)
                            Text("Parts: ${job.parts}", color = White)
                            Text("Notes: ${job.notes}", color = White)
                        }
                    }
                }
            }
        }
    }
}



@Composable
fun BrandHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(color = Gold, shape = RoundedCornerShape(13.dp)) {
            Icon(
                Icons.Default.Bolt,
                contentDescription = "GENLOG",
                tint = Dark,
                modifier = Modifier.padding(10.dp).size(25.dp)
            )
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
                color = Gold,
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
                    color = Gold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Text(
                    "Command centre",
                    color = White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "Your field work, organised in one place.",
                    color = Muted,
                    fontSize = 12.sp
                )
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Panel2)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = Gold.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "GENLOG PRO",
                                color = Gold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.4.sp,
                                modifier = Modifier.padding(
                                    horizontal = 10.dp,
                                    vertical = 7.dp
                                )
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Icon(
                            Icons.Default.Bolt,
                            contentDescription = null,
                            tint = Gold,
                            modifier = Modifier.size(27.dp)
                        )
                    }

                    Spacer(Modifier.height(15.dp))

                    Text(
                        "THE FIELD.\nUNDER CONTROL.",
                        color = White,
                        fontSize = 26.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )

                    Spacer(Modifier.height(7.dp))

                    Text(
                        "Capture work. Track assets. Build a reliable service history.",
                        color = Muted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(Modifier.height(19.dp))

                    Button(
                        onClick = newJob,
                        modifier = Modifier.fillMaxWidth().height(53.dp),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = Dark
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "START A NEW JOB",
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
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
                "NEXUS assistant",
                "Structured technical troubleshooting",
                Icons.Default.Psychology,
                "02",
                openAI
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
                JobCard(job) { }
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
                tint = Gold,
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
                    tint = Gold,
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
                color = Gold,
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
                    tint = Gold,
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
        "In Progress" -> Gold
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
                        tint = Gold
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
                color = Gold,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}





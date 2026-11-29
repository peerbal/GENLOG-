
package com.genlog.pro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Dark = Color(0xFF101820)
private val Panel = Color(0xFF1C2935)
private val Gold = Color(0xFFFFB800)
private val White = Color(0xFFF5F7FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GenlogApp()
        }
    }
}

data class Feature(
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

@Composable
fun GenlogApp() {
    var selected by remember { mutableStateOf("Home") }

    val features = listOf(
        Feature("NEXUS AI", "Intelligent fault diagnosis", Icons.Default.Psychology),
        Feature("Job Cards", "Manage service jobs", Icons.Default.Assignment),
        Feature("Photo Analysis", "Inspect equipment", Icons.Default.CameraAlt),
        Feature("Documents", "Manuals and technical files", Icons.Default.Description),
        Feature("Reports", "Professional service reports", Icons.Default.Article),
        Feature("Generator Mode", "Generator diagnostics", Icons.Default.ElectricBolt),
        Feature("Maintenance", "Track maintenance", Icons.Default.Build),
        Feature("Customers", "Customer management", Icons.Default.People)
    )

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
                NavigationBar(containerColor = Panel) {
                    listOf(
                        "Home" to Icons.Default.Home,
                        "Jobs" to Icons.Default.Work,
                        "AI" to Icons.Default.Psychology,
                        "Reports" to Icons.Default.Article
                    ).forEach { (name, icon) ->
                        NavigationBarItem(
                            selected = selected == name,
                            onClick = { selected = name },
                            icon = { Icon(icon, contentDescription = name) },
                            label = { Text(name) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Dark)
                    .padding(padding)
                    .padding(18.dp)
            ) {
                Text(
                    "GENLOG",
                    color = Gold,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black
                )

                Text(
                    "FIELD SERVICE INTELLIGENCE",
                    color = White.copy(alpha = 0.65f),
                    fontSize = 11.sp,
                    letterSpacing = 2.sp
                )

                Spacer(Modifier.height(25.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Panel),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text(
                            "GENLOG NEXUS AI",
                            color = Gold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Your intelligent technical assistant is ready.",
                            color = White
                        )
                        Spacer(Modifier.height(15.dp))
                        Button(
                            onClick = { selected = "AI" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Gold,
                                contentColor = Dark
                            )
                        ) {
                            Text("OPEN NEXUS AI")
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    "TECHNICIAN TOOLBOX",
                    color = Gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                Spacer(Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(features) { feature ->
                        Card(
                            modifier = Modifier.height(135.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Panel
                            ),
                            shape = RoundedCornerShape(16.dp),
                            onClick = { selected = feature.title }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    feature.icon,
                                    contentDescription = feature.title,
                                    tint = Gold,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    feature.title,
                                    color = White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    feature.subtitle,
                                    color = White.copy(alpha = 0.6f),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

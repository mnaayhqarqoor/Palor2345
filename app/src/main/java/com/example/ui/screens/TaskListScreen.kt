package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Task
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TaskListScreen(
    viewModel: TaskViewModel,
    onNavigateToDetails: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val tasks by viewModel.tasks.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var selectedCategoryFilter by remember { mutableStateOf("الكل") }
    var showAddTaskDialog by remember { mutableStateOf(false) }

    // Navigation fallback if user logged out
    LaunchedEffect(currentUser) {
        if (currentUser == null) {
            onLogout()
        }
    }

    // Filter tasks based on priority categories or text strings
    val filteredTasks = remember(tasks, selectedCategoryFilter) {
        if (selectedCategoryFilter == "الكل") {
            tasks
        } else {
            tasks.filter { it.category == selectedCategoryFilter }
        }
    }

    // Calculate Completion Progress
    val progressStats = remember(tasks) {
        if (tasks.isEmpty()) 0f
        else tasks.count { it.isCompleted }.toFloat() / tasks.size.toFloat()
    }

    LiquidGlassBackground {
        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddTaskDialog = true },
                    containerColor = LiquidCyan,
                    contentColor = DeepMidnight,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.padding(bottom = 16.dp, end = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Task", modifier = Modifier.size(32.dp))
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                // Welcome Header Block
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(GlassCardBg)
                            .border(1.dp, GlassCardBorder, CircleShape)
                    ) {
                        Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Logout", tint = GlassAccentRed)
                    }

                    // Welcome Text (RTL Flow)
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "أهلاً بك، ${currentUser?.fullName ?: "المستخدم"}",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "لديك اليوم مَهام تتطلب الاهتمام",
                            color = GlassTextSub,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Completion Goal Stats Card (Ultra Glass UI)
                GlassyCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Progress Circle indicator (Glass Ring)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(85.dp)
                        ) {
                            CircularProgressIndicator(
                                progress = { progressStats },
                                strokeWidth = 8.dp,
                                color = LiquidCyan,
                                trackColor = GlassCardBg.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxSize()
                            )
                            Text(
                                text = "${(progressStats * 100).toInt()}%",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        // Progress descriptive text
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.weight(1f).padding(end = 16.dp)
                        ) {
                            Text(
                                text = "معدل إنجازك اليومي",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "أنجزت ${tasks.count { it.isCompleted }} من أصل ${tasks.size} مهام بنجاح",
                                color = GlassTextSub,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // horizontal custom categories filter
                val categories = listOf("الكل", "العمل", "شخصي", "عاجل", "صحة", "دراسة")
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    reverseLayout = true // support Arabic RTL flow beautifully
                ) {
                    items(categories) { category ->
                        val isSelected = category == selectedCategoryFilter
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) LiquidViolet else GlassCardBg.copy(alpha = 0.12f)
                                )
                                .border(
                                    width = 1.dp,
                                    brush = SolidColor(if (isSelected) LiquidCyan else GlassCardBorder),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedCategoryFilter = category }
                                .padding(vertical = 8.dp, horizontal = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = category,
                                color = if (isSelected) Color.White else GlassTextSub,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Tasks List
                if (filteredTasks.isEmpty()) {
                    // Empty Glass State Panel
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = "No Tasks",
                                tint = GlassTextSub.copy(alpha = 0.4f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "لا يوجد أي مهام مسجلة حالياً",
                                color = GlassTextSub,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "اضغط على زر الأضافة (+) بالأسفل لإضافة أولى مهامك",
                                color = GlassTextSub.copy(alpha = 0.6f),
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(filteredTasks, key = { it.id }) { task ->
                            TaskRowItem(
                                task = task,
                                onToggleComplete = { viewModel.toggleTaskCompletion(task) },
                                onClick = { onNavigateToDetails(task.id) }
                            )
                        }
                    }
                }
            }
        }

        // Add Task Glass Overlay Dialog
        if (showAddTaskDialog) {
            AddTaskOverlayDialog(
                onDismiss = { showAddTaskDialog = false },
                onAddTask = { title, desc, cat, priority, date ->
                    viewModel.addTask(title, desc, cat, date, priority)
                    showAddTaskDialog = false
                }
            )
        }
    }
}

@Composable
fun TaskRowItem(
    task: Task,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit
) {
    val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
    val dueDateStr = sdf.format(Date(task.dueDate))

    val priorityColor = when (task.priority) {
        "HIGH" -> GlassAccentRed
        "MEDIUM" -> GlassAccentBlue
        else -> GlassTextSub
    }
    val priorityText = when (task.priority) {
        "HIGH" -> "عاجل"
        "MEDIUM" -> "متوسط"
        else -> "عادي"
    }

    val glowColorAccent = when {
        task.isCompleted -> GlassAccentGreen
        task.priority == "HIGH" -> GlassAccentRed
        task.priority == "MEDIUM" -> GlassAccentBlue
        else -> LiquidCyan
    }

    GlassyCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        glowColor = glowColorAccent,
        borderBrush = Brush.linearGradient(
            colors = if (task.isCompleted) {
                listOf(GlassAccentGreen.copy(alpha = 0.5f), GlassAccentGreen.copy(alpha = 0.1f))
            } else {
                listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.04f))
            }
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            // Task text indicators (Title/Description)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = task.title,
                    color = if (task.isCompleted) GlassTextSub.copy(alpha = 0.5f) else Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    // Due Date
                    Text(
                        text = dueDateStr,
                        color = GlassTextSub.copy(alpha = 0.7f),
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = GlassTextSub.copy(alpha = 0.7f),
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))

                    // Priority Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(priorityColor.copy(alpha = 0.15f))
                            .border(1.dp, priorityColor.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = priorityText,
                            color = priorityColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Category Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(LiquidCyan.copy(alpha = 0.1f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = task.category,
                            color = LiquidCyan,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Completing checkbox (Glass Glowing)
            IconButton(
                onClick = onToggleComplete,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (task.isCompleted) GlassAccentGreen.copy(alpha = 0.15f)
                        else GlassCardBg.copy(alpha = 0.2f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (task.isCompleted) GlassAccentGreen else GlassCardBorder,
                        shape = CircleShape
                    )
            ) {
                if (task.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completed",
                        tint = GlassAccentGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddTaskOverlayDialog(
    onDismiss: () -> Unit,
    onAddTask: (title: String, desc: String, category: String, priority: String, dueDate: Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("العمل") }
    var priority by remember { mutableStateOf("LOW") }

    val categories = listOf("العمل", "شخصي", "عاجل", "صحة", "دراسة")
    val priorities = listOf("LOW", "MEDIUM", "HIGH")
    
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(GlassNavy)
                .border(1.dp, GlassCardBorder, RoundedCornerShape(28.dp))
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "إضافة مهمة جديدة",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(bottom = 18.dp)
                )

                // Title Input
                GlassyTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "اسم المهمة",
                    modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)
                )

                // Description Input
                GlassyTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = "التفاصيل والملاحظات",
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)
                )

                // Category selection row
                Text(
                    text = "مجموعة التصنيف",
                    color = GlassTextSub,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    reverseLayout = true
                ) {
                    items(categories) { cat ->
                        val isSel = cat == category
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) LiquidViolet else GlassCardBg)
                                .clickable { category = cat }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(cat, color = if (isSel) Color.White else GlassTextSub, fontSize = 11.sp)
                        }
                    }
                }

                // Priority Selection
                Text(
                    text = "مستوى الأهمية",
                    color = GlassTextSub,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    priorities.forEach { prio ->
                        val isSel = prio == priority
                        val bg = when (prio) {
                            "HIGH" -> GlassAccentRed
                            "MEDIUM" -> GlassAccentBlue
                            else -> GlassTextSub
                        }
                        val nameStr = when (prio) {
                            "HIGH" -> "قصوى"
                            "MEDIUM" -> "متوسطة"
                            else -> "عادية"
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) bg else GlassCardBg)
                                .clickable { priority = prio }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = nameStr,
                                color = if (isSel) Color.White else bg,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Buttons container
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassyButton(
                        text = "إلغاء",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        glowColor = GlassAccentRed
                    )
                    GlassyButton(
                        text = "حفظ",
                        onClick = {
                            if (title.isNotBlank()) {
                                onAddTask(title, desc, category, priority, System.currentTimeMillis())
                            }
                        },
                        modifier = Modifier.weight(1.5f),
                        enabled = title.isNotBlank()
                    )
                }
            }
        }
    }
}

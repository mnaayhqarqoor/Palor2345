package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Task
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TaskDetailScreen(
    taskId: Int,
    viewModel: TaskViewModel,
    onBack: () -> Unit
) {
    val selectedTask by viewModel.selectedTask.collectAsState()

    // Trigger Room database select
    LaunchedEffect(taskId) {
        viewModel.selectTask(taskId)
    }

    // Local states for editing support
    var isEditing by remember { mutableStateOf(false) }
    var editTitle by remember { mutableStateOf("") }
    var editDesc by remember { mutableStateOf("") }
    var editCategory by remember { mutableStateOf("") }
    var editPriority by remember { mutableStateOf("") }

    // Sync editing buffers whenever selectedTask changes
    LaunchedEffect(selectedTask) {
        selectedTask?.let {
            editTitle = it.title
            editDesc = it.description
            editCategory = it.category
            editPriority = it.priority
        }
    }

    val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())

    LiquidGlassBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.End
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Back button & header title bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Delete button
                selectedTask?.let { task ->
                    IconButton(
                        onClick = {
                            viewModel.deleteTask(task)
                            onBack()
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(GlassCardBg)
                            .border(1.dp, GlassCardBorder, CircleShape)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = GlassAccentRed)
                    }
                }

                Text(
                    text = "تفاصيل المهمة",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )

                // Back Icon
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(GlassCardBg)
                        .border(1.dp, GlassCardBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack, 
                        contentDescription = "Back", 
                        tint = LiquidCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (selectedTask == null) {
                // Loading indicator
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("جاري تحميل مواصفات المهمة...", color = GlassTextSub)
                }
            } else {
                val task = selectedTask!!

                // Card displaying current content
                GlassyCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (!isEditing) {
                        // Display Mode
                        Text(
                            text = task.title,
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Priority / Category line
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val pColor = when (task.priority) {
                                "HIGH" -> GlassAccentRed
                                "MEDIUM" -> GlassAccentBlue
                                else -> GlassTextSub
                            }
                            val pStr = when (task.priority) {
                                "HIGH" -> "أهمية قصوى"
                                "MEDIUM" -> "أهمية متوسطة"
                                else -> "أهمية عادية"
                            }

                            // Priority badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(pColor.copy(alpha = 0.15f))
                                    .border(1.dp, pColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(pStr, color = pColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            // Category Label
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(LiquidCyan.copy(alpha = 0.15f))
                                    .border(1.dp, LiquidCyan.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(task.category, color = LiquidCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Separator line
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(GlassCardBorder)
                                .padding(vertical = 12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Details label
                        Text(
                            text = "الملاحظات والتفاصيل:",
                            color = GlassTextSub,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        // Detailed description body
                        Text(
                            text = if (task.description.isBlank()) "لا يوجد أي تفاصيل مسجلة لهذه المهمة." else task.description,
                            color = if (task.description.isBlank()) GlassTextSub.copy(alpha = 0.5f) else Color.White,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            modifier = Modifier.padding(bottom = 20.dp)
                        )

                        // Creation Date
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "تاريخ الإضافة: ${sdf.format(Date(task.createdAt))}",
                                color = GlassTextSub.copy(alpha = 0.4f),
                                fontSize = 11.sp
                            )
                        }

                    } else {
                        // Editing Input Form
                        Text(
                            text = "تعديل المهمة",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        GlassyTextField(
                            value = editTitle,
                            onValueChange = { editTitle = it },
                            label = "اسم المهمة",
                            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)
                        )

                        GlassyTextField(
                            value = editDesc,
                            onValueChange = { editDesc = it },
                            label = "التفاصيل",
                            singleLine = false,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)
                        )

                        // Categories editor list
                        val categories = listOf("العمل", "شخصي", "عاجل", "صحة", "دراسة")
                        Text("مجموعة التصنيف", color = GlassTextSub, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
                        LazyRow(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            reverseLayout = true
                        ) {
                            items(categories) { cat ->
                                val isSel = cat == editCategory
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSel) LiquidViolet else GlassCardBg)
                                        .clickable { editCategory = cat }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(cat, color = if (isSel) Color.White else GlassTextSub, fontSize = 11.sp)
                                }
                            }
                        }

                        // Priorities editor
                        val priorities = listOf("LOW", "MEDIUM", "HIGH")
                        Text("مستوى الأهمية", color = GlassTextSub, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            priorities.forEach { prio ->
                                val isSel = prio == editPriority
                                val badge = when (prio) {
                                    "HIGH" -> GlassAccentRed
                                    "MEDIUM" -> GlassAccentBlue
                                    else -> GlassTextSub
                                }
                                val labelTxt = when (prio) {
                                    "HIGH" -> "قصوى"
                                    "MEDIUM" -> "متوسطة"
                                    else -> "عادية"
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSel) badge else GlassCardBg)
                                        .clickable { editPriority = prio }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(labelTxt, color = if (isSel) Color.White else badge, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action buttons below
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!isEditing) {
                        // Complete/Active Toggle
                        GlassyButton(
                            text = if (task.isCompleted) "إعادة تعيين كغير مكتملة" else "تعيين كمكتملة",
                            onClick = { viewModel.toggleTaskCompletion(task) },
                            modifier = Modifier.weight(1.5f),
                            glowColor = if (task.isCompleted) GlassAccentOrange else GlassAccentGreen
                        )
                        
                        // Edit Toggle
                        GlassyButton(
                            text = "تعديل",
                            onClick = { isEditing = true },
                            modifier = Modifier.weight(1f),
                            glowColor = LiquidCyan
                        )
                    } else {
                        // Cancel editing button
                        GlassyButton(
                            text = "إلغاء",
                            onClick = { isEditing = false },
                            modifier = Modifier.weight(1f),
                            glowColor = GlassAccentRed
                        )

                        // Save edits button
                        GlassyButton(
                            text = "حفظ التعديلات",
                            onClick = {
                                if (editTitle.isNotBlank()) {
                                    val updated = task.copy(
                                        title = editTitle,
                                        description = editDesc,
                                        category = editCategory,
                                        priority = editPriority
                                    )
                                    viewModel.updateTask(updated)
                                    isEditing = false
                                }
                            },
                            modifier = Modifier.weight(1.5f),
                            enabled = editTitle.isNotBlank()
                        )
                    }
                }
            }
        }
    }
}

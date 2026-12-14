package com.nothing.diary.ui.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nothing.diary.data.local.AttendanceStatus
import com.nothing.diary.data.local.StarostaStudent
import com.nothing.diary.ui.common.buildAttendanceShareText
import com.nothing.diary.ui.common.sharePlainText
import com.nothing.diary.ui.theme.NothingBlack
import com.nothing.diary.ui.theme.NothingBorder
import com.nothing.diary.ui.theme.NothingMuted
import com.nothing.diary.ui.theme.NothingRed
import com.nothing.diary.ui.theme.NothingSurface
import com.nothing.diary.ui.theme.NothingSurfaceElevated
import com.nothing.diary.ui.theme.NothingWhite
import java.time.LocalDate

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StarostaTabContent(
    students: List<StarostaStudent>,
    onSetStatus: (String, AttendanceStatus) -> Unit,
    onCycleStatus: (String) -> Unit,
    onAddStudents: (String) -> Unit,
    onRemoveStudent: (String) -> Unit,
    onMarkAllPresent: () -> Unit
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var deletingStudent by remember { mutableStateOf<StarostaStudent?>(null) }

    val presentCount = students.count { it.status == AttendanceStatus.PRESENT }
    val lateCount = students.count { it.status == AttendanceStatus.LATE }
    val absentCount = students.count { it.status == AttendanceStatus.ABSENT }
    val sickCount = students.count { it.status == AttendanceStatus.SICK }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                color = NothingWhite,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(NothingRed)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "СТАРОСТА // ЖУРНАЛ",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 1.4.sp,
                                color = NothingBlack.copy(alpha = 0.65f)
                            )
                        }
                        Surface(
                            color = NothingBlack,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    val text = buildAttendanceShareText(LocalDate.now(), students)
                                    sharePlainText(context, "Посещаемость", text)
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Поделиться отчётом",
                                    tint = NothingWhite,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "ОТЧЁТ",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = NothingWhite
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (students.isEmpty()) "СПИСОК ПУСТ" else "НА МЕСТЕ: $presentCount / ${students.size}",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = NothingBlack
                    )

                    if (students.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ОПОЗДАЛИ: $lateCount · НЕТ: $absentCount · БОЛЕЮТ: $sickCount",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = NothingBlack.copy(alpha = 0.65f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { showAddDialog = true },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NothingBlack,
                                contentColor = NothingWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "ДОБАВИТЬ",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }

                        if (students.isNotEmpty()) {
                            OutlinedButton(
                                onClick = onMarkAllPresent,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, NothingBlack.copy(alpha = 0.25f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = NothingBlack
                                ),
                                modifier = Modifier.height(42.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "ВСЕ БЫЛИ",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        if (students.isEmpty()) {
            item {
                Surface(
                    color = NothingSurface,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, NothingBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "ДОБАВЬ УЧЕНИКОВ",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            letterSpacing = 1.4.sp,
                            color = NothingWhite
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Список сохраняется локально на устройстве и не сбрасывается при обновлениях и синхронизации.",
                            fontSize = 12.sp,
                            color = NothingMuted
                        )
                    }
                }
            }
        } else {
            items(students, key = { it.id }) { student ->
                Surface(
                    color = NothingSurface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = when (student.status) {
                            AttendanceStatus.ABSENT, AttendanceStatus.SICK -> NothingRed.copy(alpha = 0.55f)
                            AttendanceStatus.LATE -> NothingWhite.copy(alpha = 0.35f)
                            AttendanceStatus.PRESENT -> NothingBorder
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .combinedClickable(
                            onClick = { onCycleStatus(student.id) },
                            onLongClick = { deletingStudent = student }
                        )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = student.name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = NothingWhite,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ЗАЖМИ — УДАЛИТЬ",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.sp,
                                color = NothingMuted.copy(alpha = 0.65f)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AttendanceStatus.entries.forEach { st ->
                                val selected = student.status == st
                                val chipBg = when {
                                    selected && (st == AttendanceStatus.ABSENT || st == AttendanceStatus.SICK) -> NothingRed
                                    selected -> NothingWhite
                                    else -> NothingSurfaceElevated
                                }
                                val chipText = when {
                                    selected && (st == AttendanceStatus.ABSENT || st == AttendanceStatus.SICK) -> Color.White
                                    selected -> NothingBlack
                                    else -> NothingMuted
                                }
                                Surface(
                                    color = chipBg,
                                    shape = RoundedCornerShape(10.dp),
                                    border = if (selected) null else BorderStroke(1.dp, NothingBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSetStatus(student.id, st) }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = st.shortLabel,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            color = chipText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddStudentsDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { raw ->
                onAddStudents(raw)
                showAddDialog = false
            }
        )
    }

    deletingStudent?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingStudent = null },
            containerColor = NothingSurface,
            titleContentColor = NothingWhite,
            textContentColor = NothingMuted,
            title = {
                Text(
                    text = "УДАЛИТЬ УЧЕНИКА?",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            },
            text = {
                Text(text = target.name, fontSize = 13.sp)
            },
            confirmButton = {
                TextButton(onClick = {
                    onRemoveStudent(target.id)
                    deletingStudent = null
                }) {
                    Text(
                        text = "УДАЛИТЬ",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = NothingRed
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingStudent = null }) {
                    Text(
                        text = "ОТМЕНА",
                        fontFamily = FontFamily.Monospace,
                        color = NothingMuted
                    )
                }
            }
        )
    }
}

@Composable
private fun AddStudentsDialog(
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NothingSurface,
        titleContentColor = NothingWhite,
        textContentColor = NothingMuted,
        title = {
            Text(
                text = "ДОБАВИТЬ В КЛАСС",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        },
        text = {
            Column {
                Text(
                    text = "Введи фамилию/имя или вставь сразу весь список (через запятую или с новой строки):",
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Иванов Иван\nПетрова Анна", fontSize = 13.sp) },
                    minLines = 3,
                    maxLines = 8,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = NothingWhite,
                        unfocusedTextColor = NothingWhite,
                        focusedBorderColor = NothingWhite,
                        unfocusedBorderColor = NothingBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onAdd(input) },
                enabled = input.isNotBlank()
            ) {
                Text(
                    text = "СОХРАНИТЬ",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = if (input.isNotBlank()) NothingWhite else NothingMuted
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "ОТМЕНА",
                    fontFamily = FontFamily.Monospace,
                    color = NothingMuted
                )
            }
        }
    )
}

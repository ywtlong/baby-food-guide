package com.babyfood.ui.screens.record

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.babyfood.data.model.FeedingRecord
import com.babyfood.ui.components.LoadingIndicator
import com.babyfood.ui.theme.Primary
import com.babyfood.util.DateUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordScreen(
    viewModel: RecordViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }
    var showAddRecordDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddRecordDialog = true },
                containerColor = Primary
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "添加记录",
                    tint = Color.White
                )
            }
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            LoadingIndicator()
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            DateSelector(
                selectedDate = uiState.selectedDate,
                onDateSelect = { viewModel.selectDate(it) },
                onCalendarClick = { showDatePicker = true }
            )

            if (uiState.selectedDateRecords.isEmpty()) {
                EmptyRecordsView()
            } else {
                RecordsList(
                    records = uiState.selectedDateRecords,
                    onDeleteRecord = { viewModel.deleteRecord(it) }
                )
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.parseDate(uiState.selectedDate)?.time
                ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                .format(Date(millis))
                            viewModel.selectDate(date)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("取消")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showAddRecordDialog) {
        AddRecordDialog(
            currentDate = uiState.selectedDate,
            onDismiss = { showAddRecordDialog = false },
            onConfirm = { record ->
                viewModel.addRecord(record)
                showAddRecordDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateSelector(
    selectedDate: String,
    onDateSelect: (String) -> Unit,
    onCalendarClick: () -> Unit
) {
    val calendar = Calendar.getInstance()
    val dates = (0..6).map { offset ->
        calendar.time = Date()
        calendar.add(Calendar.DAY_OF_MONTH, -3 + offset)
        calendar.time to SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
    }.also {
        calendar.time = Date()
        calendar.add(Calendar.DAY_OF_MONTH, -3)
    }

    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        Text(
            text = "喂养记录",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(dates) { (date, dateString) ->
                val isSelected = dateString == selectedDate
                val dayOfWeek = SimpleDateFormat("E", Locale.getDefault()).format(date)
                val dayOfMonth = SimpleDateFormat("d", Locale.getDefault()).format(date)

                FilterChip(
                    selected = isSelected,
                    onClick = { onDateSelect(dateString) },
                    label = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = dayOfWeek,
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = dayOfMonth,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun EmptyRecordsView() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "今日暂无喂养记录",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "点击 + 按钮添加记录",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RecordsList(
    records: List<FeedingRecord>,
    onDeleteRecord: (FeedingRecord) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(records) { record ->
            RecordCard(
                record = record,
                onDelete = { onDeleteRecord(record) }
            )
        }
    }
}

@Composable
private fun RecordCard(
    record: FeedingRecord,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = getReactionText(record.reaction),
                    style = MaterialTheme.typography.titleSmall
                )
                if (!record.notes.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = record.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!record.ingredientId.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "食材ID: ${record.ingredientId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "删除",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddRecordDialog(
    currentDate: String,
    onDismiss: () -> Unit,
    onConfirm: (FeedingRecord) -> Unit
) {
    var selectedReaction by remember { mutableStateOf("normal") }
    var notes by remember { mutableStateOf("") }

    val reactions = listOf("normal", "rash", "diarrhea", "vomiting", "other")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加喂养记录") },
        text = {
            Column {
                Text(
                    text = "日期: $currentDate",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "反应",
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(reactions) { reaction ->
                        FilterChip(
                            selected = selectedReaction == reaction,
                            onClick = { selectedReaction = reaction },
                            label = { Text(getReactionText(reaction)) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val record = FeedingRecord(
                        babyId = 1,
                        date = currentDate,
                        ingredientId = null,
                        recipeId = null,
                        reaction = selectedReaction,
                        reactionDetail = null,
                        photoPath = null,
                        notes = notes.ifBlank { null },
                        createdAt = System.currentTimeMillis()
                    )
                    onConfirm(record)
                }
            ) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

private fun getReactionText(reaction: String): String {
    return when (reaction) {
        "normal" -> "正常"
        "rash" -> "皮疹"
        "diarrhea" -> "腹泻"
        "vomiting" -> "呕吐"
        "other" -> "其他"
        else -> reaction
    }
}

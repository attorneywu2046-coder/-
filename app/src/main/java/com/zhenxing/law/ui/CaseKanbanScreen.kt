package com.zhenxing.law.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhenxing.law.model.*

@Composable
fun CaseKanbanScreen(
    cases: List<MaritimeCase>,
    onMoveStage: (caseId: String, nextStage: CaseStage) -> Unit
) {
    val groupedCases = remember(cases) { cases.groupBy { it.stage } }
    var selectedCase by remember { mutableStateOf<MaritimeCase?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F5F9))
    ) {
        Surface(color = Color(0xFF0F2942), shadowElevation = 4.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "上海市振兴律师事务所",
                    color = Color(0xFF93C5FD),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "海商海事案件阶段看板",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 顶部预警汇总条
        val urgentCount = cases.flatMap { it.cycleInfo.reminders }
            .count { it.alertLevel == AlertLevel.CRITICAL }
        val warningCount = cases.flatMap { it.cycleInfo.reminders }
            .count { it.alertLevel == AlertLevel.WARNING }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "案件总数：${cases.size}", fontSize = 12.sp, color = Color(0xFF334155))
            Text(
                text = "紧急预警：$urgentCount",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB91C1C)
            )
            Text(
                text = "临期提醒：$warningCount",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFD97706)
            )
        }

        LazyRow(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(CaseStage.values()) { stage ->
                val stageCases = groupedCases[stage].orEmpty()
                StageColumn(
                    stage = stage,
                    cases = stageCases,
                    onMoveStage = onMoveStage,
                    onCaseClick = { selectedCase = it }
                )
            }
        }
    }

    selectedCase?.let { item ->
        AlertDialog(
            onDismissRequest = { selectedCase = null },
            title = { Text(text = item.title, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "案号：${item.caseNo}", fontSize = 13.sp)
                    Text(text = "涉案船舶：${item.vesselName}", fontSize = 13.sp)
                    Text(text = "提单号：${item.billOfLading}", fontSize = 13.sp)
                    Text(text = "管辖机构：${item.court}", fontSize = 13.sp)
                    Text(text = "主办律师：${item.leadLawyer}", fontSize = 13.sp)
                    Text(text = "当前阶段：${item.stage.title}", fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    CaseCycleAndRemindersSection(cycleInfo = item.cycleInfo)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedCase = null }) {
                    Text("关闭")
                }
            }
        )
    }
}

@Composable
private fun StageColumn(
    stage: CaseStage,
    cases: List<MaritimeCase>,
    onMoveStage: (String, CaseStage) -> Unit,
    onCaseClick: (MaritimeCase) -> Unit
) {
    Surface(
        modifier = Modifier
            .width(296.dp)
            .fillMaxHeight(),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFE2E8F0)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(Color(stage.colorHex), RoundedCornerShape(5.dp))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stage.title,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = Color(0xFF0F172A)
                    )
                }
                Badge(containerColor = Color(stage.colorHex)) {
                    Text(text = "${cases.size}", color = Color.White)
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(cases, key = { it.id }) { item ->
                    CaseCard(
                        item = item,
                        onClick = { onCaseClick(item) },
                        onAdvance = {
                            val nextIndex = stage.ordinal + 1
                            if (nextIndex < CaseStage.values().size) {
                                onMoveStage(item.id, CaseStage.values()[nextIndex])
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CaseCard(
    item: MaritimeCase,
    onClick: () -> Unit,
    onAdvance: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = item.caseNo, fontSize = 11.sp, color = Color(0xFF64748B))
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = item.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = "船舶：${item.vesselName}", fontSize = 12.sp, color = Color(0xFF334155))
            Text(text = "机构：${item.court}", fontSize = 12.sp, color = Color(0xFF334155))
            Text(text = "主办：${item.leadLawyer}", fontSize = 12.sp, color = Color(0xFF334155))

            CaseCycleAndRemindersSection(cycleInfo = item.cycleInfo)

            if (item.stage != CaseStage.ARCHIVED) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onAdvance,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(text = "推进阶段 →", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CaseCycleAndRemindersSection(cycleInfo: CaseCycleInfo) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "案件周期：${cycleInfo.elapsedDays}/${cycleInfo.totalDays}天",
                fontSize = 11.sp,
                color = Color(0xFF475569)
            )
            Text(
                text = "${(cycleInfo.progress * 100).toInt()}%",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F2942)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { cycleInfo.progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = Color(0xFF0F2942),
            trackColor = Color(0xFFCBD5E1)
        )
        Spacer(modifier = Modifier.height(8.dp))
        cycleInfo.reminders
            .sortedBy { it.daysLeft }
            .forEach { reminder ->
                ReminderTagRow(reminder = reminder)
                Spacer(modifier = Modifier.height(4.dp))
            }
    }
}

@Composable
private fun ReminderTagRow(reminder: CaseReminder) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = reminder.alertLevel.color.copy(alpha = 0.1f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(reminder.type.badgeColor), RoundedCornerShape(4.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = reminder.type.label,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = reminder.title,
                    fontSize = 11.sp,
                    color = Color(0xFF0F172A),
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (reminder.daysLeft >= 0) "剩${reminder.daysLeft}天" else "逾期${-reminder.daysLeft}天",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = reminder.alertLevel.color
            )
        }
    }
}

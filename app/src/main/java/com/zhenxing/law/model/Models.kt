package com.zhenxing.law.model

import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class CaseStage(val title: String, val colorHex: Long) {
    INTAKE("收案与利冲", 0xFF1E3A8A),
    ARREST_PRESERVATION("海事保全/扣船", 0xFFB91C1C),
    FILING("立案/提交仲裁", 0xFF0369A1),
    TRIAL("举证与开庭", 0xFFD97706),
    JUDGMENT("裁决/结案", 0xFF0F766E),
    ARCHIVED("归档与执行", 0xFF475569)
}

enum class ReminderType(val label: String, val badgeColor: Long) {
    TRIAL_DEADLINE("审限", 0xFF0369A1),
    HEARING("开庭", 0xFFD97706),
    PRESERVATION_RENEWAL("保全续封", 0xFFB91C1C)
}

enum class AlertLevel(val color: Color) {
    NORMAL(Color(0xFF0F766E)),
    WARNING(Color(0xFFD97706)),
    CRITICAL(Color(0xFFB91C1C))
}

data class CaseReminder(
    val id: String,
    val caseId: String,
    val type: ReminderType,
    val title: String,
    val targetDate: LocalDate,
    val remark: String = ""
) {
    val daysLeft: Long
        get() = ChronoUnit.DAYS.between(LocalDate.now(), targetDate)

    val alertLevel: AlertLevel
        get() = when (type) {
            ReminderType.PRESERVATION_RENEWAL -> when {
                daysLeft <= 15 -> AlertLevel.CRITICAL
                daysLeft <= 30 -> AlertLevel.WARNING
                else -> AlertLevel.NORMAL
            }
            ReminderType.TRIAL_DEADLINE -> when {
                daysLeft <= 7 -> AlertLevel.CRITICAL
                daysLeft <= 15 -> AlertLevel.WARNING
                else -> AlertLevel.NORMAL
            }
            ReminderType.HEARING -> when {
                daysLeft <= 3 -> AlertLevel.CRITICAL
                daysLeft <= 7 -> AlertLevel.WARNING
                else -> AlertLevel.NORMAL
            }
        }
}

data class CaseCycleInfo(
    val startDate: LocalDate,
    val expectedEndDate: LocalDate,
    val reminders: List<CaseReminder>
) {
    val totalDays: Long
        get() = ChronoUnit.DAYS.between(startDate, expectedEndDate).coerceAtLeast(1)

    val elapsedDays: Long
        get() = ChronoUnit.DAYS.between(startDate, LocalDate.now()).coerceIn(0, totalDays)

    val progress: Float
        get() = (elapsedDays.toFloat() / totalDays.toFloat()).coerceIn(0f, 1f)
}

data class MaritimeCase(
    val id: String,
    val caseNo: String,
    val title: String,
    val vesselName: String,
    val billOfLading: String,
    val court: String,
    val leadLawyer: String,
    val stage: CaseStage,
    val cycleInfo: CaseCycleInfo
)

object SampleData {
    fun initialCases(): List<MaritimeCase> {
        val today = LocalDate.now()
        return listOf(
            MaritimeCase(
                id = "c1",
                caseNo = "(2026)沪72民初1024号",
                title = "海上货物运输合同纠纷",
                vesselName = "M/V ZHENGXING STAR",
                billOfLading = "BL-SHA-20260889",
                court = "上海海事法院",
                leadLawyer = "张律师",
                stage = CaseStage.ARREST_PRESERVATION,
                cycleInfo = CaseCycleInfo(
                    startDate = today.minusDays(22),
                    expectedEndDate = today.plusDays(158),
                    reminders = listOf(
                        CaseReminder("r1", "c1", ReminderType.PRESERVATION_RENEWAL, "扣船担保30天续封", today.plusDays(8)),
                        CaseReminder("r2", "c1", ReminderType.TRIAL_DEADLINE, "一审法定审限", today.plusDays(158))
                    )
                )
            ),
            MaritimeCase(
                id = "c2",
                caseNo = "(2026)沪72民初0815号",
                title = "船舶碰撞损害责任纠纷",
                vesselName = "M/V NORTH BUND",
                billOfLading = "不适用",
                court = "上海海事法院",
                leadLawyer = "李律师",
                stage = CaseStage.TRIAL,
                cycleInfo = CaseCycleInfo(
                    startDate = today.minusDays(95),
                    expectedEndDate = today.plusDays(85),
                    reminders = listOf(
                        CaseReminder("r3", "c2", ReminderType.HEARING, "第二次开庭质证", today.plusDays(3)),
                        CaseReminder("r4", "c2", ReminderType.TRIAL_DEADLINE, "举证期/审限预警", today.plusDays(14))
                    )
                )
            ),
            MaritimeCase(
                id = "c3",
                caseNo = "CMAC-2026-SH-039",
                title = "期租合同租金追索仲裁",
                vesselName = "M/V PACIFIC HARBOR",
                billOfLading = "N/A (Charter Party)",
                court = "中国海事仲裁委员会(上海)",
                leadLawyer = "王律师",
                stage = CaseStage.FILING,
                cycleInfo = CaseCycleInfo(
                    startDate = today.minusDays(15),
                    expectedEndDate = today.plusDays(165),
                    reminders = listOf(
                        CaseReminder("r5", "c3", ReminderType.PRESERVATION_RENEWAL, "银行账户冻结续封", today.plusDays(28))
                    )
                )
            ),
            MaritimeCase(
                id = "c4",
                caseNo = "(2026)沪72收案012",
                title = "海上保险代位求偿",
                vesselName = "M/V EAST VOYAGER",
                billOfLading = "BL-NGB-20261102",
                court = "待定（拟北外滩调解）",
                leadLawyer = "陈律师",
                stage = CaseStage.INTAKE,
                cycleInfo = CaseCycleInfo(
                    startDate = today.minusDays(3),
                    expectedEndDate = today.plusDays(177),
                    reminders = listOf(
                        CaseReminder("r6", "c4", ReminderType.TRIAL_DEADLINE, "1年诉讼时效核查", today.plusDays(45))
                    )
                )
            )
        )
    }
}

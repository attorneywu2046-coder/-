package com.zhenxing.law

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.zhenxing.law.model.SampleData
import com.zhenxing.law.ui.CaseKanbanScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var cases by remember { mutableStateOf(SampleData.initialCases()) }
                CaseKanbanScreen(
                    cases = cases,
                    onMoveStage = { caseId, nextStage ->
                        cases = cases.map { item ->
                            if (item.id == caseId) item.copy(stage = nextStage) else item
                        }
                    }
                )
            }
        }
    }
}

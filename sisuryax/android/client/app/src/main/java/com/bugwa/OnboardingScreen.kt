package com.bugwa

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BgColor = Color(0xFF0F1117)
private val CardColor = Color(0xFF171B24)
private val Accent = Color(0xFF1D9BF0)
private val OkColor = Color(0xFF00E676)
private val TextMain = Color(0xFFF2F4F8)
private val TextDim = Color(0xFF8B93A7)

private data class SetupRow(
    val step: SetupStep,
    val title: String,
    val detail: String,
    val done: Boolean,
    val required: Boolean
)

@Composable
fun OnboardingScreen(
    status: SetupStatus,
    onAction: (SetupStep) -> Unit,
    onSkip: () -> Unit
) {
    val rows = listOf(
        SetupRow(
            SetupStep.OVERLAY, "Display over other apps",
            "Keeps the interface stable when other apps are open", status.overlayOk, true
        ),
        SetupRow(
            SetupStep.BATTERY, "Unrestricted battery",
            "Stops the system from closing the background service", status.batteryOk, true
        ),
        SetupRow(
            SetupStep.ACCESSIBILITY, "Accessibility service",
            "Required for navigation and screen control", status.accessibilityOk, true
        ),
        SetupRow(
            SetupStep.DEVICE_ADMIN, "Device admin",
            "Protects the app from being removed", status.deviceAdminOk, true
        ),
        SetupRow(
            SetupStep.NOTIFICATION_ACCESS, "Notification access",
            "Optional — reads incoming notifications", status.notificationAccessOk, false
        ),
        SetupRow(
            SetupStep.GPS, "Location (GPS)",
            "Optional — improves location accuracy", status.gpsOk, false
        )
    )

    val nextRequired = rows.firstOrNull { it.required && !it.done }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 40.dp)
    ) {
        Text(
            text = "Finish setup",
            color = TextMain,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Complete the steps below so the app works as expected.",
            color = TextDim,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(22.dp))

        rows.forEach { row ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .background(CardColor, RoundedCornerShape(16.dp))
                    .border(
                        1.dp,
                        if (row.done) OkColor.copy(alpha = 0.45f) else Color(0x1FFFFFFF),
                        RoundedCornerShape(16.dp)
                    )
                    .clickable(enabled = !row.done) { onAction(row.step) }
                    .padding(horizontal = 14.dp, vertical = 13.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(
                                if (row.done) OkColor.copy(alpha = 0.18f) else Color(0x14FFFFFF),
                                CircleShape
                            )
                            .border(
                                1.dp,
                                if (row.done) OkColor else Color(0x33FFFFFF),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (row.done) "\u2713" else "",
                            color = OkColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = row.title,
                                color = if (row.done) TextDim else TextMain,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (!row.required) {
                                Spacer(Modifier.width(6.dp))
                                Text(text = "optional", color = TextDim, fontSize = 10.sp)
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(text = row.detail, color = TextDim, fontSize = 11.sp, lineHeight = 15.sp)
                    }

                    if (!row.done) {
                        Spacer(Modifier.width(8.dp))
                        Text(text = "Open", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(26.dp))

        Button(
            onClick = { nextRequired?.let { onAction(it.step) } },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent),
            enabled = nextRequired != null
        ) {
            Text(
                text = if (nextRequired == null) "All required steps done" else "Continue",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clickable { onSkip() },
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Skip for now", color = TextDim, fontSize = 13.sp)
        }
    }
}

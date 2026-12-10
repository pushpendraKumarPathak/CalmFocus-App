package com.pushpendra.calmfocus

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.presagetech.smartspectra.SmartSpectraView
import com.presagetech.smartspectra.SmartSpectraSdk

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val requestPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean -> }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }

        val sdk = SmartSpectraSdk.getInstance()
        sdk.setApiKey("YiP8u8d8OO6QntKziTVYraVeNmBy83Th23aNWwnY")

        setContent {
            CalmFocusScreen(sdk)
        }
    }
}

@Composable
fun CalmFocusScreen(sdk: SmartSpectraSdk) {
    var pulseRate by remember { mutableStateOf("--") }
    var breathingRate by remember { mutableStateOf("--") }
    var statusMessage by remember { mutableStateOf("कैमरे के सामने अपना चेहरा रखें") }

    LaunchedEffect(Unit) {
        sdk.setMetricsBufferObserver { metricsBuffer ->
            val pulse = metricsBuffer.pulse.rateList.lastOrNull()?.value
            val breath = metricsBuffer.breathing.rateList.lastOrNull()?.value

            if (pulse != null && pulse > 0) {
                pulseRate = "${pulse.toInt()} BPM"
                statusMessage = when {
                    pulse > 95 -> "तनाव अधिक है: कृपया 3 गहरी सांसें लें"
                    pulse in 60.0..95.0 -> "आपका मन शांत और एकाग्र है"
                    else -> "बहुत शांत अवस्था"
                }
            }
            if (breath != null && breath > 0) {
                breathingRate = "${breath.toInt()} / मिनट"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "CalmFocus - शांत मन",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            androidx.compose.ui.viewinterop.AndroidView(
                factory = { context -> SmartSpectraView(context) },
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            MetricBox(title = "धड़कन (Pulse)", value = pulseRate, color = Color(0xFF38BDF8))
            MetricBox(title = "सांस (Breathing)", value = breathingRate, color = Color(0xFF34D399))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = statusMessage,
                color = Color(0xFFFBBF24),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
fun MetricBox(title: String, value: String, color: Color) {
    Card(
        modifier = Modifier.width(160.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, color = Color.LightGray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = value, color = color, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

package com.example.networkdetailsapp

import android.Manifest
import android.content.Context
import android.os.Bundle
import android.telephony.TelephonyManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.networkdetailsapp.ui.theme.NetworkDetailsAppTheme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

// Step 0: Fix Experimental API warnings by opting in
@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // [cite: 189]
        setContent {
            NetworkDetailsAppTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = { Header() },
                    bottomBar = { Footer() }
                ) { innerPadding ->
                    TelephonyApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// BITS Pilani Inspired Colors
val BitsBlue = Color(0xFF003366)
val BitsGold = Color(0xFFFFCC00)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Header() {
    CenterAlignedTopAppBar(
        title = {
            Text("SDPD CS 14", color = Color.White, fontWeight = FontWeight.Bold) // [cite: 5]
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = BitsBlue
        )
    )
}

@Composable
fun Footer() {
    BottomAppBar(
        containerColor = BitsBlue,
        contentColor = Color.White
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Powered By SDPD Faculty Team", fontSize = 12.sp) // [cite: 7]
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun TelephonyApp(modifier: Modifier = Modifier) {
    // Step 3: Request Permission (Compose) [cite: 191]
    // Track permission state [cite: 195, 196]
    val permissionState = rememberPermissionState(Manifest.permission.READ_PHONE_STATE)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (permissionState.status.isGranted) {
            // If permission granted -> show data [cite: 199, 201]
            TelephonyDetailsCard()
        } else {
            // Ask user for permission [cite: 203, 204]
            Text("Permission is required to read telephony information.", modifier = Modifier.padding(16.dp)) // [cite: 184]
            Button(
                onClick = { permissionState.launchPermissionRequest() }, // [cite: 205]
                colors = ButtonDefaults.buttonColors(containerColor = BitsBlue)
            ) {
                Text("Grant Permission", color = BitsGold) // [cite: 207]
            }
        }
    }
}

@Composable
fun TelephonyDetailsCard() {
    val context = LocalContext.current

    // Step 4: Read Telephony Data [cite: 211]
    // Get TelephonyManager [cite: 215, 216, 217]
    val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

    // Read values [cite: 218]
    val networkCountry = tm.networkCountryIso.uppercase() // [cite: 219]
    val simCountry = tm.simCountryIso.uppercase() // [cite: 220]
    val isRoaming = tm.isNetworkRoaming // [cite: 221]

    // Determine Phone Type [cite: 222]
    val networkType = when (tm.phoneType) {
        TelephonyManager.PHONE_TYPE_GSM -> "GSM" // [cite: 223]
        TelephonyManager.PHONE_TYPE_CDMA -> "CDMA" // [cite: 224]
        else -> "Unknown" // [cite: 225]
    }

    // Step 5: Display Data (Compose UI) [cite: 228]
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4F8)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Network Information", color = BitsBlue, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 2.dp, color = BitsGold)

            DetailRow("Network", networkCountry) // [cite: 231]
            DetailRow("SIM", simCountry) // [cite: 232]
            DetailRow("Type", networkType) // [cite: 233]
            DetailRow("Roaming", isRoaming.toString()) // [cite: 234]
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontWeight = FontWeight.Medium, color = Color.Gray)
        Text(text = value, fontWeight = FontWeight.Bold, color = BitsBlue)
    }
}
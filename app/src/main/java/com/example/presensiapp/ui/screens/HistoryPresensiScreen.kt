package com.example.presensiapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.presensiapp.model.Presensi
import com.example.presensiapp.ui.viewmodel.HistoryPresensiViewModel
import compose.icons.FeatherIcons
import compose.icons.feathericons.LogIn
import compose.icons.feathericons.LogOut
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// Color Palette
val DarkBg = Color(0xFF131822)
val CardBg = Color(0xFF1D2432)
val TextGray = Color(0xFF8E94A3)
val PrimaryBlue = Color(0xFF2B65F5)
val DividerColor = Color(0xFF262E3D)

// Status Colors
val PresentText = Color(0xFF4CAF50)
val PresentBg = PresentText.copy(alpha = 0.1f)
val LateText = Color(0xFFFFC107)
val LateBg = LateText.copy(alpha = 0.1f)
val LeaveText = Color(0xFF9C27B0)
val LeaveBg = LeaveText.copy(alpha = 0.1f)
val AbsentText = Color(0xFFF44336)
val AbsentBg = AbsentText.copy(alpha = 0.1f)
val DateBadgeBg = Color(0xFF1E2640)

// Extension functions untuk konversi tanggal
fun String.getDayOfWeek(): String {
    return try {
        val date = LocalDate.parse(this)
        date.format(DateTimeFormatter.ofPattern("EEE", Locale("id", "ID"))).uppercase()
    } catch (e: Exception) {
        "--"
    }
}

fun String.getDateNumber(): String {
    return try {
        val date = LocalDate.parse(this)
        date.dayOfMonth.toString()
    } catch (e: Exception) {
        "--"
    }
}

fun String.getFullDate(): String {
    return try {
        val date = LocalDate.parse(this)
        date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale("id", "ID")))
    } catch (e: Exception) {
        this
    }
}

@Composable
fun HistoryItem(record: Presensi) {
    val isPresent = record.jam_masuk?.isNotBlank() == true && record.jam_pulang?.isNotBlank() == true
    val statusText = if (isPresent) "Hadir" else "Tidak Hadir"
    val statusColor = if (isPresent) PresentText else AbsentText
    val statusBg = if (isPresent) PresentBg else AbsentBg

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Date Badge (Kiri)
        Column(
            modifier = Modifier
                .background(DateBadgeBg, RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = record.tanggal.getDayOfWeek(),
                color = PrimaryBlue,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = record.tanggal.getDateNumber(),
                color = PrimaryBlue,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // 2. Detail & Waktu (Kanan)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            // Baris Atas: Tanggal dan Status Badge sejajar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = record.tanggal.getFullDate(),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                // 3. Status Badge (Kanan Atas)
                Surface(
                    color = statusBg,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = statusText,
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Baris Bawah: Jam Masuk dan Jam Pulang
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Ikon Jam Masuk
                Icon(
                    imageVector = FeatherIcons.LogIn,
                    contentDescription = "Check In",
                    tint = TextGray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                if (record.jam_masuk?.isNotBlank() == true) {
                    Text(text = record.jam_masuk, color = TextGray, fontSize = 15.sp)
                } else {
                    Text(text = "-", color = TextGray, fontSize = 15.sp)
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Ikon Jam Pulang
                Icon(
                    imageVector = FeatherIcons.LogOut,
                    contentDescription = "Check Out",
                    tint = TextGray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                if (record.jam_pulang?.isNotBlank() == true) {
                    Text(text = record.jam_pulang, color = TextGray, fontSize = 15.sp)
                } else {
                    Text(text = "-", color = TextGray, fontSize = 15.sp)
                }
            }

        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryPresensiScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: HistoryPresensiViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadHistoryPresensi()
    }

    Scaffold(
        containerColor = DarkBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "History Presensi",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Left
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onNavigateBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                // Spacer kosong agar Title tetap di tengah
                actions = {
                    Spacer(modifier = Modifier.width(48.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBg)
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = PrimaryBlue
                    )
                }
                uiState.errorMessage != null -> {
                    Text(
                        text = uiState.errorMessage ?: "Terjadi kesalahan",
                        color = Color.Red,
                        modifier = Modifier.align(Alignment.Center).padding(16.dp)
                    )
                }
                uiState.records.isEmpty() -> {
                    Text(
                        text = "Belum ada riwayat presensi",
                        color = TextGray,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(uiState.records) { record ->
                            HistoryItem(record)
                            HorizontalDivider(color = DividerColor, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HistoryPresensiScreenPreview() {
    HistoryPresensiScreen()
}
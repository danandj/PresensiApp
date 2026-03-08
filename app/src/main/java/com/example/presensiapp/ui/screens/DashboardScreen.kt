package com.example.presensiapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presensiapp.viewmodel.DashboardViewModel
import com.example.presensiapp.ui.theme.DarkBg
import com.example.presensiapp.ui.theme.CardBg
import com.example.presensiapp.ui.theme.PrimaryBlue
import com.example.presensiapp.ui.theme.TextGray
import com.example.presensiapp.ui.theme.LightBlueIconBg
import com.example.presensiapp.ui.theme.WarningOrange
import com.example.presensiapp.ui.theme.WarningBg
import com.example.presensiapp.ui.theme.CardOutline
import compose.icons.FeatherIcons
import compose.icons.feathericons.LogIn
import compose.icons.feathericons.LogOut

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onPresensiMasukClick: () -> Unit,
    onPresensiPulangClick: () -> Unit,
    onProfileClick: () -> Unit,
    onInfoClick: () -> Unit,
    onHistory: () -> Unit,
    viewModel: DashboardViewModel
) {
    val state = viewModel.uiState.collectAsState().value

    Scaffold(
        containerColor = DarkBg,
        bottomBar = {
            BottomNavBar(
                onProfileClick = onProfileClick,
                onHistoryClick = onHistory
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            HeaderSection(
                state.namaLengkap,
                tanggal = state.tanggal,
                onInfoClick = onInfoClick
            )

            Spacer(modifier = Modifier.height(32.dp))
            TimeStatusCard(
                jam = state.jam,
                statusPresensi = state.sudahPresensi
            )

            Spacer(modifier = Modifier.height(24.dp))
            ActionButtonsRow(
                onPresensiMasukClick = onPresensiMasukClick,
                onPresensiPulangClick =  onPresensiPulangClick
            )

            Spacer(modifier = Modifier.height(32.dp))
            StatisticsSection(
                jumlahPresensi = state.jumlahPresensi
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun HeaderSection(
    namaLengkap: String,
    tanggal: String,
    onInfoClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CardOutline),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = "Profile", tint = PrimaryBlue)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = namaLengkap,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = tanggal,
                    color = TextGray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(CardBg),
            contentAlignment = Alignment.Center
        ) {
            IconButton(onClick = { onInfoClick() }) {
                Icon(Icons.Default.Info, contentDescription = "Info", tint = TextGray)
            }
        }
    }
}

@Composable
fun TimeStatusCard(
    jam: String,
    statusPresensi: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = jam,
                color = Color.White,
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Warning Pill
            Surface(
                color = WarningBg,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, WarningOrange.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "Warning",
                        tint = WarningOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (statusPresensi)
                            "Anda sudah presensi"
                        else
                            "Anda belum presensi",
                        color = WarningOrange,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun ActionButtonsRow(
    onPresensiMasukClick: () -> Unit,
    onPresensiPulangClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Check-In Button
        Card(
            modifier = Modifier
                .weight(1f)
                .height(160.dp),
            colors = CardDefaults.cardColors(containerColor = PrimaryBlue),
            shape = RoundedCornerShape(20.dp),
            onClick = { onPresensiMasukClick() }
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(LightBlueIconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        FeatherIcons.LogIn,
                        contentDescription = "Check-In",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Check-In",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Check-Out Button
        Card(
            modifier = Modifier
                .weight(1f)
                .height(160.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            shape = RoundedCornerShape(20.dp),
            onClick = { onPresensiPulangClick()  }
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(CardOutline),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        FeatherIcons.LogOut,
                        contentDescription = "Check-Out",
                        tint = TextGray,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Check-Out",
                    color = TextGray,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun StatisticsSection(
    jumlahPresensi : Int = 0
) {
    Column {
        Text(
            text = "STATISTIK PRESENSI",
            color = TextGray,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Main Progress Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(style = SpanStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)) {
                                append(jumlahPresensi.toString())
                            }
                            withStyle(style = SpanStyle(fontSize = 16.sp, color = TextGray)) {
                                append("/ 20")
                            }
                        }
                    )

                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "Hari Kerja", color = PrimaryBlue, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Total Presensi Bulan Ini", color = TextGray, fontSize = 14.sp)
                }

                LinearProgressIndicator(
                    progress = { (jumlahPresensi / 20f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = PrimaryBlue,
                    trackColor = CardOutline,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

    }
}

@Composable
fun BottomNavBar(
    onProfileClick: () -> Unit,
    onHistoryClick: () -> Unit
){
    NavigationBar(
        containerColor = DarkBg,
        contentColor = TextGray,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = true,
            onClick = { },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryBlue,
                selectedTextColor = PrimaryBlue,
                indicatorColor = Color.Transparent,
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
        NavigationBarItem(
            selected = false,
            onClick = { onHistoryClick() },
            icon = { Icon(Icons.Default.DateRange, contentDescription = "History") },
            label = { Text("History", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
        NavigationBarItem(
            selected = false,
            onClick = { onProfileClick() },
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
    }
}

@Composable
fun DashboardScreenPreviewContent() {
    HeaderSection(
        namaLengkap = "",
        tanggal = "",
        onInfoClick = {}
    )
}


@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    DashboardScreenPreviewContent()
}
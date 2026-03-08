package com.example.presensiapp.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import com.google.accompanist.permissions.*
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil
import com.google.maps.android.compose.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.presensiapp.ui.theme.DarkBg
import com.example.presensiapp.ui.theme.CardBg
import com.example.presensiapp.ui.theme.PrimaryBlue
import com.example.presensiapp.ui.theme.TextGray
import com.example.presensiapp.viewmodel.PresensiViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresensiScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: PresensiViewModel,
    jenis_presensi: String = "masuk" // "masuk" atau "pulang"
) {
    val uiState by viewModel.uiState.collectAsState()
    var requestMyLocation by remember { mutableStateOf(false) }
    var userLocation by remember { mutableStateOf<Location?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var dialogMessage by remember { mutableStateOf("") }

    val polygonPoints = listOf(
        LatLng(0.92104, 104.45395),
        LatLng(0.92104, 104.45382),
        LatLng(0.92085, 104.45381),
        LatLng(0.92085, 104.45410),
        LatLng(0.92095, 104.45410),
        LatLng(0.92096, 104.45394)
    )

    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            dialogMessage = it
            showDialog = true
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = DarkBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Presensi ${jenis_presensi.replaceFirstChar { it.uppercase() }}",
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBg)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. Map Section (Top Half)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                MapSection(
                    requestMyLocation = requestMyLocation,
                    polygonPoints = polygonPoints,
                    onLocationUpdate = { location ->
                        userLocation = location
                    },
                    onRequestHandled = {
                        requestMyLocation = false
                    }
                )

                // My Location Button
                IconButton(
                    onClick = { requestMyLocation = true  },
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.BottomEnd)
                        .background(CardBg, RoundedCornerShape(8.dp))
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = "My Location", tint = Color.White)
                }
            }

            // 2. Info & Action Section (Bottom Half)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.6f)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Time and Date
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DateRange, contentDescription = null, tint = TextGray, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(uiState.tanggal, color = TextGray, fontSize = 14.sp)
                }

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(uiState.jam, color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                }

                Text("Area Presensi: Gedung STTI Tanjungpinang", color = TextGray, fontSize = 14.sp)

                Spacer(modifier = Modifier.height(24.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Check-In Button
                    Button(
                        onClick = {
                            if (userLocation == null) {
                                dialogMessage = "Lokasi belum tersedia"
                                showDialog = true
                                return@Button
                            }

                            val userLatLng = LatLng(
                                userLocation!!.latitude,
                                userLocation!!.longitude
                            )

                            val inside = PolyUtil.containsLocation(
                                userLatLng,
                                polygonPoints,
                                true
                            )

                            if (inside) {
                                viewModel.simpanPresensi(jenis_presensi)
                            } else {
                                dialogMessage = "Presensi gagal. Posisi anda masih berada di luar area presensi."
                                showDialog = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.LocationOn, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("PRESENSI ${jenis_presensi.uppercase()}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                }

                Spacer(modifier = Modifier.height(16.dp))

                if (showDialog) {
                    AlertDialog(
                        onDismissRequest = { showDialog = false },
                        confirmButton = {
                            TextButton(onClick = { showDialog = false }) {
                                Text("OK")
                            }
                        },
                        title = { Text("Informasi") },
                        text = { Text(dialogMessage) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MapSection(
    modifier: Modifier = Modifier,
    polygonPoints: List<LatLng>,
    requestMyLocation: Boolean,
    onLocationUpdate: (Location) -> Unit,
    onRequestHandled: () -> Unit
){
    val locationPermissionState = rememberPermissionState(
        Manifest.permission.ACCESS_FINE_LOCATION
    )

    LaunchedEffect(Unit) {
        if (!locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        }
    }

    val context = LocalContext.current
    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    val tanjungpinang = LatLng(0.92096, 104.45390)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(tanjungpinang, 18f)
    }

    val locationRequest = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY,
        3000L
    ).build()

    val locationCallback = remember {
        object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    onLocationUpdate(location)
                    val latLng = LatLng(location.latitude, location.longitude)
                    CoroutineScope(Dispatchers.Main).launch {
                        cameraPositionState.animate(
                            CameraUpdateFactory.newLatLngZoom(latLng, 20f)
                        )
                    }
                }
            }
        }
    }

    LaunchedEffect(requestMyLocation) {
        if (requestMyLocation) {
            if (locationPermissionState.status.isGranted) {
                if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    fusedLocationClient.requestLocationUpdates(
                        locationRequest,
                        locationCallback,
                        Looper.getMainLooper()
                    )
                }
            }
            onRequestHandled()
        }
    }

    GoogleMap(
        modifier = modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        properties = MapProperties(
            isMyLocationEnabled = locationPermissionState.status.isGranted
        ),
        uiSettings = MapUiSettings(
            zoomControlsEnabled = false,
            myLocationButtonEnabled = false // Custom button handled in parent
        )
    ) {
        Marker(
            state = MarkerState(position = tanjungpinang),
            title = "Kampus STTI Tanjungpinang"
        )

        Polygon(
            points = polygonPoints,
            strokeColor = Color.Red,
            fillColor = Color.Red.copy(alpha = 0.2f),
            strokeWidth = 5f
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }
}
# PresensiApp

## Penjelasan Proyek

PresensiApp adalah aplikasi mobile berbasis Android yang dirancang untuk memfasilitasi proses presensi karyawan atau mahasiswa menggunakan teknologi lokasi GPS. Aplikasi ini memungkinkan pengguna untuk melakukan check-in (masuk) dan check-out (pulang) secara real-time, dengan integrasi peta untuk memverifikasi lokasi. Data presensi disimpan di cloud menggunakan Supabase sebagai backend, dan aplikasi menggunakan Jetpack Compose untuk antarmuka pengguna yang modern dan responsif.

Fitur utama aplikasi meliputi:
- Login dan autentikasi pengguna
- Tracking lokasi real-time menggunakan Google Maps
- Perekaman presensi dengan timestamp
- Riwayat presensi
- Statistik kehadiran
- Logout dan manajemen sesi

## Struktur Proyek

Proyek ini menggunakan struktur standar proyek Android dengan Gradle sebagai build system. Berikut adalah struktur utama:

```
PresensiApp/
├── app/                          # Modul aplikasi utama
│   ├── build.gradle.kts          # Konfigurasi build untuk modul app
│   ├── proguard-rules.pro        # Aturan ProGuard untuk obfuscation
│   ├── src/
│   │   ├── androidTest/          # Test integrasi
│   │   ├── main/                 # Kode sumber utama
│   │   │   ├── AndroidManifest.xml # Manifest aplikasi
│   │   │   ├── java/             # Kode Kotlin
│   │   │   └── res/              # Resource (layout, drawable, dll.)
│   │   └── test/                 # Unit test
│   └── build/                    # File build yang dihasilkan
├── gradle/
│   ├── libs.versions.toml        # Definisi versi library
│   └── wrapper/                  # Gradle wrapper
├── build.gradle.kts              # Build file root
├── gradle.properties             # Properti Gradle
├── gradlew                       # Script Gradle untuk Unix
├── gradlew.bat                   # Script Gradle untuk Windows
├── local.properties              # Properti lokal (API keys, dll.)
├── README.md                     # Dokumentasi proyek
└── settings.gradle.kts           # Pengaturan proyek Gradle
```

## Teknologi yang Digunakan

- **Bahasa Pemrograman**: Kotlin
- **Framework UI**: Jetpack Compose
- **Build System**: Gradle dengan Kotlin DSL
- **IDE**: Android Studio
- **Minimum SDK**: API 24 (Android 7.0)
- **Target SDK**: API 36 (Android 16)
- **Backend**: Supabase (PostgreSQL database, autentikasi, real-time)
- **Maps & Location**: Google Maps SDK, Google Play Services Location
- **Serialization**: Kotlinx Serialization
- **Dependency Injection**: ViewModel dengan Factory pattern
- **Data Storage**: DataStore Preferences untuk penyimpanan lokal

## Library/Dependency yang Digunakan

Berdasarkan file `app/build.gradle.kts`, berikut adalah library dan dependensi utama yang digunakan:

### Core Android & Kotlin
- `androidx.core:core-ktx:1.17.0` - Extension functions untuk Kotlin
- `androidx.lifecycle:lifecycle-runtime-ktx:2.10.0` - Lifecycle-aware components
- `androidx.activity:activity-compose:1.12.3` - Activity integration untuk Compose

### Jetpack Compose
- `androidx.compose:compose-bom:2024.09.00` - Bill of Materials untuk Compose
- `androidx.compose.ui:ui` - Core UI components
- `androidx.compose.ui:ui-graphics` - Graphics utilities
- `androidx.compose.ui:ui-tooling-preview` - Preview tools
- `androidx.compose.material3:material3` - Material Design 3 components
- `androidx.compose.ui:ui-tooling` - Debug tooling
- `androidx.compose.ui:ui-test-junit4` - UI testing

### Navigation & UI
- `androidx.navigation:navigation-compose:2.7.7` - Navigation component untuk Compose
- `androidx.appcompat:appcompat:1.6.1` - AppCompat support
- `com.google.android.material:material:1.10.0` - Material Design components

### Maps & Location
- `com.google.maps.android:maps-compose:4.3.3` - Compose integration untuk Google Maps
- `com.google.android.gms:play-services-maps:18.2.0` - Google Maps SDK
- `com.google.android.gms:play-services-location:21.0.1` - Location services
- `com.google.maps.android:android-maps-utils:3.8.2` - Utilities untuk Maps
- `com.google.accompanist:accompanist-permissions:0.34.0` - Permission handling untuk Compose

### Backend & Networking
- `io.github.jan-tennert.supabase:supabase-kt:2.5.0` - Supabase Kotlin client
- `io.github.jan-tennert.supabase:postgrest-kt:2.5.0` - PostgREST client
- `io.ktor:ktor-client-okhttp:2.3.7` - HTTP client
- `io.ktor:ktor-serialization-kotlinx-json:2.3.7` - JSON serialization
- `io.ktor:ktor-client-content-negotiation:2.3.7` - Content negotiation

### Data Storage
- `androidx.datastore:datastore-preferences:1.0.0` - Preferences data store

### Icons
- `br.com.devsrsouza.compose.icons:feather:1.1.1` - Feather icons untuk Compose

### Testing
- `junit:junit:4.13.2` - Unit testing
- `androidx.test.ext:junit:1.3.0` - Android JUnit extensions
- `androidx.test.espresso:espresso-core:3.7.0` - UI testing

### Plugins
- `com.android.application` (AGP 8.13.2) - Android Gradle Plugin
- `org.jetbrains.kotlin.android` (Kotlin 2.0.21) - Kotlin Android plugin
- `org.jetbrains.kotlin.plugin.compose` (Kotlin 2.0.21) - Kotlin Compose plugin
- `org.jetbrains.kotlin.plugin.serialization` (1.9.22) - Kotlin Serialization plugin

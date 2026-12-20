# AwanCuaca — Aplikasi Prakiraan Cuaca & Pantau Gempa BMKG

**AwanCuaca** adalah aplikasi Android modern berbasis **Kotlin & Jetpack Compose (Material Design 3)** untuk memantau prakiraan cuaca real-time, aktivitas gempa bumi resmi dari **BMKG (Badan Meteorologi, Klimatologi, dan Geofisika)**, serta pusat peringatan dini cuaca ekstrem dan gempa bumi di Indonesia.

---

## Fitur Utama

### 1. Prakiraan Cuaca Real-Time (`Cuaca`)
- **Latar Langit Dinamis**: Gradien langit, halo matahari/bulan, bintang malam, kabut, dan rintik hujan beranimasi otomatis menyesuaikan kondisi cuaca dan waktu siang/malam.
- **Data Saat Ini**: Suhu aktual, terasa seperti (*feels-like*), suhu tertinggi/terendah harian, kondisi cuaca, dan waktu pembaruan lokal.
- **Prakiraan 12 Jam**: Grafik kurva suhu (*sparkline*) interaktif dan kartu per jam lengkap dengan peluang hujan (%).
- **Prakiraan 5 Hari**: Bar rentang suhu proporsional harian yang dapat diperluas untuk melihat detail kondisi dan peluang curah hujan.
- **Detail Atmosfer**: Kelembapan, kecepatan & kompas arah angin interaktif, tekanan udara (hPa), tutupan awan (%), curah hujan (mm), dan indeks kenyamanan suhu.
- **Banner Peringatan Aktif**: Menampilkan peringatan cuaca ekstrem dan gempa BMKG terbaru langsung di beranda cuaca.

### 2. Pantau Gempa BMKG InaTEWS (`Gempa`)
- **Gempa Terbaru**: Kartu utama dengan animasi pulsa episentrum berkode warna sesuai magnitudo, status potensi tsunami, kedalaman (Dangkal/Menengah/Dalam), koordinat, estimasi jarak dari kota aktif (Haversine), dan skala dirasakan (MMI).
- **Peta Guncangan (Shakemap BMKG)**: Pratinjau gambar Shakemap langsung dari server BMKG yang dapat diketuk untuk diperbesar (*fullscreen*).
- **Daftar Gempa Dirasakan (MMI) & M ≥ 5.0**: Beralih antar daftar gempa dirasakan dan gempa signifikan (M ≥ 5.0), lengkap dengan lembar detail (*bottom sheet*) dan tombol **Buka Episentrum di Google Maps**.

### 3. Pusat Peringatan Dini & Notifikasi (`Peringatan`)
- **Radar Status Otomatis**: Indikator status **SIAGA**, **WASPADA**, atau **AMAN** berdasarkan evaluasi cuaca ekstrem dan gempa BMKG terkini.
- **Notifikasi Sistem Android**: Sakelar notifikasi otomatis (mendukung izin runtime `POST_NOTIFICATIONS` Android 13+) dengan deduplikasi event agar tidak mengirim notifikasi berulang, serta tombol kirim ringkasan notifikasi instan.
- **Panduan Siaga Cepat**: Panduan keselamatan ringkas untuk kondisi gempa bumi, potensi tsunami di pesisir, serta badai petir dan hujan lebat.

### 4. Jelajah Kota & GPS (`Kota`)
- **Deteksi Lokasi GPS**: Mendeteksi koordinat lokasi saat ini menggunakan Google Play Services `FusedLocationProviderClient` (`ACCESS_COARSE_LOCATION`).
- **Pencarian Kota Dinamis**: Pencarian kota seluruh Indonesia maupun dunia melalui geocoding API dengan *debounce* 350ms.
- **7 Kota Cepat & Kota Tersimpan**: Akses cepat 7 kota utama Indonesia serta penyimpanan kota favorit secara persisten menggunakan **Jetpack DataStore Preferences**.

---

## Sumber Data Resmi & Atribusi

Aplikasi ini menampilkan atribusi sumber data secara transparan di dalam antarmuka aplikasi (badge **Sumber: BMKG · InaTEWS**, kartu sumber data resmi, dan lembar informasi sumber data):

- **BMKG (Badan Meteorologi, Klimatologi, dan Geofisika)** — [https://www.bmkg.go.id](https://www.bmkg.go.id)  
  Sumber resmi data gempa bumi terkini, daftar gempa M ≥ 5.0, gempa dirasakan (MMI), peta guncangan (*Shakemap*), dan peringatan dini tsunami melalui **InaTEWS**.
- **Open-Meteo** — Sumber data prakiraan cuaca real-time, prakiraan 12 jam, ramalan 5 hari, dan geocoding pencarian kota.
- **Quakemon API** — [https://gempa.ndav.my.id/api/openapi.json](https://gempa.ndav.my.id/api/openapi.json)  
  REST API agregator publik yang menyajikan seluruh data BMKG InaTEWS dan Open-Meteo dalam format JSON terstruktur.

---

## Endpoint API yang Digunakan

| Endpoint | Fungsi |
| --- | --- |
| `GET /api/weather/forecast` | Prakiraan cuaca saat ini, 12 jam, 5 hari, dan peringatan cuaca berdasarkan `city` atau `lat`/`lon` |
| `GET /api/weather/cities` | Daftar 7 kota cepat Indonesia dan pencarian kota dinamis dengan parameter `q` |
| `GET /api/earthquakes/summary` | Ringkasan lengkap gempa BMKG (`latest`, `recent` M≥5.0, `felt` MMI, `counts`) |
| `GET /api/alerts` | Evaluasi peringatan dini cuaca ekstrem dan gempa BMKG aktif |

---

## Tangkapan Layar (Screenshots)

> Letakkan tangkapan layar aplikasi dari Streaming Emulator / perangkat Android ke folder `docs/screenshots/` agar otomatis tampil pada tabel berikut:

| Cuaca Real-Time | Pantau Gempa BMKG | Pusat Peringatan Dini | Jelajah Kota & GPS |
| :---: | :---: | :---: | :---: |
| ![Cuaca](docs/screenshots/cuaca.png) | ![Gempa](docs/screenshots/gempa.png) | ![Peringatan](docs/screenshots/peringatan.png) | ![Kota](docs/screenshots/kota.png) |

---

## Arsitektur & Teknologi

- **Bahasa**: Kotlin
- **UI**: Jetpack Compose + Material Design 3 + Edge-to-Edge + Adaptive Layout (`NavigationBar` / `NavigationRail`)
- **Tipografi**: Google Fonts lokal (`Space Grotesk` & `Plus Jakarta Sans`)
- **Arsitektur**: MVVM (`ViewModel` + `StateFlow` + `Repository`)
- **Networking**: Retrofit 2 + OkHttp + Moshi Codegen (KSP)
- **Gambar**: Coil Compose (untuk memuat Shakemap BMKG)
- **Penyimpanan Lokal**: Jetpack DataStore Preferences
- **Lokasi**: Google Play Services Location (`FusedLocationProviderClient`)

---

## Struktur Proyek

```text
app/src/main/java/com/example/
├── MainActivity.kt                      # Shell adaptif 4 tab, izin GPS & Notifikasi, Sheet Sumber Data
├── data/
│   ├── model/
│   │   ├── WeatherModels.kt             # DTO Cuaca, Kota, Peringatan & model SavedCity
│   │   └── EarthquakeModels.kt          # DTO Gempa BMKG & kalkulator jarak Haversine
│   ├── network/
│   │   ├── QuakemonApiService.kt        # Interface Retrofit endpoint Quakemon API
│   │   └── NetworkModule.kt             # Konfigurasi OkHttp, Moshi, dan Retrofit
│   ├── preferences/
│   │   └── WeatherPreferences.kt        # Persistensi kota aktif, favorit, dan preferensi notifikasi
│   └── repository/
│       └── WeatherRepository.kt         # Layer repositori cuaca, gempa, kota, dan peringatan
├── ui/
│   ├── WeatherViewModel.kt              # StateFlow MVVM & deduplikasi notifikasi peringatan
│   ├── components/
│   │   ├── WeatherArtwork.kt            # Canvas langit dinamis, ikon cuaca kustom, kompas angin, GlassCard
│   │   └── SourceAttribution.kt         # Badge BMKG, kartu atribusi sumber resmi & BottomSheet sumber
│   ├── screens/
│   │   ├── WeatherDashboardScreen.kt    # Beranda Cuaca (hero, 12 jam, 5 hari, detail atmosfer)
│   │   ├── GempaScreen.kt               # Pantau Gempa BMKG (pulsa episentrum, Shakemap, MMI & M≥5.0)
│   │   ├── AlertsScreen.kt              # Pusat Peringatan Dini, sakelar notifikasi, panduan siaga
│   │   └── CitiesScreen.kt              # Pencarian kota, GPS, kota tersimpan & 7 kota utama
│   └── theme/
│       ├── Color.kt                     # Palet atmosfer dinamis siang/malam & cuaca
│       ├── Type.kt                      # Tipografi Space Grotesk & Plus Jakarta Sans
│       └── Theme.kt                     # Material 3 Theme & LocalSkyAtmosphere
└── util/
    └── AlertNotificationHelper.kt       # NotificationChannel & pengirim notifikasi prioritas tinggi
```

---

## Izin Aplikasi (`AndroidManifest.xml`)

- `INTERNET` & `ACCESS_NETWORK_STATE` — Mengambil data cuaca, gempa BMKG, dan peta guncangan secara real-time.
- `ACCESS_COARSE_LOCATION` — Opsional, diminta saat pengguna menekan tombol deteksi lokasi GPS.
- `POST_NOTIFICATIONS` — Opsional (Android 13+), diminta saat pengguna mengaktifkan notifikasi peringatan dini.

---

## Website Pengenalan Aplikasi (`docs/`)

Selain aplikasi Android, proyek ini dilengkapi website landing page pengenalan statis siap pakai di folder `docs/` (`docs/index.html`, `docs/styles.css`, `docs/app.js`, dan `docs/assets/`):

- **Pratinjau Interaktif 4 Tab Ponsel**: Pengunjung dapat mengetuk tab Cuaca, Gempa, Peringatan, dan Kota langsung pada mockup Android.
- **Feed Live Quakemon API**: Menampilkan data cuaca 7 kota utama Indonesia dan gempa BMKG terbaru secara langsung dari `https://gempa.ndav.my.id/`.
- **Siap Deploy ke GitHub Pages**: Setelah push ke GitHub, buka **Settings → Pages → Source: Deploy from a branch → Branch `main` / folder `/docs`**.

---

## Cara Build Android

```bash
./gradlew assembleDebug
```

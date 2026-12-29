# Latihan Rumahan 7 Menit — APK Aja

Aplikasi Android offline buatan [APK Aja](https://apkaja.com/apk/latihan-rumahan/). Konsultasikan ke dokter bila punya kondisi jantung, sendi, atau sedang hamil. Latihan ini bersifat umum, bukan program medis. Tanpa iklan, tanpa pelacakan.

## Fitur

- Program **latihan seluruh tubuh di rumah tanpa alat** ala “7-minute workout”: 12 gerakan, 30 detik kerja, 10 detik istirahat.
- Bisa diatur **1–3 putaran** (sekali putaran ±8 menit, tiga putaran ±24 menit).
- Timer besar dengan **hitung mundur** per gerakan, nama gerakan berikutnya, dan petunjuk singkat cara melakukan tiap gerakan.
- Getar tanda ganti gerakan, layar tetap menyala selama latihan, tombol **Mulai / Jeda / Ulangi**.
- Daftar 12 gerakan beserta tips ada di bagian bawah; **tanpa iklan, tanpa izin, tanpa internet**.

## Patokan perhitungan

| Bagian | Patokan |
|---|---|
| Struktur | 12 gerakan × 30 detik kerja, istirahat 10 detik antar gerakan |
| Putaran | 1–3 putaran (dipilih di layar) |
| Durasi 1 putaran | ± 7,5 menit (12 × 40 − 10 detik) |
| Gerakan | Jumping Jacks, Wall Sit, Push-up, Crunch, Step-up, Squat, Triceps Dip, Plank, High Knees, Lunge, Push-up Putar, Side Plank |
| Tanpa alat | Cukup kursi dan lantai; hentikan bila nyeri atau pusing |

Aplikasi ini alat bantu edukasi, **bukan pengganti** pemeriksaan dokter/bidan atau USG.

## Unduh

APK resmi hanya dirilis lewat **GitHub Releases** repositori ini:

- [Rilis terbaru](../../releases/latest) — `apkaja-workout-1.0.0.apk` + `.sha256`
- Halaman informasi & tautan: https://apkaja.com/apk/latihan-rumahan/

Verifikasi file setelah diunduh:

```bash
sha256sum apkaja-workout-1.0.0.apk
```

Bandingkan dengan isi `apkaja-workout-1.0.0.apk.sha256` di halaman rilis.

## Kompatibilitas

| | |
|---|---|
| Paket | `com.apkaja.workout` |
| Versi | 1.0.0 (versionCode 1) |
| Android minimal | 7.0 (API 24) |
| Target SDK | 35 (Android 15) |
| Lisensi | MIT |
| Izin | tidak ada |
| Ukuran APK | lihat aset rilis |

## Privasi

Tidak ada data yang dikumpulkan. Pengaturan putaran disimpan lokal memakai `SharedPreferences`. Aplikasi tidak punya izin apa pun (termasuk internet).

## Struktur proyek

```
AndroidManifest.xml          manifest
app.json                     metadata build (versionCode/versionName/minSdk/targetSdk)
res/values/strings.xml       nama aplikasi
res/mipmap-*/ic_launcher.png ikon peluncur
src/com/apkaja/workout/MainActivity.java
```

Aplikasi ini ditulis dengan **Java 8 murni + Android framework** (tanpa AndroidX, tanpa Gradle) agar mudah diaudit dan APK-nya kecil. UI disusun programatik di `MainActivity.java`.

## Cara build

Prasyarat: JDK 17, Android SDK build-tools 35.0.0 + platform `android-35`. Skrip yang dipakai APK Aja ada di `tools/build_apk.py` (aapt2 → javac → d8 → zipalign → apksigner):

```bash
python build_apk.py path/ke/proyek-ini
# hasil: dist/workout-1.0.0.apk + dist/workout-1.0.0.apk.sha256
```

APK publik ditandatangani dengan kunci rilis APK Aja (bukan kunci debug). Jika kamu build sendiri, tanda tangan akan berbeda sehingga harus uninstall dulu sebelum memasang build lain.

## English

**7-Minute Home Workout** — offline Android app: 12 bodyweight exercises, 30 s work / 10 s rest, 1–3 rounds, countdown timer and tips. No ads, no permissions, no internet. MIT.

## Lisensi

[MIT](LICENSE) © 2026 APK Aja (apkaja.com)

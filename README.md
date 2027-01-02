## Progres Pengerjaan (Week 9 - Week 16)

*Pembagian minggu untuk tahap perancangan adalah perkiraan.*

Dokumen acuan: [SRS STUDIVA v0.6](docs/SRS_STUDIVA_v0.6.pdf)

### Week 9: Ide dan Ruang Lingkup
**Konsep:** Ruang lingkup adalah batas tentang apa yang dikerjakan dan tidak dikerjakan oleh aplikasi.

**Kegiatan:** Menentukan STUDIVA sebagai Personal Academic Management System, yaitu aplikasi Android untuk mengelola kegiatan akademik pribadi. Aplikasi dapat dipakai lintas kampus, tidak terhubung ke sistem akademik mana pun, dan datanya dimasukkan sendiri oleh pengguna.

**Bukti:** SRS bagian 1.1 dan 1.2.

### Week 10: Kebutuhan Fungsional
**Konsep:** Kebutuhan fungsional adalah daftar hal yang harus bisa dilakukan sistem.

**Kegiatan:** Menyusun kebutuhan awal (SRS v0.4): akun, semester, mata kuliah, jadwal, tugas, dan catatan. Setiap data hanya dimiliki akun yang sedang login.

**Bukti:** SRS bagian 1.4 (referensi versi 0.4) dan bagian 3.

### Week 11: Revisi Kebutuhan
**Konsep:** Revisi dilakukan agar kebutuhan sesuai tujuan dan realistis dikerjakan.

**Kegiatan:** Menambahkan To Do List, menetapkan Mahasiswa sebagai satu-satunya aktor, serta menghapus pengumuman dan notifikasi (SRS v0.5).

**Bukti:** Tabel Riwayat Revisi pada SRS.

### Week 12: Alur Sistem dan Data
**Konsep:** Flowchart menggambarkan urutan proses. ERD menggambarkan entitas data dan hubungan antarentitas.

**Kegiatan:** Mengganti activity diagram menjadi flowchart dan memperbarui ERD. Relasi utamanya: pengguna memiliki semester, semester memiliki mata kuliah, dan mata kuliah memiliki jadwal, tugas, serta catatan.

**Bukti:** SRS Lampiran D (Flowchart) dan Lampiran E (ERD).

### Week 13: Finalisasi Fitur
**Konsep:** Use case menggambarkan interaksi aktor dengan sistem.

**Kegiatan:** Menetapkan skala nilai yang diatur pengguna, input nilai manual, perhitungan IPS dan IPK, serta statistik produktivitas (SRS v0.6).

**Bukti:** SRS Lampiran A (Use Case) dan bagian 3.5 serta 3.10.

### Week 14: Kelengkapan Dokumen
**Konsep:** Kebutuhan nonfungsional mengatur kualitas sistem. Aturan bisnis mengatur ketentuan yang harus dipatuhi. CRUDS berarti Create, Read, Update, Delete, Search.

**Kegiatan:** Melengkapi kebutuhan antarmuka, nonfungsional, aturan bisnis, rumus perhitungan, dan matriks CRUDS.

**Bukti:** SRS bagian 4, 5, dan 6.

### Week 15: Implementasi
**Konsep:** REST API menjadi penghubung aplikasi Android dengan database. MVVM memisahkan tampilan, logika, dan data. JWT adalah token penanda pengguna yang sudah login.

**Kegiatan:** Membangun REST API (Node.js, Express), database PostgreSQL, dan aplikasi Android (Kotlin, Jetpack Compose) dengan login, dashboard, dan CRUD 7 modul. Koneksi emulator ke server lokal diselesaikan dengan `adb reverse`.

**Bukti:** [REST API](backend/src), [schema database](backend/sql/schema.sql), [aplikasi Android](android).

### Week 16: Penyempurnaan
**Konsep:** Authentication memastikan siapa penggunanya. Authorization memastikan pengguna hanya mengakses datanya sendiri.

**Kegiatan:** Menambahkan validasi form, pembatasan percobaan login, tabel rekap semester, struktur kode per fitur, navigasi empat tab, dan dokumentasi. File `.env` dan `node_modules` yang sempat terunggah dikeluarkan, lalu password database diganti.

**Bukti:** [keamanan](backend/src/security.js), [migrasi rekap semester](backend/sql/migration_02.sql), [navigasi](android/app/src/main/java/com/example/studivasapp/Navigation/AppNav.kt), [riwayat commit](https://github.com/Dhika158/0096_API_STUDIVAS/commits/main).

### Belum Selesai
- Splash screen
- Filter tanggal target To Do
- Deploy dengan HTTPS

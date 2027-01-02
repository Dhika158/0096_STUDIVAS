# STUDIVA

Personal Academic Management System untuk mahasiswa.

- **Android:** Kotlin, Jetpack Compose, Navigation Compose, MVVM, StateFlow, Retrofit
- **Backend:** Node.js, Express, JWT
- **Database:** PostgreSQL

## Struktur

```
android/   aplikasi Android (core, navigation, feature)
backend/   REST API (src) dan database (sql)
```

## Menjalankan

1. Buat database `studiva`.
2. Jalankan `backend/sql/schema.sql`, lalu `backend/sql/migration_02.sql` (masing-masing satu kali).
3. Salin `backend/.env.example` menjadi `backend/.env`, isi password database dan dua secret JWT.
4. Di folder `backend`: `npm install`, lalu `npm start`.
5. Nyalakan emulator, jalankan `adb reverse tcp:3000 tcp:3000`.
6. Buka folder `android` di Android Studio, lalu Run.

## REST API

Base URL: `http://localhost:3000/api`

Semua endpoint selain `/auth/*` memakai header `Authorization: Bearer <access_token>`.

### Autentikasi

| Method | Endpoint | Body |
|---|---|---|
| POST | /auth/register | full_name, email, password, confirm_password |
| POST | /auth/login | email, password |
| POST | /auth/refresh | refresh_token |
| POST | /auth/logout | refresh_token |

### Data (CRUD dan pencarian)

Berlaku untuk setiap resource di bawah:

| Method | Endpoint | Fungsi |
|---|---|---|
| GET | /{resource}?q=kata | daftar dan pencarian |
| GET | /{resource}/:id | detail |
| POST | /{resource} | tambah |
| PUT | /{resource}/:id | ubah |
| DELETE | /{resource}/:id | hapus |

| Resource | Field | Filter |
|---|---|---|
| semesters | name, academic_year, start_date, end_date, is_active | is_active |
| grade-scales | grade_label, grade_point, score_min, score_max, is_active | is_active |
| courses | semester_id, course_code, course_name, credits, lecturer, final_grade_label, final_score | semester_id |
| schedules | course_id, day (1 = Senin), start_time, end_time, room | day, course_id |
| tasks | course_id, title, description, priority, deadline, status | status, priority, course_id |
| todos | course_id (opsional), title, description, due_date, priority, status | status, priority, due_date, course_id |
| notes | course_id, title, content, tags | course_id |

`priority`: RENDAH, SEDANG, TINGGI. `status`: BELUM_SELESAI, SELESAI.

### Ringkasan dan laporan

| Method | Endpoint | Fungsi |
|---|---|---|
| GET | /dashboard | ringkasan semester aktif |
| GET | /progress | IPS tiap semester dan IPK |
| GET | /statistics?from=YYYY-MM-DD&to=YYYY-MM-DD | produktivitas |
| GET | /profile | data akun |
| GET | /reports/:type | schedules, tasks, todos, progress, productivity |

### Contoh

```
POST /api/auth/login
{ "email": "mahasiswa@contoh.com", "password": "rahasia123" }

200 OK
{ "access_token": "...", "refresh_token": "..." }
```

### Kode status

200 berhasil, 201 dibuat, 400 input tidak valid, 401 belum login, 404 tidak ditemukan, 409 bentrok atau duplikat, 429 terlalu banyak percobaan, 500 kesalahan server.

## Relasi database

- users → semesters, grade_scales, todo_items, refresh_tokens
- semesters → courses, semester_summaries
- grade_scales → courses
- courses → schedules, tasks, notes, todo_items (opsional)

## Keamanan

- Password di-hash dengan bcrypt.
- Access token 15 menit, refresh token 30 hari dan dicabut saat logout.
- Setiap pengguna hanya dapat mengakses datanya sendiri.
- Percobaan login dan registrasi dibatasi.
- Token di Android disimpan terenkripsi.

## Keterbatasan

Backend berjalan lokal (HTTP) dan belum di-deploy dengan HTTPS.

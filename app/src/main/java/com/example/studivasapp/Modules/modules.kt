package com.example.studivasapp

data class Field(
    val key: String, val label: String,
    val ref: String? = null,                              // pilihan dari resource lain
    val options: List<Pair<String, String>> = emptyList() // nilai ke teks
)
data class Module(val path: String, val title: String, val titleKey: String, val fields: List<Field>)

private val course = Field("course_id", "Mata kuliah", ref = "courses")
private val priority = Field("priority", "Prioritas",
    options = listOf("RENDAH" to "Rendah", "SEDANG" to "Sedang", "TINGGI" to "Tinggi"))
private val status = Field("status", "Status",
    options = listOf("BELUM_SELESAI" to "Belum Selesai", "SELESAI" to "Selesai"))
private val yesNo = listOf("true" to "Ya", "false" to "Tidak")
private val days = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
    .mapIndexed { i, d -> "${i + 1}" to d }

val modules = listOf(
    Module("semesters", "Semester", "name", listOf(Field("name", "Nama semester"),
        Field("academic_year", "Tahun ajaran"), Field("start_date", "Mulai (2026-09-01)"),
        Field("end_date", "Selesai (2027-01-31)"), Field("is_active", "Semester aktif", options = yesNo))),
    Module("grade-scales", "Skala Nilai", "grade_label", listOf(Field("grade_label", "Label (A, AB)"),
        Field("grade_point", "Bobot"), Field("score_min", "Angka minimum (opsional)"),
        Field("score_max", "Angka maksimum (opsional)"))),
    Module("courses", "Mata Kuliah", "course_name", listOf(Field("semester_id", "Semester", ref = "semesters"),
        Field("course_code", "Kode (opsional)"), Field("course_name", "Nama"), Field("credits", "SKS"),
        Field("lecturer", "Dosen (opsional)"), Field("final_grade_label", "Nilai huruf"),
        Field("final_score", "Nilai angka"))),
    Module("schedules", "Jadwal", "start_time", listOf(course, Field("day", "Hari", options = days),
        Field("start_time", "Jam mulai (08:00)"), Field("end_time", "Jam selesai (09:40)"), Field("room", "Ruang"))),
    Module("tasks", "Tugas Kuliah", "title", listOf(course, Field("title", "Judul"),
        Field("description", "Deskripsi"), priority, Field("deadline", "Deadline (2026-12-31 23:00)"), status)),
    Module("todos", "To Do List", "title", listOf(Field("title", "Judul"), Field("description", "Deskripsi"),
        Field("due_date", "Target (2026-12-31)"), priority, status, course)),
    Module("notes", "Catatan", "title", listOf(course, Field("title", "Judul"),
        Field("content", "Isi"), Field("tags", "Tag")))
)

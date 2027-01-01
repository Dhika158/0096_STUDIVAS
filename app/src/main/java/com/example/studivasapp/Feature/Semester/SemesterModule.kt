package com.example.studivasapp.feature.semester

import com.example.studivasapp.core.crud.Field
import com.example.studivasapp.core.crud.Kind
import com.example.studivasapp.core.crud.Link
import com.example.studivasapp.core.crud.Module

val semesterModule = Module("semesters", "Semester", "name", listOf(
    Field("name", "Nama semester"), Field("academic_year", "Tahun ajaran"),
    Field("start_date", "Mulai", kind = Kind.DATE, required = false),
    Field("end_date", "Selesai", kind = Kind.DATE, required = false),
    Field("is_active", "Semester aktif", options = listOf("true" to "Ya", "false" to "Tidak"), required = false)),
    children = listOf(Link("Mata Kuliah", "courses", "semester_id")))
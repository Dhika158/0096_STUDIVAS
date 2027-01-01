package com.example.studivasapp.feature.matakuliah

import com.example.studivasapp.core.crud.Field
import com.example.studivasapp.core.crud.Kind
import com.example.studivasapp.core.crud.Link
import com.example.studivasapp.core.crud.Module

val mataKuliahModule = Module("courses", "Mata Kuliah", "course_name", listOf(
    Field("semester_id", "Semester", ref = "semesters", filter = true),
    Field("course_code", "Kode", required = false), Field("course_name", "Nama"),
    Field("credits", "SKS", kind = Kind.NUMBER), Field("lecturer", "Dosen", required = false),
    Field("final_grade_label", "Nilai huruf", required = false),
    Field("final_score", "Nilai angka", kind = Kind.NUMBER, required = false)),
    children = listOf(Link("Jadwal", "schedules", "course_id"), Link("Tugas", "tasks", "course_id"),
        Link("Catatan", "notes", "course_id"), Link("To Do", "todos", "course_id")))
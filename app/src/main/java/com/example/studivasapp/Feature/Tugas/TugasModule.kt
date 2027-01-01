package com.example.studivasapp.feature.tugas

import com.example.studivasapp.core.crud.Field
import com.example.studivasapp.core.crud.Kind
import com.example.studivasapp.core.crud.Module
import com.example.studivasapp.core.crud.courseField
import com.example.studivasapp.core.crud.priorityField
import com.example.studivasapp.core.crud.statusField

val tugasModule = Module("tasks", "Tugas Kuliah", "title", listOf(courseField,
    Field("title", "Judul"), Field("description", "Deskripsi", required = false), priorityField,
    Field("deadline", "Deadline", kind = Kind.DATETIME), statusField))
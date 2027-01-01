package com.example.studivasapp.feature.catatan

import com.example.studivasapp.core.crud.Field
import com.example.studivasapp.core.crud.Module
import com.example.studivasapp.core.crud.courseField

val catatanModule = Module("notes", "Catatan", "title", listOf(courseField,
    Field("title", "Judul"), Field("content", "Isi"), Field("tags", "Tag", required = false)))
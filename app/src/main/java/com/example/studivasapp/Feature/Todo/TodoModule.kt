package com.example.studivasapp.feature.todo

import com.example.studivasapp.core.crud.Field
import com.example.studivasapp.core.crud.Kind
import com.example.studivasapp.core.crud.Module
import com.example.studivasapp.core.crud.courseField
import com.example.studivasapp.core.crud.priorityField
import com.example.studivasapp.core.crud.statusField

val todoModule = Module("todos", "To Do List", "title", listOf(
    Field("title", "Judul"), Field("description", "Deskripsi", required = false),
    Field("due_date", "Target", kind = Kind.DATE, required = false), priorityField, statusField,
    courseField.copy(required = false)))
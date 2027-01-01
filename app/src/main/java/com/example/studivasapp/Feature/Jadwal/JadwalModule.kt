package com.example.studivasapp.feature.jadwal

import com.example.studivasapp.core.crud.Field
import com.example.studivasapp.core.crud.Kind
import com.example.studivasapp.core.crud.Module
import com.example.studivasapp.core.crud.courseField

val jadwalModule = Module("schedules", "Jadwal", "start_time", listOf(courseField,
    Field("day", "Hari", options = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
        .mapIndexed { i, d -> "${i + 1}" to d }, filter = true),
    Field("start_time", "Jam mulai", kind = Kind.TIME), Field("end_time", "Jam selesai", kind = Kind.TIME),
    Field("room", "Ruang", required = false)))
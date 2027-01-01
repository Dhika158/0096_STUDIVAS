package com.example.studivasapp.feature.skalanilai

import com.example.studivasapp.core.crud.Field
import com.example.studivasapp.core.crud.Kind
import com.example.studivasapp.core.crud.Link
import com.example.studivasapp.core.crud.Module

val skalaNilaiModule = Module("grade-scales", "Skala Nilai", "grade_label", listOf(
    Field("grade_label", "Label (A, AB)"), Field("grade_point", "Bobot", kind = Kind.NUMBER),
    Field("score_min", "Angka minimum", kind = Kind.NUMBER, required = false),
    Field("score_max", "Angka maksimum", kind = Kind.NUMBER, required = false)),
    children = listOf(Link("Dipakai di", "courses", "grade_scale_id")))
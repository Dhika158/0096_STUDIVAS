package com.example.studivasapp.core.crud

import com.example.studivasapp.core.ui.Status

enum class Kind { TEXT, NUMBER, DATE, TIME, DATETIME }

data class Field(
    val key: String, val label: String,
    val ref: String? = null,
    val options: List<Pair<String, String>> = emptyList(),
    val kind: Kind = Kind.TEXT,
    val required: Boolean = true,
    val filter: Boolean = false
)

// Relasi induk ke anak: anak menyimpan id induk di kolom foreignKey
data class Link(val label: String, val path: String, val foreignKey: String)

data class Module(
    val path: String, val title: String, val titleKey: String,
    val fields: List<Field>, val children: List<Link> = emptyList()
)

val courseField = Field("course_id", "Mata kuliah", ref = "courses", filter = true)
val priorityField = Field("priority", "Prioritas",
    options = listOf("RENDAH" to "Rendah", "SEDANG" to "Sedang", "TINGGI" to "Tinggi"), filter = true)
val statusField = Field("status", "Status",
    options = listOf("BELUM_SELESAI" to "Belum Selesai", "SELESAI" to "Selesai"), required = false, filter = true)
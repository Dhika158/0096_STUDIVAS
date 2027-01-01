package com.example.studivasapp.core.crud

import androidx.compose.foundation.lazy.items
import com.example.studivasapp.core.data.Repo
import com.example.studivasapp.core.viewmodel.BaseViewModel
import com.google.gson.JsonObject
import kotlinx.coroutines.flow.*

class CrudViewModel(private val module: Module) : BaseViewModel() {
    private var query = ""

    fun load(q: String = query) = run { query = q; fetch() }

    private suspend fun fetch() {
        val refs = module.fields.mapNotNull { it.ref }.associateWith { r ->
            Repo.api.get(r).asJsonArray.map { it.asJsonObject }
        }
        val items = Repo.api.get(module.path, query.ifBlank { null })
        _state.update { it.copy(data = items, refs = refs) }
    }

    fun save(id: String?, body: JsonObject, done: () -> Unit) = run {
        if (id == null) Repo.api.post(module.path, body) else Repo.api.put("${module.path}/$id", body)
        done()
        fetch()
    }

    fun delete(id: String) = run { Repo.api.delete("${module.path}/$id"); fetch() }
}
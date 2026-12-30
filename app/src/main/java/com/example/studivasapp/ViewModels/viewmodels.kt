package com.example.studivasapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UiState(
    val loading: Boolean = false,
    val error: String? = null,
    val data: JsonElement? = null,
    val refs: Map<String, List<JsonObject>> = emptyMap()
)

open class BaseViewModel : ViewModel() {
    protected val _state = MutableStateFlow(UiState())
    val state = _state.asStateFlow()

    protected fun run(block: suspend () -> Unit) = viewModelScope.launch {
        _state.update { it.copy(loading = true, error = null) }
        runCatching { block() }.onFailure { e -> _state.update { it.copy(error = errorText(e)) } }
        _state.update { it.copy(loading = false) }
    }
}

class AuthViewModel : BaseViewModel() {
    fun submit(register: Boolean, name: String, email: String, pass: String, confirm: String) = run {
        if (register) Repo.api.post("auth/register",
            json("full_name" to name, "email" to email, "password" to pass, "confirm_password" to confirm))
        Repo.login(email, pass)
    }
}

class InfoViewModel(private val path: String) : BaseViewModel() {
    fun load() = run { val d = Repo.api.get(path); _state.update { it.copy(data = d) } }
}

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

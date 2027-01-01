package com.example.studivasapp.core.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studivasapp.core.data.Repo
import com.example.studivasapp.core.data.errorText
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

class InfoViewModel(private val path: String) : BaseViewModel() {
    fun load() = run { val d = Repo.api.get(path); _state.update { it.copy(data = d) } }
}
package com.example.reserveapp.features.search.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reserveapp.features.search.data.Workspace
import com.example.reserveapp.features.search.data.WorkspaceRepository
import com.google.firebase.database.DatabaseException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class WorkspacesUiState(
    val workspaces: List<Workspace> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val liveUpdates: Boolean = false,
)

private data class WorkspaceRequest(val live: Boolean = false, val refresh: Int = 0)

@OptIn(ExperimentalCoroutinesApi::class)
class WorkspacesViewModel(private val repository: WorkspaceRepository) : ViewModel() {
    private val request = MutableStateFlow(WorkspaceRequest())

    val state: StateFlow<WorkspacesUiState> = request.flatMapLatest { current ->
        flow {
            if (current.live) emitAll(repository.observeWorkspaces())
            else emit(repository.getWorkspaces())
        }.map { workspaces ->
            WorkspacesUiState(
                workspaces = workspaces.filter { it.isActive },
                isLoading = false,
                liveUpdates = current.live,
            )
        }.onStart {
            emit(WorkspacesUiState(liveUpdates = current.live))
        }.catch { failure ->
            val message = when (failure) {
                is DatabaseException -> if (failure.message?.contains("permission", ignoreCase = true) == true) {
                    "You don't have permission to view workspaces."
                } else {
                    "Unable to load workspaces. Check your connection and try again."
                }
                is IllegalArgumentException, is IllegalStateException ->
                    "Some workspace details could not be read. Please try again later."
                else -> "Unable to load workspaces. Check your connection and try again."
            }
            emit(WorkspacesUiState(isLoading = false, errorMessage = message, liveUpdates = current.live))
        }
    }.stateIn(
        scope = viewModelScope,
        // No background listener or stale replay after the last screen collector stops.
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 0, replayExpirationMillis = 0),
        initialValue = WorkspacesUiState(),
    )

    fun refresh() {
        request.update { it.copy(refresh = it.refresh + 1) }
    }

    fun setLiveUpdates(enabled: Boolean) {
        request.update { it.copy(live = enabled) }
    }
}

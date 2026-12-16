package com.example.reserveapp.features.search

import com.example.reserveapp.features.search.data.*
import com.example.reserveapp.features.search.presentation.WorkspacesViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WorkspacesViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun oneTimeFetchShowsLoadingThenFiltersInactiveWorkspaces() = runTest(dispatcher) {
        val repository = FakeRepository()
        repository.gate = CompletableDeferred()
        val model = WorkspacesViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect() }
        runCurrent()
        assertTrue(model.state.value.isLoading)
        repository.gate!!.complete(listOf(workspace(), workspace().copy(id = "inactive", isActive = false)))
        runCurrent()
        assertFalse(model.state.value.isLoading)
        assertEquals(listOf("room"), model.state.value.workspaces.map { it.id })
        assertEquals(1, repository.getCalls)
        assertEquals(0, repository.activeObservers)
    }

    @Test fun livePriceChangesUpdateStateAndSwitchingOffClosesObserver() = runTest(dispatcher) {
        val repository = FakeRepository()
        val model = WorkspacesViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect() }
        runCurrent()
        model.setLiveUpdates(true)
        runCurrent()
        assertEquals(1, repository.activeObservers)
        repository.updates.value = listOf(workspace().copy(schedule = workspace().schedule.copy(hourlyRate = 18000)))
        runCurrent()
        assertEquals(18000L, model.state.value.workspaces.single().schedule.hourlyRate)
        repository.updates.value = emptyList()
        runCurrent()
        assertTrue(model.state.value.workspaces.isEmpty())
        model.setLiveUpdates(false)
        runCurrent()
        assertEquals(0, repository.activeObservers)
        assertEquals(2, repository.getCalls)
    }

    @Test fun lastCollectorStoppingRemovesListenerAndReturningReconnectsOnce() = runTest(dispatcher) {
        val repository = FakeRepository()
        val model = WorkspacesViewModel(repository)
        model.setLiveUpdates(true)
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect() }
        runCurrent()
        assertEquals(1, repository.activeObservers)
        collector.cancel()
        runCurrent()
        assertEquals(0, repository.activeObservers)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect() }
        runCurrent()
        assertEquals(1, repository.activeObservers)
        assertEquals(2, repository.observationsStarted)
    }

    @Test fun fetchFailureIsVisibleAndRetryCanRecover() = runTest(dispatcher) {
        val repository = FakeRepository()
        repository.failure = RuntimeException("private backend details")
        val model = WorkspacesViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect() }
        runCurrent()
        assertFalse(model.state.value.isLoading)
        assertEquals("Unable to load workspaces. Check your connection and try again.", model.state.value.errorMessage)
        repository.failure = null
        model.refresh()
        runCurrent()
        assertNull(model.state.value.errorMessage)
        assertEquals(1, model.state.value.workspaces.size)
    }

    @Test fun refreshInLiveModeReplacesTheSubscription() = runTest(dispatcher) {
        val repository = FakeRepository()
        val model = WorkspacesViewModel(repository)
        model.setLiveUpdates(true)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect() }
        runCurrent()
        model.refresh()
        runCurrent()
        assertEquals(1, repository.activeObservers)
        assertEquals(2, repository.observationsStarted)
    }

    private class FakeRepository : WorkspaceRepository {
        var getCalls = 0
        var activeObservers = 0
        var observationsStarted = 0
        var failure: Exception? = null
        var gate: CompletableDeferred<List<Workspace>>? = null
        val updates = MutableStateFlow(listOf(workspace()))

        override suspend fun getWorkspaces(): List<Workspace> {
            getCalls++
            failure?.let { throw it }
            return gate?.await() ?: updates.value
        }

        override fun observeWorkspaces(): Flow<List<Workspace>> = flow {
            activeObservers++
            observationsStarted++
            try { emitAll(updates) } finally { activeObservers-- }
        }
    }

    companion object {
        private fun workspace() = Workspace(
            "room", "Meeting Room", "", WorkspaceCategory.meeting_room,
            WorkspaceScheduleInfo(8, 12000, "JOD", "08:00", "18:00", "Asia/Amman"),
            WorkspacePromotionalInfo(emptyList(), emptyList(), "Amman"), true, "",
        )
    }
}

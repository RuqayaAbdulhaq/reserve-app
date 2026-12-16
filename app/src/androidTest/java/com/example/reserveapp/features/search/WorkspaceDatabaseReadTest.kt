package com.example.reserveapp.features.search

import androidx.test.platform.app.InstrumentationRegistry
import coil3.ImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import com.example.reserveapp.features.search.data.FirebaseWorkspaceRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Read-only check of the existing database; never adds or changes records. */
class WorkspaceDatabaseReadTest {
    @Test fun workspacePhotoUrlLoadsFromTheDatabase() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("readWorkspaceDatabase") == "true")
        withTimeout(30_000) {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val url = FirebaseWorkspaceRepository().getWorkspaces()
                .first { it.promotionalInfo.imageUrls.isNotEmpty() }.promotionalInfo.imageUrls.first()
            val loader = ImageLoader.Builder(context).build()
            try {
                val result = loader.execute(ImageRequest.Builder(context).data(url).size(720, 360).build())
                assertTrue("Workspace photo could not load: " + result, result is SuccessResult)
            } finally {
                loader.shutdown()
            }
        }
    }

    @Test fun getAndValueEventListenerReadExistingWorkspaceRecords() = runBlocking {
        assumeTrue(
            "Enable with -Pandroid.testInstrumentationRunnerArguments.readWorkspaceDatabase=true",
            InstrumentationRegistry.getArguments().getString("readWorkspaceDatabase") == "true",
        )
        withTimeout(30_000) {
            val repository = FirebaseWorkspaceRepository()
            val fetched = repository.getWorkspaces()
            assertTrue(fetched.isNotEmpty())
            assertTrue(fetched.all { it.id.isNotBlank() && it.name.isNotBlank() })
            val initialLiveSnapshot = repository.observeWorkspaces().first()
            assertTrue(initialLiveSnapshot.isNotEmpty())
            assertTrue(initialLiveSnapshot.any { live -> fetched.any { it.id == live.id } })
            // first() cancels collection, invoking awaitClose's removeEventListener.
        }
    }
}

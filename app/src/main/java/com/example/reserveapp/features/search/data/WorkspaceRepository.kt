package com.example.reserveapp.features.search.data

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.tasks.await

interface WorkspaceRepository {
    suspend fun getWorkspaces(): List<Workspace>
    fun observeWorkspaces(): Flow<List<Workspace>>
}

class FirebaseWorkspaceRepository(
    private val reference: DatabaseReference = FirebaseDatabase
        .getInstance("https://reserveit-69858-default-rtdb.firebaseio.com")
        .getReference("workspace"),
) : WorkspaceRepository {
    override suspend fun getWorkspaces(): List<Workspace> =
        reference.get().await().toWorkspaces()

    override fun observeWorkspaces(): Flow<List<Workspace>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    trySend(snapshot.toWorkspaces())
                } catch (failure: Exception) {
                    close(failure)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        reference.addValueEventListener(listener)
        awaitClose { reference.removeEventListener(listener) }
    }.buffer(Channel.CONFLATED)
}

internal fun DataSnapshot.toWorkspaces(): List<Workspace> = children.map { child ->
    workspaceFromValues(
        id = requireNotNull(child.key),
        values = child.value as? Map<*, *> ?: error("Workspace must be an object."),
    )
}

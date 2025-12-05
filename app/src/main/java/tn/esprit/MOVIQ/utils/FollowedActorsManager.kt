package tn.esprit.MOVIQ.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.MOVIQ.Models.ActorDetails
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.ContentType
import io.ktor.http.contentType

object FollowedActorsManager {
    private const val PREFS_NAME = "followed_actors_prefs"
    private const val KEY_FOLLOWED_ACTORS = "followed_actors"
    private const val KEY_LAST_SYNC = "last_sync"
    
    private fun getSharedPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    
    /**
     * Save actor locally and sync with backend
     */
    fun saveFollowedActor(context: Context, actorDetails: ActorDetails) {
        val followedActors = getFollowedActors(context).toMutableList()
        if (!followedActors.any { it.id == actorDetails.id }) {
            followedActors.add(actorDetails)
            saveFollowedActors(context, followedActors)
            
            // Sync with backend in background
            CoroutineScope(Dispatchers.IO).launch {
                syncActorToBackend(context, actorDetails)
            }
        }
    }
    
    /**
     * Remove actor locally and sync with backend
     */
    fun removeFollowedActor(context: Context, actorId: Int) {
        val followedActors = getFollowedActors(context).toMutableList()
        followedActors.removeAll { it.id == actorId }
        saveFollowedActors(context, followedActors)
        
        // Sync with backend in background
        CoroutineScope(Dispatchers.IO).launch {
            removeActorFromBackend(context, actorId)
        }
    }
    
    fun isActorFollowed(context: Context, actorId: Int): Boolean {
        return getFollowedActors(context).any { it.id == actorId }
    }
    
    /**
     * Get followed actors from local storage
     */
    fun getFollowedActors(context: Context): List<ActorDetails> {
        val prefs = getSharedPreferences(context)
        val json = prefs.getString(KEY_FOLLOWED_ACTORS, null) ?: return emptyList()
        
        return try {
            val type = object : TypeToken<List<ActorDetails>>() {}.type
            Gson().fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Sync followed actors from backend (call on app start or when needed)
     * Uses server data as source of truth
     */
    suspend fun syncFromBackend(context: Context): List<ActorDetails> = withContext(Dispatchers.IO) {
        try {
            val httpClient = KtorConfig.client
            val url = "${KtorConfig.BASE_URL}/api/recommendations/followed-actors"
            println("🔄 Syncing followed actors from backend: $url")
            
            val response = httpClient.get(url)
            
            println("📡 Response status: ${response.status.value}")
            
            if (response.status.value in 200..299) {
                val serverActors: List<ActorDetails> = response.body()
                println("✅ Received ${serverActors.size} actors from backend")
                
                // Log server actors details
                serverActors.forEach { actor ->
                    println("  📋 Server actor: ${actor.name} (ID: ${actor.id})")
                }
                
                // Use server data as source of truth
                // Merge with local actors that might not be on server yet
                val localActors = getFollowedActors(context)
                println("💾 Local cache has ${localActors.size} actors")
                
                // Log local actors details
                localActors.forEach { actor ->
                    println("  📋 Local actor: ${actor.name} (ID: ${actor.id})")
                }
                
                // Server is the source of truth - use ONLY server data
                // First, sync any local-only actors to server
                val serverActorIds = serverActors.map { it.id }.toSet()
                val localOnlyActors = localActors.filter { !serverActorIds.contains(it.id) }
                
                if (localOnlyActors.isNotEmpty()) {
                    println("📤 Syncing ${localOnlyActors.size} local-only actors to server...")
                    for (actor in localOnlyActors) {
                        try {
                            syncActorToBackend(context, actor)
                            println("✅ Synced actor ${actor.id} (${actor.name}) to server")
                        } catch (e: Exception) {
                            println("⚠️ Failed to sync actor ${actor.id} to server: ${e.message}")
                        }
                    }
                    // Re-fetch from server after syncing local actors
                    val updatedResponse = httpClient.get(url)
                    if (updatedResponse.status.value in 200..299) {
                        val updatedServerActors: List<ActorDetails> = updatedResponse.body()
                        println("✅ Re-fetched ${updatedServerActors.size} actors from server after sync")
                        updatedServerActors.forEach { actor ->
                            println("  ✨ Server actor: ${actor.name} (ID: ${actor.id})")
                        }
                        // Use updated server data as source of truth
                        saveFollowedActors(context, updatedServerActors)
                        val prefs = getSharedPreferences(context)
                        prefs.edit().putLong(KEY_LAST_SYNC, System.currentTimeMillis()).apply()
                        println("✅ Sync completed successfully - using ${updatedServerActors.size} actors from server")
                        return@withContext updatedServerActors
                    }
                }
                
                // Log final actors from server
                serverActors.forEach { actor ->
                    println("  ✨ Server actor (final): ${actor.name} (ID: ${actor.id})")
                }
                
                // Save server data to local cache (server is source of truth)
                saveFollowedActors(context, serverActors)
                
                // Update last sync time
                val prefs = getSharedPreferences(context)
                prefs.edit().putLong(KEY_LAST_SYNC, System.currentTimeMillis()).apply()
                
                println("✅ Sync completed successfully - using ${serverActors.size} actors from server ONLY")
                // Return server data ONLY (server is source of truth)
                return@withContext serverActors
            } else {
                println("❌ Backend returned status: ${response.status.value}")
            }
        } catch (e: Exception) {
            println("❌ Error syncing from backend: ${e.message}")
            e.printStackTrace()
        }
        
        println("⚠️ Using local cache as fallback")
        // Return local actors if sync fails
        return@withContext getFollowedActors(context)
    }
    
    /**
     * Sync local actors to backend (merge strategy)
     */
    suspend fun syncToBackend(context: Context) = withContext(Dispatchers.IO) {
        try {
            val localActors = getFollowedActors(context)
            val httpClient = KtorConfig.client
            
            val response = httpClient.post("${KtorConfig.BASE_URL}/api/recommendations/followed-actors/sync") {
                contentType(ContentType.Application.Json)
                setBody(mapOf("actors" to localActors))
            }
            
            if (response.status.value in 200..299) {
                val syncedActors: List<ActorDetails> = response.body()
                saveFollowedActors(context, syncedActors)
                
                val prefs = getSharedPreferences(context)
                prefs.edit().putLong(KEY_LAST_SYNC, System.currentTimeMillis()).apply()
            }
        } catch (e: Exception) {
            println("❌ Error syncing to backend: ${e.message}")
        }
    }
    
    private suspend fun syncActorToBackend(context: Context, actorDetails: ActorDetails) {
        try {
            val httpClient = KtorConfig.client
            httpClient.post("${KtorConfig.BASE_URL}/api/recommendations/followed-actors") {
                contentType(ContentType.Application.Json)
                setBody(actorDetails)
            }
        } catch (e: Exception) {
            println("❌ Error syncing actor to backend: ${e.message}")
        }
    }
    
    private suspend fun removeActorFromBackend(context: Context, actorId: Int) {
        try {
            val httpClient = KtorConfig.client
            httpClient.delete("${KtorConfig.BASE_URL}/api/recommendations/followed-actors/$actorId")
        } catch (e: Exception) {
            println("❌ Error removing actor from backend: ${e.message}")
        }
    }
    
    private fun mergeActors(local: List<ActorDetails>, server: List<ActorDetails>): List<ActorDetails> {
        // Server is the source of truth - use server data primarily
        // Only add local actors that haven't been synced to server yet
        val serverActorIds = server.map { it.id }.toSet()
        val localOnlyActors = local.filter { !serverActorIds.contains(it.id) }
        
        println("🔀 Merge details:")
        println("   Server actors: ${server.size} (IDs: ${serverActorIds.joinToString()})")
        println("   Local-only actors: ${localOnlyActors.size} (IDs: ${localOnlyActors.map { it.id }.joinToString()})")
        
        // Return server actors + local-only actors (which will be synced)
        val result = server + localOnlyActors
        println("   Final result: ${result.size} actors")
        
        return result
    }
    
    private fun saveFollowedActors(context: Context, actors: List<ActorDetails>) {
        val prefs = getSharedPreferences(context)
        val json = Gson().toJson(actors)
        prefs.edit().putString(KEY_FOLLOWED_ACTORS, json).apply()
    }
    
    fun clearAllFollowedActors(context: Context) {
        val prefs = getSharedPreferences(context)
        prefs.edit().remove(KEY_FOLLOWED_ACTORS).apply()
        prefs.edit().remove(KEY_LAST_SYNC).apply()
    }
}


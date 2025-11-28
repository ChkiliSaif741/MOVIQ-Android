package tn.esprit.MOVIQ.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import tn.esprit.MOVIQ.Models.ActorDetails

object FollowedActorsManager {
    private const val PREFS_NAME = "followed_actors_prefs"
    private const val KEY_FOLLOWED_ACTORS = "followed_actors"
    
    private fun getSharedPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    
    fun saveFollowedActor(context: Context, actorDetails: ActorDetails) {
        val followedActors = getFollowedActors(context).toMutableList()
        if (!followedActors.any { it.id == actorDetails.id }) {
            followedActors.add(actorDetails)
            saveFollowedActors(context, followedActors)
        }
    }
    
    fun removeFollowedActor(context: Context, actorId: Int) {
        val followedActors = getFollowedActors(context).toMutableList()
        followedActors.removeAll { it.id == actorId }
        saveFollowedActors(context, followedActors)
    }
    
    fun isActorFollowed(context: Context, actorId: Int): Boolean {
        return getFollowedActors(context).any { it.id == actorId }
    }
    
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
    
    private fun saveFollowedActors(context: Context, actors: List<ActorDetails>) {
        val prefs = getSharedPreferences(context)
        val json = Gson().toJson(actors)
        prefs.edit().putString(KEY_FOLLOWED_ACTORS, json).apply()
    }
    
    fun clearAllFollowedActors(context: Context) {
        val prefs = getSharedPreferences(context)
        prefs.edit().remove(KEY_FOLLOWED_ACTORS).apply()
    }
}


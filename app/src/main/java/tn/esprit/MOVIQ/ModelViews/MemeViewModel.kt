package tn.esprit.MOVIQ.ModelViews

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.*
import tn.esprit.MOVIQ.services.MemeService

sealed class MemeListState {
    object Loading : MemeListState()
    data class Success(val memes: List<Meme>, val hasMore: Boolean) : MemeListState()
    data class Error(val message: String) : MemeListState()
}

sealed class MemeGenerateState {
    object Idle : MemeGenerateState()
    object Loading : MemeGenerateState()
    data class Success(val meme: Meme) : MemeGenerateState()
    data class Error(val message: String) : MemeGenerateState()
}

class MemeViewModel(application: Application) : AndroidViewModel(application) {

    private val service = MemeService.getInstance()

    // Community memes
    private val _communityState = MutableStateFlow<MemeListState>(MemeListState.Loading)
    val communityState: StateFlow<MemeListState> = _communityState.asStateFlow()
    private val _communityMemes = mutableListOf<Meme>()
    private var communityPage = 1

    // My memes
    private val _myMemesState = MutableStateFlow<MemeListState>(MemeListState.Loading)
    val myMemesState: StateFlow<MemeListState> = _myMemesState.asStateFlow()
    private val _myMemes = mutableListOf<Meme>()
    private var myMemesPage = 1

    // Generate state
    private val _generateState = MutableStateFlow<MemeGenerateState>(MemeGenerateState.Idle)
    val generateState: StateFlow<MemeGenerateState> = _generateState.asStateFlow()

    // Templates
    private val _templates = MutableStateFlow<List<MemeTemplate>>(emptyList())
    val templates: StateFlow<List<MemeTemplate>> = _templates.asStateFlow()

    // Selected template for creation
    private val _selectedTemplate = MutableStateFlow<MemeTemplate?>(null)
    val selectedTemplate: StateFlow<MemeTemplate?> = _selectedTemplate.asStateFlow()

    // TMDB content search
    private val _searchResults = MutableStateFlow<List<TmdbContent>>(emptyList())
    val searchResults: StateFlow<List<TmdbContent>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _selectedContent = MutableStateFlow<TmdbContent?>(null)
    val selectedContent: StateFlow<TmdbContent?> = _selectedContent.asStateFlow()

    init {
        loadCommunityMemes()
        loadTemplates()
    }

    fun loadCommunityMemes(refresh: Boolean = false) {
        if (refresh) {
            communityPage = 1
            _communityMemes.clear()
        }

        viewModelScope.launch {
            _communityState.value = if (_communityMemes.isEmpty()) MemeListState.Loading else _communityState.value

            val result = service.getCommunityMemes(communityPage)
            if (result != null) {
                // Filter out duplicates
                val existingIds = _communityMemes.map { it._id }.toSet()
                val newMemes = result.memes.filterNot { it._id in existingIds }
                _communityMemes.addAll(newMemes)
                _communityState.value = MemeListState.Success(_communityMemes.toList(), result.hasMore)
                if (result.hasMore) communityPage++
            } else {
                _communityState.value = MemeListState.Error("Failed to load memes")
            }
        }
    }

    fun loadMyMemes(refresh: Boolean = false) {
        if (refresh) {
            myMemesPage = 1
            _myMemes.clear()
        }

        viewModelScope.launch {
            _myMemesState.value = if (_myMemes.isEmpty()) MemeListState.Loading else _myMemesState.value

            val result = service.getMyMemes(myMemesPage)
            if (result != null) {
                // Filter out duplicates
                val existingIds = _myMemes.map { it._id }.toSet()
                val newMemes = result.memes.filterNot { it._id in existingIds }
                _myMemes.addAll(newMemes)
                _myMemesState.value = MemeListState.Success(_myMemes.toList(), result.hasMore)
                if (result.hasMore) myMemesPage++
            } else {
                _myMemesState.value = MemeListState.Error("Failed to load memes")
            }
        }
    }

    fun loadTemplates() {
        viewModelScope.launch {
            val result = service.getTemplates()
            if (result != null) {
                _templates.value = result
            }
        }
    }

    fun selectTemplate(template: MemeTemplate) {
        _selectedTemplate.value = template
    }

    fun clearSelectedTemplate() {
        _selectedTemplate.value = null
    }

    fun searchTmdbContent(query: String) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }

        viewModelScope.launch {
            _isSearching.value = true
            val result = service.searchTmdbContent(query)
            _searchResults.value = result?.results ?: emptyList()
            _isSearching.value = false
        }
    }

    fun selectContent(content: TmdbContent) {
        _selectedContent.value = content
    }

    fun clearSelectedContent() {
        _selectedContent.value = null
        _searchResults.value = emptyList()
    }

    // Prepend a new meme to the lists without full reload
    fun prependNewMeme(meme: Meme) {
        // 1. Add to My Memes
        if (_myMemes.none { it._id == meme._id }) {
            _myMemes.add(0, meme)
            _myMemesState.value = MemeListState.Success(_myMemes.toList(), (_myMemesState.value as? MemeListState.Success)?.hasMore ?: false)
        }
        
        // 2. Add to Community Memes (if public)
        if (meme.isPublic && _communityMemes.none { it._id == meme._id }) {
            _communityMemes.add(0, meme)
            _communityState.value = MemeListState.Success(_communityMemes.toList(), (_communityState.value as? MemeListState.Success)?.hasMore ?: false)
        }
    }

    fun generateAiMeme(tmdbId: Int, tmdbType: String, templateId: String, tone: String? = null) {
        if (_generateState.value is MemeGenerateState.Loading) return

        viewModelScope.launch {
            _generateState.value = MemeGenerateState.Loading

            val request = GenerateAiMemeRequest(
                tmdbId = tmdbId,
                tmdbType = tmdbType,
                templateId = templateId,
                tone = tone
            )

            val result = service.generateAiMeme(request)
            if (result != null) {
                _generateState.value = MemeGenerateState.Success(result)
                // Meme will be prepended by prependNewMeme() call from UI
            } else {
                _generateState.value = MemeGenerateState.Error("Failed to generate meme")
            }
        }
    }

    fun uploadManualMeme(
        file: java.io.File,
        templateId: String,
        templateName: String,
        captions: Map<String, String>,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _generateState.value = MemeGenerateState.Loading
            
            // 1. Upload Image
            val memeUrl = service.uploadManualMeme(file)
            if (memeUrl != null) {
                // 2. Create Meme Record
                val request = CreateManualMemeRequest(
                    tmdbId = _selectedContent.value?.id ?: 0,
                    tmdbType = _selectedContent.value?.media_type ?: "movie",
                    title = _selectedContent.value?.displayTitle ?: "Manual Meme",
                    posterPath = _selectedContent.value?.poster_path, // Could be null
                    templateId = templateId,
                    templateName = templateName,
                    captions = captions,
                    memeUrl = memeUrl
                )

                val result = service.createManualMeme(request)
                if (result != null) {
                    _generateState.value = MemeGenerateState.Success(result)
                    // Meme will be prepended by prependNewMeme() call from UI
                    onSuccess()
                } else {
                    _generateState.value = MemeGenerateState.Error("Failed to save meme record")
                    onError("Failed to save meme record")
                }
            } else {
                _generateState.value = MemeGenerateState.Error("Failed to upload meme image")
                onError("Failed to upload meme image")
            }
        }
    }

    fun createManualMeme(
        tmdbId: Int,
        tmdbType: String,
        title: String,
        templateId: String,
        templateName: String,
        captions: Map<String, String>
    ) {
        if (_generateState.value is MemeGenerateState.Loading) return

        viewModelScope.launch {
            _generateState.value = MemeGenerateState.Loading

            val request = CreateManualMemeRequest(
                tmdbId = tmdbId,
                tmdbType = tmdbType,
                title = title,
                templateId = templateId,
                templateName = templateName,
                captions = captions
            )

            val result = service.createManualMeme(request)
            if (result != null) {
                _generateState.value = MemeGenerateState.Success(result)
                // Add to my memes
                _myMemes.add(0, result)
                _myMemesState.value = MemeListState.Success(_myMemes.toList(), true)
            } else {
                _generateState.value = MemeGenerateState.Error("Failed to create meme")
            }
        }
    }

    fun likeMeme(memeId: String) {
        viewModelScope.launch {
            service.likeMeme(memeId)
            // Update local state
            updateMemeInList(_communityMemes, memeId) { it.copy(likes = it.likes + 1) }
            updateMemeInList(_myMemes, memeId) { it.copy(likes = it.likes + 1) }
        }
    }

    fun shareMeme(memeId: String) {
        viewModelScope.launch {
            service.shareMeme(memeId)
        }
    }

    fun resetGenerateState() {
        _generateState.value = MemeGenerateState.Idle
    }

    private fun updateMemeInList(list: MutableList<Meme>, memeId: String, update: (Meme) -> Meme) {
        val index = list.indexOfFirst { it._id == memeId }
        if (index >= 0) {
            list[index] = update(list[index])
        }
    }
}

package tn.esprit.MOVIQ.ModelViews.Recommendation

import android.graphics.Bitmap
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.Movie
import tn.esprit.MOVIQ.Models.FaceBounds
import tn.esprit.MOVIQ.services.RecommendationService
import java.io.ByteArrayOutputStream
import java.util.Date

data class VisionAnalysisResult(
    val genres: List<String>,
    val mood: String,
    val confidence: Int,
    val detectedElements: List<String>,
    val colorPalette: List<String>,
    val recommendedMovies: List<Movie>,
    val analysisText: String,
    val timestamp: Date
)

data class VisionAnalysisHistory(
    val _id: String,
    val userId: String,
    val imageThumbnail: String,
    val result: VisionAnalysisResult,
    val timestamp: Date
)

data class ValidatedFaceToken(
    val faceToken: String,
    val actorName: String
)

// MARK: - Gemini Film Detection Models
data class FilmSubject(
    val label: String,
    val type: String, // "actor", "poster", "character", "other"
    val confidence: Double,
    val bounding_box: List<Double>? = null,
    val metadata: Map<String, Any>? = null
)

data class GeminiFilmDetectionResult(
    val decision: String, // "film" or "not_film"
    val subjects: List<FilmSubject>? = null,
    val confidence: Double? = null,
    val timestamp: String? = null
)


class VisionViewModel : ViewModel() {
    private val recommendationService = RecommendationService.getInstance()

    // UI State
    private val _selectedImage = MutableStateFlow<Bitmap?>(null)
    val selectedImage: StateFlow<Bitmap?> = _selectedImage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isLoadingMovies = MutableStateFlow(false)
    val isLoadingMovies: StateFlow<Boolean> = _isLoadingMovies.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _infoMessage = MutableStateFlow<String?>(null)
    val infoMessage: StateFlow<String?> = _infoMessage.asStateFlow()

    private val _detectedActorName = MutableStateFlow<String?>(null)
    val detectedActorName: StateFlow<String?> = _detectedActorName.asStateFlow()

    private val _analysisResult = MutableStateFlow<VisionAnalysisResult?>(null)
    val analysisResult: StateFlow<VisionAnalysisResult?> = _analysisResult.asStateFlow()

    private val _suggestedMovies = MutableStateFlow<List<Movie>>(emptyList())
    val suggestedMovies: StateFlow<List<Movie>> = _suggestedMovies.asStateFlow()

    private val _detectedItems = MutableStateFlow<List<String>>(emptyList())
    val detectedItems: StateFlow<List<String>> = _detectedItems.asStateFlow()

    private val _confidence = MutableStateFlow(0)
    val confidence: StateFlow<Int> = _confidence.asStateFlow()

    private val _colorPalette = MutableStateFlow<List<String>>(emptyList())
    val colorPalette: StateFlow<List<String>> = _colorPalette.asStateFlow()

    private val _mood = MutableStateFlow("")
    val mood: StateFlow<String> = _mood.asStateFlow()

    private val _analysisText = MutableStateFlow("")
    val analysisText: StateFlow<String> = _analysisText.asStateFlow()

    private val _analysisHistory = MutableStateFlow<List<VisionAnalysisHistory>>(emptyList())
    val analysisHistory: StateFlow<List<VisionAnalysisHistory>> = _analysisHistory.asStateFlow()

    private val _analysisType = MutableStateFlow("actor")
    val analysisType: StateFlow<String> = _analysisType.asStateFlow()

    private val _showValidationPrompt = MutableStateFlow(false)
    val showValidationPrompt: StateFlow<Boolean> = _showValidationPrompt.asStateFlow()

    private val _validatedTokens = MutableStateFlow<List<ValidatedFaceToken>>(emptyList())
    val validatedTokens: StateFlow<List<ValidatedFaceToken>> = _validatedTokens.asStateFlow()

    private val _detectedSubjects = MutableStateFlow<List<FilmSubject>>(emptyList())
    val detectedSubjects: StateFlow<List<FilmSubject>> = _detectedSubjects.asStateFlow()

    private val _faceBounds = MutableStateFlow<FaceBounds?>(null)
    val faceBounds: StateFlow<FaceBounds?> = _faceBounds.asStateFlow()

    val analysisTypes = listOf("actor", "movie")
    
    fun setFaceBounds(bounds: FaceBounds?) {
        _faceBounds.value = bounds
    }

    // MARK: - Analyze Image
    fun analyzeImage(bitmap: Bitmap) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null
                _infoMessage.value = null
                _selectedImage.value = bitmap
                _faceBounds.value = null // Réinitialiser les bounds

                // Convert bitmap to base64
                val base64Image = bitmapToBase64(bitmap)

                // Use Gemini for film detection if analyzing actor or movie
                if (_analysisType.value == "actor" || _analysisType.value == "movie") {
                    val geminiResult = recommendationService.detectFilmSubjects(
                        imageData = base64Image,
                        mimeType = "image/jpeg"
                    )
                    
                    _confidence.value = ((geminiResult.confidence ?: 0.0) * 100).toInt()
                    val subjects = geminiResult.subjects ?: emptyList()
                    _detectedSubjects.value = subjects
                    
                    // Extraire les coordonnées du visage UNIQUEMENT pour le type "actor"
                    // Pour "movie", on détecte une affiche, donc pas de faceBounds
                    if (_analysisType.value == "actor") {
                        // Chercher un sujet de type "actor" avec bounding_box
                        val actorSubject = subjects.firstOrNull { 
                            it.type == "actor" && it.bounding_box != null && it.bounding_box!!.size >= 4 
                        }
                        
                        actorSubject?.bounding_box?.let { bbox ->
                            if (bbox.size >= 4) {
                                // bbox est normalisé [x1, y1, x2, y2] entre 0 et 1
                                val x1 = bbox[0].toFloat()
                                val y1 = bbox[1].toFloat()
                                val x2 = bbox[2].toFloat()
                                val y2 = bbox[3].toFloat()
                                
                                android.util.Log.d("VisionViewModel", "✅ Face bounds détecté: x=$x1, y=$y1, width=${x2-x1}, height=${y2-y1}")
                                
                                // Calculer les bounds (on les convertira en dp dans le composable)
                                setFaceBounds(
                                    FaceBounds(
                                        x = x1,
                                        y = y1,
                                        width = (x2 - x1),
                                        height = (y2 - y1)
                                    )
                                )
                            } else {
                                android.util.Log.d("VisionViewModel", "⚠️ Bounding box invalide (taille < 4)")
                                setFaceBounds(null)
                            }
                        } ?: run {
                            android.util.Log.d("VisionViewModel", "⚠️ Aucun acteur avec bounding_box trouvé. Sujets: ${subjects.size}")
                            setFaceBounds(null)
                        }
                    } else {
                        // Pour "movie", pas de faceBounds
                        setFaceBounds(null)
                    }
                    
                    // Check for movie poster detection
                    val posterSubject = subjects.firstOrNull { it.type == "poster" }
                    if (posterSubject != null) {
                        // Extract movie title from metadata
                        val movieTitle = (posterSubject.metadata?.get("possible_movie_title") as? String)
                            ?: posterSubject.label
                        
                        // If user selected "actor" but poster detected
                        if (_analysisType.value == "actor") {
                            _infoMessage.value = "ℹ️ Un poster de film a été détecté. Essayez le mode 'Movie' pour de meilleurs résultats."
                        }
                        
                        _detectedItems.value = listOf(movieTitle)
                        _detectedActorName.value = movieTitle
                        _analysisText.value = "🎬 $movieTitle"
                        searchMoviesByTitle(movieTitle)
                    } else {
                        // Actor / other subjects
                        _detectedItems.value = subjects.map { 
                            "${it.label} (${it.type})"
                        }
                        
                        val mainSubject = subjects.firstOrNull()
                        if (mainSubject != null) {
                            _detectedActorName.value = mainSubject.label
                            _analysisText.value = generateUserFriendlyAnalysisText(
                                analysisType = _analysisType.value,
                                detectedElements = _detectedItems.value,
                                confidence = _confidence.value
                            )
                            
                            // If user selected "movie" but actor detected
                            if (_analysisType.value == "movie" && mainSubject.type == "actor") {
                                _infoMessage.value = "ℹ️ Un acteur a été détecté au lieu d'un poster de film. Essayez le mode 'Actor' pour voir tous ses films."
                                _suggestedMovies.value = emptyList()
                            } else if (mainSubject.type == "actor") {
                                val actorName = mainSubject.label.replace("acteur: ", "").replace("actor: ", "").trim()
                                if (actorName.isNotEmpty()) {
                                    searchMoviesByActor(actorName)
                                }
                            } else if (mainSubject.type == "character") {
                                if (_analysisType.value == "actor") {
                                    _infoMessage.value = "ℹ️ Un personnage a été détecté, mais pas l'acteur. Essayez une photo de l'acteur directement pour voir ses films."
                                } else {
                                    _infoMessage.value = "ℹ️ Un personnage a été détecté. Pour voir les films, essayez une photo de l'acteur ou un poster de film."
                                }
                            } else {
                                if (_analysisType.value == "actor") {
                                    _infoMessage.value = "ℹ️ Aucun acteur de cinéma détecté. Assurez-vous que l'image contient une photo d'acteur connu."
                                } else if (_analysisType.value == "movie") {
                                    _infoMessage.value = "ℹ️ Aucun poster de film détecté. Assurez-vous que l'image contient un poster de film ou essayez le mode 'Actor' pour une photo d'acteur."
                                } else {
                                    _infoMessage.value = "ℹ️ Aucun élément cinématographique détecté. Assurez-vous que l'image contient un acteur, un poster de film ou un personnage."
                                }
                            }
                        } else {
                            if (_analysisType.value == "actor") {
                                _infoMessage.value = "ℹ️ Aucun acteur détecté dans l'image. Veuillez essayer avec une photo claire d'un acteur de cinéma."
                            } else if (_analysisType.value == "movie") {
                                _infoMessage.value = "ℹ️ Aucun poster de film détecté. Veuillez essayer avec une image de poster de film ou le mode 'Actor' pour une photo d'acteur."
                            } else {
                                _infoMessage.value = "ℹ️ Aucun élément cinématographique détecté. Veuillez essayer avec une photo d'acteur ou un poster de film."
                            }
                        }
                    }
                }
                
                _isLoading.value = false
            } catch (e: Exception) {
                _isLoading.value = false
                
                // Check if it's a timeout error
                val isTimeout = e.message?.contains("timeout", ignoreCase = true) == true ||
                        e.message?.contains("timed out", ignoreCase = true) == true ||
                        e.cause?.message?.contains("timeout", ignoreCase = true) == true ||
                        e.cause?.message?.contains("timed out", ignoreCase = true) == true ||
                        e.javaClass.simpleName.contains("Timeout", ignoreCase = true)
                
                if (isTimeout) {
                    _infoMessage.value = "⏱️ Le traitement de l'image prend trop de temps. Veuillez essayer avec une image plus claire et de meilleure qualité."
                    _errorMessage.value = null
                } else {
                    _errorMessage.value = "Erreur: ${e.localizedMessage}"
                    _infoMessage.value = null
                }
            }
        }
    }
    
    // MARK: - Search Movies by Actor
    fun searchMoviesByActor(actorName: String) {
        viewModelScope.launch {
            try {
                _isLoadingMovies.value = true
                _suggestedMovies.value = emptyList()
                _infoMessage.value = null
                
                val moviesWithActor = recommendationService.getMoviesByActor(actorName = actorName, limit = null)
                
                android.util.Log.d("VisionViewModel", "✅ Found ${moviesWithActor.size} movies for actor: $actorName")
                
                _suggestedMovies.value = moviesWithActor
                _isLoadingMovies.value = false
                
                android.util.Log.d("VisionViewModel", "📊 Suggested movies count after update: ${_suggestedMovies.value.size}")
                
                if (moviesWithActor.isEmpty()) {
                    _infoMessage.value = "ℹ️ $actorName a été détecté(e), mais aucun film n'a été trouvé dans notre base de données. Cette personne n'est peut-être pas une actrice/acteur de cinéma, ou les informations ne sont pas disponibles."
                    _errorMessage.value = null
                } else {
                    _infoMessage.value = null
                }
            } catch (e: Exception) {
                _isLoadingMovies.value = false
                
                // Check if it's a timeout error
                val isTimeout = e.message?.contains("timeout", ignoreCase = true) == true ||
                        e.message?.contains("timed out", ignoreCase = true) == true ||
                        e.cause?.message?.contains("timeout", ignoreCase = true) == true ||
                        e.cause?.message?.contains("timed out", ignoreCase = true) == true ||
                        e.javaClass.simpleName.contains("Timeout", ignoreCase = true)
                
                if (isTimeout) {
                    _infoMessage.value = "⏱️ La recherche des films prend trop de temps. Veuillez réessayer avec une image plus claire de l'acteur."
                    _errorMessage.value = null
                } else {
                    _errorMessage.value = "Erreur lors de la recherche: ${e.localizedMessage}"
                    _infoMessage.value = null
                }
            }
        }
    }
    
    // MARK: - Search Movies by Title
    fun searchMoviesByTitle(movieTitle: String) {
        viewModelScope.launch {
            try {
                _isLoadingMovies.value = true
                _suggestedMovies.value = emptyList()
                _infoMessage.value = null
                
                val movies = recommendationService.searchMoviesByTitle(movieTitle = movieTitle, limit = 50)
                
                _suggestedMovies.value = movies
                _isLoadingMovies.value = false
                
                if (movies.isEmpty()) {
                    _infoMessage.value = "ℹ️ Le film '$movieTitle' n'a pas été trouvé dans notre base de données."
                    _errorMessage.value = null
                } else {
                    _infoMessage.value = null
                }
            } catch (e: Exception) {
                _isLoadingMovies.value = false
                
                // Check if it's a timeout error
                val isTimeout = e.message?.contains("timeout", ignoreCase = true) == true ||
                        e.message?.contains("timed out", ignoreCase = true) == true ||
                        e.cause?.message?.contains("timeout", ignoreCase = true) == true ||
                        e.cause?.message?.contains("timed out", ignoreCase = true) == true ||
                        e.javaClass.simpleName.contains("Timeout", ignoreCase = true)
                
                if (isTimeout) {
                    _infoMessage.value = "⏱️ La recherche du film prend trop de temps. Veuillez réessayer avec une image de poster plus claire."
                    _errorMessage.value = null
                } else {
                    _errorMessage.value = "Erreur lors de la recherche: ${e.localizedMessage}"
                    _infoMessage.value = null
                }
            }
        }
    }

    // MARK: - Get Analysis History
    fun getAnalysisHistory() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null

                val history = recommendationService.getAnalysisHistory(limit = 10)
                _analysisHistory.value = history
                _isLoading.value = false
            } catch (e: Exception) {
                _errorMessage.value = "Erreur lors du chargement de l'historique"
                _isLoading.value = false
            }
        }
    }

    // MARK: - Delete Analysis
    fun deleteAnalysis(analysisId: String) {
        viewModelScope.launch {
            try {
                val success = recommendationService.deleteAnalysis(analysisId)
                if (success) {
                    _analysisHistory.value = _analysisHistory.value.filter { it._id != analysisId }
                } else {
                    _errorMessage.value = "Impossible de supprimer l'analyse"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Erreur: ${e.localizedMessage}"
            }
        }
    }

    // MARK: - Get Confidence Percentage
    fun getConfidencePercentage(): String {
        return "${_confidence.value}%"
    }

    // MARK: - Get Confidence Label
    fun getConfidenceLabel(): String {
        return when {
            _confidence.value > 80 -> "Very confident"
            _confidence.value > 60 -> "Fairly confident"
            _confidence.value > 40 -> "Moderately confident"
            else -> "Low confidence"
        }
    }

    // MARK: - Set Analysis Type
    fun setAnalysisType(type: String) {
        // Log pour déboguer
        android.util.Log.d("VisionViewModel", "setAnalysisType called: current=${_analysisType.value}, new=$type")
        
        // Si le type change, supprimer l'image et réinitialiser les résultats
        if (_analysisType.value != type) {
            // Supprimer l'image sélectionnée AVANT de changer le type
            _selectedImage.value = null
            
            // Réinitialiser tous les résultats
            _suggestedMovies.value = emptyList()
            _detectedItems.value = emptyList()
            _detectedActorName.value = null
            _analysisText.value = ""
            _errorMessage.value = null
            _infoMessage.value = null
            _confidence.value = 0
            _detectedSubjects.value = emptyList()
            _analysisResult.value = null
            _faceBounds.value = null
            _isLoading.value = false
            _isLoadingMovies.value = false
            
            // Changer le type APRÈS avoir réinitialisé
            _analysisType.value = type
            
            android.util.Log.d("VisionViewModel", "Analysis type changed to: $type")
        }
    }

    // MARK: - Register Validated Face Token
    fun registerValidatedFaceToken(faceToken: String, actorName: String) {
        viewModelScope.launch {
            try {
                recommendationService.registerValidatedFaceToken(
                    faceToken = faceToken,
                    actorName = actorName
                )

                _validatedTokens.value = _validatedTokens.value + ValidatedFaceToken(faceToken, actorName)
                _errorMessage.value = null
                _showValidationPrompt.value = false
            } catch (e: Exception) {
                _errorMessage.value = "Erreur lors de l'enregistrement: ${e.localizedMessage}"
            }
        }
    }

    // MARK: - Get Validated Tokens
    fun getValidatedTokens() {
        viewModelScope.launch {
            try {
                val tokens = recommendationService.getValidatedTokens()
                _validatedTokens.value = tokens
            } catch (e: Exception) {
                _errorMessage.value = "Erreur lors du chargement des tokens"
            }
        }
    }

    // MARK: - Clear Validated Tokens
    fun clearValidatedTokens() {
        viewModelScope.launch {
            try {
                recommendationService.clearValidatedTokens()
                _validatedTokens.value = emptyList()
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Erreur lors de la suppression des tokens"
            }
        }
    }

    // MARK: - Show Validation Prompt
    fun showValidationPrompt() {
        _showValidationPrompt.value = true
    }

    // MARK: - Hide Validation Prompt
    fun hideValidationPrompt() {
        _showValidationPrompt.value = false
    }

    // MARK: - Reset
    fun reset() {
        _selectedImage.value = null
        _suggestedMovies.value = emptyList()
        _detectedItems.value = emptyList()
        _detectedSubjects.value = emptyList()
        _confidence.value = 0
        _faceBounds.value = null
        _errorMessage.value = null
        _infoMessage.value = null
        _detectedActorName.value = null
        _analysisResult.value = null
        _colorPalette.value = emptyList()
        _mood.value = ""
        _analysisText.value = ""
        _showValidationPrompt.value = false
        _isLoadingMovies.value = false
    }

    // MARK: - Helper Methods
    private fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        val imageBytes = outputStream.toByteArray()
        return Base64.encodeToString(imageBytes, Base64.DEFAULT)
    }
    
    // MARK: - Generate User-Friendly Analysis Text
    private fun generateUserFriendlyAnalysisText(
        analysisType: String,
        detectedElements: List<String>,
        confidence: Int
    ): String {
        return when (analysisType) {
            "actor" -> {
                if (detectedElements.isNotEmpty()) {
                    val actorName = detectedElements.firstOrNull()?.replace("acteur: ", "")?.replace("actor: ", "")?.replace(" (actor)", "")?.trim() ?: "Actor"
                    "🎭 $actorName identified with ${confidence}% confidence"
                } else {
                    "No actor detected in the image"
                }
            }
            "movie" -> {
                if (detectedElements.isNotEmpty()) {
                    val movieTitle = detectedElements.firstOrNull() ?: "Film"
                    "🎬 $movieTitle identified with ${confidence}% confidence"
                } else {
                    "No movie poster detected in the image"
                }
            }
            else -> {
                if (detectedElements.isNotEmpty()) {
                    val elements = detectedElements.take(3).joinToString(", ")
                    "Éléments détectés : $elements"
                } else {
                    "Analyse effectuée avec ${confidence}% de confiance"
                }
            }
        }
    }
}

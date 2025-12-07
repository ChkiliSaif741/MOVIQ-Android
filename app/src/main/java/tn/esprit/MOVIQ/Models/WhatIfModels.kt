package tn.esprit.MOVIQ.Models

import kotlinx.serialization.Serializable

@Serializable
data class WhatIfRequest(
    val showName: String,
    val whatIfPrompt: String
)

@Serializable
data class WhatIfContinueRequest(
    val whatIfId: String,
    val chosenId: String? // "a", "b", or "c"
)

@Serializable
data class WhatIfChoice(
    val id: String? = null,
    val text: String? = null,
    val previewLine: String? = null,
    val consequence: String? = null
)

@Serializable
data class WhatIfAudio(
    val narration: String,
    val choices: WhatIfChoicesAudio
)

@Serializable
data class WhatIfChoicesAudio(
    val a: String,
    val b: String,
    val c: String
)

@Serializable
data class WhatIfResponse(
    val whatIfId: String,
    val title: String,
    val scene: String,
    val audio: WhatIfAudio,
    val choices: List<WhatIfChoice>? = null,
    val isEnded: Boolean? = false
)

@Serializable
data class SavedScenario(
    val _id: String,
    val whatIfId: String,
    val showName: String,
    val initialPrompt: String,
    val title: String,
    val isEnded: Boolean,
    val updatedAt: String,
    val lastResponse: WhatIfResponse
)

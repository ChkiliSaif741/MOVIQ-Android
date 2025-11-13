package tn.esprit.MOVIQ.Views

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.ModelViews.AppViewModel
import tn.esprit.MOVIQ.Models.MovieGenre
import tn.esprit.MOVIQ.Models.UpdateUserData
import java.io.File
import java.io.FileOutputStream
import tn.esprit.MOVIQ.services.UserService
import tn.esprit.MOVIQ.ui.theme.PrimaryPurple
import tn.esprit.MOVIQ.utils.KtorConfig
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImprovedOnboardingScreen(
    appViewModel: AppViewModel,
    onComplete: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userService = remember { UserService() }
    
    var currentStep by remember { mutableIntStateOf(0) }
    val totalSteps = 5 // Changed from 4 to 5
    
    // Step 1: Personal Info
    var selectedDate by remember { mutableStateOf<Date?>(null) }
    var selectedGender by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var bio by remember { mutableStateOf("") }
    
    // Step 2: Movie Preferences
    var selectedGenres by remember { mutableStateOf(setOf<MovieGenre>()) }
    var watchFrequency by remember { mutableStateOf("Weekly") }
    
    // Step 3: Language & Location
    var country by remember { mutableStateOf("") }
    var selectedLanguages by remember { mutableStateOf(setOf("English")) }
    var showCountryPicker by remember { mutableStateOf(false) }
    
    // Step 4: Watch Frequency & Summary (moved from step 2)
    
    // Step 5: Avatar Upload
    var selectedImageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    
    // Photo picker launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }
    
    // State
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    
    val progress = (currentStep + 1) / totalSteps.toFloat()
    val canProceed = when (currentStep) {
        0 -> selectedDate != null && selectedGender.isNotEmpty()
        1 -> selectedGenres.isNotEmpty()
        2 -> true
        3 -> watchFrequency.isNotEmpty()
        4 -> true // Avatar step - can always proceed
        else -> false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Progress Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 60.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                    color = PrimaryPurple,
                    trackColor = Color.White.copy(alpha = 0.3f)
                )
                
                Text(
                    text = "Step ${currentStep + 1} of $totalSteps",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Content based on current step
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (currentStep) {
                    0 -> PersonalInfoStep(
                        selectedDate = selectedDate,
                        selectedGender = selectedGender,
                        bio = bio,
                        onDateClick = { showDatePicker = true },
                        onGenderChange = { selectedGender = it },
                        onBioChange = { bio = it },
                        dateFormat = dateFormat
                    )
                    1 -> MoviePreferencesStep(
                        selectedGenres = selectedGenres,
                        onGenreToggle = { genre ->
                            selectedGenres = if (selectedGenres.contains(genre)) {
                                selectedGenres - genre
                            } else {
                                selectedGenres + genre
                            }
                        }
                    )
                    2 -> LanguageCountryStep(
                        country = country,
                        selectedLanguages = selectedLanguages,
                        onCountryClick = { showCountryPicker = true },
                        onLanguageToggle = { lang ->
                            selectedLanguages = if (selectedLanguages.contains(lang)) {
                                selectedLanguages - lang
                            } else {
                                selectedLanguages + lang
                            }
                        }
                    )
                    3 -> FrequencySummaryStep(
                        watchFrequency = watchFrequency,
                        onFrequencyChange = { watchFrequency = it },
                        selectedGenres = selectedGenres,
                        selectedLanguages = selectedLanguages
                    )
                    4 -> AvatarUploadStep(
                        selectedImageUri = selectedImageUri,
                        onUploadClick = {
                            photoPickerLauncher.launch(
                                androidx.activity.result.PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                        onSkipClick = { selectedImageUri = null },
                        username = appViewModel.userProfile?.username ?: "",
                        gender = selectedGender
                    )
                }
            }

            // Error message
            errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            // Navigation Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back button
                if (currentStep > 0) {
                    OutlinedButton(
                        onClick = { currentStep-- },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Back")
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Skip button (for steps 1-3)
                    if (currentStep > 0) {
                        TextButton(onClick = {
                            if (currentStep < totalSteps - 1) {
                                currentStep++
                            }
                        }) {
                            Text("Skip", color = Color.White.copy(alpha = 0.6f))
                        }
                    }

                    // Next/Finish button
                    Button(
                        onClick = {
                            if (currentStep < totalSteps - 1) {
                                currentStep++
                            } else {
                                // Save and complete
                                scope.launch {
                                    isLoading = true
                                    errorMessage = null
                                    
                                    try {
                                        val accessToken = KtorConfig.tokenManager?.getAccessToken()
                                        
                                        if (accessToken == null) {
                                            errorMessage = "Not authenticated. Please login again."
                                            println("❌ No access token found")
                                            isLoading = false
                                            return@launch
                                        }
                                        
                                        if (selectedDate == null) {
                                            errorMessage = "Please select your date of birth"
                                            println("❌ No date selected")
                                            isLoading = false
                                            return@launch
                                        }
                                        
                                        println("🚀 Starting onboarding completion...")
                                        
                                        // Prepare data for API
                                        val genderValue = when (selectedGender.lowercase()) {
                                            "female" -> "girl"
                                            "male" -> "boy"
                                            else -> "other"
                                        }
                                        
                                        // Send all data to backend
                                        val updateData = UpdateUserData(
                                            dateOfBirth = dateFormat.format(selectedDate!!),
                                            gender = genderValue,
                                            bio = bio.ifEmpty { null },
                                            country = country.ifEmpty { null },
                                            preferredLanguages = selectedLanguages.toList(),
                                            favoriteGenres = selectedGenres.map { it.displayName },
                                            watchFrequency = watchFrequency
                                        )
                                        
                                        println("📤 Updating user profile...")
                                        // Call API to update user profile
                                        userService.updateUserProfile(accessToken, updateData)
                                        println("✅ User profile updated successfully")
                                        
                                        // Upload avatar if user selected an image
                                        if (selectedImageUri != null) {
                                            try {
                                                println("📤 Uploading avatar...")
                                                val imageFile = uriToFile(context, selectedImageUri!!)
                                                if (imageFile != null) {
                                                    userService.uploadAvatar(accessToken, imageFile)
                                                    imageFile.delete() // Clean up temp file
                                                    println("✅ Avatar uploaded successfully")
                                                } else {
                                                    println("⚠️ Failed to convert URI to file")
                                                }
                                            } catch (e: Exception) {
                                                println("⚠️ Avatar upload failed: ${e.message}")
                                                e.printStackTrace()
                                                // Don't fail the whole onboarding if avatar upload fails
                                            }
                                        }
                                        
                                        // Save preferences locally as backup
                                        savePreferencesLocally(
                                            context = context,
                                            genres = selectedGenres.map { it.displayName },
                                            frequency = watchFrequency,
                                            country = country,
                                            languages = selectedLanguages.toList()
                                        )
                                        println("✅ Preferences saved locally")
                                        
                                        // Mark setup as complete in AppViewModel
                                        println("📝 Marking setup as complete...")
                                        appViewModel.onSetupComplete()
                                        
                                        // Small delay for state update
                                        delay(300)
                                        
                                        println("✅ Onboarding complete! Calling onComplete()")
                                        onComplete()
                                        
                                    } catch (e: Exception) {
                                        errorMessage = "Failed to save: ${e.message}"
                                        println("❌ Onboarding save error: ${e.message}")
                                        e.printStackTrace()
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        },
                        enabled = canProceed && !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryPurple,
                            disabledContainerColor = PrimaryPurple.copy(alpha = 0.5f)
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Saving...")
                        } else {
                            Text(if (currentStep < totalSteps - 1) "Next" else "Finish")
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                if (currentStep < totalSteps - 1) Icons.Default.ArrowForward 
                                else Icons.Default.Check,
                                contentDescription = null
                            )
                        }
                    }
                }
            }
        }

        // Date Picker Dialog
        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = selectedDate?.time
            )
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let {
                            selectedDate = Date(it)
                        }
                        showDatePicker = false
                    }) {
                        Text("OK", color = PrimaryPurple)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("Cancel")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
        
        // Country Picker Dialog
        if (showCountryPicker) {
            CountryPickerDialog(
                selectedCountry = country,
                onCountrySelected = { 
                    country = it
                    showCountryPicker = false
                },
                onDismiss = { showCountryPicker = false }
            )
        }
    }
}

@Composable
fun PersonalInfoStep(
    selectedDate: Date?,
    selectedGender: String,
    bio: String,
    onDateClick: () -> Unit,
    onGenderChange: (String) -> Unit,
    onBioChange: (String) -> Unit,
    dateFormat: SimpleDateFormat
) {
    val displayFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = null,
            modifier = Modifier.size(60.dp),
            tint = PrimaryPurple
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Personal Information",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Text(
            text = "Tell us a bit about yourself",
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
        )
        
        // Date of Birth
        OutlinedButton(
            onClick = onDateClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White.copy(alpha = 0.15f),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = selectedDate?.let { displayFormat.format(it) } ?: "Date of Birth *",
                    color = Color.White
                )
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PrimaryPurple)
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Gender
        Text(
            text = "Gender *",
            fontSize = 14.sp,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, bottom = 8.dp)
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf("Male", "Female", "Other").forEach { gender ->
                Surface(
                    onClick = { onGenderChange(gender) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = if (selectedGender == gender) PrimaryPurple else Color.White.copy(alpha = 0.15f),
                    border = if (selectedGender == gender) ButtonDefaults.outlinedButtonBorder.copy(
                        width = 2.dp,
                        brush = androidx.compose.ui.graphics.SolidColor(PrimaryPurple)
                    ) else null
                ) {
                    Text(
                        text = gender,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(vertical = 12.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Bio field
        Text(
            text = "Bio (Optional)",
            fontSize = 14.sp,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, bottom = 8.dp)
        )
        
        OutlinedTextField(
            value = bio,
            onValueChange = onBioChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            placeholder = { Text("Tell us about yourself...", color = Color.White.copy(alpha = 0.5f)) },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                focusedBorderColor = PrimaryPurple,
                unfocusedTextColor = Color.White,
                focusedTextColor = Color.White,
                cursorColor = PrimaryPurple
            ),
            shape = RoundedCornerShape(12.dp),
            maxLines = 4
        )
    }
}

@Composable
fun MoviePreferencesStep(
    selectedGenres: Set<MovieGenre>,
    onGenreToggle: (MovieGenre) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Movie,
            contentDescription = null,
            modifier = Modifier.size(60.dp),
            tint = PrimaryPurple
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Movie Preferences",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Text(
            text = "What kind of movies do you love?",
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
        )
        
        Text(
            text = "Favorite Genres *",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )
        
        // Genre Grid (all 17 genres)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MovieGenre.entries.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { genre ->
                        GenreChip(
                            genre = genre,
                            isSelected = selectedGenres.contains(genre),
                            onToggle = { onGenreToggle(genre) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Fill empty space if odd number
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun LanguageCountryStep(
    country: String,
    selectedLanguages: Set<String>,
    onCountryClick: () -> Unit,
    onLanguageToggle: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Language,
            contentDescription = null,
            modifier = Modifier.size(60.dp),
            tint = PrimaryPurple
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Language & Location",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Text(
            text = "Select your languages and country",
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
        )
        
        // Preferred Languages
        Text(
            text = "Preferred Languages",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )
        
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf("English", "French", "Arabic", "Spanish", "German").chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { lang ->
                        FilterChip(
                            selected = selectedLanguages.contains(lang),
                            onClick = { onLanguageToggle(lang) },
                            label = { Text(lang) },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryPurple,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White.copy(alpha = 0.15f),
                                labelColor = Color.White
                            )
                        )
                    }
                    // Fill empty space if odd number
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Country picker button
        Text(
            text = "Country",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )
        
        OutlinedButton(
            onClick = onCountryClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White.copy(alpha = 0.15f),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = country.ifEmpty { "Select your country" },
                    color = Color.White
                )
                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
            }
        }
    }
}

@Composable
fun FrequencySummaryStep(
    watchFrequency: String,
    onFrequencyChange: (String) -> Unit,
    selectedGenres: Set<MovieGenre>,
    selectedLanguages: Set<String>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(60.dp),
            tint = PrimaryPurple
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Almost Done!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Text(
            text = "How often do you watch movies?",
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
        )
        
        // Frequency options matching iOS
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf(
                "Daily", 
                "Few times a week", 
                "Weekly", 
                "Few times a month", 
                "Monthly", 
                "Rarely"
            ).forEach { freq ->
                Surface(
                    onClick = { onFrequencyChange(freq) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = if (watchFrequency == freq) PrimaryPurple else Color.White.copy(alpha = 0.15f),
                    border = if (watchFrequency == freq) ButtonDefaults.outlinedButtonBorder.copy(
                        width = 2.dp,
                        brush = androidx.compose.ui.graphics.SolidColor(PrimaryPurple)
                    ) else null
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = freq,
                            color = Color.White,
                            fontSize = 16.sp
                        )
                        if (watchFrequency == freq) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Profile Summary
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color.White.copy(alpha = 0.1f)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Your Profile Summary",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                // Genres
                Text(
                    text = "Genres",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = selectedGenres.joinToString(", ") { it.displayName },
                    fontSize = 14.sp,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                // Languages
                Text(
                    text = "Languages",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = selectedLanguages.joinToString(", "),
                    fontSize = 14.sp,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                // Watch Frequency
                Text(
                    text = "Watch Frequency",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = watchFrequency,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun AvatarUploadStep(
    selectedImageUri: android.net.Uri?,
    onUploadClick: () -> Unit,
    onSkipClick: () -> Unit,
    username: String,
    gender: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = null,
            modifier = Modifier.size(60.dp),
            tint = PrimaryPurple
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Profile Photo",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Text(
            text = "Add a profile picture or use the default",
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
        )
        
        // Profile Photo Preview
        Box(
            modifier = Modifier
                .size(150.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                modifier = Modifier.size(150.dp)
            ) {
                if (selectedImageUri != null) {
                    // Show selected image
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = "Selected profile photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                } else {
                    // Show placeholder from iran.liara.run
                    val placeholderUrl = "https://avatar.iran.liara.run/public/${if (gender == "girl") "girl" else "boy"}?username=$username"
                    AsyncImage(
                        model = placeholderUrl,
                        contentDescription = "Default profile avatar",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(40.dp))
        
        // Keep Placeholder Button
        Button(
            onClick = onSkipClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selectedImageUri == null) PrimaryPurple else Color.White.copy(alpha = 0.15f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Keep Placeholder",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Upload Photo Button
        OutlinedButton(
            onClick = onUploadClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (selectedImageUri != null) PrimaryPurple else Color.Transparent,
                contentColor = Color.White
            ),
            border = ButtonDefaults.outlinedButtonBorder.copy(
                width = 2.dp,
                brush = androidx.compose.ui.graphics.SolidColor(Color.White.copy(alpha = 0.5f))
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.CameraAlt,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (selectedImageUri != null) "Change Photo" else "Upload Photo",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Welcome, @$username!",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = PrimaryPurple
        )
    }
}

@Composable
fun GenreChip(
    genre: MovieGenre,
    isSelected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (genre.icon) {
        "bolt" -> Icons.Default.Bolt
        "mood" -> Icons.Default.Mood
        "theater_comedy" -> Icons.Default.TheaterComedy
        "nightlight" -> Icons.Default.Nightlight
        "auto_awesome" -> Icons.Default.AutoAwesome
        "favorite" -> Icons.Default.Favorite
        "warning" -> Icons.Default.Warning
        "brush" -> Icons.Default.Brush
        "movie" -> Icons.Default.Movie
        "map" -> Icons.Default.Map
        "help" -> Icons.Default.Help
        "star" -> Icons.Default.Star
        "search" -> Icons.Default.Search
        "flag" -> Icons.Default.Flag
        "terrain" -> Icons.Default.Terrain
        "music_note" -> Icons.Default.MusicNote
        "home" -> Icons.Default.Home
        else -> Icons.Default.Star
    }
    
    Surface(
        onClick = onToggle,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) PrimaryPurple else Color.White.copy(alpha = 0.15f),
        border = if (isSelected) ButtonDefaults.outlinedButtonBorder.copy(width = 2.dp, brush = androidx.compose.ui.graphics.SolidColor(PrimaryPurple)) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = genre.displayName,
                fontSize = 13.sp,
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

fun savePreferencesLocally(
    context: Context,
    genres: List<String>,
    frequency: String,
    country: String,
    languages: List<String>
) {
    val prefs = context.getSharedPreferences("moviq_prefs", Context.MODE_PRIVATE)
    prefs.edit().apply {
        putStringSet("favoriteGenres", genres.toSet())
        putString("watchFrequency", frequency)
        putString("userCountry", country)
        putStringSet("preferredLanguages", languages.toSet())
        apply()
    }
}

@Composable
fun CountryPickerDialog(
    selectedCountry: String,
    onCountrySelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val countries = listOf(
        "United States", "Canada", "United Kingdom", "Australia", "Germany",
        "France", "Spain", "Italy", "Japan", "China", "India", "Brazil",
        "Mexico", "South Korea", "Netherlands", "Sweden", "Norway", "Denmark",
        "Finland", "Poland", "Turkey", "Egypt", "South Africa", "Nigeria",
        "Kenya", "Argentina", "Chile", "Colombia", "Peru", "Venezuela",
        "Saudi Arabia", "UAE", "Qatar", "Kuwait", "Tunisia", "Morocco",
        "Algeria", "Lebanon", "Jordan", "Palestine"
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Select Country",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 400.dp)
            ) {
                items(countries.size) { index ->
                    val country = countries[index]
                    Surface(
                        onClick = { onCountrySelected(country) },
                        modifier = Modifier.fillMaxWidth(),
                        color = if (country == selectedCountry) PrimaryPurple.copy(alpha = 0.3f) else Color.Transparent
                    ) {
                        Text(
                            text = country,
                            modifier = Modifier.padding(16.dp),
                            color = Color.White,
                            fontSize = 16.sp
                        )
                    }
                    if (index < countries.size - 1) {
                        HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = PrimaryPurple)
            }
        },
        containerColor = Color(0xFF1A1A2E)
    )
}

// Helper function to convert URI to File
private fun uriToFile(context: Context, uri: Uri): File? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val tempFile = File.createTempFile("avatar_", ".jpg", context.cacheDir)
        inputStream?.use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        }
        tempFile
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

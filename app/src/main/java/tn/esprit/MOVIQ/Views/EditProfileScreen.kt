package tn.esprit.MOVIQ.Views

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.ModelViews.AppViewModel
import tn.esprit.MOVIQ.Models.MovieGenre
import tn.esprit.MOVIQ.Models.UpdateUserData
import tn.esprit.MOVIQ.services.UserService
import tn.esprit.MOVIQ.ui.theme.PrimaryPurple
import tn.esprit.MOVIQ.utils.KtorConfig
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    appViewModel: AppViewModel
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val userProfile = appViewModel.userProfile
    val userService = remember { UserService() }

    var username by remember { mutableStateOf(userProfile?.username ?: "") }
    var bio by remember { mutableStateOf(userProfile?.bio ?: "") }
    var selectedGender by remember { mutableStateOf(userProfile?.gender ?: "") }
    var selectedDate by remember { mutableStateOf<Date?>(null) }
    var country by remember { mutableStateOf(userProfile?.country ?: "") }
    var selectedLanguages by remember { mutableStateOf(userProfile?.preferredLanguages?.toSet() ?: emptySet()) }
    var selectedGenres by remember { mutableStateOf(userProfile?.favoriteGenres?.mapNotNull { genreName ->
        MovieGenre.entries.find { it.displayName == genreName }
    }?.toSet() ?: emptySet()) }
    var watchFrequency by remember { mutableStateOf(userProfile?.watchFrequency ?: "") }
    
    var showDatePicker by remember { mutableStateOf(false) }
    var showCountryPicker by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }
    
    // Photo picker
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) selectedImageUri = uri }

    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val displayDateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

    val languages = listOf("English", "French", "Spanish", "German", "Italian", "Arabic", "Chinese", "Japanese", "Korean")
    val frequencies = listOf("Daily", "Few times a week", "Weekly", "Few times a month", "Monthly", "Rarely")
    val countries = listOf(
        "United States", "United Kingdom", "Canada", "Australia", "Germany", "France", 
        "Italy", "Spain", "Japan", "China", "India", "Brazil", "Mexico", "Argentina",
        "South Korea", "Russia", "Turkey", "Netherlands", "Belgium", "Switzerland",
        "Sweden", "Norway", "Denmark", "Finland", "Austria", "Poland", "Greece",
        "Portugal", "Ireland", "New Zealand", "Singapore", "Malaysia", "Thailand",
        "Indonesia", "Philippines", "Vietnam", "Egypt", "South Africa", "Nigeria",
        "Kenya", "Morocco", "Tunisia", "Algeria", "UAE", "Saudi Arabia"
    )

    // Initialize date from user profile
    LaunchedEffect(userProfile) {
        userProfile?.dateOfBirth?.let { dateStr ->
            try {
                selectedDate = dateFormat.parse(dateStr.split("T")[0])
            } catch (e: Exception) {
                println("Error parsing date: ${e.message}")
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Back Button and Title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = PrimaryPurple,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Edit Profile",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Avatar Preview with Edit Icon
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .padding(bottom = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    modifier = Modifier.size(150.dp)
                ) {
                    if (selectedImageUri != null) {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = "Selected profile photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        val avatarUrl = userProfile?.avatar?.let {
                            "${KtorConfig.BASE_URL}/uploads/$it"
                        } ?: "https://avatar.iran.liara.run/public/${if (selectedGender == "girl") "girl" else "boy"}?username=$username"
                        
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = "Profile avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                
                // Edit icon button
                IconButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            androidx.activity.result.PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(40.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = PrimaryPurple,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit photo",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = "Avatar Preview",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Username Field
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username", color = Color.White) },
                leadingIcon = {
                    Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryPurple)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryPurple,
                    focusedLabelColor = PrimaryPurple,
                    cursorColor = PrimaryPurple,
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Bio Field
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio", color = Color.White) },
                placeholder = { Text("Write a short bio...") },
                leadingIcon = {
                    Icon(Icons.Default.Create, contentDescription = null, tint = PrimaryPurple)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryPurple,
                    focusedLabelColor = PrimaryPurple,
                    cursorColor = PrimaryPurple,
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Gender Selection
            Text(
                text = "Gender",
                fontSize = 14.sp,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, bottom = 6.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilterChip(
                    selected = selectedGender == "boy",
                    onClick = { selectedGender = "boy" },
                    label = {
                        Text("Male", fontWeight = FontWeight.SemiBold, color = Color.White)
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.White)
                    },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryPurple,
                        selectedLabelColor = Color.White,
                        labelColor = Color.White
                    )
                )
                FilterChip(
                    selected = selectedGender == "girl",
                    onClick = { selectedGender = "girl" },
                    label = {
                        Text("Female", fontWeight = FontWeight.SemiBold, color = Color.White)
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.White)
                    },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryPurple,
                        selectedLabelColor = Color.White,
                        labelColor = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Date of Birth
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedDate?.let { displayDateFormat.format(it) }
                            ?: "Select Date of Birth",
                        color = if (selectedDate != null) Color.Black else Color.Gray
                    )
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = PrimaryPurple
                    )
                }
            }
            
            // Date Error Message
            dateError?.let {
                Text(
                    text = it,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Country Selection
            OutlinedButton(
                onClick = { showCountryPicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = country.ifEmpty { "Select Country" },
                        color = if (country.isNotEmpty()) Color.Black else Color.Gray
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        tint = PrimaryPurple
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Preferred Languages
            Text(
                text = "Preferred Languages",
                fontSize = 14.sp,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, bottom = 6.dp)
            )
            
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                languages.forEach { language ->
                    FilterChip(
                        selected = selectedLanguages.contains(language),
                        onClick = {
                            selectedLanguages = if (selectedLanguages.contains(language)) {
                                selectedLanguages - language
                            } else {
                                selectedLanguages + language
                            }
                        },
                        label = { Text(language, color = Color.White) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryPurple,
                            selectedLabelColor = Color.White,
                            labelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Favorite Genres
            Text(
                text = "Favorite Genres",
                fontSize = 14.sp,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, bottom = 6.dp)
            )
            
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MovieGenre.entries.forEach { genre ->
                    FilterChip(
                        selected = selectedGenres.contains(genre),
                        onClick = {
                            selectedGenres = if (selectedGenres.contains(genre)) {
                                selectedGenres - genre
                            } else {
                                selectedGenres + genre
                            }
                        },
                        label = { Text(genre.displayName, color = Color.White) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryPurple,
                            selectedLabelColor = Color.White,
                            labelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Watch Frequency
            Text(
                text = "Watch Frequency",
                fontSize = 14.sp,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, bottom = 6.dp)
            )
            
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                frequencies.forEach { frequency ->
                    FilterChip(
                        selected = watchFrequency == frequency,
                        onClick = { watchFrequency = frequency },
                        label = { 
                            Text(
                                frequency,
                                modifier = Modifier.fillMaxWidth(),
                                color = Color.White
                            ) 
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryPurple,
                            selectedLabelColor = Color.White,
                            labelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Gender Selection
            Text(
                text = "Gender",
                fontSize = 14.sp,
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, bottom = 6.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilterChip(
                    selected = selectedGender == "boy",
                    onClick = { selectedGender = "boy" },
                    label = {
                        Text(
                            "Male",
                            color = if (selectedGender == "boy") Color.White else Color.Black
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryPurple,
                        containerColor = Color.LightGray.copy(alpha = 0.3f)
                    )
                )
                FilterChip(
                    selected = selectedGender == "girl",
                    onClick = { selectedGender = "girl" },
                    label = {
                        Text(
                            "Female",
                            color = if (selectedGender == "girl") Color.White else Color.Black
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryPurple,
                        containerColor = Color.LightGray.copy(alpha = 0.3f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bio Field
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio", color = Color.White) },
                placeholder = { Text("Write a short bio...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryPurple,
                    focusedLabelColor = PrimaryPurple,
                    cursorColor = PrimaryPurple,
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Spacer(modifier = Modifier.height(24.dp))

            // Error/Success Messages
            errorMessage?.let {
                Text(
                    text = it,
                    color = Color.Red,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            successMessage?.let {
                Text(
                    text = it,
                    color = Color.Green,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            // Save Button
            Button(
                onClick = {
                    scope.launch {
                        isLoading = true
                        errorMessage = null
                        successMessage = null
                        dateError = null

                        try {
                            val accessToken = KtorConfig.tokenManager?.getAccessToken()
                            
                            // Validate date is not in the future
                            if (selectedDate != null) {
                                val today = Calendar.getInstance().apply {
                                    set(Calendar.HOUR_OF_DAY, 23)
                                    set(Calendar.MINUTE, 59)
                                    set(Calendar.SECOND, 59)
                                    set(Calendar.MILLISECOND, 999)
                                }.time
                                
                                if (selectedDate!!.after(today)) {
                                    dateError = "Date of birth cannot be in the future"
                                    isLoading = false
                                    return@launch
                                }
                                
                                // Check minimum age (13 years old)
                                val minAgeDate = Calendar.getInstance().apply {
                                    add(Calendar.YEAR, -13)
                                }.time
                                
                                if (selectedDate!!.after(minAgeDate)) {
                                    dateError = "You must be at least 13 years old"
                                    isLoading = false
                                    return@launch
                                }
                            }
                            
                            if (accessToken != null && selectedDate != null) {
                                // Upload avatar if changed
                                if (selectedImageUri != null) {
                                    try {
                                        val imageFile = uriToFile(context, selectedImageUri!!)
                                        if (imageFile != null) {
                                            userService.uploadAvatar(accessToken, imageFile)
                                            imageFile.delete()
                                            println("✅ Avatar uploaded successfully")
                                        }
                                    } catch (e: Exception) {
                                        println("⚠️ Avatar upload failed: ${e.message}")
                                    }
                                }
                                
                                // Update profile data
                                val updateData = UpdateUserData(
                                    username = username.ifEmpty { null },
                                    dateOfBirth = dateFormat.format(selectedDate!!),
                                    gender = selectedGender,
                                    bio = bio.ifEmpty { null },
                                    country = country.ifEmpty { null },
                                    preferredLanguages = selectedLanguages.toList(),
                                    favoriteGenres = selectedGenres.map { it.displayName },
                                    watchFrequency = watchFrequency.ifEmpty { null }
                                )

                                userService.updateUserProfile(accessToken, updateData)

                                // Update the app view model
                                appViewModel.onSetupComplete()

                                successMessage = "Profile updated successfully!"

                                // Navigate back after delay
                                kotlinx.coroutines.delay(1000)
                                navController.popBackStack()
                            } else {
                                errorMessage = "Please fill all required fields"
                            }
                        } catch (e: Exception) {
                            errorMessage = "Failed to update profile: ${e.message}"
                            println("❌ Profile update error: ${e.message}")
                            e.printStackTrace()
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading && selectedDate != null && selectedGender.isNotEmpty() && dateError == null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryPurple,
                    disabledContainerColor = Color.Gray
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Changes", fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Country Picker Dialog
        if (showCountryPicker) {
            AlertDialog(
                onDismissRequest = { showCountryPicker = false },
                title = { Text("Select Country", color = Color.White) },
                text = {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 400.dp)
                    ) {
                        items(countries.size) { index ->
                            val countryName = countries[index]
                            Surface(
                                onClick = {
                                    country = countryName
                                    showCountryPicker = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                                color = if (country == countryName) PrimaryPurple.copy(alpha = 0.3f) else Color.Transparent
                            ) {
                                Text(
                                    text = countryName,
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
                    TextButton(onClick = { showCountryPicker = false }) {
                        Text("Cancel", color = PrimaryPurple)
                    }
                },
                containerColor = Color(0xFF1A1A2E)
            )
        }

        // Date Picker Dialog
        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = selectedDate?.time,
                yearRange = IntRange(1900, Calendar.getInstance().get(Calendar.YEAR))
            )
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val selected = Date(millis)
                            val today = Calendar.getInstance().apply {
                                set(Calendar.HOUR_OF_DAY, 23)
                                set(Calendar.MINUTE, 59)
                                set(Calendar.SECOND, 59)
                                set(Calendar.MILLISECOND, 999)
                            }.time
                            
                            // Validate date before setting
                            if (selected.after(today)) {
                                dateError = "Date of birth cannot be in the future"
                            } else {
                                // Check minimum age (13 years)
                                val minAgeDate = Calendar.getInstance().apply {
                                    add(Calendar.YEAR, -13)
                                }.time
                                
                                if (selected.after(minAgeDate)) {
                                    dateError = "You must be at least 13 years old"
                                } else {
                                    selectedDate = selected
                                    dateError = null
                                }
                            }
                        }
                        showDatePicker = false
                    }) {
                        Text("OK", color = PrimaryPurple)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            ) {
                DatePicker(
                    state = datePickerState,
                    colors = DatePickerDefaults.colors(
                        selectedDayContainerColor = PrimaryPurple,
                        todayContentColor = PrimaryPurple,
                        todayDateBorderColor = PrimaryPurple
                    )
                )
            }
        }
    }
}

// Helper function to convert URI to File
private fun uriToFile(context: android.content.Context, uri: Uri): File? {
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


package tn.esprit.MOVIQ.Views

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.ModelViews.AppViewModel
import tn.esprit.MOVIQ.Models.UpdateUserData
import tn.esprit.MOVIQ.services.UserService
import tn.esprit.MOVIQ.ui.theme.PrimaryPurple
import tn.esprit.MOVIQ.utils.KtorConfig
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    appViewModel: AppViewModel
) {
    val scope = rememberCoroutineScope()
    val userProfile = appViewModel.userProfile
    val userService = remember { UserService() }

    var username by remember { mutableStateOf(userProfile?.username ?: "") }
    var bio by remember { mutableStateOf(userProfile?.bio ?: "") }
    var selectedGender by remember { mutableStateOf(userProfile?.gender ?: "") }
    var selectedDate by remember { mutableStateOf<Date?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }

    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val displayDateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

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

            // Username Field
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username", color = Color.White) },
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
                                
                                // Check minimum age (optional - 13 years old)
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
                                val updateData = UpdateUserData(
                                    username = username.ifEmpty { null },
                                    dateOfBirth = dateFormat.format(selectedDate!!),
                                    gender = selectedGender,
                                    bio = bio.ifEmpty { null }
                                )

                                val updatedProfile =
                                    userService.updateUserProfile(accessToken, updateData)

                                // Update the app view model with new profile
                                appViewModel.onSetupComplete()

                                successMessage = "Profile updated successfully!"

                                // Navigate back to profile after a short delay
                                kotlinx.coroutines.delay(1000)
                                navController.popBackStack()
                            } else {
                                errorMessage = "Please fill all required fields"
                            }
                        } catch (e: Exception) {
                            errorMessage = "Failed to update profile: ${e.message}"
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


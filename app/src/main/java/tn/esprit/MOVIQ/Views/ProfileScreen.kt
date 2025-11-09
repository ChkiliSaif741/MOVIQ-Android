package tn.esprit.MOVIQ.Views

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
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
fun ProfileScreen(
    navController: NavController,
    appViewModel: AppViewModel
) {
    val scope = rememberCoroutineScope()
    var isLoggingOut by remember { mutableStateOf(false) }
    var isEditing by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    
    val userProfile = appViewModel.userProfile
    val userService = remember { UserService() }
    
    // Editable fields
    var editBio by remember { mutableStateOf(userProfile?.bio ?: "") }
    var editGender by remember { mutableStateOf(userProfile?.gender ?: "") }
    var editDateOfBirth by remember { mutableStateOf<Date?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val displayDateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
    
    // Initialize editable fields when profile loads
    LaunchedEffect(userProfile) {
        editBio = userProfile?.bio ?: ""
        editGender = userProfile?.gender ?: ""
        userProfile?.dateOfBirth?.let {
            try {
                val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
                isoFormat.timeZone = TimeZone.getTimeZone("UTC")
                editDateOfBirth = isoFormat.parse(it)
            } catch (e: Exception) {
                // Try simple date format
                try {
                    editDateOfBirth = dateFormat.parse(it.split("T")[0])
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Profile Header
            Text(
                text = "Profile",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Avatar
            val avatarUrl = userProfile?.avatar?.let {
                "${KtorConfig.BASE_URL}/uploads/$it"
            } ?: "https://avatar.iran.liara.run/public/${if (userProfile?.gender == "girl") "girl" else "boy"}?username=${userProfile?.username}"

            Image(
                painter = rememberAsyncImagePainter(model = avatarUrl),
                contentDescription = "Profile Avatar",
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Username
            Text(
                text = userProfile?.username ?: "User",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            // Email
            Text(
                text = userProfile?.email ?: "",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Profile Information Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Username (non-editable)
                    ProfileInfoRow("Username", userProfile?.username ?: "-")
                    
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    
                    // Email (non-editable)
                    ProfileInfoRow("Email", userProfile?.email ?: "-")
                    
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    
                    // Gender (editable)
                    if (isEditing) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Gender",
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryPurple,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FilterChip(
                                    selected = editGender == "boy",
                                    onClick = { editGender = "boy" },
                                    label = { Text("Male") },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PrimaryPurple,
                                        selectedLabelColor = Color.White
                                    )
                                )
                                FilterChip(
                                    selected = editGender == "girl",
                                    onClick = { editGender = "girl" },
                                    label = { Text("Female") },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PrimaryPurple,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    } else {
                        ProfileInfoRow("Gender", if (userProfile?.gender == "boy") "Male" else if (userProfile?.gender == "girl") "Female" else "-")
                    }
                    
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    
                    // Date of Birth (editable)
                    if (isEditing) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Date of Birth",
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryPurple,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            OutlinedButton(
                                onClick = { showDatePicker = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = editDateOfBirth?.let { displayDateFormat.format(it) } ?: "Select Date",
                                        color = Color.Black
                                    )
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = null,
                                        tint = PrimaryPurple
                                    )
                                }
                            }
                        }
                    } else {
                        ProfileInfoRow(
                            "Date of Birth",
                            userProfile?.dateOfBirth?.let {
                                try {
                                    val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
                                    isoFormat.timeZone = TimeZone.getTimeZone("UTC")
                                    val date = isoFormat.parse(it)
                                    date?.let { displayDateFormat.format(it) } ?: it.split("T")[0]
                                } catch (e: Exception) {
                                    it.split("T")[0]
                                }
                            } ?: "-"
                        )
                    }
                    
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    
                    // Bio (editable)
                    if (isEditing) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Bio",
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryPurple,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            OutlinedTextField(
                                value = editBio,
                                onValueChange = { editBio = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Write a short bio...") },
                                maxLines = 3,
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    } else {
                        ProfileInfoRow("Bio", userProfile?.bio ?: "-")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            // Error message
            errorMessage?.let {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                ) {
                    Text(
                        text = it,
                        color = Color.Red,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Edit/Save Button
            Button(
                onClick = {
                    if (isEditing) {
                        // Save changes
                        scope.launch {
                            isSaving = true
                            errorMessage = null
                            try {
                                val accessToken = KtorConfig.tokenManager?.getAccessToken()
                                if (accessToken != null && editDateOfBirth != null) {
                                    val updateData = UpdateUserData(
                                        dateOfBirth = dateFormat.format(editDateOfBirth!!),
                                        gender = editGender,
                                        bio = editBio.ifEmpty { null }
                                    )
                                    userService.updateUserProfile(accessToken, updateData)
                                    
                                    // Refresh profile
                                    val updatedProfile = userService.getUserProfile(accessToken)
                                    appViewModel.onLoginSuccess(updatedProfile)
                                    
                                    isEditing = false
                                } else {
                                    errorMessage = "Please fill all required fields"
                                }
                            } catch (e: Exception) {
                                errorMessage = "Failed to update profile: ${e.message}"
                            } finally {
                                isSaving = false
                            }
                        }
                    } else {
                        isEditing = true
                    }
                },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryPurple
                )
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White
                    )
                } else {
                    Icon(
                        if (isEditing) Icons.Default.Save else Icons.Default.Edit,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isEditing) "Save Changes" else "Edit Profile", fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Logout Button
            Button(
                onClick = {
                    scope.launch {
                        isLoggingOut = true
                        appViewModel.logout()
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                        isLoggingOut = false
                    }
                },
                enabled = !isLoggingOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red
                )
            ) {
                if (isLoggingOut) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White
                    )
                } else {
                    Icon(Icons.Default.ExitToApp, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Log out", fontSize = 16.sp)
                }
            }
        }
        
        // Date Picker Dialog
        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = editDateOfBirth?.time ?: System.currentTimeMillis()
            )
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let {
                            editDateOfBirth = Date(it)
                        }
                        showDatePicker = false
                    }) {
                        Text("OK")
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
    }
}

@Composable
fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.SemiBold,
            color = PrimaryPurple
        )
        Text(
            text = value,
            color = Color.Gray
        )
    }
}

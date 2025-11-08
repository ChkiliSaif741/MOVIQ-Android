package tn.esprit.MOVIQ.Views

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.ModelViews.AppViewModel
import tn.esprit.MOVIQ.Models.UpdateUserData
import tn.esprit.MOVIQ.Models.onboardingPages
import tn.esprit.MOVIQ.R
import tn.esprit.MOVIQ.services.UserService
import tn.esprit.MOVIQ.ui.theme.PrimaryPurple
import tn.esprit.MOVIQ.utils.KtorConfig
import tn.esprit.MOVIQ.utils.TokenManager
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    navController: NavController,
    username: String,
    appViewModel: AppViewModel?
) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size + 1 })
    val scope = rememberCoroutineScope()
    
    var selectedGender by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf<Date?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val userService = remember { UserService() }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val displayDateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

    val isLastPage = pagerState.currentPage == onboardingPages.size
    val isFormValid = selectedGender.isNotEmpty() && selectedDate != null
    
    // Calculate age
    val age = selectedDate?.let {
        val calendar = Calendar.getInstance()
        val birthCalendar = Calendar.getInstance().apply { time = it }
        var age = calendar.get(Calendar.YEAR) - birthCalendar.get(Calendar.YEAR)
        if (calendar.get(Calendar.DAY_OF_YEAR) < birthCalendar.get(Calendar.DAY_OF_YEAR)) {
            age--
        }
        age
    } ?: 0
    
    val isOldEnough = age >= 13

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(70.dp))
            
            // Logo MOVIQ
            Image(
                painter = painterResource(id = R.drawable.logo_movie),
                contentDescription = "MOVIQ Logo",
                modifier = Modifier
                    .size(90.dp)
                    .shadow(8.dp, CircleShape)
            )
            
            Spacer(modifier = Modifier.height(20.dp))

            // Horizontal Pager for pages
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
            if (page < onboardingPages.size) {
                    // Show intro page
                    OnboardingPageView(page = onboardingPages[page])
                } else {
                    // Show form page
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(24.dp))

                        // Date of Birth
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = "Date of Birth",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                            )
                            
                            OutlinedButton(
                                onClick = { showDatePicker = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White.copy(alpha = 0.15f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = selectedDate?.let { displayDateFormat.format(it) } ?: "Select Date",
                                        color = Color.White
                                    )
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.8f)
                                    )
                                }
                            }
                            
                            if (selectedDate != null && !isOldEnough) {
                                Text(
                                    text = "⚠️ You must be at least 13 years old.",
                                    fontSize = 12.sp,
                                    color = Color.Red,
                                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Gender Selection
                        Text(
                            text = "Select Gender",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.8f),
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
                                        color = if (selectedGender == "boy") Color.White else Color.White.copy(alpha = 0.8f)
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryPurple,
                                    containerColor = Color.White.copy(alpha = 0.15f)
                                )
                            )
                            FilterChip(
                                selected = selectedGender == "girl",
                                onClick = { selectedGender = "girl" },
                                label = { 
                                    Text(
                                        "Female",
                                        color = if (selectedGender == "girl") Color.White else Color.White.copy(alpha = 0.8f)
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryPurple,
                                    containerColor = Color.White.copy(alpha = 0.15f)
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Bio
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = "Bio (Optional)",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                            )
                            
                            OutlinedTextField(
                                value = bio,
                                onValueChange = { bio = it },
                                placeholder = { Text("Write a short bio...", color = Color.White.copy(alpha = 0.5f)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp),
                                maxLines = 3,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White.copy(alpha = 0.15f),
                                    unfocusedContainerColor = Color.White.copy(alpha = 0.15f),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    cursorColor = Color.White,
                                    focusedBorderColor = PrimaryPurple,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(40.dp))

                        // Error Message
                        errorMessage?.let {
                            Text(
                                text = it,
                                color = Color.Red,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                        }
                    }
                }
            }

            // Page Indicators
            Row(
                modifier = Modifier.padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(onboardingPages.size + 1) { index ->
                    val width by animateDpAsState(
                        targetValue = if (pagerState.currentPage == index) 32.dp else 8.dp
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(8.dp)
                            .width(width)
                            .background(
                                color = if (pagerState.currentPage == index) 
                                    PrimaryPurple 
                                else 
                                    Color.White.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                    )
                }
            }
        }

        // Floating Action Button
        if (isLastPage && isFormValid && isOldEnough) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 40.dp, end = 24.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                FloatingActionButton(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            errorMessage = null
                            try {
                                val accessToken = KtorConfig.tokenManager?.getAccessToken()
                                if (accessToken != null && selectedDate != null) {
                                    val updateData = UpdateUserData(
                                        dateOfBirth = dateFormat.format(selectedDate!!),
                                        gender = selectedGender,
                                        bio = bio.ifEmpty { null }
                                    )
                                    userService.updateUserProfile(accessToken, updateData)
                                    
                                    // Navigate to Welcome/Avatar screen
                                    navController.navigate("welcome/$username/$selectedGender/${dateFormat.format(selectedDate!!)}/${bio.ifEmpty { "none" }}")
                                }
                            } catch (e: Exception) {
                                errorMessage = "Failed to update profile: ${e.message}"
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    containerColor = PrimaryPurple,
                    contentColor = Color.White,
                    modifier = Modifier.shadow(6.dp, CircleShape)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Complete"
                        )
                    }
                }
            }
        } else if (!isLastPage) {
            // Next button for intro pages
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 40.dp, end = 24.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                FloatingActionButton(
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    },
                    containerColor = PrimaryPurple,
                    contentColor = Color.White,
                    modifier = Modifier.shadow(6.dp, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Next"
                    )
                }
            }
        }

        // Date Picker Dialog
        if (showDatePicker) {
            val datePickerState = rememberDatePickerState()
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let {
                            selectedDate = Date(it)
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

@Preview
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewOnBorading(){
    OnboardingScreen(rememberNavController(),"saif" ,null)
}

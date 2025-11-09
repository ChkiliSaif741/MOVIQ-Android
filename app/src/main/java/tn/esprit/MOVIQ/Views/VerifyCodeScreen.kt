package tn.esprit.MOVIQ.Views

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import tn.esprit.MOVIQ.ModelViews.onVerifyCodeClick
import tn.esprit.MOVIQ.ModelViews.resendCode
import tn.esprit.MOVIQ.ui.theme.LightPurple
import tn.esprit.MOVIQ.ui.theme.Purple
import tn.esprit.MOVIQ.ui.theme.LocalAppDimens
import tn.esprit.MOVIQ.ui.theme.previewColor

@Composable
fun VerifyCodeScreen(
    navController: NavHostController,
    email: String = "test@example.com",
    isEmail: Boolean
) {
    // Use mutableStateListOf so recomposition works when updating individual digits
    val code = remember { mutableStateListOf("", "", "", "", "", "") }
    var resetToken by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val dimens = LocalAppDimens.current

    val configuration = LocalConfiguration.current
    val screenHeightDp = configuration.screenHeightDp.dp
    val isSmallScreen = screenHeightDp < 700.dp

    val titleFontSize = if (isSmallScreen) 24.sp else 32.sp
    val subtitleFontSize = if (isSmallScreen) 14.sp else 16.sp
    val codeBoxSize = if (isSmallScreen) 45.dp else 50.dp

    val isCodeComplete = code.all { it.isNotEmpty() }
    val emailOrPhone = if (isEmail) {"email"} else {"phone"}

    // Create focus requesters for each box
    val focusRequesters = remember { List(6) { FocusRequester() } }
    val keyboardController = LocalSoftwareKeyboardController.current
    
    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // Content layer on top
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = dimens.medium2)
                .padding(vertical = dimens.medium2)
        ) {
        Spacer(modifier = Modifier.height(dimens.small3))

        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = LightPurple
            )
        }

        Spacer(modifier = Modifier.height(dimens.small3))

        Text(
            text = "Verify your code",
            fontSize = titleFontSize,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(dimens.small1))

        Text(
            text = "Enter the 6-digit code sent to your $emailOrPhone:\n$email",
            fontSize = subtitleFontSize,
            color = Color.Gray,
            lineHeight = if (isSmallScreen) 20.sp else 24.sp
        )

        Spacer(modifier = Modifier.height(dimens.medium3))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            code.forEachIndexed { index, digit ->
                CodeInputBox(
                    value = digit,
                    onValueChange = { newValue ->
                        // Only keep digits and at most 1 char. If user pastes >1 char, take first digit.
                        val filtered = newValue.filter { it.isDigit() }
                        val finalChar = if (filtered.isNotEmpty()) filtered.first().toString() else ""
                        code[index] = finalChar

                        if (finalChar.isNotEmpty()) {
                            // move focus to next if exists
                            if (index < focusRequesters.size - 1) {
                                focusRequesters[index + 1].requestFocus()
                            } else {
                                // last box — hide keyboard optionally
                                keyboardController?.hide()
                            }
                        }
                    },
                    isFilled = digit.isNotEmpty(),
                    boxSize = codeBoxSize,
                    focusRequester = focusRequesters[index],
                    onBackspaceWhenEmpty = {
                        // move focus to previous and clear it
                        if (index > 0) {
                            code[index - 1] = ""
                            focusRequesters[index - 1].requestFocus()
                        }
                    },
                    imeAction = if (index == 5) ImeAction.Done else ImeAction.Next
                )
            }
        }

        Spacer(modifier = Modifier.height(dimens.medium3))

        Button(
            onClick = {
                // Collect code and call verify
                val otp = code.joinToString("")
                onVerifyCodeClick(navController, scope, email, isCodeComplete, code, mutableStateOf(resetToken))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(dimens.buttonHeight),
            enabled = isCodeComplete,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isCodeComplete) Color.White else Color(0xFFC8A2FF),
                disabledContainerColor = Color(0xFFC8A2FF)
            ),
            shape = RoundedCornerShape(25.dp)
        ) {
            Text(
                text = "Verify code",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(dimens.small3))

        Text(
            text = "Didn't receive the code? Resend",
            color = Color.White,
            fontSize = subtitleFontSize,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { resendCode(email,isEmail) }
        )
    }
    
    // Focus first field when screen opens
    LaunchedEffect(Unit) {
        focusRequesters.first().requestFocus()
    }
    }
}

@Composable
fun CodeInputBox(
    value: String,
    onValueChange: (String) -> Unit,
    isFilled: Boolean,
    boxSize: androidx.compose.ui.unit.Dp,
    focusRequester: FocusRequester,
    onBackspaceWhenEmpty: () -> Unit,
    imeAction: androidx.compose.ui.text.input.ImeAction
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    BasicTextField(
        value = value,
        onValueChange = { newValue ->
            // keep logic minimal here — real logic handled by caller; still sanitize here
            onValueChange(newValue)
        },
        modifier = Modifier
            .size(boxSize)
            .focusRequester(focusRequester)
            .background(Color.White, RoundedCornerShape(12.dp))
            .border(
                width = 2.dp,
                color = if (isFilled) Purple else Color(0xFFE0E0E0),
                shape = RoundedCornerShape(12.dp)
            )
            // catch backspace when field is empty to move focus back
            .onKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.keyCode == android.view.KeyEvent.KEYCODE_DEL) {
                    // Using Key.Backspace is also possible, but some platforms differ; this works on Android
                    if (value.isEmpty()) {
                        onBackspaceWhenEmpty()
                        true
                    } else false
                } else false
            },
        textStyle = TextStyle(
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center
        ),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = imeAction
        ),
        singleLine = true,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                innerTextField()
            }
        }
    )
}

@Preview(showBackground = true, backgroundColor = previewColor)
@Composable
fun VerifyCodeScreenPreview() {
    VerifyCodeScreen(rememberNavController(), isEmail = true )
}
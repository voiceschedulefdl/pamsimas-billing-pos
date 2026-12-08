package com.example.fdl.pamsimasbilling.ui.screens

import com.example.fdl.pamsimasbilling.R
import com.example.fdl.pamsimasbilling.ui.screens.AppLogo
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WelcomeScreen(onFinishedSetup: (String, String) -> Unit) {
    val context = LocalContext.current
    val config = LocalConfiguration.current
    val screenWidthDp = config.screenWidthDp
    val sharedPref = remember { context.getSharedPreferences("pamsimas_prefs", Context.MODE_PRIVATE) }

    val textAppName = stringResource(R.string.ws_app_name)
    val textDescription = stringResource(R.string.ws_description)
    val textLabelName = stringResource(R.string.ws_label_pams_name)
    val textLabelPhone = stringResource(R.string.ws_label_phone)
    val textPlaceholderName = stringResource(R.string.ws_placeholder_pams_name)
    val textPlaceholderPhone = stringResource(R.string.ws_placeholder_phone)
    val textButton = stringResource(R.string.ws_btn_save_enter)
    val textPrivacy = stringResource(R.string.ws_footer_privacy)
    val textDeveloper = stringResource(R.string.ws_footer_developer)
    val textEmail = stringResource(R.string.ws_footer_email)
    val textToastRequired = stringResource(R.string.ws_toast_name_required)
    val textDialogTitle = stringResource(R.string.ws_dialog_reset_title)
    val textDialogDesc = stringResource(R.string.ws_dialog_reset_desc)
    val textDialogBtn = stringResource(R.string.ws_dialog_reset_btn)
    val textDialogCancel = stringResource(R.string.ws_dialog_cancel)
    val textToastReset = stringResource(R.string.ws_toast_data_reset)

    val isSmallScreen = screenWidthDp < 360
    val isLargeScreen = screenWidthDp > 480

    val cardPaddingHorizontal = if (isSmallScreen) 12.dp else 20.dp
    val cardPaddingTop = if (isSmallScreen) 16.dp else 24.dp
    val cardPaddingBottom = if (isSmallScreen) 12.dp else 20.dp

    val titleFontSize = when {
        isSmallScreen -> 18.sp
        isLargeScreen -> 26.sp
        else -> 22.sp
    }
    val descFontSize = when {
        isSmallScreen -> 12.sp
        isLargeScreen -> 15.sp
        else -> 13.sp
    }
    val labelFontSize = if (isSmallScreen) 11.sp else 12.sp
    val inputFontSize = if (isSmallScreen) 12.sp else 14.sp
    val btnFontSize = if (isSmallScreen) 13.sp else 15.sp
    val footerFontSize = if (isSmallScreen) 10.sp else 12.sp

    var pamsNameInput by remember { mutableStateOf(sharedPref.getString("PAMS_NAME", "") ?: "") }
    var phoneNoInput by remember { mutableStateOf(sharedPref.getString("PAMS_PHONE", "") ?: "") }

    var clickCount by remember { mutableIntStateOf(0) }
    var showResetDialog by remember { mutableStateOf(false) }

    fun handleTitleClick() {
        clickCount++
        if (clickCount >= 5) {
            clickCount = 0
            showResetDialog = true
        }
    }

    val bgGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFFE8F4FD), Color(0xFFF0F8FF))
    )

    val scrollState = rememberScrollState()

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(bgGradient)
    ) {
        val minScreenHeight = maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(if (isSmallScreen) 12.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minScreenHeight - 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = cardPaddingHorizontal)
                            .padding(top = cardPaddingTop, bottom = cardPaddingBottom),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        var isAnimated by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) { isAnimated = true }
                        val scale by animateFloatAsState(
                            targetValue = if (isAnimated) 1f else 0.5f,
                            animationSpec = tween(durationMillis = 800),
                            label = "logoScale"
                        )

                        val logoSize = when {
                            isSmallScreen -> 60.dp
                            isLargeScreen -> 84.dp
                            else -> 72.dp
                        }

                        // Memanggil AppLogo yang didefinisikan di bawah
                        AppLogo(
                            ukuran = logoSize,
                            modifier = Modifier.scale(scale)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(1.5.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0xFF3498DB), Color(0xFF2980B9))
                                    )
                                )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = textAppName,
                            fontSize = titleFontSize,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B4F72),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.clickable { handleTitleClick() }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = textDescription,
                            fontSize = descFontSize,
                            color = Color(0xFF34495E),
                            textAlign = TextAlign.Center,
                            lineHeight = (descFontSize.value * 1.4).sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        val inputColors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color(0xFFD6EAF8),
                            focusedBorderColor = Color(0xFF3498DB),
                            unfocusedContainerColor = Color(0xFFF8FBFE),
                            focusedContainerColor = Color(0xFFF8FBFE),
                            focusedTextColor = Color(0xFF2C3E50),
                            unfocusedTextColor = Color(0xFF2C3E50)
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = textLabelName,
                                    fontSize = labelFontSize,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2C3E50),
                                    modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                                )
                                OutlinedTextField(
                                    value = pamsNameInput,
                                    onValueChange = { pamsNameInput = it },
                                    placeholder = {
                                        Text(textPlaceholderName, fontSize = inputFontSize, color = Color.Gray)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = inputColors,
                                    singleLine = true,
                                    textStyle = LocalTextStyle.current.copy(fontSize = inputFontSize)
                                )
                            }

                            Column {
                                Text(
                                    text = textLabelPhone,
                                    fontSize = labelFontSize,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2C3E50),
                                    modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                                )
                                OutlinedTextField(
                                    value = phoneNoInput,
                                    onValueChange = { phoneNoInput = it },
                                    placeholder = {
                                        Text(textPlaceholderPhone, fontSize = inputFontSize, color = Color.Gray)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = inputColors,
                                    singleLine = true,
                                    textStyle = LocalTextStyle.current.copy(fontSize = inputFontSize),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        var isPressed by remember { mutableStateOf(false) }
                        val btnScale by animateFloatAsState(
                            targetValue = if (isPressed) 0.97f else 1f,
                            animationSpec = tween(100),
                            label = "btnScale"
                        )

                        val btnGradient = Brush.horizontalGradient(
                            colors = if (isPressed) listOf(Color(0xFF2980B9), Color(0xFF2471A3))
                            else listOf(Color(0xFF3498DB), Color(0xFF2980B9))
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .scale(btnScale)
                                .clip(RoundedCornerShape(25.dp))
                                .background(btnGradient)
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onPress = { isPressed = true; tryAwaitRelease(); isPressed = false },
                                        onTap = {
                                            if (pamsNameInput.isNotBlank()) {
                                                sharedPref.edit().apply {
                                                    putString("PAMS_NAME", pamsNameInput.trim())
                                                    putString("PAMS_PHONE", phoneNoInput.trim())
                                                    apply()
                                                }
                                                onFinishedSetup(pamsNameInput.trim(), phoneNoInput.trim())
                                            } else {
                                                Toast.makeText(context, textToastRequired, Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    )
                                }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = textButton,
                                fontSize = btnFontSize,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = textPrivacy,
                        fontSize = footerFontSize,
                        color = Color(0xFF3498DB),
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://devpaijo-privacy.carrd.co/"))
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = textDeveloper,
                        fontSize = footerFontSize,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF27AE60),
                        textAlign = TextAlign.Center,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://devpaijo-voice.carrd.co/"))
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = textEmail,
                        fontSize = if (isSmallScreen) 9.sp else 10.sp,
                        color = Color(0xFF94A3B8),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.clickable {
                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:voiceschedule.fdl@gmail.com")
                            }
                            context.startActivity(intent)
                        }
                    )
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(textDialogTitle) },
            text = {
                Column {
                    Text(text = textDialogDesc, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = {
                            sharedPref.edit().apply {
                                remove("PAMS_NAME")
                                remove("PAMS_PHONE")
                                apply()
                            }
                            Toast.makeText(context, textToastReset, Toast.LENGTH_LONG).show()
                            showResetDialog = false
                            onFinishedSetup("", "")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) { Text(textDialogBtn) }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(textDialogCancel)
                }
            }
        )
    }
}
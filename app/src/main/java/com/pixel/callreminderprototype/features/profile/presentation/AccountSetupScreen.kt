package com.pixel.callreminderprototype.features.profile.presentation

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState

private val AccountNavy = Color(0xFF111653)
private val AccountCoral = Color(0xFFF04E5A)
private val AccountText = Color(0xFF141A5E)
private val AccountFieldBorder = Color(0xFFD9DAE2)
private val AccountError = Color(0xFFC62828)
private val AccountWhite = Color(0xFFFFFFFF)

/** Request contract injected by application navigation; this feature does not depend on Android hosts. */
typealias CityLocationRequest = (
    onCityDetected: (String) -> Unit,
    onError: (String) -> Unit
) -> Unit

/**
 * Native Compose implementation of the Remindo account-creation page.
 *
 * The original React Native page used a flattened artwork image with HTML
 * inputs positioned over it. This implementation recreates its visual
 * structure with native Compose shapes, text, icons and editable fields.
 */
@Composable
fun AccountSetupScreen(
    viewModel: ProfileViewModel,
    isEditing: Boolean,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    showCancel: Boolean = true,
    onRequestCityLocation: CityLocationRequest? = null
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var validationError by remember { mutableStateOf("") }

    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is ProfileFeatureEvent.ProfileSaved -> onSaved()
                is ProfileFeatureEvent.ShowMessage ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val isLoading = state.profile is RemindoUiState.Loading
    val nameLetterCount = state.name.count(Char::isLetter)
    val liveNameHint = when {
        state.name.isBlank() -> ""
        nameLetterCount < 4 -> "Minimum 4 letters in name"
        nameLetterCount > 10 -> "Maximum 10 letters in name"
        else -> ""
    }
    val visibleError = validationError.ifBlank { liveNameHint }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FB))
    ) {
        val pageHeight = maxHeight
        val fieldHeight = pageHeight * 0.0585f
        val fieldShape = RoundedCornerShape(26.dp)

        // Deep navy header with subtle diagonal tonal bands, recreated in code.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(pageHeight * 0.245f)
                .clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF10164F), Color(0xFF1B246E), Color(0xFF10164F))
                    ),
                    shape = RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp)
                )
        ) {
            AccountHeaderBands(Modifier.fillMaxSize())
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = pageHeight * 0.034f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "REMIND",
                    color = Color(0xFF050719),
                    fontSize = 51.sp,
                    lineHeight = 56.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-2.5).sp
                )
                Text(
                    text = "O",
                    color = AccountCoral,
                    fontSize = 51.sp,
                    lineHeight = 56.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-2.5).sp
                )
            }
        }

        Text(
            text = if (isEditing) "Edit Your Account" else "Create An Account",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = pageHeight * 0.269f),
            color = AccountNavy,
            fontSize = 23.sp,
            lineHeight = 29.sp,
            fontWeight = FontWeight.Normal
        )

        AccountInputField(
            value = state.name,
            onValueChange = {
                validationError = ""
                viewModel.updateName(it.filter { char -> char.isLetter() || char.isWhitespace() })
            },
            label = "First Name",
            icon = Icons.Filled.Person,
            keyboardType = KeyboardType.Text,
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Next,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = maxWidth * 0.033f)
                .offset(y = pageHeight * 0.337f)
                .fillMaxWidth()
                .height(fieldHeight),
            shape = fieldShape
        )

        AccountInputField(
            value = state.phoneNumber,
            onValueChange = {
                validationError = ""
                if (it.length <= 10 && it.all(Char::isDigit)) viewModel.updatePhoneNumber(it)
            },
            label = "Phone Number",
            icon = Icons.Filled.Phone,
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Next,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = maxWidth * 0.033f)
                .offset(y = pageHeight * 0.422f)
                .fillMaxWidth()
                .height(fieldHeight),
            shape = fieldShape
        )

        AccountInputField(
            value = state.email,
            onValueChange = {
                validationError = ""
                viewModel.updateEmail(it)
            },
            label = "Email",
            icon = Icons.Filled.Email,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = maxWidth * 0.033f)
                .offset(y = pageHeight * 0.507f)
                .fillMaxWidth()
                .height(fieldHeight),
            shape = fieldShape
        )

        AccountInputField(
            value = state.city,
            onValueChange = {
                validationError = ""
                viewModel.updateCity(it)
            },
            label = "Your City",
            icon = Icons.Filled.LocationOn,
            keyboardType = KeyboardType.Text,
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Done,
            onFocused = {
                if (state.city.isBlank()) {
                    onRequestCityLocation?.invoke(
                        { detectedCity ->
                            viewModel.updateCity(detectedCity)
                            validationError = ""
                        },
                        { message -> validationError = message }
                    )
                }
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = maxWidth * 0.033f)
                .offset(y = pageHeight * 0.592f)
                .fillMaxWidth()
                .height(fieldHeight),
            shape = fieldShape
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = maxWidth * 0.085f)
                .offset(y = pageHeight * 0.680f)
                .fillMaxWidth()
                .height(pageHeight * 0.061f)
                .shadow(9.dp, RoundedCornerShape(40.dp))
                .background(
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFF11164F), Color(0xFF171E65), Color(0xFF11164F))
                    ),
                    shape = RoundedCornerShape(40.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        enabled = !state.isSaving && !isLoading,
                        role = Role.Button
                    ) {
                        keyboardController?.hide()
                        validationError = validateAccountDraft(
                            name = state.name,
                            phone = state.phoneNumber,
                            email = state.email,
                            city = state.city
                        )
                        if (validationError.isBlank() && !state.isSaving && !isLoading) {
                            viewModel.updateName(state.name.trim())
                            viewModel.updatePhoneNumber(state.phoneNumber.trim())
                            viewModel.updateEmail(state.email.trim().lowercase())
                            viewModel.updateCity(state.city.trim())
                            viewModel.saveProfile()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(23.dp),
                        color = AccountWhite,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (isEditing) "Save" else "Create",
                        color = AccountWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        if (visibleError.isNotBlank()) {
            Text(
                text = visibleError,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 20.dp)
                    .offset(y = pageHeight * 0.817f),
                color = AccountError,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // The artwork's lower navy sweep is drawn as a native rounded surface.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(pageHeight * 0.095f)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF10164F), Color(0xFF1A2167), Color(0xFF10164F))
                    ),
                    shape = RoundedCornerShape(topStart = 48.dp, topEnd = 48.dp)
                )
        )

        if (showCancel) {
            Text(
                text = "Cancel",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .clickable(role = Role.Button, onClick = onBack)
                    .padding(bottom = pageHeight * 0.105f),
                color = AccountNavy,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun AccountInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType,
    modifier: Modifier,
    shape: RoundedCornerShape,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    imeAction: ImeAction = ImeAction.Next,
    onFocused: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .shadow(7.dp, shape)
            .background(AccountWhite, shape)
            .border(1.dp, AccountFieldBorder, shape)
            .padding(horizontal = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AccountNavy,
            modifier = Modifier.size(23.dp)
        )
        Spacer(Modifier.size(14.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .semantics { contentDescription = label }
                .onFocusChanged { focusState ->
                    if (focusState.isFocused && value.isBlank()) onFocused?.invoke()
                },
            singleLine = true,
            textStyle = TextStyle(
                color = AccountText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                capitalization = capitalization,
                imeAction = imeAction
            ),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = label,
                            color = AccountText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}

@Composable
private fun AccountHeaderBands(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val bandColor = Color.White.copy(alpha = 0.025f)
        val step = size.width * 0.42f
        var x = -size.height
        while (x < size.width + size.height) {
            drawLine(
                color = bandColor,
                start = Offset(x, size.height),
                end = Offset(x + size.height * 0.65f, 0f),
                strokeWidth = size.width * 0.16f
            )
            x += step
        }
    }
}

private fun validateAccountDraft(
    name: String,
    phone: String,
    email: String,
    city: String
): String {
    val cleanName = name.trim()
    val letterCount = cleanName.count(Char::isLetter)
    val cleanPhone = phone.trim()
    val cleanEmail = email.trim().lowercase()
    val cleanCity = city.trim()

    return when {
        cleanName.isBlank() -> "Please enter your first name."
        letterCount < 4 -> "Minimum 4 letters in name."
        letterCount > 10 -> "Maximum 10 letters in name."
        !cleanPhone.matches(Regex("^[0-9]{10}$")) ->
            "Wrong phone number. Please enter exactly 10 digits."
        !cleanEmail.matches(Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")) ->
            "Please enter a valid Gmail or email.com address."
        cleanCity.isBlank() -> "Please enter your city."
        else -> ""
    }
}

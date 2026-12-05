package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.onGoogleSignInClicked
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.model.AvatarBadge
import com.example.ui.components.AvatarBadgeView
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.EthioGlassCard
import com.example.ui.components.LanguageSwitcherPills
import com.example.ui.components.ThemeToggleIconButton
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.LocalEthioColors
import com.example.ui.theme.NeonPurple
import kotlin.math.roundToInt

@Composable
fun AuthScreen(
    currentLanguage: AppLanguage,
    isDark: Boolean,
    onLanguageSelected: (AppLanguage) -> Unit,
    onToggleTheme: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val strings = LocalStrings.current
    val extra = LocalEthioColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = { /* Keep AuthScreen visible for interactive sign-in */ },
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        extra.heroGradientMid.copy(alpha = 0.25f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LanguageSwitcherPills(
                    currentLanguage = currentLanguage,
                    onLanguageSelected = onLanguageSelected,
                    compact = true
                )
                ThemeToggleIconButton(isDark = isDark, onToggle = onToggleTheme)
            }

            Spacer(Modifier.height(32.dp))

            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .border(
                        2.dp,
                        Brush.linearGradient(listOf(ElectricBlue, NeonPurple)),
                        RoundedCornerShape(28.dp)
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_ethio_fg),
                    contentDescription = "EthioGenius logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = strings.signInTitle,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = strings.signInSubtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            EthioGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = strings.appSubtitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = extra.accentBlue,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Biology • Chemistry • Physics • Math • English • ICT • History • Geography • Economics",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(20.dp))

                if (errorMsg != null) {
                    ErrorRetryCard(message = errorMsg!!)
                    Spacer(Modifier.height(14.dp))
                }

                Button(
                    onClick = {
                        errorMsg = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMsg = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("google_sign_in_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(strings.signingIn)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Login,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = strings.signInWithGoogle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = strings.developerCredit,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentRegistrationScreen(
    initialName: String,
    initialEmail: String?,
    currentLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    isSaving: Boolean,
    onSubmitProfile: (
        displayName: String,
        grade: Int,
        school: String,
        region: String,
        dailyGoalMinutes: Int,
        avatarKey: String
    ) -> Unit
) {
    val strings = LocalStrings.current
    val extra = LocalEthioColors.current

    var fullName by rememberSaveable { mutableStateOf(initialName.ifBlank { "Student" }) }
    var grade by rememberSaveable { mutableIntStateOf(10) }
    var school by rememberSaveable { mutableStateOf("") }
    var region by rememberSaveable { mutableStateOf("") }
    var goalMinutes by rememberSaveable { mutableFloatStateOf(45f) }
    var selectedAvatarKey by rememberSaveable { mutableStateOf(AvatarBadge.QUANTUM_OWL.key) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.registrationTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                LanguageSwitcherPills(
                    currentLanguage = currentLanguage,
                    onLanguageSelected = onLanguageSelected,
                    compact = true
                )
            }

            Text(
                text = strings.registrationSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            EthioGlassCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { if (it.length <= 80) fullName = it },
                    label = { Text(strings.fullNameLabel) },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("registration_name_input")
                )

                Spacer(Modifier.height(14.dp))

                Text(
                    text = strings.gradeLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (9..12).forEach { g ->
                        val selected = grade == g
                        FilterChip(
                            selected = selected,
                            onClick = { grade = g },
                            label = { Text("${strings.gradeWord} $g") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("grade_chip_$g")
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = school,
                    onValueChange = { if (it.length <= 100) school = it },
                    label = { Text(strings.schoolLabel) },
                    leadingIcon = { Icon(Icons.Rounded.School, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = region,
                    onValueChange = { if (it.length <= 80) region = it },
                    label = { Text(strings.regionLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = extra.accentBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.dailyGoalLabel,
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Text(
                        text = "${goalMinutes.roundToInt()} ${strings.minutesShort}",
                        style = MaterialTheme.typography.labelLarge,
                        color = extra.accentBlue
                    )
                }
                Slider(
                    value = goalMinutes,
                    onValueChange = { goalMinutes = it },
                    valueRange = 15f..180f,
                    steps = 10
                )

                Spacer(Modifier.height(10.dp))
                Text(
                    text = strings.chooseAvatar,
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AvatarBadge.entries.forEach { badge ->
                        val selected = selectedAvatarKey == badge.key
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .border(
                                    BorderStroke(
                                        if (selected) 3.dp else 0.dp,
                                        if (selected) extra.accentBlue else Color.Transparent
                                    ),
                                    CircleShape
                                )
                                .clickable { selectedAvatarKey = badge.key }
                                .padding(3.dp)
                        ) {
                            AvatarBadgeView(
                                avatarKey = badge.key,
                                avatarUri = null,
                                size = 50.dp
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onSubmitProfile(
                        fullName,
                        grade,
                        school,
                        region,
                        goalMinutes.roundToInt(),
                        selectedAvatarKey
                    )
                },
                enabled = !isSaving && fullName.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("complete_registration_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = strings.completeRegistration,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

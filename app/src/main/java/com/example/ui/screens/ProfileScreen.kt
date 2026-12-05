package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.AppThemeMode
import com.example.i18n.LocalStrings
import com.example.model.AchievementCatalog
import com.example.model.StudentAchievement
import com.example.model.UserProfile
import com.example.notifications.StudyReminderNotifier
import com.example.ui.components.AvatarBadgeView
import com.example.ui.components.EthioGlassCard
import com.example.ui.components.LanguageSwitcherPills
import com.example.ui.theme.AmberGold
import com.example.ui.theme.LocalEthioColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    achievements: List<StudentAchievement>,
    currentLanguage: AppLanguage,
    currentThemeMode: AppThemeMode,
    notificationsEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
    onLanguageSelected: (AppLanguage) -> Unit,
    onThemeModeSelected: (AppThemeMode) -> Unit,
    onUpdateProfile: (displayName: String, grade: Int, school: String, region: String, avatarUri: String?) -> Unit,
    onUpdateNotifications: (enabled: Boolean, hour: Int, minute: Int) -> Unit,
    onShowNotificationFeedback: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val strings = LocalStrings.current
    val extra = LocalEthioColors.current
    val context = LocalContext.current

    var showEditDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Non-persistable URI still works for current session
            }
            onUpdateProfile(
                profile.displayName,
                profile.grade,
                profile.school.orEmpty(),
                profile.region.orEmpty(),
                uri.toString()
            )
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUpdateNotifications(true, reminderHour, reminderMinute)
            StudyReminderNotifier.showStudyReminder(context)
            onShowNotificationFeedback(strings.notificationSentMsg)
        } else {
            onUpdateNotifications(false, reminderHour, reminderMinute)
        }
    }

    val unlockedCodes = remember(achievements) { achievements.map { it.code }.toSet() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Header Card
        item {
            EthioGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarBadgeView(
                        avatarKey = profile.avatarKey,
                        avatarUri = profile.avatarUri,
                        size = 70.dp
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.displayName.ifBlank { "Student" },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${strings.gradeWord} ${profile.grade} • ${profile.school.orEmpty().ifBlank { "Ethiopia" }}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${strings.levelLabel} ${profile.level} • ${profile.totalXp} ${strings.xpLabel}",
                            style = MaterialTheme.typography.labelLarge,
                            color = extra.accentBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showEditDialog = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.editProfile)
                    }
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.changePhoto)
                    }
                }
            }
        }

        // Achievements Showcase
        item {
            Text(
                text = "${strings.achievementsTitle} (${unlockedCodes.size}/${AchievementCatalog.all.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = 2,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AchievementCatalog.all.forEach { def ->
                    val unlocked = def.code in unlockedCodes
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = if (unlocked) {
                            AmberGold.copy(alpha = 0.14f)
                        } else {
                            extra.glassSurface
                        },
                        border = BorderStroke(
                            1.dp,
                            if (unlocked) AmberGold.copy(alpha = 0.6f) else extra.cardBorder
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (unlocked) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "+${def.xpBonus} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = strings.achievementTitle(def.code),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.achievementDesc(def.code),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Language & Theme Settings
        item {
            EthioGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = strings.languageSetting,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                LanguageSwitcherPills(
                    currentLanguage = currentLanguage,
                    onLanguageSelected = onLanguageSelected,
                    compact = false
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = strings.themeSetting,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        AppThemeMode.DARK to strings.themeDark,
                        AppThemeMode.LIGHT to strings.themeLight,
                        AppThemeMode.SYSTEM to strings.themeSystem
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = currentThemeMode == mode,
                            onClick = { onThemeModeSelected(mode) },
                            label = { Text(label) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Push Notifications & Study Reminder Settings
        item {
            EthioGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = extra.accentBlue
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = strings.notificationsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${strings.reminderTimeLabel}: ${String.format("%02d:%02d", reminderHour, reminderMinute)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !StudyReminderNotifier.hasNotificationPermission(context)
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onUpdateNotifications(enable, reminderHour, reminderMinute)
                            }
                        }
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(7 to 30, 18 to 0, 20 to 0).forEach { (h, m) ->
                        FilterChip(
                            selected = reminderHour == h && reminderMinute == m,
                            onClick = { onUpdateNotifications(notificationsEnabled, h, m) },
                            label = { Text(String.format("%02d:%02d", h, m)) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !StudyReminderNotifier.hasNotificationPermission(context)
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            StudyReminderNotifier.showStudyReminder(context)
                            onShowNotificationFeedback(strings.notificationSentMsg)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_notification_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.testNotificationBtn)
                }
            }
        }

        // Developer Credit & Sign Out
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sign_out_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.signOutBtn, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "${strings.appTitle} • ${strings.developerCredit}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(profile.displayName) }
        var grade by remember { mutableIntStateOf(profile.grade) }
        var school by remember { mutableStateOf(profile.school.orEmpty()) }
        var region by remember { mutableStateOf(profile.region.orEmpty()) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(strings.editProfile) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= 80) name = it },
                        label = { Text(strings.fullNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (9..12).forEach { g ->
                            FilterChip(
                                selected = grade == g,
                                onClick = { grade = g },
                                label = { Text("${strings.gradeWord} $g") }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = school,
                        onValueChange = { if (it.length <= 100) school = it },
                        label = { Text(strings.schoolLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = region,
                        onValueChange = { if (it.length <= 80) region = it },
                        label = { Text(strings.regionLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(name, grade, school, region, profile.avatarUri)
                        showEditDialog = false
                    },
                    enabled = name.isNotBlank()
                ) {
                    Text(strings.saveBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }
}

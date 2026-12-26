package com.ottpulse.app.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ottpulse.app.data.AppSettings
import com.ottpulse.app.data.FeedSource
import com.ottpulse.app.data.ReminderMode
import com.ottpulse.app.reminders.NotificationHelper
import com.ottpulse.app.ui.theme.OttColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    settings: AppSettings,
    isSyncing: Boolean,
    syncMessage: String?,
    syncIsError: Boolean,
    onDismiss: () -> Unit,
    onSaveSettings: (AppSettings) -> Unit,
    onSyncNow: (AppSettings) -> Unit,
    onResetToBundled: () -> Unit,
    onSendTestNotification: (AppSettings) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var draft by remember(settings) { mutableStateOf(settings) }
    var showTmdbKey by remember { mutableStateOf(false) }
    var showWatchmodeKey by remember { mutableStateOf(false) }
    var permissionMessage by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionMessage = null
            val updated = draft.copy(remindersEnabled = true)
            draft = updated
            onSaveSettings(updated)
        } else {
            permissionMessage = "Notification permission denied. Enable it in Android App Settings."
            draft = draft.copy(remindersEnabled = false)
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            onSaveSettings(draft)
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = OttColors.Surface,
        contentColor = OttColors.TextPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Reminders & Live Feeds",
                style = MaterialTheme.typography.headlineSmall,
                color = OttColors.TextPrimary
            )

            // ── Section 1: Daily Release Reminders (WorkManager) ──
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = OttColors.SurfaceElevated,
                border = BorderStroke(1.dp, OttColors.Border)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = OttColors.Gold
                            )
                            Column {
                                Text(
                                    text = "Release Reminders",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OttColors.TextPrimary
                                )
                                Text(
                                    text = "Daily WorkManager background check",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OttColors.TextMuted
                                )
                            }
                        }
                        Switch(
                            checked = draft.remindersEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !NotificationHelper.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    val updated = draft.copy(remindersEnabled = enable)
                                    draft = updated
                                    onSaveSettings(updated)
                                    permissionMessage = null
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = OttColors.Background,
                                checkedTrackColor = OttColors.Gold,
                                uncheckedTrackColor = OttColors.Surface
                            )
                        )
                    }

                    if (permissionMessage != null) {
                        Text(
                            text = permissionMessage.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF87171)
                        )
                    }

                    Text(
                        text = "Notification mode",
                        style = MaterialTheme.typography.labelSmall,
                        color = OttColors.TextMuted
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ReminderMode.entries.forEach { mode ->
                            val selected = draft.reminderMode == mode
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) OttColors.GoldContainer else OttColors.Surface,
                                border = BorderStroke(1.dp, if (selected) OttColors.Gold else OttColors.Border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val updated = draft.copy(reminderMode = mode)
                                        draft = updated
                                        onSaveSettings(updated)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = {
                                            val updated = draft.copy(reminderMode = mode)
                                            draft = updated
                                            onSaveSettings(updated)
                                        },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = OttColors.Gold,
                                            unselectedColor = OttColors.TextMuted
                                        ),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) OttColors.Gold else OttColors.TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Preferred reminder time",
                        style = MaterialTheme.typography.labelSmall,
                        color = OttColors.TextMuted
                    )
                    val hourOptions = listOf(7 to "7 AM", 9 to "9 AM", 12 to "12 PM", 18 to "6 PM", 20 to "8 PM")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        hourOptions.forEach { (hour, label) ->
                            val selected = draft.reminderHour == hour
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) OttColors.GoldContainer else OttColors.Surface,
                                border = BorderStroke(1.dp, if (selected) OttColors.Gold else OttColors.Border),
                                modifier = Modifier.clickable {
                                    val updated = draft.copy(reminderHour = hour)
                                    draft = updated
                                    onSaveSettings(updated)
                                }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) OttColors.Gold else OttColors.TextSecondary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { onSendTestNotification(draft) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, OttColors.Border)
                    ) {
                        Text(
                            text = "Send Test Notification",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OttColors.TextPrimary
                        )
                    }
                }
            }

            HorizontalDivider(color = OttColors.Border)

            // ── Section 2: Live Data Feeds (TMDB / Watchmode / Custom JSON) ──
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudSync,
                    contentDescription = null,
                    tint = OttColors.Gold
                )
                Column {
                    Text(
                        text = "Data Source & Live Sync",
                        style = MaterialTheme.typography.titleMedium,
                        color = OttColors.TextPrimary
                    )
                    Text(
                        text = "API keys are saved privately on your device only.",
                        style = MaterialTheme.typography.labelSmall,
                        color = OttColors.TextMuted
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FeedSource.entries.forEach { source ->
                    val selected = draft.activeSource == source
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { draft = draft.copy(activeSource = source) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) OttColors.GoldContainer else OttColors.SurfaceElevated,
                        border = BorderStroke(1.dp, if (selected) OttColors.Gold else OttColors.Border)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { draft = draft.copy(activeSource = source) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = OttColors.Gold,
                                    unselectedColor = OttColors.TextMuted
                                ),
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = source.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) OttColors.Gold else OttColors.TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = source.description,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OttColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Source-specific inputs
            when (draft.activeSource) {
                FeedSource.TMDB -> {
                    SettingsSecretField(
                        label = "TMDB v3 API Key",
                        value = draft.tmdbApiKey,
                        placeholder = "Paste your themoviedb.org v3 key",
                        visible = showTmdbKey,
                        onToggleVisibility = { showTmdbKey = !showTmdbKey },
                        onValueChange = { draft = draft.copy(tmdbApiKey = it) }
                    )
                    RegionSelectorRow(
                        selected = draft.watchRegion,
                        onSelect = { draft = draft.copy(watchRegion = it) }
                    )
                }

                FeedSource.WATCHMODE -> {
                    SettingsSecretField(
                        label = "Watchmode API Key",
                        value = draft.watchmodeApiKey,
                        placeholder = "Paste your api.watchmode.com key",
                        visible = showWatchmodeKey,
                        onToggleVisibility = { showWatchmodeKey = !showWatchmodeKey },
                        onValueChange = { draft = draft.copy(watchmodeApiKey = it) }
                    )
                    RegionSelectorRow(
                        selected = draft.watchRegion,
                        onSelect = { draft = draft.copy(watchRegion = it) }
                    )
                }

                FeedSource.CUSTOM_JSON -> {
                    OutlinedTextField(
                        value = draft.customJsonUrl,
                        onValueChange = { draft = draft.copy(customJsonUrl = it) },
                        label = { Text("Hosted JSON Feed URL", fontSize = 12.sp) },
                        placeholder = { Text("https://example.com/ott_releases.json", fontSize = 12.sp, color = OttColors.TextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = settingsFieldColors()
                    )
                }

                FeedSource.BUNDLED -> {
                    Text(
                        text = "Using the built-in curated Oct 2026 – Jan 2027 catalog. Switch to TMDB, Watchmode, or Custom JSON URL to fetch live schedules.",
                        style = MaterialTheme.typography.labelSmall,
                        color = OttColors.TextSecondary
                    )
                }
            }

            if (draft.activeSource != FeedSource.BUNDLED) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = OttColors.SurfaceElevated,
                    border = BorderStroke(1.dp, OttColors.Border)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Auto-sync every 24 hours",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OttColors.TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Refreshes OTT releases & posters daily in the background",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OttColors.TextMuted
                                )
                            }
                            Switch(
                                checked = draft.autoSyncEnabled,
                                onCheckedChange = { enabled ->
                                    val updated = draft.copy(autoSyncEnabled = enabled)
                                    draft = updated
                                    onSaveSettings(updated)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = OttColors.Background,
                                    checkedTrackColor = OttColors.Gold,
                                    uncheckedTrackColor = OttColors.Surface
                                )
                            )
                        }

                        if (draft.autoSyncEnabled) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Sync on Wi-Fi only",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OttColors.TextSecondary
                                )
                                Switch(
                                    checked = draft.wifiOnlySync,
                                    onCheckedChange = { wifiOnly ->
                                        val updated = draft.copy(wifiOnlySync = wifiOnly)
                                        draft = updated
                                        onSaveSettings(updated)
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = OttColors.Background,
                                        checkedTrackColor = OttColors.Gold,
                                        uncheckedTrackColor = OttColors.Surface
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (draft.lastSyncTimestamp.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = OttColors.Success,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Last synced: ${draft.lastSyncTimestamp}",
                        style = MaterialTheme.typography.labelSmall,
                        color = OttColors.Success
                    )
                }
            }

            if (!syncMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (syncIsError) Color(0xFF3A161A) else Color(0xFF0E2F26),
                    border = BorderStroke(
                        1.dp,
                        if (syncIsError) Color(0xFFEF4444).copy(alpha = 0.5f) else OttColors.Success.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = syncMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (syncIsError) Color(0xFFFCA5A5) else OttColors.Success,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        draft = draft.copy(activeSource = FeedSource.BUNDLED, lastSyncTimestamp = "")
                        onResetToBundled()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, OttColors.Border)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        tint = OttColors.TextPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Use Curated", color = OttColors.TextPrimary, fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        onSaveSettings(draft)
                        if (draft.activeSource != FeedSource.BUNDLED) {
                            onSyncNow(draft)
                        } else {
                            onDismiss()
                        }
                    },
                    enabled = !isSyncing,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OttColors.Gold,
                        contentColor = Color(0xFF1C1400)
                    )
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF1C1400)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Syncing…", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (draft.activeSource == FeedSource.BUNDLED) "Save" else "Sync Now",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSecretField(
    label: String,
    value: String,
    placeholder: String,
    visible: Boolean,
    onToggleVisibility: () -> Unit,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        placeholder = { Text(placeholder, fontSize = 12.sp, color = OttColors.TextMuted) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = onToggleVisibility) {
                Icon(
                    imageVector = if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = if (visible) "Hide key" else "Show key",
                    tint = OttColors.TextSecondary
                )
            }
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = settingsFieldColors()
    )
}

@Composable
private fun RegionSelectorRow(selected: String, onSelect: (String) -> Unit) {
    val regions = listOf("IN" to "India (IN)", "US" to "US", "GB" to "UK (GB)")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Region:",
            style = MaterialTheme.typography.labelSmall,
            color = OttColors.TextMuted
        )
        regions.forEach { (code, label) ->
            val isSelected = selected.equals(code, ignoreCase = true)
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (isSelected) OttColors.GoldContainer else OttColors.SurfaceElevated,
                border = BorderStroke(1.dp, if (isSelected) OttColors.Gold else OttColors.Border),
                modifier = Modifier.clickable { onSelect(code) }
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) OttColors.Gold else OttColors.TextSecondary,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun settingsFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = OttColors.Gold,
    unfocusedBorderColor = OttColors.Border,
    focusedContainerColor = OttColors.SurfaceElevated,
    unfocusedContainerColor = OttColors.SurfaceElevated,
    focusedTextColor = OttColors.TextPrimary,
    unfocusedTextColor = OttColors.TextPrimary,
    focusedLabelColor = OttColors.Gold,
    unfocusedLabelColor = OttColors.TextSecondary,
    cursorColor = OttColors.Gold
)

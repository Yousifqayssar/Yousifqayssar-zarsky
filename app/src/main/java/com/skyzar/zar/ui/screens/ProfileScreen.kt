package com.skyzar.zar.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.skyzar.zar.data.model.UserProfile

@Composable
fun ProfileScreen(modifier: Modifier = Modifier, profile: UserProfile, onUpdateProfile: (UserProfile) -> Unit, onLogout: () -> Unit = {}) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showDepositDialog by remember { mutableStateOf(false) }
    var depositAmount by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var cardHolderName by remember { mutableStateOf("") }
    var editedEmail by remember { mutableStateOf(profile.email) }
    var editedName by remember { mutableStateOf(profile.name) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var darkModeEnabled by remember { mutableStateOf(true) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) onUpdateProfile(profile.copy(profilePicUri = uri.toString()))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // ── Header ────────────────────────────────────────────
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Settings, null, tint = Color(0xFFC9A84C), modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
            Text("Settings", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(24.dp))

        // ── Account Card ──────────────────────────────────────
        SettingsSectionLabel("Account")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111827))
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar
                Box(
                    Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                        .border(2.dp, Color(0xFFC9A84C), CircleShape)
                        .clickable { photoPickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (profile.profilePicUri != null) {
                        AsyncImage(
                            model = profile.profilePicUri,
                            contentDescription = "Avatar",
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(Icons.Default.AccountCircle, null, Modifier.size(52.dp), Color(0xFFC9A84C))
                    }
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFC9A84C)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CameraAlt, null, Modifier.size(12.dp), Color(0xFF0A0E1A))
                    }
                }

                Spacer(Modifier.width(14.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        profile.name.ifEmpty { "No Name" },
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFFF0F2F8)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(profile.email, fontSize = 13.sp, color = Color(0xFF8A9BB8))
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, Modifier.size(13.dp), tint = Color(0xFFFFC107))
                        Spacer(Modifier.width(4.dp))
                        Text("${profile.points} XP", fontSize = 12.sp, color = Color(0xFFFFC107), fontWeight = FontWeight.SemiBold)
                    }
                }

                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFC9A84C).copy(0.15f))
                        .clickable { showEditDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Edit, null, Modifier.size(18.dp), tint = Color(0xFFC9A84C))
                }
            }

            HorizontalDivider(color = Color(0xFF1E2A3A), thickness = 1.dp)

            // Passport row
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Badge, null, Modifier.size(18.dp), tint = Color(0xFF8A9BB8))
                Spacer(Modifier.width(10.dp))
                Text("Passport", fontSize = 13.sp, color = Color(0xFF8A9BB8))
                Spacer(Modifier.weight(1f))
                Text(
                    profile.passportNumber.ifEmpty { "Not Set" },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFF0F2F8)
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Wallet Card ───────────────────────────────────────
        SettingsSectionLabel("Wallet")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111827))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFC9A84C).copy(0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AccountBalanceWallet, null, tint = Color(0xFFC9A84C))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Wallet Balance", fontSize = 12.sp, color = Color(0xFF8A9BB8))
                        Text("$${profile.walletBalance}", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFFC9A84C))
                    }
                }
                Button(onClick = { showDepositDialog = true }, shape = RoundedCornerShape(10.dp)) {
                    Text("Deposit")
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Preferences ───────────────────────────────────────
        SettingsSectionLabel("Preferences")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111827))
        ) {
            SettingsToggleRow(
                icon = Icons.Default.Notifications,
                label = "Push Notifications",
                checked = notificationsEnabled,
                onCheckedChange = { notificationsEnabled = it }
            )
            HorizontalDivider(color = Color(0xFF1E2A3A), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))
            SettingsToggleRow(
                icon = Icons.Default.DarkMode,
                label = "Dark Mode",
                checked = darkModeEnabled,
                onCheckedChange = { darkModeEnabled = it }
            )
            HorizontalDivider(color = Color(0xFF1E2A3A), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))
            SettingsTapRow(icon = Icons.Default.Language, label = "Language", value = "English")
        }

        Spacer(Modifier.height(20.dp))

        // ── General ───────────────────────────────────────────
        SettingsSectionLabel("General")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111827))
        ) {
            SettingsTapRow(icon = Icons.Default.Help, label = "Help & Support")
            HorizontalDivider(color = Color(0xFF1E2A3A), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))
            SettingsTapRow(icon = Icons.Default.Info, label = "About Zar", value = "v1.0.0")
        }

        Spacer(Modifier.height(20.dp))

        // ── Sign Out ──────────────────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showLogoutDialog = true },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A0A0A))
        ) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, Modifier.size(20.dp), tint = Color(0xFFFF6B6B))
                Spacer(Modifier.width(10.dp))
                Text("Sign Out", color = Color(0xFFFF6B6B), fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }

        Spacer(Modifier.height(32.dp))
    }

    // ── Logout Confirmation Dialog ─────────────────────────────
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = Color(0xFF111827),
            title = { Text("Sign Out", color = Color(0xFFF0F2F8), fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to sign out?", color = Color(0xFF8A9BB8)) },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogout() }) {
                    Text("Sign Out", color = Color(0xFFFF6B6B), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = Color(0xFF8A9BB8))
                }
            }
        )
    }

    // ── Deposit Dialog ─────────────────────────────────────────
    if (showDepositDialog) {
        AlertDialog(
            onDismissRequest = { showDepositDialog = false },
            title = { Text("Wallet Deposit") },
            text = {
                Column(Modifier.padding(vertical = 8.dp).verticalScroll(rememberScrollState())) {
                    Text("Enter your bank card details to complete the deposit.", fontSize = 12.sp, color = Color.Gray)
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = depositAmount,
                        onValueChange = { if (it.all { c -> c.isDigit() }) depositAmount = it },
                        label = { Text("Deposit Amount ($)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        prefix = { Text("$") }
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = cardHolderName,
                        onValueChange = { cardHolderName = it },
                        label = { Text("Cardholder Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = cardNumber,
                        onValueChange = { if (it.length <= 16 && it.all { c -> c.isDigit() }) cardNumber = it },
                        label = { Text("Card Number") },
                        placeholder = { Text("xxxx xxxx xxxx xxxx") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = expiryDate,
                            onValueChange = { if (it.length <= 5) expiryDate = it },
                            label = { Text("Expiry (MM/YY)") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = cvv,
                            onValueChange = { if (it.length <= 3 && it.all { c -> c.isDigit() }) cvv = it },
                            label = { Text("CVV") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amount = depositAmount.toIntOrNull() ?: 0
                    if (amount > 0 && cardNumber.length >= 16 && cvv.length == 3) {
                        onUpdateProfile(profile.copy(walletBalance = profile.walletBalance + amount))
                        Toast.makeText(context, "Deposit Successful!", Toast.LENGTH_SHORT).show()
                        showDepositDialog = false
                        depositAmount = ""; cardNumber = ""; expiryDate = ""; cvv = ""; cardHolderName = ""
                    } else {
                        Toast.makeText(context, "Please enter valid card details and amount", Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Process Deposit") }
            },
            dismissButton = {
                TextButton(onClick = { showDepositDialog = false }) { Text("Cancel") }
            }
        )
    }

    // ── Edit Profile Dialog ────────────────────────────────────
    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(Modifier.padding(vertical = 8.dp)) {
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { editedName = it },
                        label = { Text("Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = editedEmail,
                        onValueChange = { editedEmail = it },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    TextButton(onClick = { photoPickerLauncher.launch("image/*"); showEditDialog = false }) {
                        Icon(Icons.Default.Photo, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Change Profile Picture")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateProfile(profile.copy(email = editedEmail, name = editedName))
                    showEditDialog = false
                }) { Text("Save Changes") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsSectionLabel(label: String) {
    Text(
        label.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF8A9BB8),
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Color(0xFFC9A84C).copy(0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, Modifier.size(18.dp), tint = Color(0xFFC9A84C))
        }
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 15.sp, color = Color(0xFFF0F2F8), modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF0A0E1A),
                checkedTrackColor = Color(0xFFC9A84C),
                uncheckedThumbColor = Color(0xFF8A9BB8),
                uncheckedTrackColor = Color(0xFF1E2A3A)
            )
        )
    }
}

@Composable
private fun SettingsTapRow(
    icon: ImageVector,
    label: String,
    value: String = ""
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Color(0xFFC9A84C).copy(0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, Modifier.size(18.dp), tint = Color(0xFFC9A84C))
        }
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 15.sp, color = Color(0xFFF0F2F8), modifier = Modifier.weight(1f))
        if (value.isNotEmpty()) {
            Text(value, fontSize = 13.sp, color = Color(0xFF8A9BB8))
            Spacer(Modifier.width(6.dp))
        }
        Icon(Icons.Default.ChevronRight, null, Modifier.size(18.dp), tint = Color(0xFF4A5A6B))
    }
}

@Composable
fun ProfileStatRow(label: String, value: String, icon: ImageVector, iconColor: Color = MaterialTheme.colorScheme.primary) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = iconColor)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(label, fontSize = 12.sp, color = Color.Gray)
                Text(value.ifEmpty { "Not Set" }, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

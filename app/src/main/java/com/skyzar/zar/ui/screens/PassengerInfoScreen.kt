package com.skyzar.zar.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.skyzar.zar.ui.components.AnimatedButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassengerInfoScreen(onBack: () -> Unit, onComplete: (String, String) -> Unit) {
    var fullName by remember { mutableStateOf("") }
    var passportNumber by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Passenger Details") },
                navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { p ->
        Column(Modifier.padding(p).padding(20.dp)) {
            Text("Traveler Information", style = androidx.compose.material3.MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(24.dp))
            OutlinedTextField(fullName, { fullName = it }, label = { Text("Full Name (Passport)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(passportNumber, { passportNumber = it }, label = { Text("Passport ID") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(32.dp))
            AnimatedButton({ if (fullName.isNotEmpty() && passportNumber.isNotEmpty()) onComplete(fullName, passportNumber) }, Modifier.fillMaxWidth().height(56.dp)) { Text("Confirm & Earn Points") }
        }
    }
}

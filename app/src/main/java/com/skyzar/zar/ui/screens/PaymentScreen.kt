package com.skyzar.zar.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skyzar.zar.data.model.Flight
import com.skyzar.zar.ui.components.AnimatedButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(flight: Flight, walletBalance: Int, onBack: () -> Unit, onPaySuccess: (Boolean) -> Unit) {
    var cardName by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf("card") } // "card" or "wallet"
    val context = LocalContext.current

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Secure Payment") },
                navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { p ->
        Column(Modifier.padding(p).padding(20.dp).verticalScroll(rememberScrollState())) {
            Text("Total Amount: $${flight.price}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

            Spacer(Modifier.height(24.dp))
            Text("Select Payment Method", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp)) {
                Surface(
                    onClick = { selectedMethod = "card" },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = if (selectedMethod == "card") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, if (selectedMethod == "card") MaterialTheme.colorScheme.primary else Color.LightGray)
                ) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CreditCard, null, tint = if (selectedMethod == "card") MaterialTheme.colorScheme.primary else Color.Gray)
                        Text("Card", color = if (selectedMethod == "card") MaterialTheme.colorScheme.primary else Color.Gray)
                    }
                }
                Surface(
                    onClick = { selectedMethod = "wallet" },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = if (selectedMethod == "wallet") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, if (selectedMethod == "wallet") MaterialTheme.colorScheme.primary else Color.LightGray)
                ) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AccountBalanceWallet, null, tint = if (selectedMethod == "wallet") MaterialTheme.colorScheme.primary else Color.Gray)
                        Text("Wallet", color = if (selectedMethod == "wallet") MaterialTheme.colorScheme.primary else Color.Gray)
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            if (selectedMethod == "card") {
                OutlinedTextField(cardName, { cardName = it }, label = { Text("Cardholder Name") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(cardNumber, { cardNumber = it }, label = { Text("Card Number") }, modifier = Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth().padding(top = 16.dp)) {
                    OutlinedTextField(expiry, { expiry = it }, label = { Text("MM/YY") }, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(16.dp))
                    OutlinedTextField(cvv, { cvv = it }, label = { Text("CVV") }, modifier = Modifier.weight(1f))
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Wallet Balance", color = Color.Gray, fontSize = 14.sp)
                        Text("$${walletBalance}", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        HorizontalDivider(Modifier.padding(vertical = 12.dp))
                        Text("Deduction: -$${flight.price}", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Medium)
                        if (walletBalance < flight.price) {
                            Text("Insufficient Balance! Please deposit money from your profile.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
            AnimatedButton(
                onClick = {
                    if (selectedMethod == "wallet") {
                        if (walletBalance >= flight.price) {
                            onPaySuccess(true)
                        } else {
                            Toast.makeText(context, "Insufficient Wallet Balance", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        onPaySuccess(false)
                    }
                },
                Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(if (selectedMethod == "wallet") "Pay from Wallet" else "Pay Securely")
            }
        }
    }
}

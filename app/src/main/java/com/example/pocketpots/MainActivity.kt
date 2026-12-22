package com.pocketpots.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Navy = Color(0xFF102A43)
private val Teal = Color(0xFF16A394)
private val Pale = Color(0xFFEAF6F4)
private val Ink = Color(0xFF172B3A)

data class Pot(val name: String, val balance: Long)
data class Txn(val title: String, val amount: Long, val time: String, val isIn: Boolean)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("pocketpots", MODE_PRIVATE)
        setContent {
            var wallet by remember { mutableLongStateOf(prefs.getLong("wallet", 25000L)) }
            var pots by remember { mutableStateOf(loadPots(prefs.getString("pots", null))) }
            var txns by remember { mutableStateOf(loadTxns(prefs.getString("txns", null))) }
            var showCreate by remember { mutableStateOf(false) }
            var actionPot by remember { mutableStateOf<Pot?>(null) }
            var actionType by remember { mutableStateOf("Add money") }

            fun persist() {
                prefs.edit().putLong("wallet", wallet)
                    .putString("pots", savePots(pots))
                    .putString("txns", saveTxns(txns)).apply()
            }
            MaterialTheme(
                colorScheme = lightColorScheme(primary = Teal, secondary = Navy, background = Color(0xFFF5F8FA))
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF5F8FA)) {
                    Column(Modifier.fillMaxSize()) {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(18.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Savings, null, tint = Teal, modifier = Modifier.size(30.dp))
                                    Spacer(Modifier.width(9.dp))
                                    Column {
                                        Text("PocketPots", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Navy)
                                        Text("A little savings goes a long way", fontSize = 12.sp, color = Color.Gray)
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Surface(color = Pale, shape = RoundedCornerShape(20.dp)) {
                                        Text("DEMO", Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = Teal, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            item {
                                Card(colors = CardDefaults.cardColors(containerColor = Navy), shape = RoundedCornerShape(24.dp)) {
                                    Column(Modifier.fillMaxWidth().padding(22.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Wallet, null, tint = Color(0xFF7CE0D2))
                                            Spacer(Modifier.width(8.dp))
                                            Text("Available wallet balance", color = Color.White.copy(alpha = .8f))
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        Text("₹${wallet.money()}", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                                        Text("Simulated funds • stored on this device", color = Color(0xFFB9CEDB), fontSize = 11.sp)
                                    }
                                }
                            }
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Your pots", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                                    Spacer(Modifier.weight(1f))
                                    TextButton(onClick = { showCreate = true }) {
                                        Icon(Icons.Default.Add, null)
                                        Text("Create pot")
                                    }
                                }
                            }
                            items(pots) { pot ->
                                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(color = Pale, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(42.dp)) {
                                                Icon(Icons.Default.Savings, null, tint = Teal, modifier = Modifier.padding(9.dp))
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column(Modifier.weight(1f)) {
                                                Text(pot.name, fontWeight = FontWeight.SemiBold, color = Ink)
                                                Text("Savings pot", fontSize = 12.sp, color = Color.Gray)
                                            }
                                            Text("₹${pot.balance.money()}", fontWeight = FontWeight.Bold, color = Navy)
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(onClick = { actionPot = pot; actionType = "Add money" }, modifier = Modifier.weight(1f)) {
                                                Icon(Icons.Default.ArrowDownward, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(5.dp)); Text("Add")
                                            }
                                            OutlinedButton(onClick = { actionPot = pot; actionType = "Withdraw" }, modifier = Modifier.weight(1f), enabled = pot.balance > 0) {
                                                Icon(Icons.Default.ArrowUpward, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(5.dp)); Text("Withdraw")
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                Text("Recent activity", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                                Spacer(Modifier.height(4.dp))
                                if (txns.isEmpty()) Text("No transactions yet. Add money to a pot to get started.", color = Color.Gray, fontSize = 13.sp)
                            }
                            items(txns.take(12)) { txn ->
                                Row(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(if (txn.isIn) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward, null, tint = if (txn.isIn) Teal else Color(0xFFD97757))
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(txn.title, fontWeight = FontWeight.Medium, color = Ink)
                                        Text(txn.time, fontSize = 11.sp, color = Color.Gray)
                                    }
                                    Text("${if (txn.isIn) "+" else "-"}₹${txn.amount.money()}", fontWeight = FontWeight.Bold, color = Ink)
                                }
                            }
                            item {
                                Text("Testing only: no bank account, UPI or real-money transfers are connected.", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }

            if (showCreate) CreatePotDialog(
                onDismiss = { showCreate = false },
                onCreate = { name ->
                    if (name.isNotBlank() && pots.none { it.name.equals(name, true) }) {
                        pots = pots + Pot(name.trim(), 0L); persist()
                    }
                    showCreate = false
                }
            )
            actionPot?.let { selected ->
                MoneyDialog(
                    title = actionType, potName = selected.name, wallet = wallet,
                    onDismiss = { actionPot = null },
                    onConfirm = { amount ->
                        val index = pots.indexOfFirst { it.name == selected.name }
                        if (index >= 0 && amount > 0) {
                            val current = pots[index]
                            if (actionType == "Add money" && wallet >= amount) {
                                wallet -= amount
                                pots = pots.toMutableList().also { it[index] = current.copy(balance = current.balance + amount) }
                                txns = listOf(Txn("Added to ${current.name}", amount, now(), true)) + txns
                            } else if (actionType == "Withdraw" && current.balance >= amount) {
                                wallet += amount
                                pots = pots.toMutableList().also { it[index] = current.copy(balance = current.balance - amount) }
                                txns = listOf(Txn("Withdrawn from ${current.name}", amount, now(), false)) + txns
                            }
                            persist()
                        }
                        actionPot = null
                    }
                )
            }
        }
    }
}

@Composable
private fun CreatePotDialog(onDismiss: () -> Unit, onCreate: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Create a pot") },
        text = { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Pot name") }, singleLine = true) },
        confirmButton = { TextButton(onClick = { onCreate(name) }, enabled = name.isNotBlank()) { Text("Create") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
private fun MoneyDialog(title: String, potName: String, wallet: Long, onDismiss: () -> Unit, onConfirm: (Long) -> Unit) {
    var amount by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(potName)
                if (title == "Add money") Text("Wallet available: ₹${wallet.money()}", color = Color.Gray, fontSize = 12.sp)
                OutlinedTextField(value = amount, onValueChange = { amount = it.filter(Char::isDigit).take(9) },
                    label = { Text("Amount (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(amount.toLongOrNull() ?: 0L) }, enabled = (amount.toLongOrNull() ?: 0L) > 0) { Text("Confirm") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

private fun Long.money() = String.format(Locale("en", "IN"), "%,d", this)
private fun now() = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

private fun loadPots(raw: String?): List<Pot> = try {
    if (raw == null) listOf(Pot("Travel", 5000), Pot("Emergency", 3000), Pot("Shopping", 2000))
    else JSONArray(raw).let { a -> (0 until a.length()).map { i -> a.getJSONObject(i).let { Pot(it.getString("name"), it.getLong("balance")) } } }
} catch (_: Exception) { listOf(Pot("Travel", 5000), Pot("Emergency", 3000), Pot("Shopping", 2000)) }

private fun savePots(pots: List<Pot>) = JSONArray().apply {
    pots.forEach { put(JSONObject().put("name", it.name).put("balance", it.balance)) }
}.toString()

private fun loadTxns(raw: String?): List<Txn> = try {
    if (raw == null) emptyList() else JSONArray(raw).let { a -> (0 until a.length()).map { i -> a.getJSONObject(i).let { Txn(it.getString("title"), it.getLong("amount"), it.getString("time"), it.getBoolean("isIn")) } } }
} catch (_: Exception) { emptyList() }

private fun saveTxns(txns: List<Txn>) = JSONArray().apply {
    txns.take(100).forEach { put(JSONObject().put("title", it.title).put("amount", it.amount).put("time", it.time).put("isIn", it.isIn)) }
}.toString()

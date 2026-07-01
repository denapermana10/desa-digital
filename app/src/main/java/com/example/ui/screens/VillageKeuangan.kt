package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Apbdes
import com.example.data.Kas
import com.example.ui.VillageViewModel
import com.example.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VillageKeuangan(
    viewModel: VillageViewModel,
    modifier: Modifier = Modifier
) {
    val apbdesList by viewModel.apbdes.collectAsStateWithLifecycle()
    val cashFlowList by viewModel.kas.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedTab by remember { mutableStateOf(0) } // 0: APBDes, 1: Buku Kas Desa

    val idFormatter = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
        maximumFractionDigits = 0
    }

    // Role-based Access
    val canWriteKeuangan = currentUser?.role in listOf("Super Admin", "Admin Desa", "Bendahara")

    // Cash Ledger States
    var showAddCashDialog by remember { mutableStateOf(false) }
    var cashJenis by remember { mutableStateOf("Masuk") } // Masuk, Keluar
    var cashKategori by remember { mutableStateOf("Dana Desa") }
    var cashNominal by remember { mutableStateOf("") }
    var cashKeterangan by remember { mutableStateOf("") }

    // APBDes States
    var showAddApbdesDialog by remember { mutableStateOf(false) }
    var apbdesKategori by remember { mutableStateOf("Pendapatan") } // Pendapatan, Belanja
    var apbdesJenis by remember { mutableStateOf("") }
    var apbdesAnggaran by remember { mutableStateOf("") }
    var apbdesRealisasi by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("keuangan_module")
    ) {
        // Tab Row
        TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("APBDes Realisasi", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.TrendingUp, contentDescription = "APBDes") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Buku Kas Desa", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Buku Kas") }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (selectedTab == 0) {
                // --- TAB 1: APBDES ---
                val pendapatan = apbdesList.filter { it.kategori == "Pendapatan" }
                val belanja = apbdesList.filter { it.kategori == "Belanja" }

                val totalAnggaranIn = pendapatan.sumOf { it.anggaran }
                val totalRealisasiIn = pendapatan.sumOf { it.realisasi }
                val percentIn = if (totalAnggaranIn > 0) (totalRealisasiIn / totalAnggaranIn * 100).toFloat() else 0f

                val totalAnggaranOut = belanja.sumOf { it.anggaran }
                val totalRealisasiOut = belanja.sumOf { it.realisasi }
                val percentOut = if (totalAnggaranOut > 0) (totalRealisasiOut / totalAnggaranOut * 100).toFloat() else 0f

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                // Grand Summary Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Ringkasan APBDes TA 2026",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Total Pendapatan", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                    Text(idFormatter.format(totalRealisasiIn), fontWeight = FontWeight.Bold, color = VillageGreen)
                                }
                                Column {
                                    Text("Total Belanja", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                    Text(idFormatter.format(totalRealisasiOut), fontWeight = FontWeight.Bold, color = AccentRed)
                                }
                            }
                        }
                    }
                }

                // Header Pendapatan
                item {
                    Text(
                        text = "1. Sektor Pendapatan Desa (${idFormatter.format(totalRealisasiIn)})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = VillageGreen
                    )
                }

                items(pendapatan) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            BudgetProgressIndicator(
                                title = item.jenis,
                                budget = item.anggaran,
                                realized = item.realisasi,
                                percentage = if (item.anggaran > 0) (item.realisasi / item.anggaran * 100).toFloat() else 0f,
                                color = VillageGreen,
                                idFormatter = idFormatter
                            )
                        }
                    }
                }

                // Header Belanja
                item {
                    Text(
                        text = "2. Sektor Belanja Pembangunan (${idFormatter.format(totalRealisasiOut)})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AccentRed
                    )
                }

                items(belanja) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            BudgetProgressIndicator(
                                title = item.jenis,
                                budget = item.anggaran,
                                realized = item.realisasi,
                                percentage = if (item.anggaran > 0) (item.realisasi / item.anggaran * 100).toFloat() else 0f,
                                color = AccentRed,
                                idFormatter = idFormatter
                            )
                        }
                    }
                }
            }
        } else {
            // --- TAB 2: BUKU KAS DESA ---
            val totalIn = cashFlowList.filter { it.jenis == "Masuk" }.sumOf { it.nominal }
            val totalOut = cashFlowList.filter { it.jenis == "Keluar" }.sumOf { it.nominal }
            val balance = totalIn - totalOut

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Balance Ledger Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "SALDO KAS SEKARANG",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = idFormatter.format(balance),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = VillageGreen
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Kas Masuk", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    Text(idFormatter.format(totalIn), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = VillageGreen)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Kas Keluar", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    Text(idFormatter.format(totalOut), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AccentRed)
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Mutasi Buku Kas Umum",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Cash logs list
                if (cashFlowList.isEmpty()) {
                    item {
                        EmptyStatePlaceholder(text = "Belum ada transaksi kas desa tercatat.")
                    }
                } else {
                    items(cashFlowList) { log ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cash_log_card_${log.id}"),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            color = if (log.jenis == "Masuk") VillageLightGreen else AccentRed.copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(12.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (log.jenis == "Masuk") Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                                        contentDescription = log.jenis,
                                        tint = if (log.jenis == "Masuk") VillageGreen else AccentRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = log.keterangan,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "Pos: ${log.kategori}  •  ${log.tanggal}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                }

                                Text(
                                    text = (if (log.jenis == "Masuk") "+" else "-") + idFormatter.format(log.nominal),
                                    fontWeight = FontWeight.Bold,
                                    color = if (log.jenis == "Masuk") VillageGreen else AccentRed,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }
            }
            }

            // Action Floating Button for authorized roles
            if (canWriteKeuangan) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 0) {
                            apbdesJenis = ""
                            apbdesAnggaran = ""
                            apbdesRealisasi = ""
                            showAddApbdesDialog = true
                        } else {
                            cashNominal = ""
                            cashKeterangan = ""
                            showAddCashDialog = true
                        }
                    },
                    containerColor = VillageGreen,
                    contentColor = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(24.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Entry")
                }
            }
        }
    }

    // --- FORMS ---

    // APBDes Add Dialog
    if (showAddApbdesDialog) {
        AlertDialog(
            onDismissRequest = { showAddApbdesDialog = false },
            title = { Text("Tambah Anggaran APBDes 2026", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Kategori", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = apbdesKategori == "Pendapatan", onClick = { apbdesKategori = "Pendapatan" })
                            Text("Pendapatan")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = apbdesKategori == "Belanja", onClick = { apbdesKategori = "Belanja" })
                            Text("Belanja")
                        }
                    }

                    OutlinedTextField(
                        value = apbdesJenis,
                        onValueChange = { apbdesJenis = it },
                        label = { Text("Jenis/Nama Anggaran (ex: Dana Desa, Jalan)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = apbdesAnggaran,
                        onValueChange = { apbdesAnggaran = it },
                        label = { Text("Jumlah Anggaran (IDR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = apbdesRealisasi,
                        onValueChange = { apbdesRealisasi = it },
                        label = { Text("Realisasi Sekarang (IDR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val angVal = apbdesAnggaran.toDoubleOrNull() ?: 0.0
                        val realVal = apbdesRealisasi.toDoubleOrNull() ?: 0.0
                        if (apbdesJenis.isEmpty() || angVal <= 0) {
                            Toast.makeText(context, "Harap lengkapi nama dan anggaran!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val newApb = Apbdes(
                            tahun = "2026",
                            kategori = apbdesKategori,
                            jenis = apbdesJenis,
                            anggaran = angVal,
                            realisasi = realVal
                        )
                        viewModel.addApbdes(newApb)
                        showAddApbdesDialog = false
                        Toast.makeText(context, "Mata anggaran berhasil diregistrasikan", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VillageGreen)
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddApbdesDialog = false }) { Text("Batal") }
            }
        )
    }

    // Cash Ledger In/Out Form Dialog
    if (showAddCashDialog) {
        AlertDialog(
            onDismissRequest = { showAddCashDialog = false },
            title = { Text("Input Kas Masuk/Keluar", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Jenis Transaksi", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = cashJenis == "Masuk", onClick = { cashJenis = "Masuk" })
                            Text("Kas Masuk")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = cashJenis == "Keluar", onClick = { cashJenis = "Keluar" })
                            Text("Kas Keluar")
                        }
                    }

                    OutlinedTextField(
                        value = cashKategori,
                        onValueChange = { cashKategori = it },
                        label = { Text("Kategori Pos (ex: PAD, Pembangunan)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = cashNominal,
                        onValueChange = { cashNominal = it },
                        label = { Text("Nominal Transaksi (IDR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = cashKeterangan,
                        onValueChange = { cashKeterangan = it },
                        label = { Text("Keterangan Rincian") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nomVal = cashNominal.toDoubleOrNull() ?: 0.0
                        if (cashKeterangan.isEmpty() || nomVal <= 0) {
                            Toast.makeText(context, "Harap lengkapi nominal dan keterangan!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val newKas = Kas(
                            jenis = cashJenis,
                            kategori = cashKategori,
                            nominal = nomVal,
                            tanggal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                            keterangan = cashKeterangan
                        )
                        viewModel.addKasEntry(newKas)
                        showAddCashDialog = false
                        Toast.makeText(context, "Mutasi kas berhasil dibukukan", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VillageGreen)
                ) {
                    Text("Bukukan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCashDialog = false }) { Text("Batal") }
            }
        )
    }
}

package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.VillageViewModel
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VillageInteractive(
    viewModel: VillageViewModel,
    modifier: Modifier = Modifier
) {
    val complaints by viewModel.pengaduan.collectAsStateWithLifecycle()
    val businesses by viewModel.umkm.collectAsStateWithLifecycle()
    val socialAid by viewModel.bantuan.collectAsStateWithLifecycle()
    val newsList by viewModel.berita.collectAsStateWithLifecycle()
    val assetsList by viewModel.aset.collectAsStateWithLifecycle()
    val agendaList by viewModel.agenda.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedSubSection by remember { mutableStateOf(0) } // 0: Pengaduan, 1: UMKM, 2: Bansos, 3: Berita & Agenda, 4: Aset

    val idFormatter = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
        maximumFractionDigits = 0
    }

    // Role-based authorization
    val isCitizen = currentUser?.role == "Warga"
    val canAdminister = currentUser?.role in listOf("Super Admin", "Admin Desa", "Operator")

    // Pengaduan Form Dialog State
    var showAddComplaintDialog by remember { mutableStateOf(false) }
    var compJudul by remember { mutableStateOf("") }
    var compIsi by remember { mutableStateOf("") }
    var compKategori by remember { mutableStateOf("Infrastruktur") }
    var compLokasi by remember { mutableStateOf("") }

    // Admin Reply Dialog State
    var replyingComplaint by remember { mutableStateOf<Pengaduan?>(null) }
    var compReplyTxt by remember { mutableStateOf("") }
    var compStatusSelected by remember { mutableStateOf("Diproses") }

    // UMKM Add State
    var showAddUmkmDialog by remember { mutableStateOf(false) }
    var umkmNama by remember { mutableStateOf("") }
    var umkmPemilik by remember { mutableStateOf("") }
    var umkmKategori by remember { mutableStateOf("Kuliner") }
    var umkmAlamat by remember { mutableStateOf("") }
    var umkmWa by remember { mutableStateOf("") }

    // News Add State
    var showAddNewsDialog by remember { mutableStateOf(false) }
    var newsJudul by remember { mutableStateOf("") }
    var newsKategori by remember { mutableStateOf("Info Desa") }
    var newsIsi by remember { mutableStateOf("") }

    // Agenda Add State
    var showAddAgendaDialog by remember { mutableStateOf(false) }
    var ageJudul by remember { mutableStateOf("") }
    var ageTanggal by remember { mutableStateOf("") }
    var ageLokasi by remember { mutableStateOf("") }
    var ageKeterangan by remember { mutableStateOf("") }
    var ageKategori by remember { mutableStateOf("Musyawarah") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("interactive_module")
    ) {
        // Horizontal Subsections Bar M3 Scrollable
        ScrollableTabRow(
            selectedTabIndex = selectedSubSection,
            containerColor = MaterialTheme.colorScheme.surface,
            edgePadding = 16.dp,
            contentColor = VillageGreen
        ) {
            listOf("Pengaduan Warga", "UMKM Desa", "Bantuan Sosial", "Kabar Berita", "Aset Desa").forEachIndexed { index, title ->
                Tab(
                    selected = selectedSubSection == index,
                    onClick = { selectedSubSection = index },
                    text = { Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedSubSection) {
                0 -> {
                    // --- 0: PENGADUAN WARGA ---
                    val filteredComplaints = if (isCitizen) {
                        complaints.filter { it.pendudukId == currentUser?.id }
                    } else {
                        complaints
                    }

                    if (filteredComplaints.isEmpty()) {
                        EmptyStatePlaceholder(text = "Belum ada laporan pengaduan masuk.")
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredComplaints) { complaint ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("complaint_card_${complaint.id}"),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = complaint.judul,
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.bodyLarge
                                                )
                                                Text(
                                                    text = "Oleh: ${complaint.pendudukNama}  •  ${complaint.tanggal}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                                )
                                            }

                                            Badge(
                                                containerColor = when (complaint.status.lowercase()) {
                                                    "diajukan" -> AccentBlue.copy(alpha = 0.15f)
                                                    "diproses" -> AccentYellow.copy(alpha = 0.15f)
                                                    else -> VillageLightGreen
                                                },
                                                contentColor = when (complaint.status.lowercase()) {
                                                    "diajukan" -> AccentBlue
                                                    "diproses" -> AccentYellow
                                                    else -> VillageGreen
                                                }
                                            ) {
                                                Text(
                                                    text = complaint.status,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(text = complaint.isi, style = MaterialTheme.typography.bodyMedium)

                                        if (complaint.lokasi.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(text = "Lokasi: ${complaint.lokasi}", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                                            }
                                        }

                                        // Balasan / Follow-up section
                                        if (complaint.balasan != null) {
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                                    .border(1.dp, MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
                                                    .padding(12.dp)
                                            ) {
                                                Column {
                                                    Text(
                                                        text = "Tanggapan Aparat Desa:",
                                                        fontWeight = FontWeight.Bold,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(text = complaint.balasan, style = MaterialTheme.typography.bodyMedium)
                                                }
                                            }
                                        }

                                        // Admin Reply trigger
                                        if (canAdminister) {
                                            Spacer(modifier = Modifier.height(12.dp))
                                            OutlinedButton(
                                                onClick = {
                                                    replyingComplaint = complaint
                                                    compReplyTxt = complaint.balasan ?: ""
                                                    compStatusSelected = complaint.status
                                                },
                                                modifier = Modifier.align(Alignment.End)
                                            ) {
                                                Icon(Icons.Default.Reply, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Beri Tanggapan")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Citizens file complaint button
                    if (isCitizen) {
                        FloatingActionButton(
                            onClick = {
                                compJudul = ""
                                compIsi = ""
                                compLokasi = ""
                                showAddComplaintDialog = true
                            },
                            containerColor = VillageGreen,
                            contentColor = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(24.dp)
                        ) {
                            Icon(Icons.Default.AddComment, contentDescription = "Add Complaint")
                        }
                    }
                }

                1 -> {
                    // --- 1: UMKM DESA ---
                    if (businesses.isEmpty()) {
                        EmptyStatePlaceholder(text = "Belum ada produk/UMKM terdaftar.")
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(businesses) { b ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("umkm_card_${b.id}"),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        // Business Logo Placeholder
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .background(
                                                    Brush.linearGradient(colors = listOf(VillageLightGreen, VillageGreen.copy(0.1f))),
                                                    RoundedCornerShape(10.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Storefront, contentDescription = null, tint = VillageGreen, modifier = Modifier.size(28.dp))
                                        }

                                        Spacer(modifier = Modifier.width(16.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            ) {
                                                Text(b.kategori, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(text = b.nama, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                            Text(text = "Pemilik: ${b.pemilik}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                            Text(text = b.alamat, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                        }

                                        // WhatsApp Direct Shortcut Button (Section 13, 31)
                                        Button(
                                            onClick = {
                                                try {
                                                    val url = "https://api.whatsapp.com/send?phone=${b.wa}&text=Halo%20${b.pemilik},%20saya%20tertarik%20dengan%20produk%20UMKM%20Anda%20di%20Aplikasi%20Desa%20Digital."
                                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                                    context.startActivity(intent)
                                                } catch (e: Exception) {
                                                    Toast.makeText(context, "Membuka WhatsApp ke +${b.wa}...", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)) // WhatsApp Official Green
                                        ) {
                                            Icon(Icons.Default.Message, contentDescription = "WA", modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Hubungi", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (canAdminister) {
                        FloatingActionButton(
                            onClick = {
                                umkmNama = ""
                                umkmPemilik = ""
                                umkmAlamat = ""
                                umkmWa = ""
                                showAddUmkmDialog = true
                            },
                            containerColor = VillageGreen,
                            contentColor = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(24.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add UMKM")
                        }
                    }
                }

                2 -> {
                    // --- 2: BANTUAN SOSIAL ---
                    if (socialAid.isEmpty()) {
                        EmptyStatePlaceholder(text = "Belum ada penyaluran bantuan sosial tercatat.")
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(socialAid) { bansos ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("bansos_card_${bansos.id}"),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .background(AccentYellow.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Favorite, contentDescription = null, tint = AccentYellow)
                                        }

                                        Spacer(modifier = Modifier.width(16.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = bansos.jenis, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                            Text(text = "Penerima: ${bansos.pendudukNama} (${bansos.pendudukNik})", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                            Text(text = "Disalurkan: ${bansos.tanggal}", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                                        }

                                        Text(
                                            text = idFormatter.format(bansos.nominal),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = VillageGreen,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // --- 3: BERITA & AGENDA ---
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Portal Berita Desa", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                if (canAdminister) {
                                    TextButton(onClick = {
                                        newsJudul = ""
                                        newsIsi = ""
                                        showAddNewsDialog = true
                                    }) {
                                        Text("+ Tulis Berita")
                                    }
                                }
                            }
                        }

                        items(newsList) { news ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Badge(containerColor = VillageLightGreen, contentColor = VillageGreen) {
                                        Text(news.kategori, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = news.judul, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = news.isi, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(text = "Diterbitkan: ${news.publishAt}  •  Status: ${news.status}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                }
                            }
                        }

                        item { Spacer(modifier = Modifier.height(12.dp)) }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                        Text("Kalender Agenda Desa", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                        if (canAdminister) {
                                            TextButton(onClick = {
                                                ageJudul = ""
                                                ageTanggal = "2026-07-20"
                                                ageLokasi = ""
                                                ageKeterangan = ""
                                                showAddAgendaDialog = true
                                            }) {
                                                Text("+ Agenda")
                                            }
                                        }
                            }
                        }

                        items(agendaList) { agenda ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    }

                                    Spacer(modifier = Modifier.width(16.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = agenda.judul, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                        Text(text = "Tanggal: ${agenda.tanggal}  •  Lokasi: ${agenda.lokasi}", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                                        Text(text = agenda.keterangan, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }

                4 -> {
                    // --- 4: ASET DESA ---
                    if (assetsList.isEmpty()) {
                        EmptyStatePlaceholder(text = "Belum ada inventaris aset desa tercatat.")
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(assetsList) { asset ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("asset_card_${asset.id}"),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .background(AccentBlue.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Layers, contentDescription = null, tint = AccentBlue)
                                        }

                                        Spacer(modifier = Modifier.width(16.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = asset.nama, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                            Text(text = "Kode: ${asset.kode}  •  Lokasi: ${asset.lokasi}", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                                            Text(text = "Kondisi: ${asset.kondisi}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (asset.kondisi == "Baik") VillageGreen else AccentRed)
                                        }

                                        Text(
                                            text = idFormatter.format(asset.nilai),
                                            fontWeight = FontWeight.ExtraBold,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- FORMS DIALOG ---

    // File Complaint
    if (showAddComplaintDialog) {
        AlertDialog(
            onDismissRequest = { showAddComplaintDialog = false },
            title = { Text("Kirim Laporan Pengaduan", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = compJudul,
                        onValueChange = { compJudul = it },
                        label = { Text("Judul Laporan") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    var expandedCat by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(onClick = { expandedCat = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Kategori: $compKategori")
                        }
                        DropdownMenu(expanded = expandedCat, onDismissRequest = { expandedCat = false }) {
                            listOf("Infrastruktur", "Pelayanan", "Bantuan", "Keamanan", "Lingkungan").forEach { cat ->
                                DropdownMenuItem(text = { Text(cat) }, onClick = {
                                    compKategori = cat
                                    expandedCat = false
                                })
                            }
                        }
                    }

                    OutlinedTextField(
                        value = compLokasi,
                        onValueChange = { compLokasi = it },
                        label = { Text("Lokasi Kejadian (ex: Dusun Karanglo)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = compIsi,
                        onValueChange = { compIsi = it },
                        label = { Text("Rincian Kronologi Kejadian") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (compJudul.isEmpty() || compIsi.isEmpty()) {
                            Toast.makeText(context, "Judul dan rincian laporan wajib diisi!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.submitPengaduan(compJudul, compIsi, compKategori, compLokasi)
                        showAddComplaintDialog = false
                        Toast.makeText(context, "Laporan pengaduan berhasil diajukan", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VillageGreen)
                ) {
                    Text("Kirim Lapor")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddComplaintDialog = false }) { Text("Batal") }
            }
        )
    }

    // Follow-up / Response Complaint
    replyingComplaint?.let { complaint ->
        AlertDialog(
            onDismissRequest = { replyingComplaint = null },
            title = { Text("Tanggapi Laporan Pengaduan", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Pengadu: ${complaint.pendudukNama}\nPerihal: ${complaint.judul}", style = MaterialTheme.typography.bodySmall)

                    Text("Status Penyelesaian", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        listOf("Diajukan", "Diproses", "Selesai").forEach { stat ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = compStatusSelected == stat, onClick = { compStatusSelected = stat })
                                Text(stat)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = compReplyTxt,
                        onValueChange = { compReplyTxt = it },
                        label = { Text("Tuliskan Jawaban/Tanggapan Resmi") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updatePengaduanStatus(complaint, compStatusSelected, compReplyTxt.ifEmpty { null })
                        replyingComplaint = null
                        Toast.makeText(context, "Tanggapan berhasil disimpan", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VillageGreen)
                ) {
                    Text("Simpan Tanggapan")
                }
            },
            dismissButton = {
                TextButton(onClick = { replyingComplaint = null }) { Text("Batal") }
            }
        )
    }

    // UMKM Add Form Dialog
    if (showAddUmkmDialog) {
        AlertDialog(
            onDismissRequest = { showAddUmkmDialog = false },
            title = { Text("Registrasi Produk UMKM Desa", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = umkmNama,
                        onValueChange = { umkmNama = it },
                        label = { Text("Nama Usaha/Toko") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = umkmPemilik,
                        onValueChange = { umkmPemilik = it },
                        label = { Text("Nama Pemilik") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = umkmAlamat,
                        onValueChange = { umkmAlamat = it },
                        label = { Text("Alamat") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = umkmWa,
                        onValueChange = { umkmWa = it },
                        label = { Text("No. WhatsApp (ex: 62812...)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (umkmNama.isEmpty() || umkmWa.isEmpty()) {
                            Toast.makeText(context, "Harap lengkapi nama toko dan No WhatsApp!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val cleanWa = if (umkmWa.startsWith("0")) "62" + umkmWa.substring(1) else umkmWa
                        val newUmk = Umkm(
                            nama = umkmNama,
                            pemilik = umkmPemilik,
                            kategori = umkmKategori,
                            alamat = umkmAlamat,
                            wa = cleanWa
                        )
                        viewModel.addUmkm(newUmk)
                        showAddUmkmDialog = false
                        Toast.makeText(context, "Produk UMKM berhasil didaftarkan", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VillageGreen)
                ) {
                    Text("Daftar Usaha")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddUmkmDialog = false }) { Text("Batal") }
            }
        )
    }

    // Write News Dialog
    if (showAddNewsDialog) {
        AlertDialog(
            onDismissRequest = { showAddNewsDialog = false },
            title = { Text("Tulis Kabar Berita Desa", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newsJudul,
                        onValueChange = { newsJudul = it },
                        label = { Text("Judul Berita") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newsIsi,
                        onValueChange = { newsIsi = it },
                        label = { Text("Isi Artikel Berita") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newsJudul.isEmpty() || newsIsi.isEmpty()) {
                            Toast.makeText(context, "Lengkapi Judul dan Isi Berita!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val newBrt = Berita(
                            judul = newsJudul,
                            slug = newsJudul.lowercase().replace(" ", "-"),
                            isi = newsIsi,
                            status = "Published",
                            publishAt = "2026-06-30",
                            kategori = newsKategori
                        )
                        viewModel.addBerita(newBrt)
                        showAddNewsDialog = false
                        Toast.makeText(context, "Berita berhasil diterbitkan ke portal warga", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VillageGreen)
                ) {
                    Text("Publish")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddNewsDialog = false }) { Text("Batal") }
            }
        )
    }

    // Add Agenda Dialog
    if (showAddAgendaDialog) {
        AlertDialog(
            onDismissRequest = { showAddAgendaDialog = false },
            title = { Text("Tambah Agenda Desa", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = ageJudul,
                        onValueChange = { ageJudul = it },
                        label = { Text("Nama Kegiatan") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ageTanggal,
                        onValueChange = { ageTanggal = it },
                        label = { Text("Tanggal (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ageLokasi,
                        onValueChange = { ageLokasi = it },
                        label = { Text("Lokasi Pertemuan") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ageKeterangan,
                        onValueChange = { ageKeterangan = it },
                        label = { Text("Keterangan Singkat") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (ageJudul.isEmpty() || ageLokasi.isEmpty()) {
                            Toast.makeText(context, "Judul dan lokasi agenda wajib diisi!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val newAge = Agenda(
                            judul = ageJudul,
                            tanggal = ageTanggal,
                            lokasi = ageLokasi,
                            keterangan = ageKeterangan,
                            kategori = ageKategori
                        )
                        viewModel.addAgenda(newAge)
                        showAddAgendaDialog = false
                        Toast.makeText(context, "Agenda sukses didaftarkan", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VillageGreen)
                ) {
                    Text("Jadwalkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddAgendaDialog = false }) { Text("Batal") }
            }
        )
    }
}

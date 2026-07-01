package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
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
fun VillageDashboard(
    viewModel: VillageViewModel,
    onNavigateToSection: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val residents by viewModel.penduduk.collectAsStateWithLifecycle()
    val families by viewModel.keluarga.collectAsStateWithLifecycle()
    val letters by viewModel.surat.collectAsStateWithLifecycle()
    val socialAid by viewModel.bantuan.collectAsStateWithLifecycle()
    val cashFlow by viewModel.kas.collectAsStateWithLifecycle()
    val apbdesList by viewModel.apbdes.collectAsStateWithLifecycle()
    val complaints by viewModel.pengaduan.collectAsStateWithLifecycle()
    val businesses by viewModel.umkm.collectAsStateWithLifecycle()
    val newsList by viewModel.berita.collectAsStateWithLifecycle()
    val agendaList by viewModel.agenda.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    // Dynamic Calculations
    val totalResidents = residents.size
    val totalFamilies = families.size
    val totalMale = residents.count { it.jk.lowercase() == "laki-laki" }
    val totalFemale = residents.count { it.jk.lowercase() == "perempuan" }

    // Child calculation (born in last 5 years)
    val totalBalita = residents.count {
        try {
            val birthYear = it.tanggalLahir.split("-").firstOrNull()?.toInt() ?: 0
            val currentYear = 2026 // App static reference year
            currentYear - birthYear <= 5
        } catch (e: Exception) {
            false
        }
    }

    // Elderly calculation (age over 60)
    val totalLansia = residents.count {
        try {
            val birthYear = it.tanggalLahir.split("-").firstOrNull()?.toInt() ?: 0
            val currentYear = 2026
            currentYear - birthYear >= 60
        } catch (e: Exception) {
            false
        }
    }

    val totalAid = socialAid.size
    val pendingLetters = letters.count { it.status == "Diajukan" }
    val totalComplaints = complaints.size

    val cashIn = cashFlow.filter { it.jenis == "Masuk" }.sumOf { it.nominal }
    val cashOut = cashFlow.filter { it.jenis == "Keluar" }.sumOf { it.nominal }
    val currentBalance = cashIn - cashOut

    val idFormatter = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
        maximumFractionDigits = 0
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("village_dashboard"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero / Welcome Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hero_banner"),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(VillageGreen, VillageGreenDark)
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            text = "Aplikasi Desa Digital",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Selamat datang, ${currentUser?.name ?: "Warga"}!",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Desa Sukamaju, Kec. Karanglo - Pelayanan terpadu, aman, transparan, dan modern.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        )
                    }
                }
            }
        }

        // Active Role Quick Notice
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = "Role Notice",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Mode Akses: ${currentUser?.role ?: "Warga"}",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = when (currentUser?.role) {
                                "Super Admin" -> "Akses penuh sistem, manajemen user, dan log sistem."
                                "Admin Desa" -> "Akses penuh data penduduk, persuratan, keuangan, dan posko informasi."
                                "Operator" -> "Akses input data, edit, verifikasi surat, dan cetak laporan."
                                "Kepala Desa" -> "Akses approval surat menyurat, laporan keuangan APBDes, dan statistik."
                                "Bendahara" -> "Khusus pengelolaan APBDes dan Kas Desa masuk/keluar."
                                "Ketua RT/RW" -> "Akses data warga RT/RW, dan pengajuan administrasi warga."
                                else -> "Akses pelayanan mandiri: pengajuan surat, keluhan warga, dan info UMKM."
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // Statistics/KPI Title
        item {
            Text(
                text = "Statistik Desa Terkini",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // 2-Column KPI Cards Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiCard(
                        title = "Penduduk",
                        value = "$totalResidents Jiwa",
                        icon = Icons.Default.People,
                        color = AccentBlue,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToSection("penduduk") }
                    )
                    KpiCard(
                        title = "Kartu Keluarga",
                        value = "$totalFamilies KK",
                        icon = Icons.Default.CardMembership,
                        color = AccentYellow,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToSection("penduduk") }
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiCard(
                        title = "Laki-laki",
                        value = "$totalMale Jiwa",
                        icon = Icons.Default.Male,
                        color = AccentBlue,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Perempuan",
                        value = "$totalFemale Jiwa",
                        icon = Icons.Default.Female,
                        color = AccentRed,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiCard(
                        title = "Balita",
                        value = "$totalBalita Anak",
                        icon = Icons.Default.ChildCare,
                        color = VillageGreen,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Lansia",
                        value = "$totalLansia Jiwa",
                        icon = Icons.Default.Elderly,
                        color = AccentYellow,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiCard(
                        title = "Kas Desa",
                        value = idFormatter.format(currentBalance),
                        icon = Icons.Default.AccountBalanceWallet,
                        color = VillageGreen,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToSection("keuangan") }
                    )
                    KpiCard(
                        title = "Antrean Surat",
                        value = "$pendingLetters Pengajuan",
                        icon = Icons.Default.MailOutline,
                        color = AccentRed,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToSection("surat") }
                    )
                }
            }
        }

        // Section: Keuangan Realization Preview
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_chart_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Realisasi APBDes Tahun 2026",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val pendapatanList = apbdesList.filter { it.kategori == "Pendapatan" }
                    val totalAnggaranIn = pendapatanList.sumOf { it.anggaran }
                    val totalRealisasiIn = pendapatanList.sumOf { it.realisasi }
                    val percentIn = if (totalAnggaranIn > 0) (totalRealisasiIn / totalAnggaranIn * 100).toFloat() else 0f

                    BudgetProgressIndicator(
                        title = "Realisasi Pendapatan Desa",
                        budget = totalAnggaranIn,
                        realized = totalRealisasiIn,
                        percentage = percentIn,
                        color = VillageGreen,
                        idFormatter = idFormatter
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val belanjaList = apbdesList.filter { it.kategori == "Belanja" }
                    val totalAnggaranOut = belanjaList.sumOf { it.anggaran }
                    val totalRealisasiOut = belanjaList.sumOf { it.realisasi }
                    val percentOut = if (totalAnggaranOut > 0) (totalRealisasiOut / totalAnggaranOut * 100).toFloat() else 0f

                    BudgetProgressIndicator(
                        title = "Realisasi Belanja Desa",
                        budget = totalAnggaranOut,
                        realized = totalRealisasiOut,
                        percentage = percentOut,
                        color = AccentRed,
                        idFormatter = idFormatter
                    )
                }
            }
        }

        // Section: Upcoming Events / Agenda Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Agenda Desa Terdekat",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { onNavigateToSection("interaktif") }) {
                    Text("Lihat Semua")
                }
            }
        }

        item {
            if (agendaList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Tidak ada agenda terdekat", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(agendaList.take(3)) { agenda ->
                        Card(
                            modifier = Modifier
                                .width(260.dp)
                                .testTag("agenda_card_${agenda.id}"),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Badge(
                                    containerColor = when (agenda.kategori) {
                                        "Musyawarah" -> AccentBlue
                                        "Kerja Bakti" -> AccentYellow
                                        else -> VillageGreen
                                    },
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = agenda.kategori,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = agenda.judul,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = "Date",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = agenda.tanggal,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "Location",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = agenda.lokasi,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section: Portal Berita Desa
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Berita Desa Terbaru",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { onNavigateToSection("interaktif") }) {
                    Text("Lihat Berita")
                }
            }
        }

        items(newsList.take(2)) { news ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("news_card_${news.id}"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(VillageGreen.copy(0.2f), VillageLightGreen)
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Newspaper,
                            contentDescription = "News",
                            tint = VillageGreen,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = news.judul,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = news.isi,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = news.kategori,
                                style = MaterialTheme.typography.labelSmall,
                                color = VillageGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "•  ${news.publishAt}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Card(
        onClick = onClick ?: {},
        enabled = onClick != null,
        modifier = modifier.testTag("kpi_card_${title.lowercase()}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(color.copy(alpha = 0.1f), shape = RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun BudgetProgressIndicator(
    title: String,
    budget: Double,
    realized: Double,
    percentage: Float,
    color: Color,
    idFormatter: NumberFormat
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${String.format("%.1f", percentage)}%",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { percentage / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = color,
            trackColor = color.copy(alpha = 0.15f),
            strokeCap = StrokeCap.Round
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Anggaran: ${idFormatter.format(budget)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Text(
                text = "Realisasi: ${idFormatter.format(realized)}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Surat
import com.example.ui.VillageViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VillageSurat(
    viewModel: VillageViewModel,
    modifier: Modifier = Modifier
) {
    val letters by viewModel.surat.collectAsStateWithLifecycle()
    val residents by viewModel.penduduk.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedStatusTab by remember { mutableStateOf("Semua") } // Semua, Diajukan, Diverifikasi, Disetujui

    // Request Form States
    var showRequestDialog by remember { mutableStateOf(false) }
    var selectedJenis by remember { mutableStateOf("SKTM (Surat Keterangan Tidak Mampu)") }
    var reqKeterangan by remember { mutableStateOf("") }
    var targetNik by remember { mutableStateOf("") }

    // Approval / Verification States
    var showApproveDialog by remember { mutableStateOf<Surat?>(null) }
    var letterNumber by remember { mutableStateOf("") }

    // Certificate Preview State
    var previewingLetter by remember { mutableStateOf<Surat?>(null) }

    // Letter Types from PRD Section 7
    val letterTypes = listOf(
        "SKTM (Surat Keterangan Tidak Mampu)",
        "Domisili (Keterangan Domisili)",
        "Usaha (Keterangan Usaha)",
        "Kelahiran (Keterangan Kelahiran)",
        "Kematian (Keterangan Kematian)",
        "Belum Menikah (Keterangan Belum Menikah)",
        "Nikah (Pengantar Perkawinan)",
        "Pindah (Keterangan Pindah)",
        "Datang (Keterangan Kedatangan)",
        "Pengantar (Surat Pengantar)",
        "Lainnya"
    )

    // Roles and Capabilities
    val isCitizen = currentUser?.role == "Warga"
    val isOperatorOrAdmin = currentUser?.role in listOf("Super Admin", "Admin Desa", "Operator")
    val isKades = currentUser?.role in listOf("Super Admin", "Kepala Desa")

    // Filtered letters based on Role
    val visibleLetters = if (isCitizen) {
        // Citizen can only see their own requests
        letters.filter { it.pendudukNik == currentUser?.nik }
    } else {
        letters
    }

    val filteredLetters = visibleLetters.filter {
        selectedStatusTab == "Semua" || it.status.lowercase() == selectedStatusTab.lowercase()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("surat_module")
    ) {
        // Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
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
                            text = "Layanan Surat Menyurat",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isCitizen) "Ajukan dan pantau status surat pelayanan Anda" else "Kelola pengajuan surat administrasi desa",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }

                    if (isCitizen || currentUser?.role == "Ketua RT/RW") {
                        Button(
                            onClick = {
                                targetNik = currentUser?.nik ?: ""
                                reqKeterangan = ""
                                showRequestDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VillageGreen)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "New")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ajukan Surat")
                        }
                    }
                }
            }
        }

        // Horizontal Status Tab Selector
        ScrollableTabRow(
            selectedTabIndex = when (selectedStatusTab) {
                "Semua" -> 0
                "Diajukan" -> 1
                "Diverifikasi" -> 2
                "Disetujui" -> 3
                else -> 0
            },
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = VillageGreen,
            edgePadding = 16.dp
        ) {
            listOf("Semua", "Diajukan", "Diverifikasi", "Disetujui").forEach { tab ->
                Tab(
                    selected = selectedStatusTab == tab,
                    onClick = { selectedStatusTab = tab },
                    text = { Text(tab, fontWeight = FontWeight.Bold) }
                )
            }
        }

        // Active List
        if (filteredLetters.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                EmptyStatePlaceholder(text = "Belum ada pengajuan surat dalam kategori ini")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredLetters) { item ->
                    LetterItemCard(
                        surat = item,
                        currentUserRole = currentUser?.role ?: "Warga",
                        onVerify = {
                            viewModel.verifySurat(item)
                            Toast.makeText(context, "Surat berhasil diverifikasi oleh Operator", Toast.LENGTH_SHORT).show()
                        },
                        onApproveClick = {
                            // Open dialog to input letter number
                            val year = "2026"
                            val romanMonth = when (item.tanggal.split("-").getOrNull(1)) {
                                "01" -> "I"
                                "02" -> "II"
                                "03" -> "III"
                                "04" -> "IV"
                                "05" -> "V"
                                "06" -> "VI"
                                "07" -> "VII"
                                "08" -> "VIII"
                                "09" -> "IX"
                                "10" -> "X"
                                "11" -> "XI"
                                "12" -> "XII"
                                else -> "VII"
                            }
                            val randomNum = (10..99).random()
                            letterNumber = "140/$randomNum/$romanMonth/$year"
                            showApproveDialog = item
                        },
                        onReject = {
                            viewModel.rejectSurat(item)
                            Toast.makeText(context, "Pengajuan surat ditolak", Toast.LENGTH_SHORT).show()
                        },
                        onCetak = {
                            // Show beautiful simulation PDF dialog
                            previewingLetter = item
                        }
                    )
                }
            }
        }
    }

    // --- DIALOGS ---

    // Warga / RT-RW Request Letter Form Dialog
    if (showRequestDialog) {
        AlertDialog(
            onDismissRequest = { showRequestDialog = false },
            title = { Text("Form Pengajuan Surat", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Pilih Jenis Surat", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)

                    var expandedTypes by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(
                            onClick = { expandedTypes = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(selectedJenis)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = expandedTypes,
                            onDismissRequest = { expandedTypes = false }
                        ) {
                            letterTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type) },
                                    onClick = {
                                        selectedJenis = type
                                        expandedTypes = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = targetNik,
                        onValueChange = { targetNik = it },
                        label = { Text("NIK Pemohon") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = currentUser?.role != "Warga" // Warga locked to their own NIK
                    )

                    OutlinedTextField(
                        value = reqKeterangan,
                        onValueChange = { reqKeterangan = it },
                        label = { Text("Keperluan / Keterangan Tambahan") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val selectedRes = residents.firstOrNull { it.nik == targetNik }
                        if (selectedRes == null) {
                            Toast.makeText(context, "NIK Pemohon tidak terdaftar di data penduduk desa!", Toast.LENGTH_LONG).show()
                            return@Button
                        }
                        viewModel.requestSurat(selectedJenis, targetNik, reqKeterangan)
                        showRequestDialog = false
                        Toast.makeText(context, "Surat berhasil diajukan! Status: Menunggu Verifikasi", Toast.LENGTH_LONG).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VillageGreen)
                ) {
                    Text("Ajukan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRequestDialog = false }) { Text("Batal") }
            }
        )
    }

    // Kades Letter Number Assignment Dialog
    showApproveDialog?.let { letter ->
        AlertDialog(
            onDismissRequest = { showApproveDialog = null },
            title = { Text("Approval Kepala Desa", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Tentukan nomor registrasi surat untuk menerbitkan dokumen ini.")
                    OutlinedTextField(
                        value = letterNumber,
                        onValueChange = { letterNumber = it },
                        label = { Text("Nomor Surat Resmi") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (letterNumber.isEmpty()) {
                            Toast.makeText(context, "Nomor surat tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.approveSurat(letter, letterNumber)
                        showApproveDialog = null
                        Toast.makeText(context, "Surat berhasil disetujui & ditandatangani digital!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VillageGreen)
                ) {
                    Text("Setujui & Tanda Tangan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showApproveDialog = null }) { Text("Batal") }
            }
        )
    }

    // --- FULL SCREEN PDF / CERTIFICATE PREVIEW DIALOG ---
    previewingLetter?.let { letter ->
        val resident = residents.firstOrNull { it.id == letter.pendudukId }

        Dialog(
            onDismissRequest = { previewingLetter = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF525659)) // PDF viewer classic gray background
                    .padding(16.dp),
                color = Color(0xFF525659)
            ) {
                Column {
                    // Title Bar / Actions
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF212529), shape = RoundedCornerShape(8.dp))
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PDF Preview - Surat Desa Resmi",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Row {
                            IconButton(
                                onClick = {
                                    Toast.makeText(context, "Mengunduh file PDF ke perangkat Anda...", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Icon(Icons.Default.Download, contentDescription = "Download", tint = Color.White)
                            }
                            IconButton(onClick = { previewingLetter = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Simulated White A4 Paper Sheet
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(4.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // 1. KOP SURAT (Letterhead)
                            item {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "PEMERINTAH KABUPATEN CILACAP",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.Black,
                                        fontFamily = FontFamily.Serif
                                    )
                                    Text(
                                        text = "KECAMATAN KARANGLO",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.Black,
                                        fontFamily = FontFamily.Serif
                                    )
                                    Text(
                                        text = "KANTOR KEPALA DESA SUKAMAJU",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        fontFamily = FontFamily.Serif
                                    )
                                    Text(
                                        text = "Alamat: Jl. Balai Desa No. 1, Desa Sukamaju, Kec. Karanglo Kode Pos: 53282",
                                        fontSize = 10.sp,
                                        fontStyle = FontStyle.Italic,
                                        color = Color.DarkGray,
                                        fontFamily = FontFamily.Serif
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Double line divider
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                    ) {
                                        drawLine(
                                            color = Color.Black,
                                            start = Offset(0f, 0f),
                                            end = Offset(size.width, 0f),
                                            strokeWidth = 3f
                                        )
                                        drawLine(
                                            color = Color.Black,
                                            start = Offset(0f, 6f),
                                            end = Offset(size.width, 6f),
                                            strokeWidth = 1f
                                        )
                                    }
                                }
                            }

                            item { Spacer(modifier = Modifier.height(20.dp)) }

                            // 2. JUDUL SURAT (Document Title)
                            item {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = letter.jenis.split(" (").firstOrNull()?.uppercase() ?: letter.jenis.uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        fontFamily = FontFamily.Serif,
                                        textDecoration = TextDecoration.Underline,
                                        color = Color.Black
                                    )
                                    Text(
                                        text = "Nomor: ${letter.nomor ?: "140/______/VII/2026"}",
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Serif,
                                        color = Color.Black
                                    )
                                }
                            }

                            item { Spacer(modifier = Modifier.height(24.dp)) }

                            // 3. SURAT CONTENT / BODY
                            item {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Yang bertanda tangan di bawah ini, Kepala Desa Sukamaju, Kecamatan Karanglo, Kabupaten Cilacap menerangkan dengan sebenarnya bahwa:",
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Serif,
                                        color = Color.Black,
                                        textAlign = TextAlign.Justify,
                                        lineHeight = 18.sp
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Residents Details Block
                                    Column(
                                        modifier = Modifier.padding(start = 24.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PdfFieldRow(label = "Nama Lengkap", value = letter.pendudukNama)
                                        PdfFieldRow(label = "NIK", value = letter.pendudukNik)
                                        PdfFieldRow(label = "KK", value = resident?.kk ?: "________")
                                        PdfFieldRow(label = "Tempat/Tgl Lahir", value = "${resident?.tempatLahir ?: "____"}, ${resident?.tanggalLahir ?: "____"}")
                                        PdfFieldRow(label = "Agama", value = resident?.agama ?: "____")
                                        PdfFieldRow(label = "Pekerjaan", value = resident?.pekerjaan ?: "____")
                                        PdfFieldRow(label = "Alamat", value = "${resident?.alamat ?: "____"}, RT ${resident?.rt ?: "01"}/RW ${resident?.rw ?: "04"}, ${resident?.dusun ?: "Karanglo"}")
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Purpose / Keterangan
                                    Text(
                                        text = "Orang tersebut di atas benar adalah warga Desa Sukamaju yang berdomisili di alamat tersebut. Berdasarkan data kami, Surat Keterangan ini diterbitkan untuk keperluan:",
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Serif,
                                        color = Color.Black,
                                        textAlign = TextAlign.Justify,
                                        lineHeight = 18.sp
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Purpose box
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, Color.LightGray, RoundedCornerShape(4.dp))
                                            .background(Color(0xFFF9FAFB))
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = letter.keterangan.ifEmpty { "Keterangan Domisili/Keperluan Administrasi Umum." },
                                            fontSize = 12.sp,
                                            fontStyle = FontStyle.Italic,
                                            fontFamily = FontFamily.Serif,
                                            color = Color.Black
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = "Demikian Surat Keterangan ini dibuat agar dapat dipergunakan sebagaimana mestinya dengan penuh tanggung jawab.",
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Serif,
                                        color = Color.Black,
                                        textAlign = TextAlign.Justify,
                                        lineHeight = 18.sp
                                    )
                                }
                            }

                            item { Spacer(modifier = Modifier.height(30.dp)) }

                            // 4. SIGNATURE AND DIGITAL SEAL (TANDA TANGAN & QR)
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    // Verified QR Code Digital Seal (Section 7, 31)
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .width(130.dp)
                                            .clickable {
                                                Toast
                                                    .makeText(
                                                        context,
                                                        "Verifikasi QR: Dokumen Asli ditandatangani secara elektronik oleh Kades H. Ahmad Dahlan pada ${letter.approvalDate ?: "hari ini"}.",
                                                        Toast.LENGTH_LONG
                                                    )
                                                    .show()
                                            }
                                    ) {
                                        Text(
                                            text = "Scan Verifikasi",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.DarkGray,
                                            fontFamily = FontFamily.Serif
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        // Mock QR code design using customized borders and boxes
                                        Box(
                                            modifier = Modifier
                                                .size(80.dp)
                                                .border(2.dp, Color.Black)
                                                .padding(6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            // Simulated internal QR pattern
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .drawBehind {
                                                        // Draw a nice dashed pattern representing a QR code
                                                        val pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                                        drawRect(
                                                            color = Color.Black,
                                                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                                                width = 4f,
                                                                pathEffect = pathEffect
                                                            )
                                                        )
                                                        drawRect(color = Color.Black, topLeft = Offset(10f, 10f), size = androidx.compose.ui.geometry.Size(20f, 20f))
                                                        drawRect(color = Color.Black, topLeft = Offset(size.width - 30f, 10f), size = androidx.compose.ui.geometry.Size(20f, 20f))
                                                        drawRect(color = Color.Black, topLeft = Offset(10f, size.height - 30f), size = androidx.compose.ui.geometry.Size(20f, 20f))
                                                        drawCircle(color = Color.Black, radius = 6f, center = Offset(size.width / 2, size.height / 2))
                                                    }
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Digital Signature Verified",
                                            fontSize = 8.sp,
                                            color = VillageGreen,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.SansSerif
                                        )
                                    }

                                    // Traditional Government Signature and Seal Block
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(180.dp)
                                    ) {
                                        Text(
                                            text = "Sukamaju, ${letter.tanggal}",
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Serif,
                                            color = Color.Black
                                        )
                                        Text(
                                            text = "Kepala Desa Sukamaju",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Serif,
                                            color = Color.Black
                                        )

                                        // Sealed overlay section (Circular stamp + Signature)
                                        Box(
                                            modifier = Modifier
                                                .height(70.dp)
                                                .fillMaxWidth(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            // Government Blue circular seal watermarked (Section 26, 31)
                                            Canvas(modifier = Modifier.size(60.dp)) {
                                                drawCircle(
                                                    color = Color(0x3A3B82F6), // Transparent royal blue
                                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                                                )
                                                drawCircle(
                                                    color = Color(0x3A3B82F6),
                                                    radius = 24f,
                                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f)
                                                )
                                            }

                                            // Sealed stamp Text representation
                                            Text(
                                                text = "KADES SUKAMAJU",
                                                color = Color(0x4F3B82F6),
                                                fontSize = 7.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.width(50.dp)
                                            )

                                            // Hand-written simulated signature
                                            Text(
                                                text = "Dahlan",
                                                fontFamily = FontFamily.Cursive,
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1E3A8A), // Blue ink pen
                                                modifier = Modifier.offset(y = 5.dp)
                                            )
                                        }

                                        Text(
                                            text = letter.approvedBy ?: "H. AHMAD DAHLAN",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Serif,
                                            textDecoration = TextDecoration.Underline,
                                            color = Color.Black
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
}

@Composable
fun PdfFieldRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Serif,
            fontSize = 11.sp,
            color = Color.Black,
            modifier = Modifier.width(110.dp)
        )
        Text(
            text = ":",
            fontFamily = FontFamily.Serif,
            fontSize = 11.sp,
            color = Color.Black,
            modifier = Modifier.width(12.dp)
        )
        Text(
            text = value,
            fontFamily = FontFamily.Serif,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun LetterItemCard(
    surat: Surat,
    currentUserRole: String,
    onVerify: () -> Unit,
    onApproveClick: () -> Unit,
    onReject: () -> Unit,
    onCetak: () -> Unit
) {
    val isCitizen = currentUserRole == "Warga"
    val isOperator = currentUserRole == "Operator"
    val isKades = currentUserRole == "Kepala Desa"
    val isAdmin = currentUserRole in listOf("Super Admin", "Admin Desa")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("letter_item_card_${surat.id}"),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = surat.jenis,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Pemohon: ${surat.pendudukNama} (${surat.pendudukNik})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                // Workflow status badge
                Badge(
                    containerColor = when (surat.status) {
                        "Diajukan" -> AccentBlue.copy(alpha = 0.15f)
                        "Diverifikasi" -> AccentYellow.copy(alpha = 0.15f)
                        "Disetujui" -> VillageLightGreen
                        else -> AccentRed.copy(alpha = 0.15f)
                    },
                    contentColor = when (surat.status) {
                        "Diajukan" -> AccentBlue
                        "Diverifikasi" -> AccentYellow
                        "Disetujui" -> VillageGreen
                        else -> AccentRed
                    }
                ) {
                    Text(
                        text = surat.status,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Keperluan: ${surat.keterangan.ifEmpty { "-" }}",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Diajukan pada: ${surat.tanggal}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            if (surat.nomor != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "No. Surat: ${surat.nomor}",
                    fontWeight = FontWeight.Bold,
                    color = VillageGreen,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons based on Role & Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Reject Button (Available for Admin/Operator/Kades on unapproved letters)
                if (surat.status in listOf("Diajukan", "Diverifikasi") && (isOperator || isKades || isAdmin)) {
                    OutlinedButton(
                        onClick = onReject,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentRed),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tolak", fontSize = 12.sp)
                    }
                }

                // Verify Button (Operator or Admin can verify first)
                if (surat.status == "Diajukan" && (isOperator || isAdmin)) {
                    Button(
                        onClick = onVerify,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(Icons.Default.AssignmentTurnedIn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Verifikasi", fontSize = 12.sp)
                    }
                }

                // Approve Button (Kades or Admin only)
                if (surat.status in listOf("Diajukan", "Diverifikasi") && (isKades || isAdmin)) {
                    Button(
                        onClick = onApproveClick,
                        colors = ButtonDefaults.buttonColors(containerColor = VillageGreen),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Approve & Sign", fontSize = 12.sp)
                    }
                }

                // Download/Cetak PDF Button (Available for everyone once approved)
                if (surat.status == "Disetujui") {
                    Button(
                        onClick = onCetak,
                        colors = ButtonDefaults.buttonColors(containerColor = VillageGreen)
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cetak / PDF", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

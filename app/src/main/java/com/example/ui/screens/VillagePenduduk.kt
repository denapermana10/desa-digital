package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.data.Keluarga
import com.example.data.Penduduk
import com.example.ui.VillageViewModel
import com.example.ui.theme.VillageGreen
import com.example.ui.theme.VillageLightGreen
import com.example.ui.theme.AccentRed
import com.example.ui.theme.AccentYellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VillagePenduduk(
    viewModel: VillageViewModel,
    modifier: Modifier = Modifier
) {
    val residents by viewModel.penduduk.collectAsStateWithLifecycle()
    val families by viewModel.keluarga.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedTab by remember { mutableStateOf(0) } // 0: Penduduk, 1: Keluarga

    // Search and Filter States
    var searchTxt by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("Semua") } // Semua, Aktif, Pindah, Meninggal
    var dusunFilter by remember { mutableStateOf("Semua") } // Semua, Dusun Karanglo, Dusun Suko

    // Form States
    var showAddResidentDialog by remember { mutableStateOf(false) }
    var editingResident by remember { mutableStateOf<Penduduk?>(null) }

    var showAddFamilyDialog by remember { mutableStateOf(false) }

    // Forms fields
    var nik by remember { mutableStateOf("") }
    var kk by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var tempatLahir by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var jk by remember { mutableStateOf("Laki-laki") }
    var agama by remember { mutableStateOf("Islam") }
    var statusKawin by remember { mutableStateOf("Belum Kawin") }
    var pendidikan by remember { mutableStateOf("SMA") }
    var pekerjaan by remember { mutableStateOf("Swasta") }
    var ayah by remember { mutableStateOf("") }
    var ibu by remember { mutableStateOf("") }
    var alamat by remember { mutableStateOf("") }
    var rt by remember { mutableStateOf("01") }
    var rw by remember { mutableStateOf("04") }
    var dusun by remember { mutableStateOf("Dusun Karanglo") }

    // Family form fields
    var famKk by remember { mutableStateOf("") }
    var famKepala by remember { mutableStateOf("") }
    var famAlamat by remember { mutableStateOf("") }
    var famRt by remember { mutableStateOf("01") }
    var famRw by remember { mutableStateOf("04") }
    var famDusun by remember { mutableStateOf("Dusun Karanglo") }

    // Helpers to reset form
    fun resetResidentForm() {
        nik = ""
        kk = ""
        nama = ""
        tempatLahir = ""
        tanggalLahir = "1995-01-01"
        jk = "Laki-laki"
        agama = "Islam"
        statusKawin = "Belum Kawin"
        pendidikan = "SMA"
        pekerjaan = "Swasta"
        ayah = ""
        ibu = ""
        alamat = ""
        rt = "01"
        rw = "04"
        dusun = "Dusun Karanglo"
        editingResident = null
    }

    fun resetFamilyForm() {
        famKk = ""
        famKepala = ""
        famAlamat = ""
        famRt = "01"
        famRw = "04"
        famDusun = "Dusun Karanglo"
    }

    // Role rules
    val canWrite = currentUser?.role in listOf("Super Admin", "Admin Desa", "Operator", "Ketua RT/RW")
    val canDelete = currentUser?.role in listOf("Super Admin", "Admin Desa")

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("residents_module")
    ) {
        // Tab row M3
        TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Data Penduduk (${residents.size})", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.People, contentDescription = "Residents") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Kartu Keluarga (${families.size})", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.CardMembership, contentDescription = "Family") }
            )
        }

        // Search and Tools Bar
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Search Input
                OutlinedTextField(
                    value = searchTxt,
                    onValueChange = { searchTxt = it },
                    placeholder = { Text("Cari NIK, KK, atau Nama...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("resident_search_field"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VillageGreen,
                        cursorColor = VillageGreen
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Status Filter for Residents tab
                    if (selectedTab == 0) {
                        var expandedStatus by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedButton(
                                onClick = { expandedStatus = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Status: $statusFilter", maxLines = 1)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                            }
                            DropdownMenu(
                                expanded = expandedStatus,
                                onDismissRequest = { expandedStatus = false }
                            ) {
                                listOf("Semua", "Aktif", "Pindah", "Meninggal").forEach { status ->
                                    DropdownMenuItem(
                                        text = { Text(status) },
                                        onClick = {
                                            statusFilter = status
                                            expandedStatus = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Dusun Filter
                    var expandedDusun by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { expandedDusun = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Wilayah: $dusunFilter", maxLines = 1)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                        }
                        DropdownMenu(
                            expanded = expandedDusun,
                            onDismissRequest = { expandedDusun = false }
                        ) {
                            listOf("Semua", "Dusun Karanglo", "Dusun Suko").forEach { d ->
                                DropdownMenuItem(
                                    text = { Text(d) },
                                    onClick = {
                                        dusunFilter = d
                                        expandedDusun = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Simulation Buttons (Section 5: Import Excel, Export Excel, PDF, Print)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            Toast.makeText(context, "Mengekspor data ke format Excel...", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VillageGreen),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "Export")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            Toast.makeText(context, "Mengimpor data dari Excel...", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = "Import")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Import", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            Toast.makeText(context, "Mencetak dokumen PDF rekapitulasi...", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Print, contentDescription = "Print")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Print PDF", fontSize = 12.sp)
                    }
                }
            }
        }

        // Active resident list or family list
        Box(modifier = Modifier.weight(1f)) {
            if (selectedTab == 0) {
                // PENDUDUK TAB
                val filteredResidents = residents.filter { res ->
                    val matchesSearch = res.nama.contains(searchTxt, ignoreCase = true) ||
                            res.nik.contains(searchTxt) ||
                            res.kk.contains(searchTxt)
                    val matchesStatus = statusFilter == "Semua" || res.statusAktif.lowercase() == statusFilter.lowercase()
                    val matchesDusun = dusunFilter == "Semua" || res.dusun.lowercase() == dusunFilter.lowercase()

                    matchesSearch && matchesStatus && matchesDusun
                }

                if (filteredResidents.isEmpty()) {
                    EmptyStatePlaceholder(text = "Penduduk tidak ditemukan atau data kosong.")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredResidents) { p ->
                            ResidentCard(
                                penduduk = p,
                                canWrite = canWrite,
                                canDelete = canDelete,
                                onEdit = {
                                    editingResident = p
                                    nik = p.nik
                                    kk = p.kk
                                    nama = p.nama
                                    tempatLahir = p.tempatLahir
                                    tanggalLahir = p.tanggalLahir
                                    jk = p.jk
                                    agama = p.agama
                                    statusKawin = p.status
                                    pendidikan = p.pendidikan
                                    pekerjaan = p.pekerjaan
                                    ayah = p.ayah
                                    ibu = p.ibu
                                    alamat = p.alamat
                                    rt = p.rt
                                    rw = p.rw
                                    dusun = p.dusun
                                    showAddResidentDialog = true
                                },
                                onDelete = { viewModel.deletePenduduk(p) },
                                onUpdateStatus = { status -> viewModel.updatePendudukStatus(p, status) }
                            )
                        }
                    }
                }
            } else {
                // KELUARGA TAB
                val filteredFamilies = families.filter { fam ->
                    val matchesSearch = fam.noKk.contains(searchTxt) ||
                            fam.kepalaKeluarga.contains(searchTxt, ignoreCase = true)
                    val matchesDusun = dusunFilter == "Semua" || fam.dusun.lowercase() == dusunFilter.lowercase()

                    matchesSearch && matchesDusun
                }

                if (filteredFamilies.isEmpty()) {
                    EmptyStatePlaceholder(text = "Kartu Keluarga tidak ditemukan atau data kosong.")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredFamilies) { f ->
                            // Count members
                            val memberCount = residents.count { it.kk == f.noKk }
                            FamilyCard(
                                keluarga = f,
                                memberCount = memberCount,
                                canDelete = canDelete,
                                onDelete = { viewModel.deleteKeluarga(f) }
                            )
                        }
                    }
                }
            }

            // Floating Action Button
            if (canWrite) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 0) {
                            resetResidentForm()
                            showAddResidentDialog = true
                        } else {
                            resetFamilyForm()
                            showAddFamilyDialog = true
                        }
                    },
                    containerColor = VillageGreen,
                    contentColor = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(24.dp)
                        .testTag("add_data_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add New Record")
                }
            }
        }
    }

    // --- FORM DIALOGS ---

    // Resident Add/Edit Form Wizard Dialog
    if (showAddResidentDialog) {
        AlertDialog(
            onDismissRequest = { showAddResidentDialog = false },
            title = {
                Text(
                    text = if (editingResident == null) "Tambah Data Penduduk" else "Edit Data Penduduk",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = nik,
                            onValueChange = { nik = it },
                            label = { Text("NIK (16 Digit)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = kk,
                            onValueChange = { kk = it },
                            label = { Text("Nomor KK (16 Digit)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = nama,
                            onValueChange = { nama = it },
                            label = { Text("Nama Lengkap") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = tempatLahir,
                                onValueChange = { tempatLahir = it },
                                label = { Text("Tempat Lahir") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = tanggalLahir,
                                onValueChange = { tanggalLahir = it },
                                label = { Text("Tgl Lahir (YYYY-MM-DD)") },
                                modifier = Modifier.weight(1.2f)
                            )
                        }
                    }
                    item {
                        Text("Jenis Kelamin", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = jk == "Laki-laki", onClick = { jk = "Laki-laki" })
                                Text("Laki-laki")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = jk == "Perempuan", onClick = { jk = "Perempuan" })
                                Text("Perempuan")
                            }
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = agama,
                            onValueChange = { agama = it },
                            label = { Text("Agama") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = statusKawin,
                            onValueChange = { statusKawin = it },
                            label = { Text("Status Kawin (Kawin/Belum Kawin/dll)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = pendidikan,
                                onValueChange = { pendidikan = it },
                                label = { Text("Pendidikan") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = pekerjaan,
                                onValueChange = { pekerjaan = it },
                                label = { Text("Pekerjaan") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = ayah,
                                onValueChange = { ayah = it },
                                label = { Text("Nama Ayah") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = ibu,
                                onValueChange = { ibu = it },
                                label = { Text("Nama Ibu") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = alamat,
                            onValueChange = { alamat = it },
                            label = { Text("Alamat Jalan/Rumah") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = rt,
                                onValueChange = { rt = it },
                                label = { Text("RT") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = rw,
                                onValueChange = { rw = it },
                                label = { Text("RW") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = dusun,
                                onValueChange = { dusun = it },
                                label = { Text("Dusun") },
                                modifier = Modifier.weight(2f)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nik.length < 12 || nama.isEmpty()) {
                            Toast.makeText(context, "Harap lengkapi NIK dan Nama!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val newResident = Penduduk(
                            id = editingResident?.id ?: 0,
                            nik = nik,
                            kk = kk,
                            nama = nama,
                            tempatLahir = tempatLahir,
                            tanggalLahir = tanggalLahir,
                            jk = jk,
                            agama = agama,
                            status = statusKawin,
                            pendidikan = pendidikan,
                            pekerjaan = pekerjaan,
                            ayah = ayah,
                            ibu = ibu,
                            alamat = alamat,
                            rt = rt,
                            rw = rw,
                            dusun = dusun,
                            statusAktif = editingResident?.statusAktif ?: "Aktif"
                        )
                        viewModel.addPenduduk(newResident)
                        showAddResidentDialog = false
                        Toast.makeText(context, "Data penduduk berhasil disimpan", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VillageGreen)
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddResidentDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // Family Add Form Dialog
    if (showAddFamilyDialog) {
        AlertDialog(
            onDismissRequest = { showAddFamilyDialog = false },
            title = { Text("Tambah Kartu Keluarga (KK)", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = famKk,
                        onValueChange = { famKk = it },
                        label = { Text("Nomor KK (16 Digit)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = famKepala,
                        onValueChange = { famKepala = it },
                        label = { Text("Kepala Keluarga") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = famAlamat,
                        onValueChange = { famAlamat = it },
                        label = { Text("Alamat") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = famRt,
                            onValueChange = { famRt = it },
                            label = { Text("RT") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = famRw,
                            onValueChange = { famRw = it },
                            label = { Text("RW") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = famDusun,
                            onValueChange = { famDusun = it },
                            label = { Text("Dusun") },
                            modifier = Modifier.weight(2f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (famKk.length < 12 || famKepala.isEmpty()) {
                            Toast.makeText(context, "Lengkapi Nomor KK dan Kepala Keluarga!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val newFamily = Keluarga(
                            noKk = famKk,
                            kepalaKeluarga = famKepala,
                            alamat = famAlamat,
                            rt = famRt,
                            rw = famRw,
                            dusun = famDusun
                        )
                        viewModel.addKeluarga(newFamily)
                        showAddFamilyDialog = false
                        Toast.makeText(context, "Kartu Keluarga berhasil didaftarkan", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VillageGreen)
                ) {
                    Text("Daftar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddFamilyDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun ResidentCard(
    penduduk: Penduduk,
    canWrite: Boolean,
    canDelete: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onUpdateStatus: (String) -> Unit
) {
    var expandedMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("resident_card_${penduduk.id}"),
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
                        text = penduduk.nama,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "NIK: ${penduduk.nik}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                // Status Badge & Action Menu
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Badge(
                        containerColor = when (penduduk.statusAktif.lowercase()) {
                            "aktif" -> VillageLightGreen
                            "pindah" -> AccentYellow.copy(alpha = 0.2f)
                            else -> AccentRed.copy(alpha = 0.2f)
                        },
                        contentColor = when (penduduk.statusAktif.lowercase()) {
                            "aktif" -> VillageGreen
                            "pindah" -> AccentYellow
                            else -> AccentRed
                        },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(penduduk.statusAktif, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontWeight = FontWeight.Bold)
                    }

                    if (canWrite) {
                        Box {
                            IconButton(onClick = { expandedMenu = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Actions")
                            }
                            DropdownMenu(
                                expanded = expandedMenu,
                                onDismissRequest = { expandedMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Edit Profil") },
                                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                    onClick = {
                                        onEdit()
                                        expandedMenu = false
                                    }
                                )
                                Divider()
                                DropdownMenuItem(
                                    text = { Text("Set Aktif") },
                                    onClick = {
                                        onUpdateStatus("Aktif")
                                        expandedMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Set Pindah") },
                                    onClick = {
                                        onUpdateStatus("Pindah")
                                        expandedMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Set Meninggal") },
                                    onClick = {
                                        onUpdateStatus("Meninggal")
                                        expandedMenu = false
                                    }
                                )
                                if (canDelete) {
                                    Divider()
                                    DropdownMenuItem(
                                        text = { Text("Hapus Permanen", color = AccentRed) },
                                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = AccentRed) },
                                        onClick = {
                                            onDelete()
                                            expandedMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(8.dp))

            // Sub-details grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    DetailRow(label = "No. KK", value = penduduk.kk)
                    DetailRow(label = "Gender", value = penduduk.jk)
                    DetailRow(label = "Tgl Lahir", value = penduduk.tanggalLahir)
                    DetailRow(label = "Pekerjaan", value = penduduk.pekerjaan)
                }
                Column(modifier = Modifier.weight(1f)) {
                    DetailRow(label = "Wilayah", value = "${penduduk.dusun} RT ${penduduk.rt}/RW ${penduduk.rw}")
                    DetailRow(label = "Alamat", value = penduduk.alamat)
                    DetailRow(label = "Pendidikan", value = penduduk.pendidikan)
                    DetailRow(label = "Orang Tua", value = "A: ${penduduk.ayah} / I: ${penduduk.ibu}")
                }
            }
        }
    }
}

@Composable
fun FamilyCard(
    keluarga: Keluarga,
    memberCount: Int,
    canDelete: Boolean,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("family_card_${keluarga.id}"),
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
                        text = "KK: ${keluarga.noKk}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Kepala Keluarga: ${keluarga.kepalaKeluarga}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VillageGreen
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Badge(
                        containerColor = VillageLightGreen,
                        contentColor = VillageGreen
                    ) {
                        Text(
                            text = "$memberCount Anggota",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (canDelete) {
                        var confirmDelete by remember { mutableStateOf(false) }
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AccentRed)
                        }
                        if (confirmDelete) {
                            AlertDialog(
                                onDismissRequest = { confirmDelete = false },
                                title = { Text("Hapus Kartu Keluarga") },
                                text = { Text("Apakah Anda yakin ingin menghapus KK ini permanen?") },
                                confirmButton = {
                                    Button(onClick = {
                                        onDelete()
                                        confirmDelete = false
                                    }, colors = ButtonDefaults.buttonColors(containerColor = AccentRed)) {
                                        Text("Hapus")
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { confirmDelete = false }) { Text("Batal") }
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(8.dp))

            DetailRow(label = "Alamat Lengkap", value = "${keluarga.alamat}, RT ${keluarga.rt} / RW ${keluarga.rw}, ${keluarga.dusun}")
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 2.dp)) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
fun EmptyStatePlaceholder(text: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Inbox,
                contentDescription = "Empty",
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                modifier = Modifier.size(54.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}

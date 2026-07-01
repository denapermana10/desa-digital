package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class VillageViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: VillageRepository

    init {
        val database = VillageDatabase.getDatabase(application)
        repository = VillageRepository(database.villageDao())
        seedInitialData()
    }

    // --- Current Session States ---
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // --- Reactive Data Flows ---
    val users: StateFlow<List<User>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val penduduk: StateFlow<List<Penduduk>> = repository.allPenduduk
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val keluarga: StateFlow<List<Keluarga>> = repository.allKeluarga
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val surat: StateFlow<List<Surat>> = repository.allSurat
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bantuan: StateFlow<List<Bantuan>> = repository.allBantuan
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val kas: StateFlow<List<Kas>> = repository.allKas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val apbdes: StateFlow<List<Apbdes>> = repository.allApbdes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aset: StateFlow<List<Aset>> = repository.allAset
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val umkm: StateFlow<List<Umkm>> = repository.allUmkm
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val berita: StateFlow<List<Berita>> = repository.allBerita
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pengaduan: StateFlow<List<Pengaduan>> = repository.allPengaduan
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val agenda: StateFlow<List<Agenda>> = repository.allAgenda
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Search & Filter Local States ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // --- Auth Simulation ---
    fun selectProfile(user: User) {
        _currentUser.value = user
    }

    fun logout() {
        _currentUser.value = null
    }

    // --- Database Operations ---

    // Resident (Penduduk) Ops
    fun addPenduduk(p: Penduduk) = viewModelScope.launch {
        repository.insertPenduduk(p)
        // Also update / auto insert to Family if new head or family
        if (p.pekerjaan.lowercase().contains("kepala keluarga") || p.status.lowercase() == "kawin") {
            // Check if family already exists
            val exists = keluarga.value.any { it.noKk == p.kk }
            if (!exists) {
                repository.insertKeluarga(
                    Keluarga(
                        noKk = p.kk,
                        kepalaKeluarga = p.nama,
                        alamat = p.alamat,
                        rt = p.rt,
                        rw = p.rw,
                        dusun = p.dusun
                    )
                )
            }
        }
    }

    fun updatePendudukStatus(p: Penduduk, status: String) = viewModelScope.launch {
        repository.insertPenduduk(p.copy(statusAktif = status))
    }

    fun deletePenduduk(p: Penduduk) = viewModelScope.launch {
        repository.deletePenduduk(p)
    }

    // Family (Keluarga) Ops
    fun addKeluarga(k: Keluarga) = viewModelScope.launch {
        repository.insertKeluarga(k)
    }

    fun deleteKeluarga(k: Keluarga) = viewModelScope.launch {
        repository.deleteKeluarga(k)
    }

    // Letters (Surat) Workflow
    fun requestSurat(jenis: String, NIK: String, keterangan: String) = viewModelScope.launch {
        val resident = penduduk.value.firstOrNull { it.nik == NIK } ?: return@launch
        val newSurat = Surat(
            jenis = jenis,
            pendudukId = resident.id,
            pendudukNik = resident.nik,
            pendudukNama = resident.nama,
            tanggal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
            status = "Diajukan",
            keterangan = keterangan
        )
        repository.insertSurat(newSurat)
    }

    fun verifySurat(s: Surat) = viewModelScope.launch {
        repository.insertSurat(s.copy(status = "Diverifikasi"))
    }

    fun approveSurat(s: Surat, num: String) = viewModelScope.launch {
        val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        // Generate mock signature/QR code representation
        val qrRep = "DESADIGITAL-VERIFIED-${s.jenis.uppercase()}-${num.replace("/", "-")}"
        repository.insertSurat(
            s.copy(
                nomor = num,
                status = "Disetujui",
                approvedBy = "H. Ahmad Dahlan (Kepala Desa)",
                approvalDate = dateStr,
                qrCode = qrRep
            )
        )
    }

    fun rejectSurat(s: Surat) = viewModelScope.launch {
        repository.insertSurat(s.copy(status = "Ditolak"))
    }

    // Financial (APBDes & Kas) Ops
    fun addApbdes(a: Apbdes) = viewModelScope.launch {
        repository.insertApbdes(a)
    }

    fun addKasEntry(k: Kas) = viewModelScope.launch {
        repository.insertKas(k)
    }

    // Social Aid (Bantuan) Ops
    fun addBantuan(b: Bantuan) = viewModelScope.launch {
        repository.insertBantuan(b)
    }

    // Asset Ops
    fun addAset(a: Aset) = viewModelScope.launch {
        repository.insertAset(a)
    }

    fun deleteAset(a: Aset) = viewModelScope.launch {
        repository.deleteAset(a)
    }

    // Local Businesses (UMKM) Ops
    fun addUmkm(u: Umkm) = viewModelScope.launch {
        repository.insertUmkm(u)
    }

    fun deleteUmkm(u: Umkm) = viewModelScope.launch {
        repository.deleteUmkm(u)
    }

    // News (Berita) Ops
    fun addBerita(b: Berita) = viewModelScope.launch {
        repository.insertBerita(b)
    }

    fun deleteBerita(b: Berita) = viewModelScope.launch {
        repository.deleteBerita(b)
    }

    // Complaints (Pengaduan) Ops
    fun submitPengaduan(judul: String, isi: String, kategori: String, lokasi: String) = viewModelScope.launch {
        val user = _currentUser.value
        val name = user?.name ?: "Warga Anonim"
        val pId = user?.id ?: 0
        val report = Pengaduan(
            pendudukId = pId,
            pendudukNama = name,
            judul = judul,
            isi = isi,
            kategori = kategori,
            lokasi = lokasi,
            status = "Diajukan",
            tanggal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        )
        repository.insertPengaduan(report)
    }

    fun updatePengaduanStatus(p: Pengaduan, status: String, balasan: String?) = viewModelScope.launch {
        repository.insertPengaduan(p.copy(status = status, balasan = balasan))
    }

    // Agenda Ops
    fun addAgenda(a: Agenda) = viewModelScope.launch {
        repository.insertAgenda(a)
    }

    fun deleteAgenda(a: Agenda) = viewModelScope.launch {
        repository.deleteAgenda(a)
    }

    // --- Seeding Logic ---
    private fun seedInitialData() = viewModelScope.launch {
        // Collect users to see if empty
        val existingUsers = repository.allUsers.first()
        if (existingUsers.isEmpty()) {
            // 1. Seed simulated system users for role selection
            val seedUsers = listOf(
                User(name = "Eko Prasetyo", email = "superadmin@desa.id", role = "Super Admin"),
                User(name = "Siti Rahma", email = "admin@desa.id", role = "Admin Desa"),
                User(name = "Budi Santoso", email = "operator@desa.id", role = "Operator"),
                User(name = "H. Ahmad Dahlan", email = "kades@desa.id", role = "Kepala Desa"),
                User(name = "Agus Wijaya", email = "bendahara@desa.id", role = "Bendahara"),
                User(name = "Slamet Utomo", email = "rt@desa.id", role = "Ketua RT/RW"),
                User(name = "Dewi Lestari", email = "dewi@gmail.com", role = "Warga", nik = "3301024405920001")
            )
            seedUsers.forEach { repository.insertUser(it) }

            // Set default current user as siti rahma (Admin Desa) to give an immediate full view
            _currentUser.value = seedUsers[1]

            // 2. Seed residents (Penduduk)
            val seedResidents = listOf(
                Penduduk(
                    nik = "3301024405920001",
                    kk = "3301021203080002",
                    nama = "Dewi Lestari",
                    tempatLahir = "Cilacap",
                    tanggalLahir = "1992-05-24",
                    jk = "Perempuan",
                    agama = "Islam",
                    status = "Belum Kawin",
                    pendidikan = "S1 Sarjana",
                    pekerjaan = "Wiraswasta",
                    golonganDarah = "AB",
                    ayah = "Sugeng Prayitno",
                    ibu = "Suryani",
                    alamat = "Jl. Merpati No. 12",
                    rt = "02",
                    rw = "04",
                    dusun = "Dusun Karanglo"
                ),
                Penduduk(
                    nik = "3301021508880003",
                    kk = "3301021203080002",
                    nama = "Sugeng Prayitno",
                    tempatLahir = "Cilacap",
                    tanggalLahir = "1960-08-15",
                    jk = "Laki-laki",
                    agama = "Islam",
                    status = "Kawin",
                    pendidikan = "SMA",
                    pekerjaan = "Kepala Keluarga / Petani",
                    golonganDarah = "O",
                    ayah = "Mangunredjo",
                    ibu = "Siti",
                    alamat = "Jl. Merpati No. 12",
                    rt = "02",
                    rw = "04",
                    dusun = "Dusun Karanglo"
                ),
                Penduduk(
                    nik = "3301025010950005",
                    kk = "3301021203080004",
                    nama = "Slamet Utomo",
                    tempatLahir = "Banyumas",
                    tanggalLahir = "1975-10-10",
                    jk = "Laki-laki",
                    agama = "Islam",
                    status = "Kawin",
                    pendidikan = "Diploma III",
                    pekerjaan = "PNS",
                    golonganDarah = "A",
                    ayah = "Karto Utomo",
                    ibu = "Warni",
                    alamat = "Jl. Kenanga No. 5",
                    rt = "01",
                    rw = "04",
                    dusun = "Dusun Suko"
                ),
                Penduduk(
                    nik = "3301024211990008",
                    kk = "3301021203080004",
                    nama = "Hayati",
                    tempatLahir = "Banyumas",
                    tanggalLahir = "1980-11-20",
                    jk = "Perempuan",
                    agama = "Islam",
                    status = "Kawin",
                    pendidikan = "SMA",
                    pekerjaan = "Ibu Rumah Tangga",
                    golonganDarah = "B",
                    ayah = "Supardi",
                    ibu = "Ruminah",
                    alamat = "Jl. Kenanga No. 5",
                    rt = "01",
                    rw = "04",
                    dusun = "Dusun Suko"
                ),
                Penduduk(
                    nik = "3301021212230009",
                    kk = "3301021203080004",
                    nama = "Rizky Ramadhan",
                    tempatLahir = "Cilacap",
                    tanggalLahir = "2023-12-12",
                    jk = "Laki-laki",
                    agama = "Islam",
                    status = "Belum Kawin",
                    pendidikan = "Tidak/Belum Sekolah",
                    pekerjaan = "Lainnya",
                    golonganDarah = "O",
                    ayah = "Slamet Utomo",
                    ibu = "Hayati",
                    alamat = "Jl. Kenanga No. 5",
                    rt = "01",
                    rw = "04",
                    dusun = "Dusun Suko"
                ),
                Penduduk(
                    nik = "3301021503460010",
                    kk = "3301021203080004",
                    nama = "Karto Utomo",
                    tempatLahir = "Banyumas",
                    tanggalLahir = "1946-03-15",
                    jk = "Laki-laki",
                    agama = "Islam",
                    status = "Kawin",
                    pendidikan = "SD",
                    pekerjaan = "Pensiunan",
                    golonganDarah = "A",
                    ayah = "Amat",
                    ibu = "Sanimah",
                    alamat = "Jl. Kenanga No. 5",
                    rt = "01",
                    rw = "04",
                    dusun = "Dusun Suko"
                )
            )
            seedResidents.forEach { repository.insertPenduduk(it) }

            // 3. Seed Family Cards (Keluarga)
            val seedFamilies = listOf(
                Keluarga(
                    noKk = "3301021203080002",
                    kepalaKeluarga = "Sugeng Prayitno",
                    alamat = "Jl. Merpati No. 12",
                    rt = "02",
                    rw = "04",
                    dusun = "Dusun Karanglo"
                ),
                Keluarga(
                    noKk = "3301021203080004",
                    kepalaKeluarga = "Slamet Utomo",
                    alamat = "Jl. Kenanga No. 5",
                    rt = "01",
                    rw = "04",
                    dusun = "Dusun Suko"
                )
            )
            seedFamilies.forEach { repository.insertKeluarga(it) }

            // 4. Seed Letters (Surat)
            val seedLetters = listOf(
                Surat(
                    nomor = "140/012/VII/2026",
                    jenis = "SKTM (Surat Keterangan Tidak Mampu)",
                    pendudukId = 1,
                    pendudukNik = "3301024405920001",
                    pendudukNama = "Dewi Lestari",
                    tanggal = "2026-06-15",
                    status = "Disetujui",
                    keterangan = "Pengajuan beasiswa kuliah",
                    approvedBy = "H. Ahmad Dahlan (Kepala Desa)",
                    approvalDate = "16/06/2026",
                    qrCode = "DESADIGITAL-VERIFIED-SKTM-140-012-VII-2026"
                ),
                Surat(
                    nomor = null,
                    jenis = "Domisili (Keterangan Domisili)",
                    pendudukId = 3,
                    pendudukNik = "3301025010950005",
                    pendudukNama = "Slamet Utomo",
                    tanggal = "2026-06-29",
                    status = "Diajukan",
                    keterangan = "Pengurusan rekening bank baru"
                )
            )
            seedLetters.forEach { repository.insertSurat(it) }

            // 5. Seed Financial APBDes
            val seedApbdes = listOf(
                Apbdes(tahun = "2026", kategori = "Pendapatan", jenis = "Dana Desa (Transfer Pemerintah)", anggaran = 1200000000.0, realisasi = 960000000.0),
                Apbdes(tahun = "2026", kategori = "Pendapatan", jenis = "PAD (Pendapatan Asli Desa)", anggaran = 150000000.0, realisasi = 110000000.0),
                Apbdes(tahun = "2026", kategori = "Pendapatan", jenis = "Retribusi Pasar & Parkir", anggaran = 45000000.0, realisasi = 32000000.0),
                Apbdes(tahun = "2026", kategori = "Belanja", jenis = "Pembangunan Jalan Rabat Beton Dusun Suko", anggaran = 450000000.0, realisasi = 450000000.0),
                Apbdes(tahun = "2026", kategori = "Belanja", jenis = "Pembangunan Drainase Dusun Karanglo", anggaran = 150000000.0, realisasi = 80000000.0),
                Apbdes(tahun = "2026", kategori = "Belanja", jenis = "Siltap (Siltap & Operasional Kantor)", anggaran = 250000000.0, realisasi = 187500000.0),
                Apbdes(tahun = "2026", kategori = "Belanja", jenis = "Pemberdayaan Posyandu & Balita", anggaran = 80000000.0, realisasi = 60000000.0),
                Apbdes(tahun = "2026", kategori = "Belanja", jenis = "Insentif Ketua RT & RW", anggaran = 120000000.0, realisasi = 90000000.0)
            )
            seedApbdes.forEach { repository.insertApbdes(it) }

            // 6. Seed Cash Flow (Kas)
            val seedKas = listOf(
                Kas(jenis = "Masuk", kategori = "Dana Desa", nominal = 600000000.0, tanggal = "2026-03-10", keterangan = "Penerimaan Dana Desa Tahap I"),
                Kas(jenis = "Masuk", kategori = "Dana Desa", nominal = 360000000.0, tanggal = "2026-06-15", keterangan = "Penerimaan Dana Desa Tahap II"),
                Kas(jenis = "Keluar", kategori = "Pembangunan", nominal = 450000000.0, tanggal = "2026-04-20", keterangan = "Pembayaran Kontraktor Rabat Beton Suko"),
                Kas(jenis = "Keluar", kategori = "Pembangunan", nominal = 80000000.0, tanggal = "2026-05-15", keterangan = "Pembangunan Drainase Karanglo Tahap I"),
                Kas(jenis = "Keluar", kategori = "Operasional", nominal = 18750000.0, tanggal = "2026-06-01", keterangan = "Pembayaran Siltap Serta Honor Staf Juni"),
                Kas(jenis = "Masuk", kategori = "PAD", nominal = 12500000.0, tanggal = "2026-06-25", keterangan = "Penyetoran Retribusi Pasar Desa")
            )
            seedKas.forEach { repository.insertKas(it) }

            // 7. Seed Social Aid (Bantuan)
            val seedBantuan = listOf(
                Bantuan(pendudukId = 1, pendudukNik = "3301024405920001", pendudukNama = "Dewi Lestari", jenis = "BLT Dana Desa", nominal = 300000.0, tanggal = "2026-06-10", status = "Aktif"),
                Bantuan(pendudukId = 2, pendudukNik = "3301021508880003", pendudukNama = "Sugeng Prayitno", jenis = "PKH (Keluarga Harapan)", nominal = 600000.0, tanggal = "2026-05-20", status = "Aktif")
            )
            seedBantuan.forEach { repository.insertBantuan(it) }

            // 8. Seed Assets (Aset)
            val seedAssets = listOf(
                Aset(kode = "AST-MB01", nama = "Ambulans Siaga Desa Suzuki APV", kategori = "Kendaraan", nilai = 215000000.0, lokasi = "Balai Desa", kondisi = "Baik", tanggalBeli = "2024-03-12"),
                Aset(kode = "AST-GP02", nama = "Gedung Pertemuan Serbaguna", kategori = "Bangunan", nilai = 650000000.0, lokasi = "Kawasan Alun-alun Desa", kondisi = "Baik", tanggalBeli = "2021-08-17"),
                Aset(kode = "AST-LP03", nama = "Laptop Kantor Pelayanan Lenovo", kategori = "Peralatan", nilai = 14500000.0, lokasi = "Meja Operator", kondisi = "Baik", tanggalBeli = "2025-01-10")
            )
            seedAssets.forEach { repository.insertAset(it) }

            // 9. Seed Businesses (UMKM)
            val seedUmkm = listOf(
                Umkm(nama = "Warung Bakso & Mie Ayam Pak Kumis", pemilik = "Wahyudi", kategori = "Kuliner", alamat = "RT 01/RW 04 Dusun Karanglo", wa = "628123456789", instagram = "baksopakkumis_desa"),
                Umkm(nama = "Seni Anyaman Bambu Lestari", pemilik = "Siti Aminah", kategori = "Kerajinan", alamat = "RT 03/RW 04 Dusun Suko", wa = "628572233445", instagram = "bambuestari_art"),
                Umkm(nama = "Keripik Singkong Krenyes Desa", pemilik = "Suryanto", kategori = "Kuliner", alamat = "RT 02/RW 04 Dusun Karanglo", wa = "628987654321")
            )
            seedUmkm.forEach { repository.insertUmkm(it) }

            // 10. Seed News (Berita)
            val seedBerita = listOf(
                Berita(
                    judul = "Pembangunan Rabat Beton Dusun Suko Selesai Lebih Cepat",
                    slug = "pembangunan-rabat-beton-selesai",
                    isi = "Pembangunan jalan rabat beton di Dusun Suko sepanjang 800 meter akhirnya selesai 100% pada hari ini. Kepala Desa mengapresiasi gotong royong warga desa yang ikut mempercepat pengerjaan sehingga jalan sudah dapat dilalui kendaraan demi kelancaran ekonomi warga.",
                    status = "Published",
                    publishAt = "2026-06-25",
                    kategori = "Pembangunan"
                ),
                Berita(
                    judul = "Pelatihan Digital Marketing UMKM Desa Sukses Digelar",
                    slug = "pelatihan-digital-marketing-sukses",
                    isi = "Dalam rangka memperluas pasar bagi produk-produk lokal desa, pemerintah desa mengadakan pelatihan digital marketing bagi 20 pelaku UMKM di Gedung Pertemuan Desa. Diharapkan setelah pelatihan ini, produk desa seperti Anyaman Bambu dan Keripik Singkong dapat dipasarkan secara online.",
                    status = "Published",
                    publishAt = "2026-06-28",
                    kategori = "Pemberdayaan"
                ),
                Berita(
                    judul = "Pengumuman Pembagian BLT Dana Desa Tahap II",
                    slug = "pembagian-blt-tahap-2",
                    isi = "Diberitahukan kepada seluruh Keluarga Penerima Manfaat (KPM) BLT Dana Desa bahwa pencairan BLT Tahap II sebesar Rp 300.000 akan dilaksanakan besok pagi pukul 09:00 WIB di Aula Balai Desa. Harap membawa Kartu Keluarga dan KTP asli.",
                    status = "Published",
                    publishAt = "2026-06-30",
                    kategori = "Pengumuman"
                )
            )
            seedBerita.forEach { repository.insertBerita(it) }

            // 11. Seed Complaints (Pengaduan)
            val seedPengaduan = listOf(
                Pengaduan(
                    pendudukId = 1,
                    pendudukNama = "Dewi Lestari",
                    judul = "Lampu Penerangan Jalan Umum (PJU) Karanglo Padam",
                    isi = "Lampu jalan di pertigaan dekat Masjid Dusun Karanglo sudah padam selama satu minggu terakhir. Kondisi ini membahayakan pengendara motor di malam hari karena jalannya cukup gelap. Mohon segera diperbaiki.",
                    kategori = "Infrastruktur",
                    status = "Diproses",
                    balasan = "Terima kasih atas laporannya. Pihak operator desa telah berkordinasi dengan bagian kelistrikan desa dan lampu pengganti sedang disiapkan untuk dipasang hari ini.",
                    tanggal = "2026-06-27",
                    lokasi = "Pertigaan Masjid Karanglo"
                ),
                Pengaduan(
                    pendudukId = 3,
                    pendudukNama = "Slamet Utomo",
                    judul = "Aliran Selokan Tersumbat Sampah di Kenanga",
                    isi = "Selokan air di sepanjang Jalan Kenanga tersumbat tumpukan daun kering dan plastik belanjaan. Air tergenang jika hujan deras tiba. Perlu gotong royong warga atau bantuan petugas.",
                    kategori = "Lingkungan",
                    status = "Diajukan",
                    tanggal = "2026-06-30",
                    lokasi = "Jl. Kenanga No. 5"
                )
            )
            seedPengaduan.forEach { repository.insertPengaduan(it) }

            // 12. Seed Agenda (Agenda)
            val seedAgenda = listOf(
                Agenda(
                    judul = "Musyawarah Perencanaan Desa (Musrenbangdes)",
                    tanggal = "2026-07-05",
                    lokasi = "Gedung Pertemuan Balai Desa",
                    keterangan = "Membahas usulan pembangunan infrastruktur desa untuk tahun anggaran 2027.",
                    kategori = "Musyawarah"
                ),
                Agenda(
                    judul = "Kerja Bakti Massal Kebersihan Lingkungan",
                    tanggal = "2026-07-12",
                    lokasi = "Seluruh Wilayah RT/RW Desa",
                    keterangan = "Gotong royong membersihkan selokan dan pemotongan rumput liar untuk mencegah DBD.",
                    kategori = "Kerja Bakti"
                ),
                Agenda(
                    judul = "Posyandu Balita & Imunisasi Bulanan",
                    tanggal = "2026-07-15",
                    lokasi = "Posyandu Melati Dusun Suko",
                    keterangan = "Pemeriksaan tinggi/berat badan balita, imunisasi tambahan, dan pembagian makanan tambahan (PMT).",
                    kategori = "Posyandu"
                )
            )
            seedAgenda.forEach { repository.insertAgenda(it) }
        } else {
            // Setup default current user if database already seeded
            _currentUser.value = existingUsers.firstOrNull { it.role == "Admin Desa" } ?: existingUsers.firstOrNull()
        }
    }
}

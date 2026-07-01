package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val role: String, // Super Admin, Admin Desa, Operator, Kepala Desa, Bendahara, Ketua RT/RW, Warga
    val status: String = "Aktif",
    val nik: String? = null, // linked to Penduduk if role is Warga or RT/RW
    val createdAt: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "penduduk")
data class Penduduk(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nik: String,
    val kk: String,
    val nama: String,
    val tempatLahir: String,
    val tanggalLahir: String,
    val jk: String, // Laki-laki, Perempuan
    val agama: String,
    val status: String, // Kawin, Belum Kawin, Cerai Hidup, Cerai Mati
    val pendidikan: String,
    val pekerjaan: String,
    val golonganDarah: String = "O",
    val ayah: String,
    val ibu: String,
    val alamat: String,
    val rt: String,
    val rw: String,
    val dusun: String,
    val latitude: Double = -7.25044, // Default Central Java coordinate
    val longitude: Double = 112.75083,
    val foto: String? = null,
    val statusAktif: String = "Aktif", // Aktif, Pindah, Meninggal
    val createdAt: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "keluarga")
data class Keluarga(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val noKk: String,
    val kepalaKeluarga: String,
    val alamat: String,
    val rt: String,
    val rw: String,
    val dusun: String,
    val status: String = "Aktif"
) : Serializable

@Entity(tableName = "surat")
data class Surat(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nomor: String? = null, // Will be filled after verification/approval
    val jenis: String, // Domisili, Usaha, SKTM, Kelahiran, Kematian, Belum Menikah, Nikah, Pindah, Datang, Pengantar
    val pendudukId: Int,
    val pendudukNik: String,
    val pendudukNama: String,
    val tanggal: String,
    val status: String, // Diajukan, Diverifikasi, Disetujui, Ditolak
    val filePdf: String? = null,
    val qrCode: String? = null,
    val keterangan: String = "",
    val approvedBy: String? = null,
    val approvalDate: String? = null
) : Serializable

@Entity(tableName = "bantuan")
data class Bantuan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val pendudukId: Int,
    val pendudukNik: String,
    val pendudukNama: String,
    val jenis: String, // PKH, BLT, BPNT, Dana Desa, Lainnya
    val nominal: Double,
    val tanggal: String,
    val status: String // Aktif, Selesai, Ditangguhkan
) : Serializable

@Entity(tableName = "kas")
data class Kas(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val jenis: String, // Masuk, Keluar
    val kategori: String, // PAD, Dana Desa, Retribusi, Pegawai, Operasional, Pembangunan, Lainnya
    val nominal: Double,
    val tanggal: String,
    val keterangan: String
) : Serializable

@Entity(tableName = "apbdes")
data class Apbdes(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tahun: String,
    val kategori: String, // Pendapatan, Belanja, Pembiayaan
    val jenis: String, // Dana Desa, PAD, Pegawai, Operasional, Pembangunan, dll
    val anggaran: Double,
    val realisasi: Double
) : Serializable

@Entity(tableName = "aset")
data class Aset(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val kode: String,
    val nama: String,
    val kategori: String, // Kendaraan, Peralatan, Bangunan, Lahan, Lainnya
    val nilai: Double,
    val lokasi: String,
    val foto: String? = null,
    val kondisi: String = "Baik", // Baik, Rusak Ringan, Rusak Berat
    val tanggalBeli: String = ""
) : Serializable

@Entity(tableName = "umkm")
data class Umkm(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String,
    val pemilik: String,
    val kategori: String, // Kuliner, Jasa, Kerajinan, Pertanian, Fashion, Lainnya
    val alamat: String,
    val wa: String,
    val instagram: String = "",
    val foto: String? = null,
    val status: String = "Aktif"
) : Serializable

@Entity(tableName = "berita")
data class Berita(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val judul: String,
    val slug: String,
    val isi: String,
    val thumbnail: String? = null,
    val status: String = "Draft", // Draft, Published
    val publishAt: String,
    val kategori: String = "Info Desa" // Pengumuman, Kegiatan, Pembangunan, Prestasi
) : Serializable

@Entity(tableName = "pengaduan")
data class Pengaduan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val pendudukId: Int,
    val pendudukNama: String,
    val judul: String,
    val isi: String,
    val kategori: String, // Infrastruktur, Pelayanan, Bantuan, Keamanan, Lainnya
    val foto: String? = null,
    val status: String = "Diajukan", // Diajukan, Diproses, Selesai
    val balasan: String? = null,
    val tanggal: String,
    val lokasi: String = ""
) : Serializable

@Entity(tableName = "agenda")
data class Agenda(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val judul: String,
    val tanggal: String,
    val lokasi: String,
    val keterangan: String,
    val kategori: String = "Musyawarah" // Musyawarah, Kerja Bakti, Posyandu, Acara Desa
) : Serializable

package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VillageDao {
    // --- USERS ---
    @Query("SELECT * FROM users ORDER BY id DESC")
    fun getAllUsers(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    // --- PENDUDUK ---
    @Query("SELECT * FROM penduduk ORDER BY nama ASC")
    fun getAllPenduduk(): Flow<List<Penduduk>>

    @Query("SELECT * FROM penduduk WHERE id = :id LIMIT 1")
    suspend fun getPendudukById(id: Int): Penduduk?

    @Query("SELECT * FROM penduduk WHERE nik = :nik LIMIT 1")
    suspend fun getPendudukByNik(nik: String): Penduduk?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPenduduk(penduduk: Penduduk)

    @Delete
    suspend fun deletePenduduk(penduduk: Penduduk)

    // --- KELUARGA ---
    @Query("SELECT * FROM keluarga ORDER BY noKk DESC")
    fun getAllKeluarga(): Flow<List<Keluarga>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKeluarga(keluarga: Keluarga)

    @Delete
    suspend fun deleteKeluarga(keluarga: Keluarga)

    // --- SURAT ---
    @Query("SELECT * FROM surat ORDER BY id DESC")
    fun getAllSurat(): Flow<List<Surat>>

    @Query("SELECT * FROM surat WHERE pendudukId = :pendudukId ORDER BY id DESC")
    fun getSuratByPenduduk(pendudukId: Int): Flow<List<Surat>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurat(surat: Surat)

    @Delete
    suspend fun deleteSurat(surat: Surat)

    // --- BANTUAN ---
    @Query("SELECT * FROM bantuan ORDER BY tanggal DESC")
    fun getAllBantuan(): Flow<List<Bantuan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBantuan(bantuan: Bantuan)

    @Delete
    suspend fun deleteBantuan(bantuan: Bantuan)

    // --- KAS ---
    @Query("SELECT * FROM kas ORDER BY tanggal DESC, id DESC")
    fun getAllKas(): Flow<List<Kas>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKas(kas: Kas)

    @Delete
    suspend fun deleteKas(kas: Kas)

    // --- APBDES ---
    @Query("SELECT * FROM apbdes ORDER BY tahun DESC, kategori ASC")
    fun getAllApbdes(): Flow<List<Apbdes>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApbdes(apbdes: Apbdes)

    @Delete
    suspend fun deleteApbdes(apbdes: Apbdes)

    // --- ASET ---
    @Query("SELECT * FROM aset ORDER BY nama ASC")
    fun getAllAset(): Flow<List<Aset>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAset(aset: Aset)

    @Delete
    suspend fun deleteAset(aset: Aset)

    // --- UMKM ---
    @Query("SELECT * FROM umkm ORDER BY nama ASC")
    fun getAllUmkm(): Flow<List<Umkm>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUmkm(umkm: Umkm)

    @Delete
    suspend fun deleteUmkm(umkm: Umkm)

    // --- BERITA ---
    @Query("SELECT * FROM berita ORDER BY publishAt DESC")
    fun getAllBerita(): Flow<List<Berita>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBerita(berita: Berita)

    @Delete
    suspend fun deleteBerita(berita: Berita)

    // --- PENGADUAN ---
    @Query("SELECT * FROM pengaduan ORDER BY id DESC")
    fun getAllPengaduan(): Flow<List<Pengaduan>>

    @Query("SELECT * FROM pengaduan WHERE pendudukId = :pendudukId ORDER BY id DESC")
    fun getPengaduanByPenduduk(pendudukId: Int): Flow<List<Pengaduan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPengaduan(pengaduan: Pengaduan)

    @Delete
    suspend fun deletePengaduan(pengaduan: Pengaduan)

    // --- AGENDA ---
    @Query("SELECT * FROM agenda ORDER BY tanggal ASC")
    fun getAllAgenda(): Flow<List<Agenda>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgenda(agenda: Agenda)

    @Delete
    suspend fun deleteAgenda(agenda: Agenda)
}

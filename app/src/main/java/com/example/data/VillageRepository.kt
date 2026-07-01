package com.example.data

import kotlinx.coroutines.flow.Flow

class VillageRepository(private val villageDao: VillageDao) {
    val allUsers: Flow<List<User>> = villageDao.getAllUsers()
    val allPenduduk: Flow<List<Penduduk>> = villageDao.getAllPenduduk()
    val allKeluarga: Flow<List<Keluarga>> = villageDao.getAllKeluarga()
    val allSurat: Flow<List<Surat>> = villageDao.getAllSurat()
    val allBantuan: Flow<List<Bantuan>> = villageDao.getAllBantuan()
    val allKas: Flow<List<Kas>> = villageDao.getAllKas()
    val allApbdes: Flow<List<Apbdes>> = villageDao.getAllApbdes()
    val allAset: Flow<List<Aset>> = villageDao.getAllAset()
    val allUmkm: Flow<List<Umkm>> = villageDao.getAllUmkm()
    val allBerita: Flow<List<Berita>> = villageDao.getAllBerita()
    val allPengaduan: Flow<List<Pengaduan>> = villageDao.getAllPengaduan()
    val allAgenda: Flow<List<Agenda>> = villageDao.getAllAgenda()

    fun getSuratByPenduduk(pendudukId: Int): Flow<List<Surat>> = villageDao.getSuratByPenduduk(pendudukId)
    fun getPengaduanByPenduduk(pendudukId: Int): Flow<List<Pengaduan>> = villageDao.getPengaduanByPenduduk(pendudukId)

    suspend fun getPendudukById(id: Int) = villageDao.getPendudukById(id)
    suspend fun getPendudukByNik(nik: String) = villageDao.getPendudukByNik(nik)

    suspend fun insertUser(user: User) = villageDao.insertUser(user)
    suspend fun deleteUser(user: User) = villageDao.deleteUser(user)

    suspend fun insertPenduduk(penduduk: Penduduk) = villageDao.insertPenduduk(penduduk)
    suspend fun deletePenduduk(penduduk: Penduduk) = villageDao.deletePenduduk(penduduk)

    suspend fun insertKeluarga(keluarga: Keluarga) = villageDao.insertKeluarga(keluarga)
    suspend fun deleteKeluarga(keluarga: Keluarga) = villageDao.deleteKeluarga(keluarga)

    suspend fun insertSurat(surat: Surat) = villageDao.insertSurat(surat)
    suspend fun deleteSurat(surat: Surat) = villageDao.deleteSurat(surat)

    suspend fun insertBantuan(bantuan: Bantuan) = villageDao.insertBantuan(bantuan)
    suspend fun deleteBantuan(bantuan: Bantuan) = villageDao.deleteBantuan(bantuan)

    suspend fun insertKas(kas: Kas) = villageDao.insertKas(kas)
    suspend fun deleteKas(kas: Kas) = villageDao.deleteKas(kas)

    suspend fun insertApbdes(apbdes: Apbdes) = villageDao.insertApbdes(apbdes)
    suspend fun deleteApbdes(apbdes: Apbdes) = villageDao.deleteApbdes(apbdes)

    suspend fun insertAset(aset: Aset) = villageDao.insertAset(aset)
    suspend fun deleteAset(aset: Aset) = villageDao.deleteAset(aset)

    suspend fun insertUmkm(umkm: Umkm) = villageDao.insertUmkm(umkm)
    suspend fun deleteUmkm(umkm: Umkm) = villageDao.deleteUmkm(umkm)

    suspend fun insertBerita(berita: Berita) = villageDao.insertBerita(berita)
    suspend fun deleteBerita(berita: Berita) = villageDao.deleteBerita(berita)

    suspend fun insertPengaduan(pengaduan: Pengaduan) = villageDao.insertPengaduan(pengaduan)
    suspend fun deletePengaduan(pengaduan: Pengaduan) = villageDao.deletePengaduan(pengaduan)

    suspend fun insertAgenda(agenda: Agenda) = villageDao.insertAgenda(agenda)
    suspend fun deleteAgenda(agenda: Agenda) = villageDao.deleteAgenda(agenda)
}

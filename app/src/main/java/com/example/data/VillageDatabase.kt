package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        User::class,
        Penduduk::class,
        Keluarga::class,
        Surat::class,
        Bantuan::class,
        Kas::class,
        Apbdes::class,
        Aset::class,
        Umkm::class,
        Berita::class,
        Pengaduan::class,
        Agenda::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VillageDatabase : RoomDatabase() {
    abstract fun villageDao(): VillageDao

    companion object {
        @Volatile
        private var INSTANCE: VillageDatabase? = null

        fun getDatabase(context: Context): VillageDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VillageDatabase::class.java,
                    "village_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

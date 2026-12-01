package com.duoc.mpazpro.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.duoc.mpazpro.data.local.dao.MaterialDescargadoDao
import com.duoc.mpazpro.data.local.entity.MaterialDescargadoEntity

@Database(
    entities = [
        MaterialDescargadoEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MpazProDatabase : RoomDatabase() {

    abstract fun materialDescargadoDao():
        MaterialDescargadoDao

    companion object {

        @Volatile
        private var INSTANCE: MpazProDatabase? = null

        fun obtenerDatabase(
            context: Context
        ): MpazProDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MpazProDatabase::class.java,
                    "mpazpro_local.db"
                ).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
package com.example.insertcode_grupojm.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.insertcode_grupojm.data.local.dao.PedidoDao
import com.example.insertcode_grupojm.data.local.dao.UsuarioDao
import com.example.insertcode_grupojm.data.local.entity.PedidoEntity
import com.example.insertcode_grupojm.data.local.entity.UsuarioEntity

@Database(entities = [UsuarioEntity::class, PedidoEntity::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun pedidoDao(): PedidoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "insertcode_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}

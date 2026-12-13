package cl.grupo11.mmconecta.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// version = 2: se agregó "username" a la clave primaria de FavoriteEntity
// (antes los favoritos eran globales y se mezclaban entre cuentas). Como son
// solo datos de prueba en el dispositivo, se usa fallbackToDestructiveMigration
// en vez de escribir una migración real: Room borra y recrea la tabla.
@Database(entities = [FavoriteEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mmconecta.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}

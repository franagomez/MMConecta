package cl.grupo11.mmconecta.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * DAO de Room para favoritos: solo 3 operaciones (insertar, eliminar por id,
 * consultar todos los ids de una cuenta), que es todo lo que
 * FavoritesRepository necesita. Todo filtrado por username para que cada
 * cuenta vea solo sus propios favoritos.
 */
@Dao
interface FavoriteDao {
    @Query("SELECT contentId FROM favorites WHERE username = :username")
    suspend fun getIdsForUser(username: String): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE contentId = :contentId AND username = :username")
    suspend fun deleteByIdForUser(contentId: String, username: String)
}

package cl.grupo11.mmconecta.repository

import android.content.Context
import cl.grupo11.mmconecta.data.AppDatabase
import cl.grupo11.mmconecta.data.FavoriteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

interface FavoritesRepository {
    suspend fun load(): Set<String>
    suspend fun save(ids: Set<String>)
}

// Implementación anterior (SharedPreferences), se deja en el proyecto como
// referencia pero ya no se usa: ver RoomFavoritesRepository más abajo.
class LocalFavoritesRepository(context: Context, name: String = "favorites") : FavoritesRepository {
    private val preferences = context.applicationContext.getSharedPreferences(name, Context.MODE_PRIVATE)
    override suspend fun load(): Set<String> = withContext(Dispatchers.IO) {
        preferences.getStringSet("content_ids", emptySet()).orEmpty().toSet()
    }
    override suspend fun save(ids: Set<String>) = withContext(Dispatchers.IO) {
        if (!preferences.edit().putStringSet("content_ids", ids.toSet()).commit()) {
            throw IOException("No se pudieron guardar los favoritos")
        }
    }
}

/**
 * Persistencia real con Room (EFT: IE2.3.1/IE2.3.2 piden mostrar la clase DAO
 * y las entidades, no solo "algo que persiste en el dispositivo"). Reemplaza
 * a LocalFavoritesRepository sin que HomeViewModel necesite cambiar ni una
 * línea, porque ambas implementan la misma interfaz FavoritesRepository
 * (polimorfismo: mismo patrón que DemoContentRepository/RetrofitContentRepository).
 *
 * Recibe el username (igual que LocalProfileRepository) para que los
 * favoritos queden separados por cuenta y no se mezclen entre perfiles.
 */
class RoomFavoritesRepository(context: Context, private val username: String) : FavoritesRepository {
    private val dao = AppDatabase.getInstance(context).favoriteDao()

    override suspend fun load(): Set<String> = withContext(Dispatchers.IO) {
        dao.getIdsForUser(username).toSet()
    }

    override suspend fun save(ids: Set<String>) = withContext(Dispatchers.IO) {
        // En vez de "reemplazar todo", se calcula qué ids son nuevos y cuáles
        // se sacaron, así el DAO hace inserciones y eliminaciones puntuales
        // (más fácil de explicar y de demostrar en vivo en la defensa).
        val actuales = dao.getIdsForUser(username).toSet()
        val nuevos = ids - actuales
        val eliminados = actuales - ids
        nuevos.forEach { dao.insert(FavoriteEntity(it, username)) }
        eliminados.forEach { dao.deleteByIdForUser(it, username) }
    }
}

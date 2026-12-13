package cl.grupo11.mmconecta.data

import androidx.room.Entity

/**
 * Entidad Room: una fila por cada contenido marcado como favorito en este
 * dispositivo, para una cuenta en particular. La clave primaria combina
 * contentId + username para que los favoritos de una cuenta no se mezclen
 * con los de otra (mismo criterio que ya se usaba para el perfil, que
 * guarda sus preferencias como "profile_<username>").
 */
@Entity(tableName = "favorites", primaryKeys = ["contentId", "username"])
data class FavoriteEntity(
    val contentId: String,
    val username: String
)

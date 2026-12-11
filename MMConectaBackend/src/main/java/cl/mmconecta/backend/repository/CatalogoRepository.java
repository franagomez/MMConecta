package cl.mmconecta.backend.repository;

import cl.mmconecta.backend.model.Contenido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Interfaz de acceso a datos del catalogo. No tiene ningun codigo adentro:
 * Spring Data JPA la implementa solo, en tiempo de ejecucion, a partir del
 * nombre de los metodos.
 *
 * JpaRepository<Contenido, String> ya trae gratis: save(), findById(),
 * findAll(), deleteById(), existsById(), count(), etc.
 *
 * findByCategoryIgnoreCase es un metodo que inventamos nosotras: Spring Data
 * JPA lee el nombre ("find By Category Ignore Case") y arma solo la consulta
 * SQL equivalente a "SELECT * FROM contenido WHERE LOWER(category) = LOWER(?)".
 */
public interface CatalogoRepository extends JpaRepository<Contenido, String> {
    List<Contenido> findByCategoryIgnoreCase(String category);
}

package cl.mmconecta.backend.service;

import cl.mmconecta.backend.model.Contenido;
import cl.mmconecta.backend.repository.CatalogoRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Logica del catalogo. Antes usaba un ArrayList en memoria; ahora delega
 * todo en CatalogoRepository, que habla con la base de datos H2 real.
 * El Controller no cambio nada, porque sigue llamando a los mismos
 * metodos (listarPorCategoria, buscarPorId, agregar, actualizar, eliminar)
 * con la misma firma de antes.
 */
@Service
public class CatalogoService {

    private final CatalogoRepository catalogoRepository;

    public CatalogoService(CatalogoRepository catalogoRepository) {
        this.catalogoRepository = catalogoRepository;
    }

    // Se ejecuta una sola vez, apenas Spring termina de armar este Service.
    // Si la tabla ya tiene datos (por ejemplo, porque ya corriste el backend
    // antes y los guardo en el archivo de H2), no vuelve a sembrar nada.
    @PostConstruct
    public void sembrarDatosIniciales() {
        if (catalogoRepository.count() == 0) {
            catalogoRepository.save(new Contenido(
                    "1",
                    "Introduccion a las masas",
                    "Descubre conceptos basicos para preparar tus primeras masas.",
                    "Panaderia",
                    List.of(
                            "Selecciona harina de buena calidad",
                            "Respeta los tiempos de reposo",
                            "Amasa hasta lograr una textura elastica"
                    )
            ));
            catalogoRepository.save(new Contenido(
                    "2",
                    "Rellenos clasicos de pasteleria",
                    "Aprende a preparar cremas y rellenos para tortas y pasteles.",
                    "Pasteleria",
                    List.of(
                            "Prepara una crema pastelera base",
                            "Incorpora saborizantes naturales",
                            "Deja enfriar antes de usar"
                    )
            ));
            catalogoRepository.save(new Contenido(
                    "3",
                    "Temperado de chocolate",
                    "Tecnica basica para lograr brillo y textura en el chocolate.",
                    "Chocolateria",
                    List.of(
                            "Funde el chocolate a baño maria",
                            "Controla la temperatura con termometro",
                            "Enfria sobre una superficie de marmol"
                    )
            ));
        }
    }

    public List<Contenido> listar() {
        return catalogoRepository.findAll();
    }

    public List<Contenido> listarPorCategoria(String categoria) {
        if (categoria == null || categoria.isBlank() || categoria.equalsIgnoreCase("Todos")) {
            return catalogoRepository.findAll();
        }
        return catalogoRepository.findByCategoryIgnoreCase(categoria);
    }

    public Optional<Contenido> buscarPorId(String id) {
        return catalogoRepository.findById(id);
    }

    // --- CRUD ---

    public Contenido agregar(Contenido nuevo) {
        return catalogoRepository.save(nuevo);
    }

    public Optional<Contenido> actualizar(String id, Contenido datos) {
        return catalogoRepository.findById(id).map(existente -> {
            existente.setTitle(datos.getTitle());
            existente.setDescription(datos.getDescription());
            existente.setCategory(datos.getCategory());
            existente.setSteps(datos.getSteps());
            return catalogoRepository.save(existente);
        });
    }

    public boolean eliminar(String id) {
        if (!catalogoRepository.existsById(id)) {
            return false;
        }
        catalogoRepository.deleteById(id);
        return true;
    }
}

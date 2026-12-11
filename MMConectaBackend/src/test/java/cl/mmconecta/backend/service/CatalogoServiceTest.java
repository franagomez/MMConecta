package cl.mmconecta.backend.service;

import cl.mmconecta.backend.model.Contenido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de CatalogoService.
 *
 * No se mockea nada aca: CatalogoService no depende de ninguna otra clase
 * (los datos viven en una lista interna), asi que se prueba directo sobre
 * una instancia real. Cada test crea su propio CatalogoService en setUp()
 * para que los 3 contenidos iniciales queden siempre frescos y los tests
 * no se afecten entre si (por ejemplo, si un test elimina un contenido,
 * el siguiente test no deberia notarlo).
 */
class CatalogoServiceTest {

    private CatalogoService catalogoService;

    @BeforeEach
    void setUp() {
        catalogoService = new CatalogoService();
    }

    @Test
    void listarSinFiltro_devuelveLosTresContenidosIniciales() {
        List<Contenido> resultado = catalogoService.listarPorCategoria(null);

        assertEquals(3, resultado.size());
    }

    @Test
    void listarPorCategoria_filtraSoloLaCategoriaPedida() {
        List<Contenido> resultado = catalogoService.listarPorCategoria("Panaderia");

        assertEquals(1, resultado.size());
        assertEquals("Introduccion a las masas", resultado.get(0).getTitle());
    }

    @Test
    void listarPorCategoria_conTodosDevuelveElCatalogoCompleto() {
        List<Contenido> resultado = catalogoService.listarPorCategoria("Todos");

        assertEquals(3, resultado.size());
    }

    @Test
    void buscarPorId_contenidoExistente_loEncuentra() {
        Optional<Contenido> resultado = catalogoService.buscarPorId("2");

        assertTrue(resultado.isPresent());
        assertEquals("Rellenos clasicos de pasteleria", resultado.get().getTitle());
    }

    @Test
    void buscarPorId_idInexistente_devuelveOptionalVacio() {
        Optional<Contenido> resultado = catalogoService.buscarPorId("id-que-no-existe");

        assertTrue(resultado.isEmpty());
    }

    @Test
    void agregar_sumaUnNuevoContenidoAlCatalogo() {
        Contenido nuevo = new Contenido("4", "Pan de masa madre", "Introduccion a la masa madre.",
                "Panaderia", List.of("Alimenta el fermento", "Deja reposar 12 horas"));

        Contenido creado = catalogoService.agregar(nuevo);

        assertEquals(nuevo, creado);
        assertEquals(4, catalogoService.listarPorCategoria(null).size());
        assertTrue(catalogoService.buscarPorId("4").isPresent());
    }

    @Test
    void actualizar_contenidoExistente_modificaSusCampos() {
        Contenido datosNuevos = new Contenido(null, "Masas actualizadas", "Descripcion nueva.",
                "Panaderia", List.of("Paso unico actualizado"));

        Optional<Contenido> resultado = catalogoService.actualizar("1", datosNuevos);

        assertTrue(resultado.isPresent());
        assertEquals("Masas actualizadas", resultado.get().getTitle());
        assertEquals("Descripcion nueva.", resultado.get().getDescription());
        // El id original se mantiene; solo cambian los datos, no la identidad del contenido.
        assertEquals("1", resultado.get().getId());
    }

    @Test
    void actualizar_idInexistente_devuelveOptionalVacio() {
        Contenido datosNuevos = new Contenido(null, "No importa", "No importa",
                "Panaderia", List.of());

        Optional<Contenido> resultado = catalogoService.actualizar("id-que-no-existe", datosNuevos);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void eliminar_contenidoExistente_loQuitaYDevuelveTrue() {
        boolean eliminado = catalogoService.eliminar("3");

        assertTrue(eliminado);
        assertTrue(catalogoService.buscarPorId("3").isEmpty());
        assertEquals(2, catalogoService.listarPorCategoria(null).size());
    }

    @Test
    void eliminar_idInexistente_devuelveFalseYNoCambiaElCatalogo() {
        boolean eliminado = catalogoService.eliminar("id-que-no-existe");

        assertFalse(eliminado);
        assertEquals(3, catalogoService.listarPorCategoria(null).size());
    }
}

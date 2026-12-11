package cl.mmconecta.backend.service;

import cl.mmconecta.backend.model.Contenido;
import cl.mmconecta.backend.repository.CatalogoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de CatalogoService, version con base de datos real.
 *
 * Antes CatalogoService no dependia de nada (la lista vivia adentro de el),
 * asi que se probaba directo. Ahora depende de CatalogoRepository (la
 * interfaz que habla con la base de datos), asi que para una prueba
 * UNITARIA (no una prueba de integracion contra una base de datos de
 * verdad) se mockea ese repositorio: le decimos "cuando te pidan esto,
 * responde esto otro", y asi probamos solo la logica de CatalogoService,
 * sin depender de que H2 este configurado o funcionando.
 */
@ExtendWith(MockitoExtension.class)
class CatalogoServiceTest {

    @Mock
    private CatalogoRepository catalogoRepository;

    private CatalogoService catalogoService;

    @BeforeEach
    void setUp() {
        catalogoService = new CatalogoService(catalogoRepository);
    }

    @Test
    void listarSinFiltro_delegaEnFindAll() {
        Contenido c1 = new Contenido("1", "Panes", "desc", "Panaderia", List.of());
        Contenido c2 = new Contenido("2", "Tortas", "desc", "Pasteleria", List.of());
        when(catalogoRepository.findAll()).thenReturn(List.of(c1, c2));

        List<Contenido> resultado = catalogoService.listarPorCategoria(null);

        assertEquals(2, resultado.size());
        verify(catalogoRepository, times(1)).findAll();
        verify(catalogoRepository, never()).findByCategoryIgnoreCase(any());
    }

    @Test
    void listarPorCategoria_delegaEnFindByCategoryIgnoreCase() {
        Contenido c1 = new Contenido("1", "Panes", "desc", "Panaderia", List.of());
        when(catalogoRepository.findByCategoryIgnoreCase("Panaderia")).thenReturn(List.of(c1));

        List<Contenido> resultado = catalogoService.listarPorCategoria("Panaderia");

        assertEquals(1, resultado.size());
        assertEquals("Panes", resultado.get(0).getTitle());
        verify(catalogoRepository, never()).findAll();
    }

    @Test
    void listarPorCategoria_conTodosUsaFindAll() {
        when(catalogoRepository.findAll()).thenReturn(List.of());

        catalogoService.listarPorCategoria("Todos");

        verify(catalogoRepository, times(1)).findAll();
        verify(catalogoRepository, never()).findByCategoryIgnoreCase(any());
    }

    @Test
    void buscarPorId_contenidoExistente_loEncuentra() {
        Contenido c1 = new Contenido("2", "Rellenos", "desc", "Pasteleria", List.of());
        when(catalogoRepository.findById("2")).thenReturn(Optional.of(c1));

        Optional<Contenido> resultado = catalogoService.buscarPorId("2");

        assertTrue(resultado.isPresent());
        assertEquals("Rellenos", resultado.get().getTitle());
    }

    @Test
    void buscarPorId_idInexistente_devuelveOptionalVacio() {
        when(catalogoRepository.findById("id-que-no-existe")).thenReturn(Optional.empty());

        Optional<Contenido> resultado = catalogoService.buscarPorId("id-que-no-existe");

        assertTrue(resultado.isEmpty());
    }

    @Test
    void agregar_llamaSaveYDevuelveElGuardado() {
        Contenido nuevo = new Contenido("4", "Pan de masa madre", "desc", "Panaderia", List.of());
        when(catalogoRepository.save(nuevo)).thenReturn(nuevo);

        Contenido resultado = catalogoService.agregar(nuevo);

        assertEquals(nuevo, resultado);
        verify(catalogoRepository, times(1)).save(nuevo);
    }

    @Test
    void actualizar_contenidoExistente_modificaSusCamposYGuarda() {
        Contenido existente = new Contenido("1", "Titulo viejo", "desc vieja", "Panaderia", List.of());
        Contenido datosNuevos = new Contenido(null, "Masas actualizadas", "Descripcion nueva.",
                "Panaderia", List.of("Paso unico actualizado"));
        when(catalogoRepository.findById("1")).thenReturn(Optional.of(existente));
        when(catalogoRepository.save(existente)).thenReturn(existente);

        Optional<Contenido> resultado = catalogoService.actualizar("1", datosNuevos);

        assertTrue(resultado.isPresent());
        assertEquals("Masas actualizadas", resultado.get().getTitle());
        assertEquals("Descripcion nueva.", resultado.get().getDescription());
        // El id original se mantiene; solo cambian los datos, no la identidad del contenido.
        assertEquals("1", resultado.get().getId());
        verify(catalogoRepository, times(1)).save(existente);
    }

    @Test
    void actualizar_idInexistente_devuelveOptionalVacioYNoGuardaNada() {
        Contenido datosNuevos = new Contenido(null, "No importa", "No importa", "Panaderia", List.of());
        when(catalogoRepository.findById("id-que-no-existe")).thenReturn(Optional.empty());

        Optional<Contenido> resultado = catalogoService.actualizar("id-que-no-existe", datosNuevos);

        assertTrue(resultado.isEmpty());
        verify(catalogoRepository, never()).save(any());
    }

    @Test
    void eliminar_contenidoExistente_llamaDeleteByIdYDevuelveTrue() {
        when(catalogoRepository.existsById("3")).thenReturn(true);

        boolean eliminado = catalogoService.eliminar("3");

        assertTrue(eliminado);
        verify(catalogoRepository, times(1)).deleteById("3");
    }

    @Test
    void eliminar_idInexistente_devuelveFalseYNoLlamaDeleteById() {
        when(catalogoRepository.existsById("id-que-no-existe")).thenReturn(false);

        boolean eliminado = catalogoService.eliminar("id-que-no-existe");

        assertFalse(eliminado);
        verify(catalogoRepository, never()).deleteById(any());
    }
}

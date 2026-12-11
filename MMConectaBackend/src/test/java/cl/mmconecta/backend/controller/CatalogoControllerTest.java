package cl.mmconecta.backend.controller;

import cl.mmconecta.backend.model.Contenido;
import cl.mmconecta.backend.service.CatalogoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de CatalogoController.
 *
 * Aca SI se mockea: con @Mock se crea un CatalogoService falso (no el real),
 * y se le dice manualmente que devolver en cada metodo (ej: "cuando te
 * llamen buscarPorId('9'), responde Optional.empty()"). La idea es probar
 * SOLO la logica del controller (que arma la respuesta HTTP correcta:
 * 200, 404, 204) sin depender de si la logica interna del service esta
 * bien o mal -esa parte ya se prueba aparte en CatalogoServiceTest.
 * Esto hace las pruebas del controller mas rapidas y aisladas.
 */
@ExtendWith(MockitoExtension.class)
class CatalogoControllerTest {

    @Mock
    private CatalogoService catalogoService;

    private CatalogoController catalogoController;

    @BeforeEach
    void setUp() {
        // El controller se arma a mano con el service mockeado (no hace falta
        // levantar todo el contexto de Spring para esta prueba).
        catalogoController = new CatalogoController(catalogoService);
    }

    @Test
    void listar_delegaEnElServiceYDevuelveSuResultado() {
        Contenido c1 = new Contenido("1", "Panes", "desc", "Panaderia", List.of());
        when(catalogoService.listarPorCategoria(null)).thenReturn(List.of(c1));

        List<Contenido> resultado = catalogoController.listar(null);

        assertEquals(1, resultado.size());
        assertEquals("Panes", resultado.get(0).getTitle());
        verify(catalogoService, times(1)).listarPorCategoria(null);
    }

    @Test
    void detalle_contenidoExistente_devuelve200ConElContenido() {
        Contenido c1 = new Contenido("1", "Panes", "desc", "Panaderia", List.of());
        when(catalogoService.buscarPorId("1")).thenReturn(Optional.of(c1));

        ResponseEntity<Contenido> respuesta = catalogoController.detalle("1");

        assertEquals(200, respuesta.getStatusCode().value());
        assertEquals("Panes", respuesta.getBody().getTitle());
    }

    @Test
    void detalle_idInexistente_devuelve404() {
        when(catalogoService.buscarPorId("id-que-no-existe")).thenReturn(Optional.empty());

        ResponseEntity<Contenido> respuesta = catalogoController.detalle("id-que-no-existe");

        assertEquals(404, respuesta.getStatusCode().value());
        assertNull(respuesta.getBody());
    }

    @Test
    void crear_delegaEnElServiceYDevuelveElContenidoCreado() {
        Contenido nuevo = new Contenido("5", "Nuevo", "desc", "Chocolateria", List.of());
        when(catalogoService.agregar(nuevo)).thenReturn(nuevo);

        Contenido resultado = catalogoController.crear(nuevo);

        assertEquals(nuevo, resultado);
        verify(catalogoService, times(1)).agregar(nuevo);
    }

    @Test
    void actualizar_contenidoExistente_devuelve200ConElContenidoActualizado() {
        Contenido datos = new Contenido(null, "Titulo editado", "desc", "Panaderia", List.of());
        Contenido actualizado = new Contenido("1", "Titulo editado", "desc", "Panaderia", List.of());
        when(catalogoService.actualizar("1", datos)).thenReturn(Optional.of(actualizado));

        ResponseEntity<Contenido> respuesta = catalogoController.actualizar("1", datos);

        assertEquals(200, respuesta.getStatusCode().value());
        assertEquals("Titulo editado", respuesta.getBody().getTitle());
    }

    @Test
    void actualizar_idInexistente_devuelve404() {
        Contenido datos = new Contenido(null, "No importa", "desc", "Panaderia", List.of());
        when(catalogoService.actualizar("id-que-no-existe", datos)).thenReturn(Optional.empty());

        ResponseEntity<Contenido> respuesta = catalogoController.actualizar("id-que-no-existe", datos);

        assertEquals(404, respuesta.getStatusCode().value());
    }

    @Test
    void eliminar_contenidoExistente_devuelve204SinContenido() {
        when(catalogoService.eliminar("1")).thenReturn(true);

        ResponseEntity<Void> respuesta = catalogoController.eliminar("1");

        assertEquals(204, respuesta.getStatusCode().value());
    }

    @Test
    void eliminar_idInexistente_devuelve404() {
        when(catalogoService.eliminar("id-que-no-existe")).thenReturn(false);

        ResponseEntity<Void> respuesta = catalogoController.eliminar("id-que-no-existe");

        assertEquals(404, respuesta.getStatusCode().value());
    }
}

package cl.mmconecta.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CatalogoControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listarCatalogoCompletoDevuelveTresItems() throws Exception {
        mockMvc.perform(get("/api/catalogo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void filtrarPorCategoriaChocolateriaDevuelveUnItem() throws Exception {
        mockMvc.perform(get("/api/catalogo").param("categoria", "Chocolateria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void buscarContenidoInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/api/catalogo/no-existe"))
                .andExpect(status().isNotFound());
    }

    // Usa el usuario "admin" que el backend crea solo al arrancar
    // (ver UsuarioService.sembrarUsuarioInicial), ya que el login ahora
    // revisa de verdad contra la base de datos en vez de solo validar el
    // formato de la contrasena.
    @Test
    void loginConCredencialesValidasDevuelveSuccess() throws Exception {
        mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void loginConContrasenaCortaDevuelve401() throws Exception {
        mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"panchita\",\"password\":\"123\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }
}

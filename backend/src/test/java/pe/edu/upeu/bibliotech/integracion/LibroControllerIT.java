package pe.edu.upeu.bibliotech.integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.bibliotech.controller.LibroController;
import pe.edu.upeu.bibliotech.exception.DuplicadoException;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.service.LibroService;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Capa web aislada (Sesión 4): solo LibroController + MockMvc; el servicio es un mock. */
@WebMvcTest(LibroController.class)
@DisplayName("@WebMvcTest · LibroController")
class LibroControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LibroService libroService;

    @Test
    @DisplayName("GET /api/libros → 200 con la lista y el estado calculado")
    void listar_200() throws Exception {
        when(libroService.listar()).thenReturn(List.of(
                new Libro("9786123170011", "Ingeniería de Software", "Ian Sommerville", 3),
                new Libro("9780321125217", "Domain-Driven Design", "Eric Evans", 0)));

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].isbn").value("9786123170011"))
                .andExpect(jsonPath("$[0].estado").value("DISPONIBLE"))
                .andExpect(jsonPath("$[1].estado").value("NO DISPONIBLE"));
    }

    @Test
    @DisplayName("POST /api/libros válido → 201")
    void registrar_201() throws Exception {
        Libro guardado = new Libro("9780132350884", "Clean Code", "Robert C. Martin", 2);
        guardado.setId(7L);
        when(libroService.registrar(any(Libro.class))).thenReturn(guardado);

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isbn":"9780132350884","titulo":"Clean Code","autor":"Robert C. Martin","ejemplaresDisponibles":2}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.estado").value("DISPONIBLE"));
    }

    @Test
    @DisplayName("POST /api/libros con ejemplares negativos → 400 con mensaje")
    void registrar_400() throws Exception {
        when(libroService.registrar(any(Libro.class)))
                .thenThrow(new ReglaNegocioException("Los ejemplares no pueden ser negativos"));

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isbn":"111","titulo":"X","autor":"Y","ejemplaresDisponibles":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Los ejemplares no pueden ser negativos"));
    }

    @Test
    @DisplayName("POST /api/libros con JSON mal formado → 400 sin llamar al servicio")
    void registrar_jsonInvalido_400() throws Exception {
        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{isbn:"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El cuerpo de la petición no es válido"));
        verify(libroService, never()).registrar(any());
    }

    @Test
    @DisplayName("POST /api/libros con ISBN repetido → 409")
    void registrar_409() throws Exception {
        when(libroService.registrar(any(Libro.class)))
                .thenThrow(new DuplicadoException("Ya existe un libro con el ISBN 111"));

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isbn":"111","titulo":"X","autor":"Y","ejemplaresDisponibles":1}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("GET /api/libros/{id} inexistente → 404")
    void buscar_404() throws Exception {
        when(libroService.buscarPorId(99L)).thenThrow(new RecursoNoEncontradoException("El libro no existe"));

        mockMvc.perform(get("/api/libros/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("El libro no existe"));
    }

    @Test
    @DisplayName("GET /api/libros/{id} existente → 200")
    void buscar_200() throws Exception {
        when(libroService.buscarPorId(1L)).thenReturn(new Libro("1", "T", "A", 1));

        mockMvc.perform(get("/api/libros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("T"));
    }
}

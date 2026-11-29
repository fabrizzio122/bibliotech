package pe.edu.upeu.bibliotech.integracion;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.EstadoPrestamo;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Flujo completo (Sesión 4): controlador → servicio → repositorio → base H2 de prueba.
 * Cada prueba parte de una base vacía y crea sus propios datos (datos controlados).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("@SpringBootTest · Flujo de préstamos")
class PrestamoFlujoIT {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private PrestamoRepository prestamoRepository;
    @Autowired
    private LibroRepository libroRepository;
    @Autowired
    private EstudianteRepository estudianteRepository;

    @BeforeEach
    void limpiarBase() {
        prestamoRepository.deleteAll();
        libroRepository.deleteAll();
        estudianteRepository.deleteAll();
    }

    private long crearLibro(String isbn, int ejemplares) throws Exception {
        String json = mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"" + isbn + "\",\"titulo\":\"Libro " + isbn
                                + "\",\"autor\":\"Autor\",\"ejemplaresDisponibles\":" + ejemplares + "}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(json).get("id").asLong();
    }

    private long crearEstudiante(String dni) throws Exception {
        String json = mockMvc.perform(post("/api/estudiantes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dni\":\"" + dni + "\",\"nombre\":\"Estudiante " + dni + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"))
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(json).get("id").asLong();
    }

    private JsonNode prestar(long estudianteId, long libroId, int estadoEsperado) throws Exception {
        String json = mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estudianteId\":" + estudianteId + ",\"libroId\":" + libroId + "}"))
                .andExpect(status().is(estadoEsperado))
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(json);
    }

    @Test
    @DisplayName("Registrar préstamo baja un ejemplar; sin ejemplares se rechaza; devolver lo restituye")
    void flujoCompleto() throws Exception {
        // Arrange
        long libroId = crearLibro("9786123170011", 1);
        long estudianteId = crearEstudiante("70123456");

        // Act 1: préstamo exitoso → baja de 1 a 0
        JsonNode prestamo = prestar(estudianteId, libroId, 201);
        assertThat(prestamo.get("estado").asText()).isEqualTo("ACTIVO");
        assertThat(libroRepository.findById(libroId).orElseThrow().getEjemplaresDisponibles()).isZero();
        mockMvc.perform(get("/api/libros/" + libroId))
                .andExpect(jsonPath("$.estado").value("NO DISPONIBLE"));

        // Act 2: sin ejemplares → 400 y no se crea otro préstamo
        JsonNode rechazo = prestar(estudianteId, libroId, 400);
        assertThat(rechazo.get("mensaje").asText()).isEqualTo("El libro no tiene ejemplares disponibles");
        assertThat(prestamoRepository.count()).isEqualTo(1);

        // Act 3: devolver → sube a 1 y pasa a DEVUELTO
        long prestamoId = prestamo.get("id").asLong();
        mockMvc.perform(put("/api/prestamos/" + prestamoId + "/devolucion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DEVUELTO"));
        assertThat(libroRepository.findById(libroId).orElseThrow().getEjemplaresDisponibles()).isEqualTo(1);
        assertThat(prestamoRepository.findById(prestamoId).orElseThrow().getEstado()).isEqualTo(EstadoPrestamo.DEVUELTO);

        // Act 4: devolver de nuevo → 400; el ejemplar no se duplica
        mockMvc.perform(put("/api/prestamos/" + prestamoId + "/devolucion"))
                .andExpect(status().isBadRequest());
        assertThat(libroRepository.findById(libroId).orElseThrow().getEjemplaresDisponibles()).isEqualTo(1);
    }

    @Test
    @DisplayName("Un estudiante no puede tener más de 3 préstamos activos")
    void maximoTresPrestamos() throws Exception {
        long estudianteId = crearEstudiante("70000001");
        long libroId = crearLibro("9780000000001", 10);

        prestar(estudianteId, libroId, 201);
        prestar(estudianteId, libroId, 201);
        prestar(estudianteId, libroId, 201);
        JsonNode cuarto = prestar(estudianteId, libroId, 400);

        assertThat(cuarto.get("mensaje").asText()).isEqualTo("El estudiante ya tiene 3 préstamos activos");
        assertThat(libroRepository.findById(libroId).orElseThrow().getEjemplaresDisponibles()).isEqualTo(7);
        mockMvc.perform(get("/api/prestamos")).andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    @DisplayName("Estudiante INACTIVO y libro inexistente se rechazan")
    void rechazosPorEstudianteYLibro() throws Exception {
        Estudiante inactivo = new Estudiante("70000002", "Luis Mamani");
        inactivo.setEstado(EstadoEstudiante.INACTIVO);
        long inactivoId = estudianteRepository.save(inactivo).getId();
        long libroId = crearLibro("9780000000002", 2);

        prestar(inactivoId, libroId, 400);
        prestar(inactivoId, 9999L, 404);
        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        assertThat(prestamoRepository.count()).isZero();
    }

    @Test
    @DisplayName("Devolver un préstamo inexistente → 404")
    void devolverInexistente() throws Exception {
        mockMvc.perform(put("/api/prestamos/9999/devolucion"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("El préstamo no existe"));
    }

    @Test
    @DisplayName("RN-01 / RN-02 contra la base: ISBN y DNI repetidos → 409")
    void unicidadEnBase() throws Exception {
        crearLibro("9780000000003", 1);
        crearEstudiante("70000003");

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"9780000000003\",\"titulo\":\"Otro\",\"autor\":\"Otro\",\"ejemplaresDisponibles\":1}"))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/api/estudiantes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dni\":\"70000003\",\"nombre\":\"Otro\"}"))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/api/estudiantes")).andExpect(jsonPath("$.length()").value(1));
    }
}

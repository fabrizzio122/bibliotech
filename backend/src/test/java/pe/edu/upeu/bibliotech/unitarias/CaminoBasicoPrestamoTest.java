package pe.edu.upeu.bibliotech.unitarias;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.*;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;
import pe.edu.upeu.bibliotech.service.PrestamoService;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Método del camino básico (Sesión 2): un caso JUnit por cada camino independiente.
 * registrarPrestamo(): V(G) = 5 → caminos C1..C5. devolverLibro(): V(G) = 3 → caminos C1..C3.
 * Los nodos numerados están comentados en PrestamoService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Camino básico · PrestamoService")
class CaminoBasicoPrestamoTest {

    @Mock
    private PrestamoRepository prestamoRepository;
    @Mock
    private LibroRepository libroRepository;
    @Mock
    private EstudianteRepository estudianteRepository;
    @InjectMocks
    private PrestamoService prestamoService;

    private static Libro libro(int ejemplares) {
        Libro libro = new Libro("9786123170011", "Ingeniería de Software", "Ian Sommerville", ejemplares);
        libro.setId(1L);
        return libro;
    }

    private static Estudiante estudiante(EstadoEstudiante estado) {
        Estudiante estudiante = new Estudiante("70123456", "Ana Quispe");
        estudiante.setId(10L);
        estudiante.setEstado(estado);
        return estudiante;
    }

    @Nested
    @DisplayName("registrarPrestamo() · V(G) = 5")
    class RegistrarPrestamo {

        @Test
        @DisplayName("C1 · 1-2-3 · D1 falso: el libro no existe")
        void c1_libroNoExiste() {
            // Arrange
            when(libroRepository.buscarParaPrestamo(1L)).thenReturn(Optional.empty());
            // Act + Assert
            assertThatThrownBy(() -> prestamoService.registrarPrestamo(10L, 1L))
                    .isInstanceOf(RecursoNoEncontradoException.class)
                    .hasMessage("El libro no existe");
        }

        @Test
        @DisplayName("C2 · 1-2-4-5 · D2 falso: el libro no tiene ejemplares")
        void c2_sinEjemplares() {
            // Arrange
            when(libroRepository.buscarParaPrestamo(1L)).thenReturn(Optional.of(libro(0)));
            // Act + Assert
            assertThatThrownBy(() -> prestamoService.registrarPrestamo(10L, 1L))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessage("El libro no tiene ejemplares disponibles");
        }

        @Test
        @DisplayName("C3 · 1-2-4-6-7-8 · D3 falso: el estudiante está INACTIVO")
        void c3_estudianteInactivo() {
            // Arrange
            when(libroRepository.buscarParaPrestamo(1L)).thenReturn(Optional.of(libro(2)));
            when(estudianteRepository.findById(10L)).thenReturn(Optional.of(estudiante(EstadoEstudiante.INACTIVO)));
            // Act + Assert
            assertThatThrownBy(() -> prestamoService.registrarPrestamo(10L, 1L))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessage("El estudiante no existe o no está ACTIVO");
        }

        @Test
        @DisplayName("C4 · 1-2-4-6-7-9-10-11 · D4 falso: ya tiene 3 préstamos activos")
        void c4_tresPrestamosActivos() {
            // Arrange
            when(libroRepository.buscarParaPrestamo(1L)).thenReturn(Optional.of(libro(2)));
            when(estudianteRepository.findById(10L)).thenReturn(Optional.of(estudiante(EstadoEstudiante.ACTIVO)));
            when(prestamoRepository.countByEstudianteIdAndEstado(10L, EstadoPrestamo.ACTIVO)).thenReturn(3L);
            // Act + Assert
            assertThatThrownBy(() -> prestamoService.registrarPrestamo(10L, 1L))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessage("El estudiante ya tiene 3 préstamos activos");
        }

        @Test
        @DisplayName("C5 · 1-2-4-6-7-9-10-12-13 · todas verdaderas: préstamo ACTIVO y baja un ejemplar")
        void c5_prestamoExitoso() {
            // Arrange
            Libro libro = libro(2);
            when(libroRepository.buscarParaPrestamo(1L)).thenReturn(Optional.of(libro));
            when(estudianteRepository.findById(10L)).thenReturn(Optional.of(estudiante(EstadoEstudiante.ACTIVO)));
            when(prestamoRepository.countByEstudianteIdAndEstado(10L, EstadoPrestamo.ACTIVO)).thenReturn(2L);
            when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));
            // Act
            Prestamo prestamo = prestamoService.registrarPrestamo(10L, 1L);
            // Assert
            assertThat(prestamo.getEstado()).isEqualTo(EstadoPrestamo.ACTIVO);
            assertThat(prestamo.getFechaPrestamo()).isEqualTo(LocalDate.now());
            assertThat(libro.getEjemplaresDisponibles()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("devolverLibro() · V(G) = 3")
    class DevolverLibro {

        private Prestamo prestamo(EstadoPrestamo estado, Libro libro) {
            Prestamo prestamo = new Prestamo(estudiante(EstadoEstudiante.ACTIVO), libro, LocalDate.now());
            prestamo.setId(5L);
            prestamo.setEstado(estado);
            return prestamo;
        }

        @Test
        @DisplayName("C1 · 1-2-3 · D1 falso: el préstamo no existe")
        void c1_prestamoNoExiste() {
            // Arrange
            when(prestamoRepository.findById(5L)).thenReturn(Optional.empty());
            // Act + Assert
            assertThatThrownBy(() -> prestamoService.devolverLibro(5L))
                    .isInstanceOf(RecursoNoEncontradoException.class)
                    .hasMessage("El préstamo no existe");
        }

        @Test
        @DisplayName("C2 · 1-2-4-5 · D2 falso: el préstamo ya está DEVUELTO")
        void c2_prestamoYaDevuelto() {
            // Arrange
            when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamo(EstadoPrestamo.DEVUELTO, libro(1))));
            // Act + Assert
            assertThatThrownBy(() -> prestamoService.devolverLibro(5L))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessage("El préstamo ya fue devuelto");
        }

        @Test
        @DisplayName("C3 · 1-2-4-6-7 · préstamo ACTIVO: pasa a DEVUELTO y sube un ejemplar")
        void c3_devolucionExitosa() {
            // Arrange
            Libro libro = libro(0);
            when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamo(EstadoPrestamo.ACTIVO, libro)));
            when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));
            // Act
            Prestamo devuelto = prestamoService.devolverLibro(5L);
            // Assert
            assertThat(devuelto.getEstado()).isEqualTo(EstadoPrestamo.DEVUELTO);
            assertThat(libro.getEjemplaresDisponibles()).isEqualTo(1);
            assertThat(libro.getEstado()).isEqualTo(Libro.DISPONIBLE);
        }
    }
}

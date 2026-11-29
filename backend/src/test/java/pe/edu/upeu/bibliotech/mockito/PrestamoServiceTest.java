package pe.edu.upeu.bibliotech.mockito;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * PrestamoService con repositorios simulados (Sesión 3, patrón MatriculaServiceTest).
 * Caso exitoso con verify(save) y casos de rechazo con verify(never()). No usa base de datos.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Mockito · PrestamoService")
class PrestamoServiceTest {

    @Mock
    private PrestamoRepository prestamoRepository;
    @Mock
    private LibroRepository libroRepository;
    @Mock
    private EstudianteRepository estudianteRepository;
    @InjectMocks
    private PrestamoService prestamoService;

    private Libro libro;
    private Estudiante estudiante;

    @BeforeEach
    void setUp() {
        libro = new Libro("9786123170011", "Ingeniería de Software", "Ian Sommerville", 1);
        libro.setId(1L);
        estudiante = new Estudiante("70123456", "Ana Quispe");
        estudiante.setId(10L);
        estudiante.setEstado(EstadoEstudiante.ACTIVO);
    }

    @Test
    @DisplayName("Éxito · registra el préstamo: verify(save) del libro y del préstamo")
    void registrarPrestamo_exitoso() {
        // Arrange
        when(libroRepository.buscarParaPrestamo(1L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(10L)).thenReturn(Optional.of(estudiante));
        when(prestamoRepository.countByEstudianteIdAndEstado(10L, EstadoPrestamo.ACTIVO)).thenReturn(0L);
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        prestamoService.registrarPrestamo(10L, 1L);

        // Assert
        ArgumentCaptor<Prestamo> captor = ArgumentCaptor.forClass(Prestamo.class);
        verify(prestamoRepository, times(1)).save(captor.capture());
        verify(libroRepository).save(libro);
        Prestamo guardado = captor.getValue();
        assertThat(guardado.getEstado()).isEqualTo(EstadoPrestamo.ACTIVO);
        assertThat(guardado.getEstudiante()).isSameAs(estudiante);
        assertThat(guardado.getLibro().getEjemplaresDisponibles()).isZero();
        assertThat(guardado.getLibro().getEstado()).isEqualTo(Libro.NO_DISPONIBLE);
    }

    @Test
    @DisplayName("Rechazo · libro inexistente: no consulta al estudiante ni guarda nada")
    void registrarPrestamo_libroInexistente() {
        // Arrange
        when(libroRepository.buscarParaPrestamo(1L)).thenReturn(Optional.empty());
        // Act + Assert
        assertThatThrownBy(() -> prestamoService.registrarPrestamo(10L, 1L))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(estudianteRepository, never()).findById(anyLong());
        verify(prestamoRepository, never()).save(any());
        verify(libroRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rechazo · sin ejemplares: verify(never()).save")
    void registrarPrestamo_sinEjemplares() {
        // Arrange
        libro.setEjemplaresDisponibles(0);
        when(libroRepository.buscarParaPrestamo(1L)).thenReturn(Optional.of(libro));
        // Act + Assert
        assertThatThrownBy(() -> prestamoService.registrarPrestamo(10L, 1L))
                .isInstanceOf(ReglaNegocioException.class);
        verify(prestamoRepository, never()).save(any());
        verify(libroRepository, never()).save(any());
        assertThat(libro.getEjemplaresDisponibles()).isZero();
    }

    @Test
    @DisplayName("Rechazo · estudiante inexistente: verify(never()).save")
    void registrarPrestamo_estudianteInexistente() {
        // Arrange
        when(libroRepository.buscarParaPrestamo(1L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(10L)).thenReturn(Optional.empty());
        // Act + Assert
        assertThatThrownBy(() -> prestamoService.registrarPrestamo(10L, 1L))
                .isInstanceOf(ReglaNegocioException.class);
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rechazo · 3 préstamos activos: no se descuenta el ejemplar")
    void registrarPrestamo_limiteDePrestamos() {
        // Arrange
        when(libroRepository.buscarParaPrestamo(1L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(10L)).thenReturn(Optional.of(estudiante));
        when(prestamoRepository.countByEstudianteIdAndEstado(10L, EstadoPrestamo.ACTIVO)).thenReturn(3L);
        // Act + Assert
        assertThatThrownBy(() -> prestamoService.registrarPrestamo(10L, 1L))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("3 préstamos activos");
        verify(prestamoRepository, never()).save(any());
        verify(libroRepository, never()).save(any());
        assertThat(libro.getEjemplaresDisponibles()).isEqualTo(1);
    }

    @Test
    @DisplayName("Éxito · devolver: verify(save) y el préstamo pasa a DEVUELTO")
    void devolverLibro_exitoso() {
        // Arrange
        libro.setEjemplaresDisponibles(0);
        Prestamo prestamo = new Prestamo(estudiante, libro, LocalDate.now());
        prestamo.setId(5L);
        when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamo));
        when(prestamoRepository.save(prestamo)).thenReturn(prestamo);
        // Act
        Prestamo devuelto = prestamoService.devolverLibro(5L);
        // Assert
        verify(libroRepository).save(libro);
        verify(prestamoRepository).save(prestamo);
        assertThat(devuelto.getEstado()).isEqualTo(EstadoPrestamo.DEVUELTO);
        assertThat(libro.getEjemplaresDisponibles()).isEqualTo(1);
    }

    @Test
    @DisplayName("Rechazo · devolver préstamo inexistente: verify(never()).save")
    void devolverLibro_inexistente() {
        // Arrange
        when(prestamoRepository.findById(99L)).thenReturn(Optional.empty());
        // Act + Assert
        assertThatThrownBy(() -> prestamoService.devolverLibro(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(prestamoRepository, never()).save(any());
        verify(libroRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rechazo · devolver dos veces: el ejemplar no se suma otra vez")
    void devolverLibro_yaDevuelto() {
        // Arrange
        Prestamo prestamo = new Prestamo(estudiante, libro, LocalDate.now());
        prestamo.setEstado(EstadoPrestamo.DEVUELTO);
        when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamo));
        // Act + Assert
        assertThatThrownBy(() -> prestamoService.devolverLibro(5L))
                .isInstanceOf(ReglaNegocioException.class);
        verify(libroRepository, never()).save(any());
        assertThat(libro.getEjemplaresDisponibles()).isEqualTo(1);
    }

    @Test
    @DisplayName("Listar préstamos delega en el repositorio")
    void listar() {
        when(prestamoRepository.findAll()).thenReturn(List.of());
        assertThat(prestamoService.listar()).isEmpty();
        verify(prestamoRepository).findAll();
    }
}

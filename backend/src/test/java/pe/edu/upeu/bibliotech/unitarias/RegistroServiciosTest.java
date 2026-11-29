package pe.edu.upeu.bibliotech.unitarias;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.upeu.bibliotech.exception.DuplicadoException;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.service.EstudianteService;
import pe.edu.upeu.bibliotech.service.LibroService;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Reglas de unicidad de RN-01 (ISBN) y RN-02 (DNI) y estado inicial ACTIVO. */
@ExtendWith(MockitoExtension.class)
@DisplayName("RN-01 / RN-02 · Unicidad y registro")
class RegistroServiciosTest {

    @Mock
    private LibroRepository libroRepository;
    @Mock
    private EstudianteRepository estudianteRepository;
    @InjectMocks
    private LibroService libroService;
    @InjectMocks
    private EstudianteService estudianteService;

    @Test
    @DisplayName("CP03 · ISBN duplicado (978001 ya registrado) → se rechaza (CA-02)")
    void cp03_isbnDuplicado() {
        // Arrange
        Libro libro = new Libro("978001", "Java", "Juan Pérez", 5);
        when(libroRepository.existsByIsbn("978001")).thenReturn(true);
        // Act + Assert
        assertThatThrownBy(() -> libroService.registrar(libro))
                .isInstanceOf(DuplicadoException.class);
        verify(libroRepository, never()).save(any());
    }

    @Test
    @DisplayName("RN-01 · ISBN con espacios se normaliza antes de verificar unicidad")
    void isbnConEspaciosSeNormaliza() {
        // Arrange
        Libro libro = new Libro("  9786123170011 ", "Título", "Autor", 1);
        when(libroRepository.existsByIsbn("9786123170011")).thenReturn(true);
        // Act + Assert
        assertThatThrownBy(() -> libroService.registrar(libro))
                .isInstanceOf(DuplicadoException.class);
    }

    @Test
    @DisplayName("CP-LIB-001 · ISBN no registrado (precondición) → el libro se guarda")
    void libroNuevoSeGuarda() {
        // Arrange
        Libro libro = new Libro("978001", "Programación Java", "Juan Pérez", 5);
        when(libroRepository.existsByIsbn("978001")).thenReturn(false);
        when(libroRepository.save(libro)).thenReturn(libro);
        // Act
        Libro guardado = libroService.registrar(libro);
        // Assert
        assertThat(guardado.getEstado()).isEqualTo(Libro.DISPONIBLE);
        verify(libroRepository).save(libro);
    }

    @Test
    @DisplayName("Buscar un libro inexistente lanza 'no encontrado'")
    void buscarLibroInexistente() {
        when(libroRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> libroService.buscarPorId(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    @DisplayName("Listar libros delega en el repositorio")
    void listarLibros() {
        when(libroRepository.findAll()).thenReturn(List.of(new Libro("1", "A", "B", 1)));
        assertThat(libroService.listar()).hasSize(1);
    }

    @Test
    @DisplayName("RN-02 · DNI repetido se rechaza")
    void dniDuplicado() {
        // Arrange
        Estudiante estudiante = new Estudiante("70123456", "Ana Quispe");
        when(estudianteRepository.existsByDni("70123456")).thenReturn(true);
        // Act + Assert
        assertThatThrownBy(() -> estudianteService.registrar(estudiante))
                .isInstanceOf(DuplicadoException.class);
        verify(estudianteRepository, never()).save(any());
    }

    @Test
    @DisplayName("RN-02 · Estudiante nuevo queda con estado inicial ACTIVO")
    void estudianteNuevoActivo() {
        // Arrange
        Estudiante estudiante = new Estudiante("70123456", "Ana Quispe");
        when(estudianteRepository.existsByDni("70123456")).thenReturn(false);
        when(estudianteRepository.save(any(Estudiante.class))).thenAnswer(inv -> inv.getArgument(0));
        // Act
        Estudiante guardado = estudianteService.registrar(estudiante);
        // Assert
        assertThat(guardado.getEstado()).isEqualTo(EstadoEstudiante.ACTIVO);
    }

    @Test
    @DisplayName("Listar estudiantes delega en el repositorio")
    void listarEstudiantes() {
        when(estudianteRepository.findAll()).thenReturn(List.of());
        assertThat(estudianteService.listar()).isEmpty();
    }
}

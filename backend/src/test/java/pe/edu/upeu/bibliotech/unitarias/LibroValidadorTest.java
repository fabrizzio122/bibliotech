package pe.edu.upeu.bibliotech.unitarias;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.service.LibroValidador;

import static org.assertj.core.api.Assertions.*;

/**
 * RN-01 · Registrar libro (RF-01). Casos CP01–CP06 de la Sesión 1 automatizados con JUnit 5 y patrón AAA.
 * Datos de la Sesión 1: ISBN 978001 · "Programación Java" · Juan Pérez · stock 5.
 * CP03 (ISBN duplicado) necesita el repositorio: está en RegistroServiciosTest.
 */
@DisplayName("RN-01 · Validación de libros (CP01–CP06)")
class LibroValidadorTest {

    private Libro libroValido() {
        return new Libro("978001", "Programación Java", "Juan Pérez", 5);
    }

    @Test
    @DisplayName("CP01 · Datos correctos (978001, Java, 5) → se registra y queda DISPONIBLE (CA-06)")
    void cp01_libroValido() {
        // Arrange
        Libro libro = libroValido();
        // Act
        Throwable error = catchThrowable(() -> LibroValidador.validar(libro));
        // Assert
        assertThat(error).isNull();
        assertThat(libro.getEstado()).isEqualTo(Libro.DISPONIBLE);
        assertThat(libro.getEjemplaresDisponibles()).isEqualTo(5);
    }

    @ParameterizedTest(name = "CP02 · ISBN vacío [{0}] → se rechaza (CA-01)")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void cp02_isbnObligatorio(String isbn) {
        // Arrange
        Libro libro = libroValido();
        libro.setIsbn(isbn);
        // Act + Assert
        assertThatThrownBy(() -> LibroValidador.validar(libro))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("El ISBN es obligatorio");
    }

    @Test
    @DisplayName("CP04 · Título vacío (978004) → se rechaza (CA-03)")
    void cp04_tituloObligatorio() {
        // Arrange
        Libro libro = new Libro("978004", "", "Juan Pérez", 5);
        // Act
        Throwable error = catchThrowable(() -> LibroValidador.validar(libro));
        // Assert
        assertThat(error).isInstanceOf(ReglaNegocioException.class)
                .hasMessage("El título es obligatorio");
    }

    @Test
    @DisplayName("CP05 · Stock = -1 (978005, borde inválido) → se rechaza (CA-05)")
    void cp05_stockNegativo() {
        // Arrange
        Libro libro = new Libro("978005", "Java", "Juan Pérez", -1);
        // Act
        Throwable error = catchThrowable(() -> LibroValidador.validar(libro));
        // Assert
        assertThat(error).isInstanceOf(ReglaNegocioException.class)
                .hasMessage("Los ejemplares no pueden ser negativos");
    }

    @Test
    @DisplayName("CP06 · Stock = 0 (978006, borde válido) → se registra y queda NO DISPONIBLE (CA-07)")
    void cp06_stockCero() {
        // Arrange
        Libro libro = new Libro("978006", "Java", "Juan Pérez", 0);
        // Act
        Throwable error = catchThrowable(() -> LibroValidador.validar(libro));
        // Assert
        assertThat(error).isNull();
        assertThat(libro.getEstado()).isEqualTo(Libro.NO_DISPONIBLE);
    }

    @Test
    @DisplayName("Adicional · Autor nulo → se rechaza (CA-04)")
    void autorObligatorio() {
        // Arrange
        Libro libro = libroValido();
        libro.setAutor(null);
        // Act
        Throwable error = catchThrowable(() -> LibroValidador.validar(libro));
        // Assert
        assertThat(error).isInstanceOf(ReglaNegocioException.class)
                .hasMessage("El autor es obligatorio");
    }

    @Test
    @DisplayName("Adicional · Borde stock = 1 → DISPONIBLE (CA-06)")
    void stockUno_disponible() {
        // Arrange
        Libro libro = libroValido();
        libro.setEjemplaresDisponibles(1);
        // Act
        String estado = libro.getEstado();
        // Assert
        assertThat(estado).isEqualTo(Libro.DISPONIBLE);
    }

    @Test
    @DisplayName("Adicional · Stock nulo → se rechaza")
    void stockNulo() {
        // Arrange
        Libro libro = libroValido();
        libro.setEjemplaresDisponibles(null);
        // Act + Assert
        assertThatThrownBy(() -> LibroValidador.validar(libro))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    @DisplayName("Adicional · Libro nulo → se rechaza")
    void libroNulo() {
        assertThatThrownBy(() -> LibroValidador.validar(null))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("Los datos del libro son obligatorios");
    }
}

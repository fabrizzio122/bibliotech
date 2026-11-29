package pe.edu.upeu.bibliotech.unitarias;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.service.EstudianteValidador;

import static org.assertj.core.api.Assertions.*;

/** RN-02 · Registrar estudiante: DNI obligatorio (8 dígitos) y nombre obligatorio. Patrón AAA. */
@DisplayName("RN-02 · Validación de estudiantes")
class EstudianteValidadorTest {

    @Test
    @DisplayName("Estudiante con DNI de 8 dígitos y nombre se acepta")
    void estudianteValido() {
        // Arrange
        Estudiante estudiante = new Estudiante("70123456", "Ana Quispe");
        // Act
        Throwable error = catchThrowable(() -> EstudianteValidador.validar(estudiante));
        // Assert
        assertThat(error).isNull();
    }

    @Test
    @DisplayName("DNI vacío se rechaza")
    void dniObligatorio() {
        // Arrange
        Estudiante estudiante = new Estudiante("", "Ana Quispe");
        // Act + Assert
        assertThatThrownBy(() -> EstudianteValidador.validar(estudiante))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("El DNI es obligatorio");
    }

    @ParameterizedTest(name = "Borde · DNI [{0}] se rechaza")
    @ValueSource(strings = {"7012345", "701234567", "7012345A"})
    void dniConFormatoInvalido(String dni) {
        // Arrange
        Estudiante estudiante = new Estudiante(dni, "Ana Quispe");
        // Act + Assert
        assertThatThrownBy(() -> EstudianteValidador.validar(estudiante))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("El DNI debe tener 8 dígitos");
    }

    @Test
    @DisplayName("Nombre en blanco se rechaza")
    void nombreObligatorio() {
        // Arrange
        Estudiante estudiante = new Estudiante("70123456", "  ");
        // Act
        Throwable error = catchThrowable(() -> EstudianteValidador.validar(estudiante));
        // Assert
        assertThat(error).isInstanceOf(ReglaNegocioException.class)
                .hasMessage("El nombre es obligatorio");
    }

    @Test
    @DisplayName("Estudiante nulo se rechaza")
    void estudianteNulo() {
        assertThatThrownBy(() -> EstudianteValidador.validar(null))
                .isInstanceOf(ReglaNegocioException.class);
    }
}

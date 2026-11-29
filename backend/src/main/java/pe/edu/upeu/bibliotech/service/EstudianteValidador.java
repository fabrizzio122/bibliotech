package pe.edu.upeu.bibliotech.service;

import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.Estudiante;

/**
 * RN-02 · Registrar estudiante: DNI obligatorio (8 dígitos); nombre obligatorio.
 * (La unicidad del DNI se valida en EstudianteService.)
 */
public final class EstudianteValidador {

    private EstudianteValidador() {
    }

    public static void validar(Estudiante estudiante) {
        if (estudiante == null) {
            throw new ReglaNegocioException("Los datos del estudiante son obligatorios");
        }
        if (LibroValidador.estaVacio(estudiante.getDni())) {
            throw new ReglaNegocioException("El DNI es obligatorio");
        }
        if (!estudiante.getDni().matches("\\d{8}")) {
            throw new ReglaNegocioException("El DNI debe tener 8 dígitos");
        }
        if (LibroValidador.estaVacio(estudiante.getNombre())) {
            throw new ReglaNegocioException("El nombre es obligatorio");
        }
    }
}

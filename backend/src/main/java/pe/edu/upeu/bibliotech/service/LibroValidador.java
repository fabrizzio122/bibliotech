package pe.edu.upeu.bibliotech.service;

import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.Libro;

/**
 * RN-01 · Registrar libro: ISBN obligatorio; título y autor obligatorios; ejemplares >= 0.
 * (La unicidad del ISBN necesita la base de datos y se valida en LibroService.)
 */
public final class LibroValidador {

    private LibroValidador() {
    }

    public static void validar(Libro libro) {
        if (libro == null) {
            throw new ReglaNegocioException("Los datos del libro son obligatorios");
        }
        if (estaVacio(libro.getIsbn())) {
            throw new ReglaNegocioException("El ISBN es obligatorio");
        }
        if (estaVacio(libro.getTitulo())) {
            throw new ReglaNegocioException("El título es obligatorio");
        }
        if (estaVacio(libro.getAutor())) {
            throw new ReglaNegocioException("El autor es obligatorio");
        }
        if (libro.getEjemplaresDisponibles() == null || libro.getEjemplaresDisponibles() < 0) {
            throw new ReglaNegocioException("Los ejemplares no pueden ser negativos");
        }
    }

    static boolean estaVacio(String valor) {
        return valor == null || valor.isBlank();
    }
}

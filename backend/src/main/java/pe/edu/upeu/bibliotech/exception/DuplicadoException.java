package pe.edu.upeu.bibliotech.exception;

/** Se lanza cuando se repite un ISBN o un DNI (reglas de unicidad, HTTP 409). */
public class DuplicadoException extends RuntimeException {

    public DuplicadoException(String mensaje) {
        super(mensaje);
    }
}

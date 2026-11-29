package pe.edu.upeu.bibliotech.exception;

/** Se lanza cuando el libro, estudiante o préstamo solicitado no existe (HTTP 404). */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}

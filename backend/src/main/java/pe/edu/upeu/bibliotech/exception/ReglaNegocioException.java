package pe.edu.upeu.bibliotech.exception;

/** Se lanza cuando un dato no cumple una regla de negocio (HTTP 400). */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}

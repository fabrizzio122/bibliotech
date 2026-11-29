package pe.edu.upeu.bibliotech.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

/**
 * Tabla libros (Sesión 1). Se agrega la columna isbn (CA-01 y CA-02).
 * El estado NO se guarda: se calcula a partir de ejemplares_disponibles (CA-06 y CA-07).
 */
@Entity
@Table(name = "libros")
public class Libro {

    public static final String DISPONIBLE = "DISPONIBLE";
    public static final String NO_DISPONIBLE = "NO DISPONIBLE";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String autor;

    @Column(name = "ejemplares_disponibles", nullable = false)
    private Integer ejemplaresDisponibles;

    public Libro() {
    }

    public Libro(String isbn, String titulo, String autor, Integer ejemplaresDisponibles) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.ejemplaresDisponibles = ejemplaresDisponibles;
    }

    /** CA-06 / CA-07: mayor que 0 = DISPONIBLE; igual a 0 = NO DISPONIBLE. */
    @JsonProperty(value = "estado", access = JsonProperty.Access.READ_ONLY)
    public String getEstado() {
        return ejemplaresDisponibles != null && ejemplaresDisponibles > 0 ? DISPONIBLE : NO_DISPONIBLE;
    }

    public void prestarEjemplar() {
        this.ejemplaresDisponibles = this.ejemplaresDisponibles - 1;
    }

    public void devolverEjemplar() {
        this.ejemplaresDisponibles = this.ejemplaresDisponibles + 1;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public Integer getEjemplaresDisponibles() { return ejemplaresDisponibles; }
    public void setEjemplaresDisponibles(Integer ejemplaresDisponibles) { this.ejemplaresDisponibles = ejemplaresDisponibles; }
}

package pe.edu.upeu.bibliotech.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

/** Tabla estudiantes (Sesión 1). Se agrega la columna dni (regla "DNI obligatorio y único"). */
@Entity
@Table(name = "estudiantes")
public class Estudiante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 8)
    private String dni;

    @Column(nullable = false)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private EstadoEstudiante estado;

    public Estudiante() {
    }

    public Estudiante(String dni, String nombre) {
        this.dni = dni;
        this.nombre = nombre;
    }

    public boolean estaActivo() {
        return estado == EstadoEstudiante.ACTIVO;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public EstadoEstudiante getEstado() { return estado; }
    public void setEstado(EstadoEstudiante estado) { this.estado = estado; }
}

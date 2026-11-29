package pe.edu.upeu.bibliotech.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.upeu.bibliotech.model.Libro;

import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    boolean existsByIsbn(String isbn);

    /**
     * Corrección del hallazgo H-01: bloquea la fila del libro (SELECT ... FOR UPDATE) durante la
     * transacción del préstamo, para que dos préstamos simultáneos no lean el mismo ejemplar.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Libro l where l.id = :id")
    Optional<Libro> buscarParaPrestamo(@Param("id") Long id);
}

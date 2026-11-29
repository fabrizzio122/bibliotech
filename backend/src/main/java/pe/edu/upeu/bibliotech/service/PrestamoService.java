package pe.edu.upeu.bibliotech.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.EstadoPrestamo;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.model.Prestamo;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrestamoService {

    public static final int MAXIMO_PRESTAMOS_ACTIVOS = 3;

    private final PrestamoRepository prestamoRepository;
    private final LibroRepository libroRepository;
    private final EstudianteRepository estudianteRepository;

    public PrestamoService(PrestamoRepository prestamoRepository,
                           LibroRepository libroRepository,
                           EstudianteRepository estudianteRepository) {
        this.prestamoRepository = prestamoRepository;
        this.libroRepository = libroRepository;
        this.estudianteRepository = estudianteRepository;
    }

    public List<Prestamo> listar() {
        return prestamoRepository.findAll();
    }

    /**
     * RN-03 · Registrar préstamo. Evalúa cuatro decisiones en orden (camino básico, V(G) = 5):
     * D1 ¿el libro existe? · D2 ¿tiene ejemplares? · D3 ¿el estudiante está ACTIVO? ·
     * D4 ¿tiene menos de 3 préstamos activos? Al prestar baja un ejemplar y el préstamo queda ACTIVO.
     */
    @Transactional
    public Prestamo registrarPrestamo(Long estudianteId, Long libroId) {
        Libro libro = libroRepository.buscarParaPrestamo(libroId).orElse(null);            // 1
        if (libro == null) {                                                                // D1 (2)
            throw new RecursoNoEncontradoException("El libro no existe");                   // 3
        }
        if (libro.getEjemplaresDisponibles() <= 0) {                                        // D2 (4)
            throw new ReglaNegocioException("El libro no tiene ejemplares disponibles");    // 5
        }
        Estudiante estudiante = estudianteRepository.findById(estudianteId)
                .filter(Estudiante::estaActivo).orElse(null);                               // 6
        if (estudiante == null) {                                                           // D3 (7)
            throw new ReglaNegocioException("El estudiante no existe o no está ACTIVO");    // 8
        }
        long activos = prestamoRepository.countByEstudianteIdAndEstado(
                estudianteId, EstadoPrestamo.ACTIVO);                                       // 9
        if (activos >= MAXIMO_PRESTAMOS_ACTIVOS) {                                          // D4 (10)
            throw new ReglaNegocioException("El estudiante ya tiene 3 préstamos activos");  // 11
        }
        libro.prestarEjemplar();                                                            // 12
        libroRepository.save(libro);
        Prestamo prestamo = new Prestamo(estudiante, libro, LocalDate.now());
        return prestamoRepository.save(prestamo);                                           // 13 (fin)
    }

    /**
     * RN-04 · Devolver libro. Decisiones (camino básico, V(G) = 3):
     * D1 ¿el préstamo existe? · D2 ¿está ACTIVO? Al devolver sube un ejemplar y pasa a DEVUELTO.
     */
    @Transactional
    public Prestamo devolverLibro(Long prestamoId) {
        Prestamo prestamo = prestamoRepository.findById(prestamoId).orElse(null);          // 1
        if (prestamo == null) {                                                             // D1 (2)
            throw new RecursoNoEncontradoException("El préstamo no existe");                // 3
        }
        if (prestamo.getEstado() != EstadoPrestamo.ACTIVO) {                                // D2 (4)
            throw new ReglaNegocioException("El préstamo ya fue devuelto");                 // 5
        }
        Libro libro = prestamo.getLibro();                                                  // 6
        libro.devolverEjemplar();
        libroRepository.save(libro);
        prestamo.setEstado(EstadoPrestamo.DEVUELTO);
        return prestamoRepository.save(prestamo);                                           // 7 (fin)
    }
}

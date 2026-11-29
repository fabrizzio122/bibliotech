package pe.edu.upeu.bibliotech.integracion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;
import pe.edu.upeu.bibliotech.service.PrestamoService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Hallazgo H-01: dos o más préstamos simultáneos del ÚLTIMO ejemplar.
 * Sin bloqueo, varias transacciones leen ejemplares = 1 a la vez y todas aprueban el préstamo.
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("@SpringBootTest · Concurrencia en préstamos (H-01)")
class PrestamoConcurrenciaIT {

    private static final int SOLICITUDES = 8;

    @Autowired
    private PrestamoService prestamoService;
    @Autowired
    private PrestamoRepository prestamoRepository;
    @Autowired
    private LibroRepository libroRepository;
    @Autowired
    private EstudianteRepository estudianteRepository;

    @BeforeEach
    void limpiarBase() {
        prestamoRepository.deleteAll();
        libroRepository.deleteAll();
        estudianteRepository.deleteAll();
    }

    @Test
    @DisplayName("8 solicitudes simultáneas por el último ejemplar: solo 1 préstamo se aprueba")
    void ultimoEjemplarSoloSePrestaUnaVez() throws Exception {
        // Arrange
        Long libroId = libroRepository.save(new Libro("9789999999999", "Último ejemplar", "Autor", 1)).getId();
        List<Long> estudiantes = new ArrayList<>();
        for (int i = 0; i < SOLICITUDES; i++) {
            Estudiante e = new Estudiante(String.format("8%07d", i), "Estudiante " + i);
            e.setEstado(EstadoEstudiante.ACTIVO);
            estudiantes.add(estudianteRepository.save(e).getId());
        }
        ExecutorService pool = Executors.newFixedThreadPool(SOLICITUDES);
        CountDownLatch salida = new CountDownLatch(1);
        AtomicInteger aprobados = new AtomicInteger();
        List<Future<?>> tareas = new ArrayList<>();

        // Act
        for (Long estudianteId : estudiantes) {
            tareas.add(pool.submit(() -> {
                salida.await();
                try {
                    prestamoService.registrarPrestamo(estudianteId, libroId);
                    aprobados.incrementAndGet();
                } catch (RuntimeException rechazado) {
                    // esperado para todos menos uno
                }
                return null;
            }));
        }
        salida.countDown();
        for (Future<?> t : tareas) {
            t.get(30, TimeUnit.SECONDS);
        }
        pool.shutdown();

        // Assert
        assertThat(aprobados.get()).isEqualTo(1);
        assertThat(prestamoRepository.count()).isEqualTo(1);
        assertThat(libroRepository.findById(libroId).orElseThrow().getEjemplaresDisponibles()).isZero();
    }
}

package pe.edu.upeu.bibliotech.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;

/** Datos de demostración: solo sin perfil o con el perfil "dev" (en prod los carga database/init.sql). */
@Component
@Profile({"default", "dev"})
public class DatosIniciales implements CommandLineRunner {

    private final LibroRepository libroRepository;
    private final EstudianteRepository estudianteRepository;

    public DatosIniciales(LibroRepository libroRepository, EstudianteRepository estudianteRepository) {
        this.libroRepository = libroRepository;
        this.estudianteRepository = estudianteRepository;
    }

    @Override
    public void run(String... args) {
        if (libroRepository.count() == 0) {
            libroRepository.save(new Libro("978001", "Programación Java", "Juan Pérez", 5));
            libroRepository.save(new Libro("9780132350884", "Clean Code", "Robert C. Martin", 2));
            libroRepository.save(new Libro("9780321125217", "Domain-Driven Design", "Eric Evans", 0));
        }
        if (estudianteRepository.count() == 0) {
            Estudiante ana = new Estudiante("70123456", "Ana Quispe");
            ana.setEstado(EstadoEstudiante.ACTIVO);
            Estudiante luis = new Estudiante("70654321", "Luis Mamani");
            luis.setEstado(EstadoEstudiante.INACTIVO);
            estudianteRepository.save(ana);
            estudianteRepository.save(luis);
        }
    }
}

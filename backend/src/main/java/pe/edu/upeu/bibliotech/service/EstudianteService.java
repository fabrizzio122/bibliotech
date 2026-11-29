package pe.edu.upeu.bibliotech.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.bibliotech.exception.DuplicadoException;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;

import java.util.List;

@Service
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;

    public EstudianteService(EstudianteRepository estudianteRepository) {
        this.estudianteRepository = estudianteRepository;
    }

    public List<Estudiante> listar() {
        return estudianteRepository.findAll();
    }

    /** RN-02: valida, verifica DNI único y registra con estado inicial ACTIVO. */
    @Transactional
    public Estudiante registrar(Estudiante estudiante) {
        EstudianteValidador.validar(estudiante);
        if (estudianteRepository.existsByDni(estudiante.getDni())) {
            throw new DuplicadoException("Ya existe un estudiante con el DNI " + estudiante.getDni());
        }
        estudiante.setId(null);
        estudiante.setEstado(EstadoEstudiante.ACTIVO);
        return estudianteRepository.save(estudiante);
    }
}

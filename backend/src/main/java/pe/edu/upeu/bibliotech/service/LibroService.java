package pe.edu.upeu.bibliotech.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.bibliotech.exception.DuplicadoException;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.repository.LibroRepository;

import java.util.List;

@Service
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public List<Libro> listar() {
        return libroRepository.findAll();
    }

    public Libro buscarPorId(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El libro no existe"));
    }

    /** RN-01: valida los campos, la unicidad del ISBN y guarda. */
    @Transactional
    public Libro registrar(Libro libro) {
        LibroValidador.validar(libro);
        libro.setIsbn(libro.getIsbn().trim());
        if (libroRepository.existsByIsbn(libro.getIsbn())) {
            throw new DuplicadoException("Ya existe un libro con el ISBN " + libro.getIsbn());
        }
        libro.setId(null);
        return libroRepository.save(libro);
    }
}

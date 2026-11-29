package pe.edu.upeu.bibliotech.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.service.LibroService;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    /** GET /api/libros → 200 con la lista de libros y su estado calculado. */
    @GetMapping
    public List<Libro> listar() {
        return libroService.listar();
    }

    /** GET /api/libros/{id} → 200 o 404 si no existe. */
    @GetMapping("/{id}")
    public Libro buscar(@PathVariable Long id) {
        return libroService.buscarPorId(id);
    }

    /** POST /api/libros → 201 si cumple RN-01; 400 si un dato es inválido; 409 si el ISBN se repite. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Libro registrar(@RequestBody Libro libro) {
        return libroService.registrar(libro);
    }
}

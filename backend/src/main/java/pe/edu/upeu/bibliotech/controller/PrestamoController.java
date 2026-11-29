package pe.edu.upeu.bibliotech.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.Prestamo;
import pe.edu.upeu.bibliotech.service.PrestamoService;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    public record PrestamoRequest(Long estudianteId, Long libroId) {
    }

    @GetMapping
    public List<Prestamo> listar() {
        return prestamoService.listar();
    }

    /** POST /api/prestamos → 201 si cumple RN-03; 400/404 si se rechaza. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Prestamo registrar(@RequestBody PrestamoRequest request) {
        if (request.estudianteId() == null || request.libroId() == null) {
            throw new ReglaNegocioException("El estudiante y el libro son obligatorios");
        }
        return prestamoService.registrarPrestamo(request.estudianteId(), request.libroId());
    }

    /** PUT /api/prestamos/{id}/devolucion → 200; 404 si el préstamo no existe; 400 si ya fue devuelto (RN-04). */
    @PutMapping("/{id}/devolucion")
    public Prestamo devolver(@PathVariable Long id) {
        return prestamoService.devolverLibro(id);
    }
}

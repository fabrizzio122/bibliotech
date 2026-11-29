import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { LibroService } from './libro.service';
import { Libro } from '../models';

/** LibroService con HttpTestingController (Sesión 5): sin backend real. */
describe('LibroService (HttpTestingController)', () => {
  let service: LibroService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(LibroService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('GET /api/libros devuelve la lista de libros', () => {
    const respuesta: Libro[] = [
      { id: 1, isbn: '9786123170011', titulo: 'Ingeniería de Software', autor: 'Sommerville', ejemplaresDisponibles: 3, estado: 'DISPONIBLE' },
    ];
    let recibido: Libro[] = [];

    service.listar().subscribe((libros) => (recibido = libros));

    const req = http.expectOne('/api/libros');
    expect(req.request.method).toBe('GET');
    req.flush(respuesta);
    expect(recibido.length).toBe(1);
    expect(recibido[0].estado).toBe('DISPONIBLE');
  });

  it('POST /api/libros envía el libro en el cuerpo y recibe 201', () => {
    const nuevo: Libro = { isbn: '9780132350884', titulo: 'Clean Code', autor: 'Robert C. Martin', ejemplaresDisponibles: 2 };
    let creado: Libro | undefined;

    service.registrar(nuevo).subscribe((l) => (creado = l));

    const req = http.expectOne('/api/libros');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(nuevo);
    req.flush({ ...nuevo, id: 7, estado: 'DISPONIBLE' }, { status: 201, statusText: 'Created' });
    expect(creado?.id).toBe(7);
  });

  it('POST /api/libros propaga el error 400 del backend', () => {
    let mensaje = '';

    service.registrar({ isbn: '1', titulo: 'X', autor: 'Y', ejemplaresDisponibles: -1 }).subscribe({
      error: (err) => (mensaje = err.error.mensaje),
    });

    http.expectOne('/api/libros').flush(
      { mensaje: 'Los ejemplares no pueden ser negativos' },
      { status: 400, statusText: 'Bad Request' },
    );
    expect(mensaje).toBe('Los ejemplares no pueden ser negativos');
  });
});

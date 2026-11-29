import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PrestamoService } from './prestamo.service';

/** PrestamoService con HttpTestingController: RN-02, RN-03 y RN-04 a nivel HTTP. */
describe('PrestamoService (HttpTestingController)', () => {
  let service: PrestamoService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(PrestamoService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('POST /api/prestamos envía estudianteId y libroId', () => {
    service.registrar(10, 1).subscribe();

    const req = http.expectOne('/api/prestamos');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ estudianteId: 10, libroId: 1 });
    req.flush({ id: 1, estado: 'ACTIVO' }, { status: 201, statusText: 'Created' });
  });

  it('PUT /api/prestamos/{id}/devolucion devuelve el préstamo DEVUELTO', () => {
    let estado = '';
    service.devolver(5).subscribe((p) => (estado = p.estado));

    const req = http.expectOne('/api/prestamos/5/devolucion');
    expect(req.request.method).toBe('PUT');
    req.flush({ id: 5, estado: 'DEVUELTO' });
    expect(estado).toBe('DEVUELTO');
  });

  it('PUT de un préstamo inexistente propaga el 404', () => {
    let status = 0;
    service.devolver(999).subscribe({ error: (err) => (status = err.status) });

    http.expectOne('/api/prestamos/999/devolucion').flush(
      { mensaje: 'El préstamo no existe' },
      { status: 404, statusText: 'Not Found' },
    );
    expect(status).toBe(404);
  });

  it('GET y POST de estudiantes usan /api/estudiantes', () => {
    service.listarEstudiantes().subscribe();
    service.registrarEstudiante({ dni: '70123456', nombre: 'Ana' }).subscribe();

    expect(http.expectOne({ method: 'GET', url: '/api/estudiantes' })).toBeTruthy();
    const post = http.expectOne({ method: 'POST', url: '/api/estudiantes' });
    expect(post.request.body.dni).toBe('70123456');
    http.match(() => true).forEach((r) => r.flush([]));
  });

  it('GET /api/prestamos lista los préstamos', () => {
    let cantidad = -1;
    service.listar().subscribe((prestamos) => (cantidad = prestamos.length));

    http.expectOne({ method: 'GET', url: '/api/prestamos' }).flush([]);
    expect(cantidad).toBe(0);
  });
});

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PrestamosComponent } from './prestamos.component';

/** Pruebas de componente de la Pantalla 2 · Registrar préstamo (RN-03 y RN-04). */
describe('PrestamosComponent', () => {
  let fixture: ComponentFixture<PrestamosComponent>;
  let component: PrestamosComponent;
  let http: HttpTestingController;
  let html: HTMLElement;

  const ana = { id: 10, dni: '70123456', nombre: 'Ana Quispe', estado: 'ACTIVO' };
  const libro = { id: 1, isbn: '9786123170011', titulo: 'Ingeniería de Software', autor: 'S', ejemplaresDisponibles: 1, estado: 'DISPONIBLE' };
  const prestamo = { id: 5, fechaPrestamo: '2026-11-28', estado: 'ACTIVO', estudiante: ana, libro };

  /** Responde a las 3 cargas de la pantalla. */
  const responderCarga = (prestamos: unknown[] = [], ejemplares = 1) => {
    http.expectOne('/api/estudiantes').flush([ana]);
    http.expectOne('/api/libros').flush([{ ...libro, ejemplaresDisponibles: ejemplares }]);
    http.expectOne({ method: 'GET', url: '/api/prestamos' }).flush(prestamos);
    fixture.detectChanges();
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PrestamosComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(PrestamosComponent);
    component = fixture.componentInstance;
    http = TestBed.inject(HttpTestingController);
    html = fixture.nativeElement;
    fixture.detectChanges();
    responderCarga();
  });

  afterEach(() => http.verify());

  it('registra un préstamo y muestra el mensaje de éxito (RN-03)', () => {
    component.formPrestamo.setValue({ estudianteId: 10, libroId: 1 });

    component.registrarPrestamo();
    http.expectOne({ method: 'POST', url: '/api/prestamos' }).flush(prestamo, { status: 201, statusText: 'Created' });
    responderCarga([prestamo], 0);

    expect(html.querySelector('[data-cy="mensaje"]')?.textContent).toContain('Préstamo registrado');
    expect(html.querySelector('[data-cy="ejemplares-libro"]')?.textContent?.trim()).toBe('0');
  });

  it('muestra el mensaje de rechazo del backend (sin ejemplares, RN-03)', () => {
    component.formPrestamo.setValue({ estudianteId: 10, libroId: 1 });

    component.registrarPrestamo();
    http.expectOne({ method: 'POST', url: '/api/prestamos' }).flush(
      { mensaje: 'El libro no tiene ejemplares disponibles' },
      { status: 400, statusText: 'Bad Request' },
    );
    fixture.detectChanges();

    expect(html.querySelector('[data-cy="error"]')?.textContent).toContain('no tiene ejemplares');
  });

  it('no envía el préstamo si no se eligió estudiante ni libro', () => {
    component.registrarPrestamo();
    fixture.detectChanges();

    expect(component.error).toBe('Seleccione un estudiante y un libro');
    http.expectNone({ method: 'POST', url: '/api/prestamos' });
  });

  it('devuelve un préstamo ACTIVO con PUT (RN-04)', () => {
    component.prestamos = [prestamo as any];
    fixture.detectChanges();

    html.querySelector<HTMLButtonElement>('[data-cy="btn-devolver"]')!.click();
    http.expectOne({ method: 'PUT', url: '/api/prestamos/5/devolucion' }).flush({ ...prestamo, estado: 'DEVUELTO' });
    responderCarga([{ ...prestamo, estado: 'DEVUELTO' }], 1);

    expect(html.querySelector('[data-cy="mensaje"]')?.textContent).toContain('devuelto');
    expect(html.querySelector('[data-cy="btn-devolver"]')).toBeNull();
  });

  it('muestra el 404 cuando el préstamo a devolver ya no existe (RN-04)', () => {
    component.devolver(prestamo as any);
    http.expectOne({ method: 'PUT', url: '/api/prestamos/5/devolucion' }).flush(
      { mensaje: 'El préstamo no existe' },
      { status: 404, statusText: 'Not Found' },
    );
    fixture.detectChanges();

    expect(component.error).toBe('El préstamo no existe');
  });

  it('valida el DNI de 8 dígitos antes de registrar un estudiante (RN-02)', () => {
    component.formEstudiante.setValue({ dni: '123', nombre: 'Pedro' });

    component.registrarEstudiante();

    expect(component.error).toContain('DNI de 8 dígitos');
    http.expectNone({ method: 'POST', url: '/api/estudiantes' });
  });

  it('registra un estudiante válido con estado ACTIVO (RN-02)', () => {
    component.formEstudiante.setValue({ dni: '70999999', nombre: 'Pedro Ramos' });

    component.registrarEstudiante();
    http.expectOne({ method: 'POST', url: '/api/estudiantes' }).flush(
      { id: 11, dni: '70999999', nombre: 'Pedro Ramos', estado: 'ACTIVO' },
      { status: 201, statusText: 'Created' },
    );
    responderCarga();

    expect(component.mensaje).toContain('Pedro Ramos registrado (ACTIVO)');
  });

  it('muestra el error del backend si el DNI está repetido', () => {
    component.formEstudiante.setValue({ dni: '70123456', nombre: 'Otra' });

    component.registrarEstudiante();
    http.expectOne({ method: 'POST', url: '/api/estudiantes' }).flush(
      { mensaje: 'Ya existe un estudiante con el DNI 70123456' },
      { status: 409, statusText: 'Conflict' },
    );

    expect(component.error).toContain('Ya existe un estudiante');
  });
});

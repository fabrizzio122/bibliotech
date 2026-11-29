import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { LibrosComponent, noVacio } from './libros.component';
import { FormControl } from '@angular/forms';

/** Pruebas de componente (TestBed) de la Pantalla 1 · Catálogo de libros (RN-01). */
describe('LibrosComponent', () => {
  let fixture: ComponentFixture<LibrosComponent>;
  let component: LibrosComponent;
  let http: HttpTestingController;
  let html: HTMLElement;

  const libros = [
    { id: 1, isbn: '9786123170011', titulo: 'Ingeniería de Software', autor: 'Sommerville', ejemplaresDisponibles: 3, estado: 'DISPONIBLE' },
    { id: 2, isbn: '9780321125217', titulo: 'Domain-Driven Design', autor: 'Evans', ejemplaresDisponibles: 0, estado: 'NO DISPONIBLE' },
  ];

  const escribir = (campo: string, valor: string) => {
    const input = html.querySelector<HTMLInputElement>(`[data-cy="${campo}"]`)!;
    input.value = valor;
    input.dispatchEvent(new Event('input'));
  };
  const enviar = () => {
    html.querySelector<HTMLButtonElement>('[data-cy="btn-registrar"]')!.click();
    fixture.detectChanges();
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LibrosComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(LibrosComponent);
    component = fixture.componentInstance;
    http = TestBed.inject(HttpTestingController);
    html = fixture.nativeElement;
    fixture.detectChanges(); // ngOnInit → GET /api/libros
    http.expectOne('/api/libros').flush(libros);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  it('lista los libros del backend con su estado', () => {
    const filas = html.querySelectorAll('[data-cy="fila-libro"]');
    expect(filas.length).toBe(2);
    expect(filas[0].textContent).toContain('DISPONIBLE');
    expect(filas[1].textContent).toContain('NO DISPONIBLE');
  });

  it('muestra "El ISBN es obligatorio" y NO envía el POST si falta el ISBN', () => {
    escribir('titulo', 'Clean Code');
    escribir('autor', 'Robert C. Martin');

    enviar();

    expect(html.querySelector('[data-cy="error-isbn"]')?.textContent).toContain('El ISBN es obligatorio');
    http.expectNone({ method: 'POST', url: '/api/libros' });
  });

  it('rechaza ejemplares negativos en el formulario', () => {
    escribir('isbn', '9780132350884');
    escribir('titulo', 'Clean Code');
    escribir('autor', 'Robert C. Martin');
    escribir('ejemplares', '-1');

    enviar();

    expect(component.form.controls.ejemplaresDisponibles.hasError('min')).toBeTrue();
    expect(html.querySelector('[data-cy="error-ejemplares"]')).not.toBeNull();
    http.expectNone({ method: 'POST', url: '/api/libros' });
  });

  it('acepta 0 ejemplares (borde) y registra el libro', () => {
    escribir('isbn', '9780132350884');
    escribir('titulo', 'Clean Code');
    escribir('autor', 'Robert C. Martin');
    escribir('ejemplares', '0');

    enviar();

    const post = http.expectOne({ method: 'POST', url: '/api/libros' });
    expect(post.request.body.ejemplaresDisponibles).toBe(0);
    post.flush({ ...post.request.body, id: 3, estado: 'NO DISPONIBLE' }, { status: 201, statusText: 'Created' });
    http.expectOne('/api/libros').flush([...libros, { id: 3, isbn: '9780132350884', titulo: 'Clean Code', autor: 'Robert C. Martin', ejemplaresDisponibles: 0, estado: 'NO DISPONIBLE' }]);
    fixture.detectChanges();

    expect(html.querySelector('[data-cy="mensaje"]')?.textContent).toContain('Clean Code');
    expect(html.querySelectorAll('[data-cy="fila-libro"]').length).toBe(3);
  });

  it('muestra el mensaje del backend cuando el ISBN está repetido (409)', () => {
    escribir('isbn', '9786123170011');
    escribir('titulo', 'Repetido');
    escribir('autor', 'Autor');

    enviar();
    http.expectOne({ method: 'POST', url: '/api/libros' }).flush(
      { mensaje: 'Ya existe un libro con el ISBN 9786123170011' },
      { status: 409, statusText: 'Conflict' },
    );
    fixture.detectChanges();

    expect(html.querySelector('[data-cy="error"]')?.textContent).toContain('Ya existe un libro');
  });

  it('el validador noVacio rechaza un ISBN de solo espacios', () => {
    expect(noVacio(new FormControl('   '))).toEqual({ required: true });
    expect(noVacio(new FormControl('978'))).toBeNull();
  });
});

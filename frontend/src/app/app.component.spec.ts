import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AppComponent } from './app.component';

describe('AppComponent', () => {
  it('muestra el menú con las dos pantallas', async () => {
    await TestBed.configureTestingModule({
      imports: [AppComponent],
      providers: [provideRouter([])],
    }).compileComponents();

    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    const html: HTMLElement = fixture.nativeElement;

    expect(html.querySelector('h1')?.textContent).toContain('BiblioTech');
    expect(html.querySelector('[data-cy="nav-libros"]')?.getAttribute('href')).toBe('/libros');
    expect(html.querySelector('[data-cy="nav-prestamos"]')?.getAttribute('href')).toBe('/prestamos');
  });
});

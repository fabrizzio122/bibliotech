import { Component, OnInit, inject } from '@angular/core';
import { AbstractControl, ReactiveFormsModule, FormBuilder, ValidationErrors, Validators } from '@angular/forms';
import { LibroService } from './libro.service';
import { Libro, mensajeDeError } from '../models';

/** Campo obligatorio que además no acepta solo espacios. */
export function noVacio(control: AbstractControl): ValidationErrors | null {
  const valor = control.value;
  return valor === null || valor === undefined || String(valor).trim() === '' ? { required: true } : null;
}

/** Pantalla 1 · Catálogo de libros (ruta /libros) · RN-01 */
@Component({
  selector: 'app-libros',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './libros.component.html',
})
export class LibrosComponent implements OnInit {
  private readonly libroService = inject(LibroService);
  private readonly fb = inject(FormBuilder);

  libros: Libro[] = [];
  mensaje = '';
  error = '';

  form = this.fb.nonNullable.group({
    isbn: ['', noVacio],
    titulo: ['', noVacio],
    autor: ['', noVacio],
    ejemplaresDisponibles: [1, [Validators.required, Validators.min(0)]],
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.libroService.listar().subscribe({
      next: (libros) => (this.libros = libros),
      error: (err) => (this.error = mensajeDeError(err)),
    });
  }

  invalido(campo: keyof typeof this.form.controls): boolean {
    const control = this.form.controls[campo];
    return control.invalid && (control.touched || control.dirty);
  }

  registrar(): void {
    this.mensaje = '';
    this.error = '';
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.libroService.registrar(this.form.getRawValue()).subscribe({
      next: (libro) => {
        this.mensaje = `Libro "${libro.titulo}" registrado`;
        this.form.reset();
        this.cargar();
      },
      error: (err) => (this.error = mensajeDeError(err)),
    });
  }
}

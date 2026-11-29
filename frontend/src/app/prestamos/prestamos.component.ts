import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { PrestamoService } from './prestamo.service';
import { LibroService } from '../libros/libro.service';
import { noVacio } from '../libros/libros.component';
import { Estudiante, Libro, Prestamo, mensajeDeError } from '../models';

/** Pantalla 2 · Registrar préstamo (ruta /prestamos) · RN-02, RN-03 y RN-04 */
@Component({
  selector: 'app-prestamos',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './prestamos.component.html',
})
export class PrestamosComponent implements OnInit {
  private readonly prestamoService = inject(PrestamoService);
  private readonly libroService = inject(LibroService);
  private readonly fb = inject(FormBuilder);

  estudiantes: Estudiante[] = [];
  libros: Libro[] = [];
  prestamos: Prestamo[] = [];
  mensaje = '';
  error = '';

  formEstudiante = this.fb.nonNullable.group({
    dni: ['', [noVacio, Validators.pattern(/^\d{8}$/)]],
    nombre: ['', noVacio],
  });

  formPrestamo = this.fb.group({
    estudianteId: [null as number | null, Validators.required],
    libroId: [null as number | null, Validators.required],
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.prestamoService.listarEstudiantes().subscribe((e) => (this.estudiantes = e));
    this.libroService.listar().subscribe((l) => (this.libros = l));
    this.prestamoService.listar().subscribe((p) => (this.prestamos = p));
  }

  private limpiarMensajes(): void {
    this.mensaje = '';
    this.error = '';
  }

  registrarEstudiante(): void {
    this.limpiarMensajes();
    if (this.formEstudiante.invalid) {
      this.formEstudiante.markAllAsTouched();
      this.error = 'DNI de 8 dígitos y nombre son obligatorios';
      return;
    }
    this.prestamoService.registrarEstudiante(this.formEstudiante.getRawValue()).subscribe({
      next: (e) => {
        this.mensaje = `Estudiante ${e.nombre} registrado (${e.estado})`;
        this.formEstudiante.reset();
        this.cargar();
      },
      error: (err) => (this.error = mensajeDeError(err)),
    });
  }

  registrarPrestamo(): void {
    this.limpiarMensajes();
    const { estudianteId, libroId } = this.formPrestamo.getRawValue();
    if (estudianteId == null || libroId == null) {
      this.error = 'Seleccione un estudiante y un libro';
      return;
    }
    this.prestamoService.registrar(Number(estudianteId), Number(libroId)).subscribe({
      next: (p) => {
        this.mensaje = `Préstamo registrado: "${p.libro.titulo}" para ${p.estudiante.nombre}`;
        this.cargar();
      },
      error: (err) => (this.error = mensajeDeError(err)),
    });
  }

  devolver(prestamo: Prestamo): void {
    this.limpiarMensajes();
    this.prestamoService.devolver(prestamo.id).subscribe({
      next: () => {
        this.mensaje = `Libro "${prestamo.libro.titulo}" devuelto`;
        this.cargar();
      },
      error: (err) => (this.error = mensajeDeError(err)),
    });
  }
}

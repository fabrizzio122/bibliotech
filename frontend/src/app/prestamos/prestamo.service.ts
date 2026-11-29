import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Estudiante, Prestamo } from '../models';

@Injectable({ providedIn: 'root' })
export class PrestamoService {
  private readonly http = inject(HttpClient);
  static readonly URL = '/api/prestamos';
  static readonly URL_ESTUDIANTES = '/api/estudiantes';

  listar(): Observable<Prestamo[]> {
    return this.http.get<Prestamo[]>(PrestamoService.URL);
  }

  registrar(estudianteId: number, libroId: number): Observable<Prestamo> {
    return this.http.post<Prestamo>(PrestamoService.URL, { estudianteId, libroId });
  }

  devolver(prestamoId: number): Observable<Prestamo> {
    return this.http.put<Prestamo>(`${PrestamoService.URL}/${prestamoId}/devolucion`, {});
  }

  listarEstudiantes(): Observable<Estudiante[]> {
    return this.http.get<Estudiante[]>(PrestamoService.URL_ESTUDIANTES);
  }

  registrarEstudiante(estudiante: Estudiante): Observable<Estudiante> {
    return this.http.post<Estudiante>(PrestamoService.URL_ESTUDIANTES, estudiante);
  }
}

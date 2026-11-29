export interface Libro {
  id?: number;
  isbn: string;
  titulo: string;
  autor: string;
  ejemplaresDisponibles: number;
  estado?: 'DISPONIBLE' | 'NO DISPONIBLE';
}

export interface Estudiante {
  id?: number;
  dni: string;
  nombre: string;
  estado?: 'ACTIVO' | 'INACTIVO';
}

export interface Prestamo {
  id: number;
  fechaPrestamo: string;
  estado: 'ACTIVO' | 'DEVUELTO';
  estudiante: Estudiante;
  libro: Libro;
}

/** Extrae el mensaje que envía el backend en {"mensaje": "..."}. */
export function mensajeDeError(err: any): string {
  return err?.error?.mensaje ?? 'No se pudo conectar con el servidor';
}

import { Routes } from '@angular/router';
import { LibrosComponent } from './libros/libros.component';
import { PrestamosComponent } from './prestamos/prestamos.component';

export const routes: Routes = [
  { path: 'libros', component: LibrosComponent },
  { path: 'prestamos', component: PrestamosComponent },
  { path: '', redirectTo: 'libros', pathMatch: 'full' },
];

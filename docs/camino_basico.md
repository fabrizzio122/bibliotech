# Método del camino básico

Código numerado en `backend/src/main/java/pe/edu/upeu/bibliotech/service/PrestamoService.java`
(los comentarios `// n` indican cada nodo). Pruebas: `unitarias/CaminoBasicoPrestamoTest.java`.

## registrarPrestamo() · RN-03

Grafo: `grafo_registrarPrestamo.png` (fuente `.dot` incluida).

| Fórmula | Cálculo |
|---|---|
| V(G) = A − N + 2 | 17 − 14 + 2 = **5** |
| V(G) = P + 1 | 4 decisiones (D1–D4) + 1 = **5** |
| V(G) = regiones | 4 cerradas + 1 externa = **5** |

| Camino | Nodos | Datos de entrada | Resultado esperado | Prueba |
|---|---|---|---|---|
| C1 | 1-2-3-F | libro inexistente | 404 "El libro no existe" | `c1_libroNoExiste` |
| C2 | 1-2-4-5-F | libro con 0 ejemplares | 400 "sin ejemplares" | `c2_sinEjemplares` |
| C3 | 1-2-4-6-7-8-F | estudiante INACTIVO | 400 "no está ACTIVO" | `c3_estudianteInactivo` |
| C4 | 1-2-4-6-7-9-10-11-F | 3 préstamos activos | 400 "3 préstamos activos" | `c4_tresPrestamosActivos` |
| C5 | 1-2-4-6-7-9-10-12-13-F | todo válido, 2 ejemplares | préstamo ACTIVO, quedan 1 | `c5_prestamoExitoso` |

## devolverLibro() · RN-04

Decisiones identificadas: D1 ¿el préstamo existe? · D2 ¿está ACTIVO?

| Fórmula | Cálculo |
|---|---|
| V(G) = A − N + 2 | 9 − 8 + 2 = **3** |
| V(G) = P + 1 | 2 + 1 = **3** |

| Camino | Nodos | Datos de entrada | Resultado esperado | Prueba |
|---|---|---|---|---|
| C1 | 1-2-3-F | préstamo inexistente | 404 "El préstamo no existe" | `c1_prestamoNoExiste` |
| C2 | 1-2-4-5-F | préstamo DEVUELTO | 400 "ya fue devuelto" | `c2_prestamoYaDevuelto` |
| C3 | 1-2-4-6-7-F | préstamo ACTIVO, libro con 0 | DEVUELTO, libro con 1 | `c3_devolucionExitosa` |

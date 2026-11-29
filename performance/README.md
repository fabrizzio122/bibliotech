# Rendimiento · JMeter

Plan: `performance/bibliotech.jmx` (JMeter 5.6.3). Mide **GET /api/libros** y **POST /api/prestamos** contra el despliegue `prod` por **HTTPS** (`docker-compose.release.yml`).

## Cómo ejecutarlo

```bash
# Con BiblioTech desplegado (https://localhost):
jmeter -n -t performance/bibliotech.jmx -l performance/resultados/resultados.jtl -e -o performance/resultados/reporte
# Parámetros opcionales: -Jusuarios=50 -Jrampa=10 -Jiteraciones=20 -Jhost=localhost -Jpuerto=443 -Jprotocolo=https
```

`performance/resultados/` está en `.gitignore`: el reporte HTML se genera en cada ejecución.

## Diseño del plan

| Elemento | Qué hace |
|---|---|
| setUp Thread Group | Crea 1 libro con 1 000 000 de ejemplares para que la regla de stock no frene la carga |
| Una vez por usuario | Cada usuario virtual registra su estudiante (DNI aleatorio de 8 dígitos) |
| Bucle por usuario | GET /api/libros → POST /api/prestamos → PUT devolución. La devolución libera el préstamo, para no chocar con el máximo de 3 préstamos activos (RN-03) |
| Temporizador | 200–500 ms de "tiempo de lectura" entre iteraciones |
| Aserciones | Código 200 (GET), 201 (POST) y 200 (PUT): cualquier otro cuenta como error |

**Criterio de aceptación:** p95 < 500 ms y errores < 1 %.

## Resultados (28/11/2026 · equipo de 2 núcleos; JMeter y los 4 contenedores en la misma máquina)

| Escenario | Endpoint | Muestras | Promedio | p90 | p95 | Máx. | Error | Rendimiento |
|---|---|---|---|---|---|---|---|---|
| A · 50 usuarios, rampa 10 s, 20 iter. | GET /api/libros | 1 000 | 16 ms | 35 ms | 50 ms | 158 ms | 0 % | 31,9 req/s |
| | POST /api/prestamos | 1 000 | 40 ms | 92 ms | 131 ms | 433 ms | 0 % | 31,9 req/s |
| B · 200 usuarios, rampa 20 s, 10 iter. | GET /api/libros | 2 000 | 140 ms | 347 ms | 398 ms | 900 ms | 0 % | 58,2 req/s |
| | POST /api/prestamos | 2 000 | 192 ms | 424 ms | 477 ms | 1 021 ms | 0 % | 57,9 req/s |
| B (repetición) | POST /api/prestamos | 2 000 | 199 ms | 456 ms | **546 ms** | 1 398 ms | 0 % | 58,4 req/s |

## Hallazgos y acciones

| # | Hallazgo | Acción |
|---|---|---|
| R-01 | Con 50 usuarios todo cumple holgadamente. Con 200, el rendimiento se estanca en unos 58 préstamos/s, y el p95 de POST /api/prestamos queda en 477–546 ms: **supera el umbral en una de las dos corridas**. | Capacidad documentada: una instancia en este equipo atiende 50 usuarios concurrentes con margen. Se probó *keepalive* en los dos Nginx y **no mejoró** (p95 de 131 a 209 ms con 50 usuarios): el límite es la CPU, no las conexiones, así que se revirtió. Para 200 usuarios se recomienda más CPU o réplicas del backend, y medir con JMeter en otra máquina. |
| R-02 | POST /api/prestamos es 2,5 veces más lento que GET /api/libros (40 frente a 16 ms con 50 usuarios). Todos los usuarios piden el mismo libro y el bloqueo pesimista (`SELECT … FOR UPDATE`, hallazgo H-01 de la Unidad 1) los atiende uno por uno. | Se acepta: es el costo de no prestar dos veces el mismo ejemplar. Este escenario es el peor caso (un solo libro), y en uso real los préstamos se reparten entre muchos libros. |
| R-03 | 0 % de errores en 11 000 peticiones, incluso con 200 usuarios: no hay *timeouts*, ni errores 500, ni préstamos duplicados. | Ninguna. Se mantiene el plan en el repositorio para repetirlo antes de cada versión. |

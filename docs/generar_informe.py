import sys
from reportlab.lib.pagesizes import A4
from reportlab.platypus import (BaseDocTemplate, PageTemplate, Frame, Paragraph, Spacer, Table, TableStyle,
                                Image, PageBreak, KeepTogether, NextPageTemplate, Preformatted)
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib import colors
from reportlab.lib.units import cm
from reportlab.lib.enums import TA_CENTER, TA_JUSTIFY
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.graphics.shapes import Drawing, Polygon, String
from PIL import Image as PILImage

ROOT = sys.argv[1]; OUT = sys.argv[2]
L = '/usr/share/fonts/truetype/liberation/'
pdfmetrics.registerFont(TTFont('Sans', L+'LiberationSans-Regular.ttf'))
pdfmetrics.registerFont(TTFont('Sans-B', L+'LiberationSans-Bold.ttf'))
pdfmetrics.registerFont(TTFont('Sans-I', L+'LiberationSans-Italic.ttf'))
pdfmetrics.registerFont(TTFont('Mono', '/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf'))
from reportlab.pdfbase.pdfmetrics import registerFontFamily
registerFontFamily('Sans', normal='Sans', bold='Sans-B', italic='Sans-I', boldItalic='Sans-B')

AZUL = colors.HexColor('#1e3a5f'); GRIS = colors.HexColor('#f1f5f9'); BORDE = colors.HexColor('#cbd5e1')
body = ParagraphStyle('b', fontName='Sans', fontSize=11, leading=14.5, alignment=TA_JUSTIFY, spaceAfter=6)
small = ParagraphStyle('s', parent=body, fontSize=9.5, leading=12, alignment=0, spaceAfter=0)
cell = ParagraphStyle('c', parent=small, fontSize=9.5, leading=11.5)
cellb = ParagraphStyle('cb', parent=cell, fontName='Sans-B', textColor=colors.white)
cap = ParagraphStyle('cap', parent=small, fontName='Sans-I', fontSize=9, textColor=colors.HexColor('#475569'), alignment=TA_CENTER, spaceBefore=2, spaceAfter=8)
h1 = ParagraphStyle('h1', fontName='Sans-B', fontSize=15, leading=19, textColor=AZUL, spaceBefore=4, spaceAfter=8)
h2 = ParagraphStyle('h2', fontName='Sans-B', fontSize=12, leading=15, textColor=AZUL, spaceBefore=8, spaceAfter=4)
code = ParagraphStyle('code', fontName='Mono', fontSize=7.6, leading=9.4, backColor=GRIS, borderPadding=5, leftIndent=5, rightIndent=5, spaceAfter=10)

P = lambda t, s=body: Paragraph(t, s)
W = A4[0] - 4*cm

def tabla(rows, widths, zebra=True, head=True):
    data = [[c if not isinstance(c, str) else Paragraph(c, cellb if (head and i == 0) else cell) for c in r] for i, r in enumerate(rows)]
    t = Table(data, colWidths=widths, repeatRows=1 if head else 0)
    st = [('GRID', (0,0), (-1,-1), 0.5, BORDE), ('VALIGN', (0,0), (-1,-1), 'MIDDLE'),
          ('TOPPADDING', (0,0), (-1,-1), 3), ('BOTTOMPADDING', (0,0), (-1,-1), 3)]
    if head: st.append(('BACKGROUND', (0,0), (-1,0), AZUL))
    if zebra:
        for i in range(1 if head else 0, len(rows)):
            if i % 2 == 0: st.append(('BACKGROUND', (0,i), (-1,i), GRIS))
    t.setStyle(TableStyle(st)); return t

def img(path, width, maxh=None):
    w, h = PILImage.open(path).size
    ww = width; hh = width * h / w
    if maxh and hh > maxh: hh = maxh; ww = maxh * w / h
    return Image(path, ww, hh)

def figura(path, width, texto, maxh=None):
    return KeepTogether([img(path, width, maxh), P(texto, cap)])

def pie(c, doc):
    c.saveState(); c.setFont('Sans', 8.5); c.setFillColor(colors.HexColor('#64748b'))
    c.drawString(2*cm, 1.2*cm, 'BiblioTech · Estrategia integral de pruebas del software · Producto Académico U1')
    c.drawRightString(A4[0]-2*cm, 1.2*cm, str(doc.page)); c.restoreState()

doc = BaseDocTemplate(OUT, pagesize=A4, leftMargin=2*cm, rightMargin=2*cm, topMargin=1.8*cm, bottomMargin=2*cm,
                      title='Informe · Estrategia integral de pruebas · BiblioTech', author='Fabrizzio Espinoza')
fr = Frame(2*cm, 2*cm, W, A4[1]-3.8*cm, id='f')
doc.addPageTemplates([PageTemplate('portada', [fr]), PageTemplate('normal', [fr], onPage=pie)])
S = []
C = lambda p: f'{ROOT}/docs/capturas/{p}'

# ---------------- PORTADA ----------------
cen = lambda t, size, font='Sans', color=colors.black, sp=6: Paragraph(t, ParagraphStyle('x', fontName=font, fontSize=size, leading=size*1.3, alignment=TA_CENTER, textColor=color, spaceAfter=sp))
S += [Spacer(1, 1.5*cm), cen('UNIVERSIDAD PERUANA UNIÓN', 18, 'Sans-B', AZUL),
      cen('Facultad de Ingeniería y Arquitectura', 13), cen('E.P. Ingeniería de Sistemas', 13, sp=40),
      cen('Pruebas y Despliegue del Software', 14, 'Sans-B', sp=4), cen('Producto Académico · Unidad 1', 12, sp=36),
      cen('Estrategia integral de pruebas del software', 22, 'Sans-B', AZUL, 8),
      cen('Sistema BiblioTech', 15, 'Sans-I', colors.HexColor('#475569'), 48)]
port = [['Integrante', 'Fabrizzio Espinoza'],
        ['Docente', 'Dayvis Víctor Farfan Gavancho'],
        ['Repositorio', '<font color="#1d4ed8">https://github.com/fabrizzio122/Bibliotech</font>'],
        ['Fecha', 'Noviembre de 2026']]
t = Table([[Paragraph(a, ParagraphStyle('pa', fontName='Sans-B', fontSize=11, leading=15)), Paragraph(b, ParagraphStyle('pb', fontName='Sans', fontSize=11, leading=15))] for a, b in port],
          colWidths=[3.5*cm, 9.5*cm])
t.setStyle(TableStyle([('LINEBELOW', (0,0), (-1,-1), 0.5, BORDE), ('VALIGN', (0,0), (-1,-1), 'TOP'), ('TOPPADDING', (0,0), (-1,-1), 6), ('BOTTOMPADDING', (0,0), (-1,-1), 6)]))
S += [t, Spacer(1, 1.2*cm), cen('Lima, Perú', 11, color=colors.HexColor('#475569')), NextPageTemplate('normal'), PageBreak()]

# ---------------- 1. ESTRATEGIA ----------------
S.append(P('1. Estrategia de pruebas', h1))
S.append(P('BiblioTech se construyó desde el modelo de datos de la Sesión 1 (se agregaron las columnas <b>isbn</b> y <b>dni</b>) y se completó con las reglas RN-01 a RN-04, cinco endpoints REST y dos pantallas Angular. '
           'Los casos CP01–CP06 de la Sesión 1 (datos 978001 · Programación Java · Juan Pérez · 5) se documentaron en Excel (docs/casos_prueba_RN01.xlsx) y luego se automatizaron con los mismos datos. '
           'La API funciona con PostgreSQL (perfil <i>postgres</i>, stack del curso) y las pruebas usan una base H2 aislada. En total se automatizaron <b>99 pruebas y 15 peticiones de API</b>, todas en verde.'))

def piramide():
    d = Drawing(W, 145)
    niveles = [  # (texto, n, color)
        ('Unitarias · JUnit 5, camino básico, Mockito, Angular', '66 pruebas (43 backend + 23 Angular)', '#1e3a5f'),
        ('Integración · WebMvc, SpringBoot, Newman', '13 pruebas + 15 requests', '#3b6ea5'),
        ('E2E · Cypress', '5 pruebas · 3 flujos', '#7aa6d6')]
    base_w, top_w, h, y0, cx = W*0.98, W*0.26, 46, 2, W/2
    for i, (t1, t2, col) in enumerate(niveles):
        yb, yt = y0 + i*h, y0 + (i+1)*h
        wb = base_w - (base_w-top_w) * (i/3); wt = base_w - (base_w-top_w) * ((i+1)/3)
        d.add(Polygon([cx-wb/2, yb, cx+wb/2, yb, cx+wt/2, yt-2, cx-wt/2, yt-2], fillColor=colors.HexColor(col), strokeColor=colors.white))
        fs = 10 if i < 2 else 9
        d.add(String(cx, yb+h/2+3, t1, fontName='Sans-B', fontSize=fs, fillColor=colors.white, textAnchor='middle'))
        d.add(String(cx, yb+h/2-11, t2, fontName='Sans', fontSize=fs-0.5, fillColor=colors.white, textAnchor='middle'))
    return d
S += [piramide(), P('Figura 1. Pirámide de pruebas de BiblioTech con la cantidad real de pruebas por nivel.', cap)]

S.append(P('<b>Por qué esta distribución.</b> Las reglas de negocio (unicidad de ISBN/DNI, ejemplares, estudiante ACTIVO, máximo 3 préstamos, devolución) se verifican casi por completo en la base. Allí cada prueba tarda milisegundos y señala el método exacto que falla, por eso concentra dos tercios del total. '
           'El nivel medio comprueba lo que la base no puede: el mapeo HTTP (códigos 200/201/400/404/409), la serialización JSON y la persistencia real en una base H2 de prueba. '
           'En la cima, Cypress solo recorre los tres flujos que un usuario realiza (registrar libro, registrar estudiante, prestar y devolver), porque son las pruebas más lentas y frágiles. '
           'Los datos E2E y de API se generan con ISBN y DNI únicos para que las pruebas sean repetibles.'))
S.append(tabla([
    ['Nivel', 'Herramienta', 'Mínimo', 'Logrado', 'Ubicación'],
    ['Unitarias RN-01/RN-02 (CP01–CP06 + Excel)', 'JUnit 5 · AAA', '5', '26', 'test/.../unitarias'],
    ['Camino básico', 'JUnit 5', '2 métodos', '2 métodos · 8 casos', 'CaminoBasicoPrestamoTest'],
    ['Dobles de prueba', 'Mockito', '4', '9', 'test/.../mockito'],
    ['Cobertura backend', 'JaCoCo', '80 %', '98,2 % líneas', 'target/site/jacoco'],
    ['Controlador', '@WebMvcTest + MockMvc', '2', '7', 'LibroControllerIT'],
    ['Integración', '@SpringBootTest', '2', '6', 'PrestamoFlujoIT, ...ConcurrenciaIT'],
    ['Angular', 'TestBed · HttpTestingController', '4', '23', 'frontend/src/app/**.spec.ts'],
    ['E2E', 'Cypress', '2 flujos', '3 flujos · 5 pruebas', 'e2e/'],
    ['API', 'Postman / Newman', '8 requests', '15 requests · 34 aserciones', 'postman/coleccion.json'],
], [4.3*cm, 3.9*cm, 1.8*cm, 3.3*cm, 3.7*cm]))
S.append(P('Tabla 1. Mínimos exigidos frente a lo implementado.', cap))
S.append(PageBreak())

# ---------------- 2. CAMINO BÁSICO ----------------
S.append(P('2. Método del camino básico', h1))
S.append(P('Se numeraron las sentencias de <b>PrestamoService</b>. Cada condición <i>if</i> es un nodo predicado y todas las salidas (excepciones y retorno) convergen en el nodo final F. '
           'La búsqueda del estudiante usa <i>findById(...).filter(estaActivo)</i>, de modo que D3 evalúa en una sola condición si existe y está ACTIVO, como lo pide RN-03.'))
S.append(P('2.1 registrarPrestamo() · RN-03', h2))
cod1 = '''public Prestamo registrarPrestamo(Long estudianteId, Long libroId) {
  Libro libro = libroRepository.buscarParaPrestamo(libroId).orElse(null);       // 1
  if (libro == null)                                                              // 2  D1
      throw new RecursoNoEncontradoException("El libro no existe");               // 3
  if (libro.getEjemplaresDisponibles() <= 0)                                      // 4  D2
      throw new ReglaNegocioException("El libro no tiene ejemplares disponibles");// 5
  Estudiante est = estudianteRepository.findById(estudianteId)
                       .filter(Estudiante::estaActivo).orElse(null);              // 6
  if (est == null)                                                                // 7  D3
      throw new ReglaNegocioException("El estudiante no existe o no está ACTIVO");// 8
  long activos = prestamoRepository.countByEstudianteIdAndEstado(id, ACTIVO);     // 9
  if (activos >= 3)                                                               // 10 D4
      throw new ReglaNegocioException("El estudiante ya tiene 3 préstamos activos");// 11
  libro.prestarEjemplar(); libroRepository.save(libro);                           // 12
  return prestamoRepository.save(new Prestamo(est, libro, LocalDate.now()));      // 13
}'''
S.append(Preformatted(cod1, code))
g1 = img(f'{ROOT}/docs/grafo_registrarPrestamo.png', 6.2*cm, maxh=10.2*cm)
calc1 = [P('<b>Complejidad ciclomática</b>', small), Spacer(1, 4),
         tabla([['Fórmula', 'Cálculo'], ['A − N + 2', '17 − 14 + 2 = <b>5</b>'], ['P + 1', '4 predicados + 1 = <b>5</b>'], ['Regiones', '4 internas + 1 externa = <b>5</b>']], [2.6*cm, 5.6*cm]),
         Spacer(1, 8), P('Nodos azules: decisiones D1–D4. Rojos: rechazos. Verde: préstamo registrado.', small)]
t = Table([[g1, calc1]], colWidths=[7*cm, W-7*cm]); t.setStyle(TableStyle([('VALIGN', (0,0), (-1,-1), 'MIDDLE')]))
S += [t, P('Figura 2. Grafo de flujo de registrarPrestamo() (docs/grafo_registrarPrestamo.png).', cap)]
S.append(KeepTogether([tabla([
    ['Camino', 'Secuencia de nodos', 'Datos de entrada', 'Resultado esperado', 'Caso JUnit'],
    ['C1', '1-2-3-F', 'Libro inexistente', '404 · "El libro no existe"', 'c1_libroNoExiste'],
    ['C2', '1-2-4-5-F', 'Libro con 0 ejemplares', '400 · sin ejemplares', 'c2_sinEjemplares'],
    ['C3', '1-2-4-6-7-8-F', 'Estudiante INACTIVO', '400 · no está ACTIVO', 'c3_estudianteInactivo'],
    ['C4', '1-2-4-6-7-9-10-11-F', 'Ya tiene 3 activos', '400 · 3 préstamos activos', 'c4_tresPrestamosActivos'],
    ['C5', '1-2-4-6-7-9-10-12-13-F', '2 ejemplares, ACTIVO, 2 préstamos', 'Préstamo ACTIVO; queda 1 ejemplar', 'c5_prestamoExitoso'],
], [1.4*cm, 3.6*cm, 3.6*cm, 4*cm, 4.4*cm]), P('Tabla 2. Caminos independientes y casos de prueba de registrarPrestamo().', cap)]))

S.append(P('2.2 devolverLibro() · RN-04', h2))
S.append(P('A partir de la regla se identificaron dos decisiones: <b>D1</b> ¿el préstamo existe? y <b>D2</b> ¿el préstamo está ACTIVO? (un préstamo DEVUELTO no se puede devolver otra vez).'))
cod2 = '''public Prestamo devolverLibro(Long prestamoId) {
  Prestamo prestamo = prestamoRepository.findById(prestamoId).orElse(null);   // 1
  if (prestamo == null)                                                        // 2 D1
      throw new RecursoNoEncontradoException("El préstamo no existe");         // 3
  if (prestamo.getEstado() != EstadoPrestamo.ACTIVO)                           // 4 D2
      throw new ReglaNegocioException("El préstamo ya fue devuelto");          // 5
  Libro libro = prestamo.getLibro(); libro.devolverEjemplar();                 // 6
  libroRepository.save(libro); prestamo.setEstado(EstadoPrestamo.DEVUELTO);
  return prestamoRepository.save(prestamo);                                    // 7
}'''
g2 = img(f'{ROOT}/docs/grafo_devolverLibro.png', 4.6*cm, maxh=5.6*cm)
right = [Preformatted(cod2, ParagraphStyle('c2', parent=code, fontSize=6.9, leading=8.6)),
         tabla([['Fórmula', 'Cálculo'], ['A − N + 2', '9 − 8 + 2 = <b>3</b>'], ['P + 1', '2 predicados + 1 = <b>3</b>']], [2.6*cm, 5*cm], zebra=False)]
t = Table([[g2, right]], colWidths=[5*cm, W-5*cm]); t.setStyle(TableStyle([('VALIGN', (0,0), (-1,-1), 'MIDDLE')]))
S += [t, P('Figura 3. Código numerado y grafo de flujo de devolverLibro().', cap)]
S.append(KeepTogether([tabla([
    ['Camino', 'Secuencia', 'Datos de entrada', 'Resultado esperado', 'Caso JUnit'],
    ['C1', '1-2-3-F', 'Préstamo inexistente', '404 · "El préstamo no existe"', 'c1_prestamoNoExiste'],
    ['C2', '1-2-4-5-F', 'Préstamo DEVUELTO', '400 · "ya fue devuelto"', 'c2_prestamoYaDevuelto'],
    ['C3', '1-2-4-6-7-F', 'Préstamo ACTIVO, libro con 0', 'DEVUELTO; libro con 1 ejemplar', 'c3_devolucionExitosa'],
], [1.4*cm, 2.6*cm, 4.2*cm, 4.6*cm, 4.2*cm]), P('Tabla 3. Caminos independientes de devolverLibro(). Los 8 casos pasan (ver Figura 4).', cap)]))
S.append(PageBreak())

# ---------------- 3. RESULTADOS ----------------
S.append(P('3. Resultados por nivel', h1))
S.append(tabla([
    ['Nivel', 'Cantidad', 'Herramienta / comando', 'Resultado', 'Evidencia'],
    ['Unitarias (RN-01, RN-02)', '26', 'JUnit 5 · mvn test', '26 / 26', 'Figura 4'],
    ['Camino básico', '8', 'JUnit 5 · mvn test', '8 / 8', 'Figura 4'],
    ['Mockito', '9', 'Mockito · mvn test', '9 / 9', 'Figura 4'],
    ['Controlador', '7', '@WebMvcTest · mvn verify', '7 / 7', 'Figura 4'],
    ['Integración', '6', '@SpringBootTest · mvn verify', '6 / 6', 'Figura 4'],
    ['Cobertura backend', '—', 'JaCoCo · mvn verify', '98,2 % líneas · 96 % ramas', 'Figuras 8 y 9'],
    ['Angular', '23', 'ng test --watch=false --code-coverage', '23 / 23 · 98,8 % líneas', 'Figura 5'],
    ['E2E', '5 (3 flujos)', 'npx cypress run', '5 / 5', 'Figuras 6 y 7'],
    ['API', '15 requests', 'newman run postman/coleccion.json', '34 / 34 aserciones', 'Figura 7'],
], [3.6*cm, 2*cm, 5.3*cm, 3.8*cm, 2.3*cm]))
S.append(P('Tabla 4. Resumen de ejecución (28/11/2026). Todos los comandos son los que el docente ejecutará.', cap))
S.append(figura(C('mvn_verify.png'), W*0.9, 'Figura 4. mvn verify: 43 pruebas con Surefire (unitarias, camino básico, Mockito) y 13 con Failsafe (integración), umbral JaCoCo cumplido.'))
S.append(figura(C('ng_test.png'), W*0.62, 'Figura 5. ng test: 23 pruebas Angular (TestBed y HttpTestingController) en verde, con cobertura.'))
S.append(P('<b>Detalle de las pruebas Angular.</b> <i>LibrosComponent</i> (6): lista de libros, ISBN obligatorio sin enviar POST, ejemplares negativos, borde de 0 ejemplares, mensaje 409 y validador de espacios. '
           '<i>PrestamosComponent</i> (8): préstamo exitoso, rechazo RN-03, devolución, 404, validación y registro de estudiante. '
           '<i>LibroService</i> (3) y <i>PrestamoService</i> (5) verifican método, URL y cuerpo con HttpTestingController (GET, POST y PUT).'))
S.append(figura(C('cypress_run.png'), W*0.8, 'Figura 6. npx cypress run: los 3 flujos E2E pasan contra la aplicación levantada (backend :8080, Angular :4200).'))
cy = f'{ROOT}/docs/evidencias/cypress/flujo3_prestar_libro.cy.js/flujo3-prestamo-sin-ejemplares.png'
t = Table([[img(cy, 8*cm, maxh=7.6*cm), img(C('newman_resumen.png'), W-9.4*cm)]], colWidths=[9.2*cm, W-9.2*cm])
t.setStyle(TableStyle([('VALIGN', (0,0), (-1,-1), 'MIDDLE')]))
S += [t, P('Figura 7. Izquierda: captura de Cypress del Flujo 3. El libro bajó a 0 ejemplares (NO DISPONIBLE) y un segundo préstamo se rechaza con el mensaje de RN-03. Derecha: resumen de Newman, 15 requests y 34 aserciones sin fallos.', cap)]
S.append(P('La colección Postman cubre libros (5 requests), estudiantes (3) y préstamos (7), incluidos los casos de error 400, 404 y 409. '
           'Cada request comprueba el código de estado y el cuerpo, por ejemplo el campo <i>mensaje</i>, el estado ACTIVO/DEVUELTO y los ejemplares. '
           'Las variables (ISBN, DNI, ids) se generan y encadenan entre requests, así que la colección se puede ejecutar varias veces sobre la misma base.'))

# ---------------- 4. COBERTURA ----------------
S.append(P('4. Cobertura', h1))
S.append(figura(C('jacoco_paquetes.png'), W*0.85, 'Figura 8. Reporte JaCoCo por paquete: 98 % de instrucciones y 96 % de ramas. El umbral de 80 % de líneas está configurado como regla en el pom.xml (jacoco:check).'))
S.append(figura(C('jacoco_service.png'), W*0.85, 'Figura 9. Reporte JaCoCo por clase del paquete service: las reglas de negocio tienen 100 % de instrucciones y ramas.'))
S.append(P('<b>Clases con menor cobertura y qué se hizo.</b>'))
S.append(tabla([
    ['Clase', 'Cobertura', 'Qué no se cubre', 'Acción'],
    ['model.Prestamo', '83 % líneas', 'setFechaPrestamo, setEstudiante y setLibro: solo los usa JPA, la lógica nunca los llama', 'Se aceptan sin cubrir: no tienen lógica y probarlos no reduce riesgo.'],
    ['model.Libro', '3/4 ramas', 'getEstado() con ejemplares nulo', 'LibroValidador impide guardar ejemplares nulos (prueba "Ejemplares nulos se rechazan").'],
    ['controller.PrestamoController', '3/4 ramas', 'POST con estudianteId presente y libroId nulo', 'Se cubrió el cuerpo vacío {} (400). La combinación restante queda como mejora.'],
    ['exception.ManejadorErrores', '100 %', 'Antes faltaba el caso de JSON mal formado', 'Se agregó registrar_jsonInvalido_400 en @WebMvcTest.'],
    ['service.*Service', '100 %', 'Antes faltaban listar() y buscarPorId() inexistente', 'Se agregaron casos en RegistroServiciosTest y GET /api/libros/{id} (200 y 404).'],
], [3.6*cm, 2.1*cm, 5.6*cm, 5.7*cm]))
S.append(P('Tabla 5. Análisis de lo no cubierto. Se excluyeron del reporte BibliotechApplication (solo arranca Spring) y el paquete config (CORS y datos de demostración).', cap))
S.append(P('En el frontend la cobertura de Istanbul es de 98,8 % de líneas y 93,3 % de ramas. La única rama sin cubrir es la de <i>mensajeDeError</i> cuando el servidor no responde, y una función de AppComponent sin lógica.'))

# ---------------- 5. HALLAZGOS ----------------
S.append(PageBreak())
S.append(P('5. Hallazgos', h1))
S.append(P('H-01 · Un mismo ejemplar se podía prestar varias veces a la vez (defecto corregido)', h2))
S.append(P('<b>Cómo se detectó.</b> Las pruebas de camino básico y Mockito pasaban, pero ejecutan una solicitud a la vez. Se escribió la prueba de integración <i>PrestamoConcurrenciaIT</i>: un libro con <b>1 ejemplar</b> y 8 estudiantes ACTIVOS que solicitan el préstamo al mismo tiempo (8 hilos liberados con un CountDownLatch). '
           'Lo esperado era 1 préstamo aprobado y 7 rechazados. <b>Se aprobaron los 8</b>.'))
S.append(figura(C('h01_antes.png'), W, 'Figura 10. Antes de la corrección: se esperaba 1 préstamo aprobado y se aprobaron 8.'))
S.append(P('<b>Causa.</b> Las 8 transacciones leen <i>ejemplaresDisponibles = 1</i> antes de que alguna guarde el cambio. Todas pasan D2 y todas escriben 0. Es una "actualización perdida": el sistema registra 8 préstamos de un libro que tiene un solo ejemplar físico, y se incumple RN-03.'))
S.append(P('<b>Corrección.</b> Se agregó a <i>LibroRepository</i> el método <i>buscarParaPrestamo</i> con <i>@Lock(PESSIMISTIC_WRITE)</i>, que genera un SELECT ... FOR UPDATE. <i>registrarPrestamo()</i> lo usa en el nodo 1, así que la segunda transacción espera a que la primera termine y luego ve 0 ejemplares. '
           'El grafo no cambia (V(G) sigue siendo 5) y en las pruebas Mockito solo se actualizó el método simulado. La prueba queda en la suite como prueba de regresión.'))
S.append(figura(C('h01_despues.png'), W, 'Figura 11. Después de la corrección: la prueba de concurrencia pasa (1 préstamo aprobado y 0 ejemplares).'))
S.append(P('<b>Riesgo residual.</b> D4 (máximo 3 préstamos) cuenta los préstamos del estudiante sin bloquearlo. Si un mismo estudiante envía varias solicitudes simultáneas por libros distintos, podría superar el límite. '
           'Se propone bloquear también la fila del estudiante (la misma técnica) y agregar la prueba de concurrencia equivalente.'))
doc.build(S)

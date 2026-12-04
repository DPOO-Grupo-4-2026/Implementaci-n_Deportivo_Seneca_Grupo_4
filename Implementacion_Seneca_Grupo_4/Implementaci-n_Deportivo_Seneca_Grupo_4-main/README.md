# CLUB DEPORTIVO SÉNECA - GRUPO 4

Proyectos 1, 2 y 3 de DPOO (ISIS 1226) sobre el caso del Club Deportivo Séneca. Todo el código está en el proyecto de Eclipse `ClubDeportivoSeneca`. Los documentos de cada entrega están en `Documentos/P1` y `Documentos/P2`; los del Proyecto 3 irán en `Documentos/P3` (todavía no se han creado).

## CÓMO CORRERLO

1. En Eclipse: File > Import > General > Existing Projects into Workspace, y escoger la carpeta `ClubDeportivoSeneca`.
2. Interfaz gráfica (P3): clic derecho en `gui/VentanaPrincipal.java` > Run As > Java Application.
3. Consolas (P2): `interfaz/AplicacionSocio`, `interfaz/AplicacionEmpleado` e `interfaz/AplicacionAdministrador`.
4. Pruebas (JUnit 5): clic derecho en la carpeta `test` > Run As > JUnit Test. Incluye `CorreccionesTorneoTest` y `PruebasIntegralesTest` (autenticación, torneos, persistencia, reinicio y datos de las gráficas).

Usuarios de prueba (el botón "Usuarios de ejemplo" del login solo muestra esta lista, no inicia sesión):

| Rol | Login / clave | Pantalla |
|---|---|---|
| Administradora | `admin / admin123` | `PanelAdministrador` |
| Socio | `sofia / sofia123` | `PanelSocio` |
| Entrenador | `ent1 / ent123` | `PanelEmpleado` (con entrenamientos) |
| Fisioterapeuta | `fis1 / fis123` | `PanelEmpleado` |
| Invitado estudiante | `est1 / est123` | `PanelInvitado` |
| Invitado externo | `ext1 / ext123` | `PanelInvitado` |

Qué puede hacer cada rol en torneos: el socio juega torneos de conjunto e individuales; el invitado (estudiante o externo) juega torneos individuales y usa sus bonos en la tienda y la cafetería; el empleado (entrenador o fisioterapeuta) solo puede inscribirse y retirarse de torneos individuales, y no puede jugar un día en que esté de turno. Las operaciones de torneos de los tres roles están en `gui/AccionesTorneos`.

Datos de prueba para las gráficas: el login ya no tiene botones de reinicio. Entre como administrador y, en la sección "Datos del club", oprima "Cargar datos de prueba" (carga `datos/club_pruebas.txt`, con dos meses de partidos, ventas, reservas y entrenamientos) o "Volver al club de ejemplo" (carga `datos/club_ejemplo.txt`). Al reiniciar se pierde lo que se había hecho y la sesión vuelve al login. El archivo de pruebas lo arma `pruebas/GeneradorDatosPrueba` usando los mismos métodos del club, así que los datos cumplen las reglas.

## QUÉ HAY EN CADA PAQUETE

Todos los paquetes empiezan por `uniandes.dpoo.proyecto1`.

| Paquete | Qué tiene |
|---|---|
| `administracion` | `Club`, que es el objeto raíz, y `GeneradorReportes`, que hace las consultas de los reportes y de las gráficas |
| `usuarios` | Socio, administrador, entrenador, fisioterapeuta e invitado |
| `conjunto`, `competencias`, `individuales`, `entrenamiento`, `tienda` | El dominio del P1 |
| `torneos` | Torneos internos (P2) |
| `persistencia` | Lectura y escritura de `datos/club.txt` y `datos/torneos.txt` |
| `interfaz` | Las consolas (P1 y P2) |
| `gui` | La interfaz gráfica (P3): ventana, login, paneles por rol y gráficas |
| `pruebas` | El generador de datos de prueba |

La regla que se sigue en todo el proyecto es que la interfaz pide y muestra, y el dominio decide. Si un panel necesita calcular algo, el cálculo va en `Club` o en `GeneradorReportes` y el panel solo lo llama. Así la consola y la ventana usan la misma lógica.

## CÓMO LLEGA UN BOTÓN AL DOMINIO (EJEMPLO: EL PASTEL)

1. El usuario cambia el equipo en el filtro de la gráfica de resultados.
2. `PanelGrafica` es el listener del combo (patrón Observer de Swing). En `actionPerformed` llama a `actualizar()`.
3. `actualizar()` borra la gráfica que había y llama a `crearGrafica()`, que cada gráfica implementa a su manera.
4. `PanelGraficaResultados.crearGrafica()` le pide a `GeneradorReportes.contarResultadosDeEquipo(equipo, tipo)` el conteo de victorias, derrotas y empates.
5. El panel pasa ese mapa a un `DefaultPieDataset` y JFreeChart dibuja el pastel.

JFreeChart solo se usa dentro de `gui/graficas`. La lógica devuelve mapas y listas normales y no sabe nada de la librería. La cuarta gráfica, `MapaOcupacion`, está dibujada a mano con Java2D.

## CÓMO TRABAJAR SIN DAÑARLE NADA A LOS DEMÁS

La rama `main` siempre tiene que compilar y correr. Para hacer un cambio o probar otro diseño, cada uno trabaja en su propia rama:

```
git checkout main
git pull
git checkout -b nombre-de-la-rama
(hacer cambios y commits)
git push -u origin nombre-de-la-rama
```

Después se abre un Pull Request en GitHub, otro del grupo lo revisa y se une a `main`. Si el diseño no convence, la rama se deja y `main` no cambia.

Commits pequeños y con un mensaje que diga qué se hizo, por ejemplo "Pantalla para inscribirse a un torneo". No se suben `bin/` ni `datos/club.txt`, y eso ya lo controla el `.gitignore`.

## LO QUE YA ESTÁ HECHO EN EL P3

- Pantallas de torneos para socios, empleados (solo individuales), invitados y administrador.
- La ventana carga y guarda `datos/torneos.txt`.
- Los invitados entran con su propio panel (`PanelInvitado`).
- Las cuatro gráficas (pastel, barras, líneas y mapa de ocupación).
- Reiniciar el club solo lo puede hacer el administrador.
- En las compras desde la ventana se pueden usar los bonos de torneo.

## LO QUE FALTA

| # | Qué | Dónde | Responsable |
|---|---|---|---|
| 1 | Sacar de los paneles la lógica que quedó ahí y pasarla a `GeneradorReportes` o `Club` | `PanelEmpleado.registrarEstadisticas` (escoge la estadística por el nombre del deporte), `PanelEmpleado.registrarAsistencia`, `PanelSocio.programarPractica`, `PanelSocio.registrarResultadoPractica` (`verConvocatorias` ya usa `GeneradorReportes`) | |
| 2 | Bocetos a mano del diseño preliminar de la interfaz, para el documento | `Documentos/P3` | |
| 3 | Probar a mano, con la ventana abierta, todas las pantallas de cada rol y las cuatro gráficas | | |
| 4 | Documento del P3: tres diagramas de clases, diagramas de secuencia, decisiones de diseño y anexo de IA | `Documentos/P3` | |
| 5 | Cambiar `lib/jfreechart-1.5.6.jar` por el oficial de Maven Central (misma versión y mismo nombre) | `lib` | |
| 6 | Guion de la sustentación (máximo 6 minutos) | | |

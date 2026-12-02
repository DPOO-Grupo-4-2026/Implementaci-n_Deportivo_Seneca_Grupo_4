# CLUB DEPORTIVO SÉNECA - GRUPO 4

Proyectos 1, 2 y 3 de DPOO (ISIS 1226) sobre el caso del Club Deportivo Séneca. Todo el código está en el proyecto de Eclipse `ClubDeportivoSeneca`. Los documentos de cada entrega están en `Documentos/P1` y `Documentos/P2`.

## CÓMO CORRERLO

1. En Eclipse: File > Import > General > Existing Projects into Workspace, y escoger la carpeta `ClubDeportivoSeneca`.
2. Interfaz gráfica (P3): clic derecho en `gui/VentanaPrincipal.java` > Run As > Java Application.
3. Consolas (P2): `interfaz/AplicacionSocio`, `interfaz/AplicacionEmpleado` e `interfaz/AplicacionAdministrador`.
4. Pruebas (P2): clic derecho en la carpeta `test` > Run As > JUnit Test.

Usuarios de prueba: `admin / admin123`, `sofia / sofia123`, `ent1 / ent123`, `fis1 / fis123`.

Para que las gráficas muestren algo, en el login hay que oprimir "Cargar datos de prueba". Ese botón carga `datos/club_pruebas.txt`, que tiene dos meses de partidos, ventas, reservas y entrenamientos. Ese archivo lo arma `pruebas/GeneradorDatosPrueba` usando los mismos métodos del club, así que los datos cumplen las reglas.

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

## LO QUE FALTA

| # | Qué | Dónde | Responsable |
|---|---|---|---|
| 1 | Pantallas de torneos internos (crear, inscribirse, ver cuadro y premios) | `gui`, usando lo que ya hace `interfaz/OpcionesTorneos` | |
| 2 | Que la ventana cargue y guarde `datos/torneos.txt` igual que `AplicacionClub` | `VentanaPrincipal` (cargar y `guardarClub`) | |
| 3 | Que un invitado pueda entrar. Hoy la ventana lo trata como empleado y se cae | `VentanaPrincipal.iniciarSesion` | |
| 4 | Sacar de los paneles la lógica que quedó ahí y pasarla a `GeneradorReportes` o `Club` | `PanelEmpleado.registrarEstadisticas` (escoge la estadística por el nombre del deporte), `PanelEmpleado.registrarAsistencia`, `PanelSocio.programarPractica`, `PanelSocio.registrarResultadoPractica`, `PanelSocio.verConvocatorias` (ya existe `GeneradorReportes.convocatoriasDeJugador`) | |
| 5 | Bocetos a mano del diseño preliminar de la interfaz, para el documento | `Documentos/P3` | |
| 6 | Probar a mano comprar, reservar e inscribirse desde la ventana | | |
| 7 | Documento del P3: diagrama de clases completo (sección 9) y anexo de IA | `Documentos/P3` | |
| 8 | Cambiar `lib/jfreechart-1.5.6.jar` por el oficial de Maven Central (misma versión y mismo nombre) | `lib` | |
| 9 | Guion de la sustentación (máximo 6 minutos) | | |

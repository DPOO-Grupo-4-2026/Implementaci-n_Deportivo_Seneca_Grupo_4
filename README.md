# CLUB DEPORTIVO SÉNECA - PROYECTO 2

## IMPORTAR Y EJECUTAR EN ECLIPSE

1. Descomprimir la entrega conservando `Proyecto 2/Entrega única/`.
2. En Eclipse: **File > Import > General > Existing Projects into Workspace**. Seleccionar `ClubDeportivoSeneca`, que contiene `.project` y `.classpath`.
3. Requiere JDK 17 o superior.
4. La carpeta `test` usa **JUnit 5**. Si Eclipse no resuelve su contenedor: Project > Properties > Java Build Path > Libraries > Add Library > JUnit > JUnit 5.
5. Ejecutar una clase principal con **Run As > Java Application**. En Run Configurations > Arguments > Working directory, usar la carpeta `ClubDeportivoSeneca`.

## LOS TRES PROGRAMAS

- `uniandes.dpoo.proyecto1.interfaz.AplicacionSocio`: socios, jugadores e invitados.
- `uniandes.dpoo.proyecto1.interfaz.AplicacionEmpleado`: entrenadores y fisioterapeutas.
- `uniandes.dpoo.proyecto1.interfaz.AplicacionAdministrador`: administrador.

Ejecutar una aplicación a la vez y salir antes de abrir otra para cargar los cambios guardados.

## USUARIOS DE EJEMPLO

| Rol | Usuario | Clave |
| --- | --- | --- |
| Administrador | admin | admin123 |
| Socia | sofia | sofia123 |
| Socio/jugador | andres | andres123 |
| Entrenador | ent1 | ent123 |
| Fisioterapeuta | fis1 | fis123 |

## ARCHIVOS DE DATOS

- `datos/club_ejemplo.txt`: datos iniciales incluidos.
- `datos/club.txt`: se crea y actualiza al cerrar sesión o salir.
- `datos/torneos.txt`: se crea y actualiza al cerrar sesión o salir; guarda torneos y bonos.

Primero se carga el club y luego sus torneos. La entrega no incluye `bin`, `datos/club.txt` ni `datos/torneos.txt`.

**Volver a empezar con el club de ejemplo** solo aparece en la aplicación del administrador y reemplaza los cambios guardados.

## PROBAR UN TORNEO AHORA

1. Entrar por AplicacionAdministrador con admin/admin123.
2. Torneos internos > Crear un torneo > Individual > Recreativo.
3. Dar un nombre nuevo. En fecha del torneo pulsar Enter para hoy; indicar 2 cupos y pulsar Enter en fecha límite preferencial. Elegir bono 15 %, Tenis, Intermedio y Sencillos.
4. Cerrar sesión y salir.
5. Abrir AplicacionSocio. Entrar como andres, elegir Torneos internos > Inscribirme a un torneo y seleccionar el creado. Cerrar sesión.
6. Entrar como sofia y repetir la inscripción. Cerrar sesión y salir. Su perfil se crea cuando hace falta.
7. Abrir AplicacionAdministrador: Torneos internos > Iniciar un torneo. Seleccionar el torneo.
8. Registrar el resultado de un encuentro > seleccionar torneo, final y ganador. El programa muestra campeón y premio.
9. Consultar el historial, cerrar y salir. Volver a abrir y consultar el historial: debe conservarse el campeón, los participantes y el premio.

## PRUEBAS JUNIT

Ejecutar `test/uniandes/dpoo/proyecto1/CorreccionesTorneoTest.java` con Run As > JUnit Test. Usar la carpeta del proyecto como directorio de trabajo.

Hay **12 pruebas de regresión**: 4 rechazos por perfil/usuario inactivo en pareja o equipo, 2 inscripciones activas, 4 rechazos por fechas pasadas y 2 creaciones válidas de hoy. Pasaron las 12.

También se verificaron los tres main, el filtro de empleados, el torneo completo y la persistencia mediante recorridos reales de consola. Esas verificaciones no se cuentan como pruebas JUnit.

Estas 12 pruebas no cubren todos los requerimientos del Proyecto 1 ni todas las historias nuevas: todavía no satisfacen por sí solas el criterio de una prueba de integración por cada requerimiento funcional.

## DOCUMENTO Y DIAGRAMAS

`Documentos/Documento_de_Analisis_y_Diseno_P2_Grupo4.docx` contiene la primera versión del documento. `Diagramas/` contiene seis fuentes PlantUML y sus PNG.

Quedan los avisos solicitados para completar el banco oficial de la mini-competencia y la colección completa de prompts. RN-35 ya existía para jugadores inactivos; se reutiliza y no se introduce RN-53.

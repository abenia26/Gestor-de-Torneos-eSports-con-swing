# TourneyManager · Gestor de torneos de eSports
Trabajo Nº2 · Desarrollo de Interfaces · 2º DAM · Izquierdo FP

## 1. Temática y autores
- Temática: TourneyManager
- Héctor Abenia Cámara — abenia26
- Sergio Sarasa — sergioyaraya
- Enlace al programa: https://github.com/abenia26/Gestor-de-Torneos-eSports-con-swing/releases/tag/v1.0

## 2. Capturas de la aplicación
![Ventana principal en tema claro](capturas/principal-claro.png)
![Ventana principal en tema oscuro](capturas/principal-oscuro.png)
![Torneos futuros y pasados](capturas/torneos.png)
![Inscripciones de torneos con nombre del torneo, equipos que han participado y su posicion en el torneo](capturas/inscripciones.png)
![Dar de alta a un equipo eligiendo su nombre, año de creación o logo entre otras](capturas/dialogo-equipo.png)
![Dar de alta a un jugador completando su nick, nombre, rol y edad](capturas/dialogo-jugador.png)
![Nombre de los juegos y roles que pueden tener los jugadores de cada equipo](capturas/catalogos.png)
![Ranking de los equipos con su nombre, posicion, puntos y rúbrica sobre como funciona la puntuación](capturas/ranking.png)

## 3. Requisitos del sistema
- Instalador: Windows 10/11 de 64 bits. No podemos confirmar si es necesario o no tener Java ya que no hemos podido corroborarlo, a pesar de ello el propio programa lo lleva dentro.
- JAR: Un sistema con Java 21.
- 116MB de espacio.

## 4. Instalación paso a paso
### Con el instalador
1. Descargar TourneyManager-1.0.0-setup.exe de la Release (enlace en el apartado 1) y abrirlo.
2. En el aviso de SmartScreen, hacer click en "Más información" > "Ejecutar de todas formas".
![Aviso de Smartscreen](capturas/smartscreen.png)
3. Elegir la carpeta en la que se instala el programa > Siguiente.
![Elegir carpeta](capturas/instalar.png)
4. Seguir dando a Siguiente, pulsar Instalar y al final Finalizar.
![Última pantalla](capturas/instalar2.png)
5. Abrirlo desde el menú Inicio.
![Menú Inicio](capturas/menu-inicio.png)
![Aplicación abierta](capturas/app-instalada.png)
### Con el JAR
1. Comprobar que hay Java 21 con "java -version".
2. Descargar TourneyManager-1.0.jar y abrirlo con doble clic o con "java -jar TourneyManager-1.0.jar". Funciona sin la carpeta lib.
![Aplicación abierta con el JAR](capturas/jar.png)

## 5. Uso rápido
1.- Abrir: menú Inicio > TourneyManager, o doble clic en el .jar. La primera vez la BD ya trae datos de prueba (8 equipos, 6 torneos).
2.- Crear un equipo: pestaña Equipos > "Nuevo equipo". Nombre y ciudad obligatorios, año de fundación y logo opcional. Guardar.
3.- Añadir jugadores: seleccionar el equipo > abajo "Añadir". Nick, nombre, edad y rol. Máximo 7 por equipo.
4.- Editar o borrar: botones Editar/Eliminar, doble clic o clic derecho. Al borrar pide confirmación.
5.- Buscar: escribir en "Buscar"; la tabla se filtra mientras escribes. Hay uno en cada pestaña.
6.- Crear un torneo: pestaña Torneos > "Nuevo". Colores de la tabla: gris si ya pasó, naranja si es en los próximos 7 días, verde si es más adelante.
7.- Inscribir un equipo: pestaña Inscripciones > "Inscribir equipo". Se elige equipo y torneo, máximo 16 equipos por torneo.
8.- Apuntar el resultado: "Editar posición" cuando el torneo ha terminado. 1º, 2º y 3º salen en oro, plata y bronce.
9.- Ranking: Ver > Ranking global. Puntos: 10, 6, 4 y 1.
10.- Catálogos: Edición > Catálogos, para añadir, renombrar o borrar juegos y roles.
11.- Tema: Ver > Tema > Claro/Oscuro, sin reiniciar.
12. Clasificación: pestaña Torneos > seleccionar un torneo > "Clasificación".
13. Exportar: Archivo > Exportar CSV guarda la tabla de la pestaña abierta.
14. Atajos: Ctrl+N nuevo, Ctrl+E editar, Supr eliminar, Ctrl+S exportar, Ctrl+Q salir.

## 6. Configuración y administración
1.-Encontrarás la base de datos en "C:\Users\<usuario>\.tourneymanager\tourneymanager.db" Es un solo archivo SQLite. La crea el programa la primera vez que se abre, tanto con el instalador como con el JAR. No se guarda junto al programa.
2.-Copia de seguridad: cerrar la aplicación y copiar tourneymanager.db a otro sitio (USB, nube...).
3. Restaurar: cerrar la aplicación y poner la copia en esa carpeta con el mismo nombre, sustituyendo la actual.
4.-Empezar de cero: cerrar la aplicación y borrar el .db. Al volver a abrirla se crea otra vez con los datos de prueba: DatabaseManager los mete si las tablas están vacías.
5.-Desinstalar:
- ![Desde Configuración > Aplicaciones > TourneyManager > Desinstalar](capturas/aplicaciones.png) 
  ![](capturas/desinstalar.png)
  -No se borra al desinstalarla, sino que se necesita borrar a mano la carpeta .tourneymanager

## 7. Métodos de empaquetado
| Método |        Qué es |                                   Ventajas |                          Inconvenientes |            Cuándo usarlo |
| JAR normal | Lo genera NetBeans, con las librerías aparte | No hay que configurar nada | Necesita la carpeta lib y Java | Mientras programamos |
| JAR con dependencias | Un solo archivo de unos 13 MB con todo dentro | No se instala | Necesita Java 21 y no crea accesos | Si ya se tiene Java |
| App-image (jpackage) | Carpeta de unos 113 MB con Java dentro | No necesita Java ni instalarse | Son muchos archivos y no crea accesos | Como versión portable |
| Instalador (Inno Setup) | Descarga de unos 34 MB que instala la app-image | No necesita Java, crea accesos y desinstalador | Solo Windows, y sale SmartScreen porque no está firmado | Para un usuario normal de Windows |

## 8. Estructura del árbol
C:\USERS\<usuario>\DOCUMENTS\NETBEANSPROJECTS\TOURNEYMANAGER\DIST\JPACKAGE\TOURNEYMANAGER
|   TourneyManager.exe
|   
+---app
|       .jpackage.xml
|       TourneyManager-1.0.jar
|       TourneyManager.cfg
|       
\---runtime
    |   release
    |   
    +---bin
    |   |   api-ms-win-core-console-l1-1-0.dll
    |   |   api-ms-win-core-console-l1-2-0.dll
    |   |   api-ms-win-core-datetime-l1-1-0.dll
    |   |   api-ms-win-core-debug-l1-1-0.dll
    |   |   api-ms-win-core-errorhandling-l1-1-0.dll
    |   |   api-ms-win-core-fibers-l1-1-0.dll
    |   |   api-ms-win-core-fibers-l1-1-1.dll
    |   |   api-ms-win-core-file-l1-1-0.dll
    |   |   api-ms-win-core-file-l1-2-0.dll
    |   |   api-ms-win-core-file-l2-1-0.dll
    |   |   api-ms-win-core-handle-l1-1-0.dll
    |   |   api-ms-win-core-heap-l1-1-0.dll
    |   |   api-ms-win-core-interlocked-l1-1-0.dll
    |   |   api-ms-win-core-kernel32-legacy-l1-1-1.dll
    |   |   api-ms-win-core-libraryloader-l1-1-0.dll
    |   |   api-ms-win-core-localization-l1-2-0.dll
    |   |   api-ms-win-core-memory-l1-1-0.dll
    |   |   api-ms-win-core-namedpipe-l1-1-0.dll
    |   |   api-ms-win-core-processenvironment-l1-1-0.dll
    |   |   api-ms-win-core-processthreads-l1-1-0.dll
    |   |   api-ms-win-core-processthreads-l1-1-1.dll
    |   |   api-ms-win-core-profile-l1-1-0.dll
    |   |   api-ms-win-core-rtlsupport-l1-1-0.dll
    |   |   api-ms-win-core-string-l1-1-0.dll
    |   |   api-ms-win-core-synch-l1-1-0.dll
    |   |   api-ms-win-core-synch-l1-2-0.dll
    |   |   api-ms-win-core-sysinfo-l1-1-0.dll
    |   |   api-ms-win-core-sysinfo-l1-2-0.dll
    |   |   api-ms-win-core-timezone-l1-1-0.dll
    |   |   api-ms-win-core-util-l1-1-0.dll
    |   |   api-ms-win-crt-conio-l1-1-0.dll
    |   |   api-ms-win-crt-convert-l1-1-0.dll
    |   |   api-ms-win-crt-environment-l1-1-0.dll
    |   |   api-ms-win-crt-filesystem-l1-1-0.dll
    |   |   api-ms-win-crt-heap-l1-1-0.dll
    |   |   api-ms-win-crt-locale-l1-1-0.dll
    |   |   api-ms-win-crt-math-l1-1-0.dll
    |   |   api-ms-win-crt-multibyte-l1-1-0.dll
    |   |   api-ms-win-crt-private-l1-1-0.dll
    |   |   api-ms-win-crt-process-l1-1-0.dll
    |   |   api-ms-win-crt-runtime-l1-1-0.dll
    |   |   api-ms-win-crt-stdio-l1-1-0.dll
    |   |   api-ms-win-crt-string-l1-1-0.dll
    |   |   api-ms-win-crt-time-l1-1-0.dll
    |   |   api-ms-win-crt-utility-l1-1-0.dll
    |   |   awt.dll
    |   |   fontmanager.dll
    |   |   freetype.dll
    |   |   java.dll
    |   |   java.exe
    |   |   javajpeg.dll
    |   |   javaw.exe
    |   |   jawt.dll
    |   |   jimage.dll
    |   |   jli.dll
    |   |   jsound.dll
    |   |   keytool.exe
    |   |   lcms.dll
    |   |   mlib_image.dll
    |   |   msvcp140.dll
    |   |   net.dll
    |   |   nio.dll
    |   |   prefs.dll
    |   |   splashscreen.dll
    |   |   syslookup.dll
    |   |   ucrtbase.dll
    |   |   vcruntime140.dll
    |   |   vcruntime140_1.dll
    |   |   verify.dll
    |   |   zip.dll
    |   |   
    |   \---server
    |           jvm.dll
    |           
    +---conf
    |   |   jaxp.properties
    |   |   logging.properties
    |   |   net.properties
    |   |   sound.properties
    |   |   
    |   \---security
    |       |   java.policy
    |       |   java.security
    |       |   
    |       \---policy
    |           |   README.txt
    |           |   
    |           +---limited
    |           |       default_local.policy
    |           |       default_US_export.policy
    |           |       exempt_local.policy
    |           |       
    |           \---unlimited
    |                   default_local.policy
    |                   default_US_export.policy
    |                   
    +---legal
    |   +---java.base
    |   |       aes.md
    |   |       asm.md
    |   |       c-libutl.md
    |   |       cldr.md
    |   |       COPYRIGHT
    |   |       icu.md
    |   |       LICENSE
    |   |       public_suffix.md
    |   |       siphash.md
    |   |       unicode.md
    |   |       wepoll.md
    |   |       zlib.md
    |   |       
    |   +---java.datatransfer
    |   |       COPYRIGHT
    |   |       LICENSE
    |   |       
    |   +---java.desktop
    |   |       colorimaging.md
    |   |       COPYRIGHT
    |   |       freetype.md
    |   |       giflib.md
    |   |       harfbuzz.md
    |   |       jpeg.md
    |   |       lcms.md
    |   |       libpng.md
    |   |       LICENSE
    |   |       mesa3d.md
    |   |       
    |   +---java.logging
    |   |       COPYRIGHT
    |   |       LICENSE
    |   |       
    |   +---java.prefs
    |   |       COPYRIGHT
    |   |       LICENSE
    |   |       
    |   +---java.sql
    |   |       COPYRIGHT
    |   |       LICENSE
    |   |       
    |   +---java.transaction.xa
    |   |       COPYRIGHT
    |   |       LICENSE
    |   |       
    |   +---java.xml
    |   |       bcel.md
    |   |       COPYRIGHT
    |   |       dom.md
    |   |       jcup.md
    |   |       LICENSE
    |   |       xalan.md
    |   |       xerces.md
    |   |       
    |   \---jdk.localedata
    |           cldr.md
    |           COPYRIGHT
    |           LICENSE
    |           thaidict.md
    |           
    \---lib
        |   classlist
        |   fontconfig.bfc
        |   fontconfig.properties.src
        |   jawt.lib
        |   jrt-fs.jar
        |   jvm.cfg
        |   jvm.lib
        |   modules
        |   psfont.properties.ja
        |   psfontj2d.properties
        |   tzdb.dat
        |   tzmappings
        |   
        \---security
                blocked.certs
                cacerts
                default.policy
                public_suffix_list.dat
                

-TourneyManager.exe hace que el programa arranque
-El .exe lee app/TourneyManager.cfg, donde indica que JAR usar y que clases hay que ejecutar, en nuestro caso el Main,
arranca el java que hay dentro de runtime, no el del propio ordenador y ese java ejecuta app/TourneyManager-1.0.jar, que ya contiene FlatLaf y SQLite.
- La carpeta runtime es un Java 21 recortado, solo con los módulos que usa nuestro programa. Por eso no hace falta tener Java instalado en el ordenador.
- Dentro de runtime, bin tiene la máquina virtual y las DLL, conf la configuración, legal las licencias y lib las clases de Java (archivo modules).
- Todo esto es lo que el instalador copia en C:\Program Files\TourneyManager. La base de datos no está aquí, se crea en la carpeta del usuario.
 

  
  
  
 
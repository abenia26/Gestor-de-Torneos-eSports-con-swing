# IA.md

Hemos usado Claude (Claude Code) para la parte de distribución. Pongo aquí para qué la usamos y lo que hace cada cosa.

## 1. JAR con dependencias (-post-jar)

Qué necesitábamos: el jar que hace NetBeans solo funciona si tiene la carpeta lib al lado, y nos piden un TourneyManager-1.0.jar que vaya solo.

Qué preguntamos: cómo hacer el -post-jar en el build.xml para meter dentro flatlaf y sqlite-jdbc.

Qué usamos: el target -post-jar que está al final del build.xml.

Explicación: -post-jar se ejecuta después de hacer Build. Crea otro jar en dist juntando nuestras clases y lo que hay dentro de los dos jar de lib. A las librerías les quitamos el MANIFEST.MF, porque solo puede haber uno y tiene que ser el nuestro, y también los archivos de firma (.SF, .DSA y .RSA), porque si no Java da error al mezclarlas. En el manifest ponemos Main-Class para que se abra con doble clic, y Multi-Release porque flatlaf y sqlite-jdbc lo usan.

Lo probamos copiando el jar solo a otra carpeta y se abre bien con los datos.

## 2. jpackage (target instalador)

Qué necesitábamos: que la aplicación lleve Java dentro para que funcione en un ordenador que no lo tenga.

Qué preguntamos: cómo llamar a jpackage desde el build.xml y qué módulos hacían falta.

Qué usamos: el target instalador del build.xml (clic derecho en build.xml > Run Target > instalador).

Explicación: hace un Clean and Build, copia el jar a una carpeta aparte y llama a jpackage con --type app-image. Eso crea dist/jpackage/TourneyManager con TourneyManager.exe, la carpeta app (el jar y un .cfg que dice qué clase arrancar) y la carpeta runtime, que es un Java más pequeño. Con --main-jar y --main-class le decimos qué ejecutar, y con --icon, --app-version y --vendor el icono, la versión 1.0.0 y nuestros nombres.

Los módulos los sacamos con jdeps --print-module-deps, que dio java.base, java.desktop y java.sql. Añadimos java.logging por el Logger de la ventana y jdk.localedata, porque sin él el premio no salía en euros. Las opciones --strip-debug, --no-man-pages y --no-header-files quitan cosas que no hacen falta para que ocupe menos.

Lo probamos abriendo la aplicación con el java de la carpeta runtime y va bien. Queriamos probarlo en un ordenador sin Java pero no hemos podido ya que en mi ordenador (Héctor) no funcionaba ninguna VM y en los del instituto ya estaban instalados por lo que esa prueba se queda sin realizar.

## 3. Instalador con Inno Setup (instalador.iss)

Qué falló: jpackage --type exe pide WiX y no lo teníamos, así que hicimos el instalador con Inno Setup a partir de lo que genera jpackage.

Qué preguntamos: un .iss para instalar la app-image con acceso en el menú Inicio y desinstalador.

Qué usamos: instalador.iss, en la raíz del repo. Si está instalado Inno Setup, el target instalador lo compila solo.

Explicación: en [Setup] van el nombre, la versión, los autores, el AppId (con eso Windows sabe qué programa es al desinstalarlo), la carpeta donde se instala (Archivos de programa), el icono y el nombre del exe que sale (TourneyManager-1.0.0-setup.exe). [Files] copia todo lo de la app-image, [Icons] crea los accesos del menú Inicio (y el del escritorio si se marca) y [Run] deja abrir el programa al acabar.

La base de datos no va en el instalador. La crea el programa la primera vez en C:\Users\usuario\.tourneymanager, y al desinstalar no se borra.

Hemos probado a instalarto y desinstalarlo en mi ordenador (Héctor) y funciona correctamente el proceso de instalación y desinstalación del programa.

## 4. Icono

El icono (recursos/icono.png y icono.ico) lo hicimos con un programa en Java que nos pasó la IA, que dibuja una copa y la guarda en png y en ico. El ico hace falta para Windows y lleva varios tamaños dentro. El programa no lo hemos metido en el proyecto, solo las imágenes.

## 5.Readme

Hemos realizado el commit del readme y hemos detectado dos fallos al subirlo:

1.La tabla salia descolocada.

2.El arbol del punto 8 estaba mal puesto.

Hemos preguntado a la IA por estos dos fallos ya que desconociamos como arreglarlo y nos ha dicho que debiamos añadir una fila separadora en el caso de
la tabla y en el caso del arbol tres comillas simples invertidas para que saliera bien.

Además nos ha recomendado que en las Secciones 5 y 6 el uso del guión(-) no eran una lista valida en Markdown por lo que lo hemos corregido y dejado como punto (.).

Finalmente hemos cambiado el apartado 5 de la sección 4 ya quehabíamos puesto el texto principal como pie de imágen.

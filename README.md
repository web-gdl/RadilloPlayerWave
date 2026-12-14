# RadilloPlayerWave

Reproductor de música local para Android con un motor de visualización en tiempo real,
**optimizado para autoestéreos Android genéricos de gama baja** — modelo **JCAC10003**,
plataforma **alps 8227L** (CPU AC822TL / MediaTek MT8227L: Cortex‑A7 de 32 bits, GPU Mali‑450,
1 GB de RAM, pantalla de 1024×600, de la que quedan 1024×534 útiles bajo la barra del sistema) — y que también funciona en teléfonos y tabletas.

[![Android CI](https://github.com/web-gdl/RadilloPlayerWave/actions/workflows/android.yml/badge.svg)](https://github.com/web-gdl/RadilloPlayerWave/actions/workflows/android.yml)
[![Última versión](https://img.shields.io/github/v/release/web-gdl/RadilloPlayerWave?label=APK)](https://github.com/web-gdl/RadilloPlayerWave/releases/latest)

**Descargar el APK:** <https://github.com/web-gdl/RadilloPlayerWave/releases/latest/download/RadilloPlayerWave.apk>

## Reseña

RadilloPlayerWave nació como un reproductor de MP3 «de los de antes»: tu música, en tu
dispositivo, sin cuentas, sin anuncios, sin telemetría y sin pedir permisos que no necesita (ni
siquiera el micrófono, aunque tenga visualizador). Reproduce lo que haya en la memoria interna o
en una memoria USB, organiza por canciones, álbumes, artistas, carpetas y listas, guarda favoritos,
busca, sigue sonando en segundo plano con controles en la notificación y la pantalla bloqueada
(también cuando el escritorio o la radio del coche piden el audio), recuerda dónde te quedaste,
permite **editar etiquetas y portada** de los MP3 (se guardan dentro del archivo),
tiene temporizador de apagado y abre el ecualizador del propio equipo (en el estéreo, el del
sistema, con balance izquierda/derecha y adelante/atrás).

Lo que lo distingue es el **visualizador**: analiza el audio que reproduce (FFT en tiempo real
sobre el PCM, sin micrófono) y lo convierte en cinco escenas originales — Barras LED (el «SPECTRUM
DISPLAY» clásico de un ecualizador Hi-Fi), Barras modernas, Radial, Onda y osciloscopio, y Terreno synthwave — con paletas, modo inmersivo y ajustes de
sensibilidad, intensidad, velocidad, densidad y sincronía imagen/sonido.

Y lo que lo hace distinto de la mayoría de reproductores modernos es **para quién está
optimizado**: para los autoestéreos Android baratos que vienen en millones de coches —
concretamente el modelo **JCAC10003** sobre la plataforma **alps 8227L (CPU AC822TL, MediaTek)**,
con 1 GB de RAM, procesador Cortex‑A7 de 32 bits, GPU Mali‑450 (solo OpenGL ES 2.0), pantalla
de 1024×600 a 160 dpi (1024×534 útiles) y una versión de Android que suele estar «maquillada» en la ROM. En esos
equipos las apps actuales van a tirones o se cierran por falta de memoria. Por eso aquí:

- el APK **release** pesa ~1,4 MB (vistas nativas sin Compose, R8, recursos reducidos, solo audio en el reproductor);
- la app detecta el **nivel de Android real** aunque el sistema declare otro, y no usa nada que no
  exista en el equipo;
- un **perfil de dispositivo** ajusta solo los valores por defecto: visualizador a 30 fps, menos
  partículas y líneas, búferes de audio de 2 MB, carátulas pequeñas, pantalla horizontal fija;
- el visualizador dibuja en un **`SurfaceView` con su propio hilo** y por lotes, así que un
  fotograma lento nunca congela los botones;
- un **gobernador de calidad** mide la fluidez y baja el detalle cuando hace falta;
- una pantalla de **Diagnóstico** muestra RAM, GPU, Android real y fps, el registro de eventos y el
  último cierre inesperado, con el informe copiable (en estos equipos no suele haber `adb`).

La adaptación avanza por fases documentadas en `docs/TARGET_DEVICE.md`: A (cimientos),
B (visualizador en `SurfaceView`) y C (interfaz en vistas nativas para 1024×600, sin Compose)
están hechas; de la D (coche) ya están el escaneo al conectar la USB y, en estéreos Jancar,
las teclas del volante y la vuelta al encender el auto.

> **In English:** a local music player for Android with a real‑time audio visualizer (FFT on the
> player's own PCM, no microphone), tuned for cheap Android car head units — model JCAC10003 on the
> alps 8227L platform (AC822TL / MediaTek MT8227L, 1 GB RAM, Cortex‑A7, Mali‑450, 1024×600). Release
> APK ≈ 1.4 MB (native Views, no Compose), real‑API‑level detection, low‑end device profile, 30 fps cap, quality governor and a
> diagnostics screen. Spanish and English UI.

Nombre provisional: comprobar disponibilidad de marca antes de cualquier uso comercial.

## Capturas (autoestéreo, 1024×534 útiles bajo la barra del sistema)

| Reproduciendo (portada) | Reproduciendo (visualizador) |
|---|---|
| ![Reproduciendo con portada](docs/screenshots/reproduciendo.png) | ![Reproduciendo con visualizador](docs/screenshots/reproduciendo-visualizador.png) |
| **Visualizador a pantalla completa** | **Biblioteca** |
| ![Visualizador a pantalla completa](docs/screenshots/visualizador.png) | ![Biblioteca](docs/screenshots/biblioteca.png) |
| **Ajustes** | |
| ![Ajustes](docs/screenshots/ajustes.png) | |

**Visualizadores**

| Barras LED | Barras modernas |
|---|---|
| ![Barras LED](docs/screenshots/escena-barras-led.png) | ![Barras modernas](docs/screenshots/escena-barras-modernas.png) |
| **Radial** | **Onda y osciloscopio** |
| ![Radial](docs/screenshots/escena-radial.png) | ![Onda y osciloscopio](docs/screenshots/escena-onda.png) |
| **Terreno synthwave** | |
| ![Terreno synthwave](docs/screenshots/escena-terreno.png) | |

El naranja es un ejemplo: la barra superior, el botón de reproducir y el progreso toman el color de la
portada de la canción que suena. En el recuadro de la portada: un toque alterna portada y
visualizador, dos toques cambian de visualizador y tres lo abren a pantalla completa.

## Estado

**0.9.0 (auditoría y rediseño).** Corrige los cierres al cambiar entre el visualizador y
«Reproduciendo», sigue sonando en el coche aunque el equipo pida el audio, recuerda cola,
aleatorio, repetición y carpeta, y arranca sin volver a escanear la música. Interfaz rediseñada
para usarla al volante. Detalles en `docs/AUDITORIA.md`.

**0.10.x:** editor de etiquetas y portada (título, artista, álbum, año, pista y portada) que
escribe dentro del MP3 a prueba de cortes de corriente (copia de seguridad, diario, verificación por
CRC y recuperación al arrancar); también en memorias USB.

**0.11.0:** integración con el estéreo (equipos Jancar como el alps 8227L): la app se registra
como fuente de audio del sistema, así que responde a las teclas del volante, se pausa en las
llamadas, no se cierra al apagar el auto y sigue sonando al encenderlo; el estéreo la vuelve a
abrir al arrancar. Con la cámara de reversa el visualizador deja de dibujar. En otros equipos
la app funciona como siempre.

**0.12.0:** crossfade (Ajustes ▸ Reproducción): mezcla el final de una canción con el principio de
la siguiente, de 2 a 12 segundos, sin silencio entre ellas. Desde la 0.13.0 también mezcla (en
corto, hasta 3 s) al cambiar de canción a mano: siguiente, anterior o elegir en la cola. En
«Reproduciendo» la tarjeta **Crossfade** lo activa o desactiva de un toque (el temporizador de
apagado pasó al menú «⋮»). Interfaz rediseñada para el espacio útil real del estéreo
(1024×534): sin raíl lateral, secciones en una barra superior (Buscar primero, Ajustes a la derecha), y carátula
grande en «Reproduciendo».

**0.13.2 (correcciones):** al adelantar o retroceder con crossfade ya no hay medio segundo de
silencio: la canción actual sigue sonando hasta que la mezcla está lista. Al apagar el auto con la
música sonando, la app se queda esperando el encendido (Android 8 la cerraba en segundo plano) y,
si al encender el estéreo no la reanuda o ya no estaba abierta, la reabre y sigue donde iba.
En la 0.13.3 el widget del escritorio vuelve a mostrar la última canción al encender el auto.
En la 0.13.4 cada canción muestra la portada que trae su propio archivo (la misma del editor de
etiquetas), en «Reproduciendo», el mini reproductor, las listas y el widget del estéreo.

**0.14.0 (revisión del código):** en «Reproduciendo» los controles pasan a la izquierda y la
portada a la derecha. Revisión completa del código: la biblioteca ya no se vacía si Android no
responde mientras indexa una USB, las portadas no se quedan en blanco al desplazarse rápido, el
ecualizador no deja efectos abiertos si falla, el visualizador lee bien el audio al cambiar de
formato entre canciones y ya no genera basura de memoria en pausa, y la interfaz hace menos
trabajo cada medio segundo. En la 0.14.1 el menú «⋮» va junto al título de la canción y los
ajustes del visualizador son un botón con texto, «Ajustar escena», abajo a la derecha (ya no un
segundo engrane bajo el de Ajustes).

**0.15.0:** la app ya no trae ecualizador propio. El botón «Ecualizador» (en «Reproduciendo» y en
Ajustes) abre el ecualizador del estéreo, que además controla el balance izquierda/derecha y
adelante/atrás de las bocinas. En un teléfono abre el ecualizador de Android, si el teléfono tiene.

**0.15.1:** preparada para Google Play: paquete `.aab` firmado, [política de privacidad](docs/PRIVACY.md)
(la app no recopila datos ni usa internet), ficha de la tienda en `docs/play/` y guía de
publicación en [docs/PLAY_STORE.md](docs/PLAY_STORE.md).

**Distribución:** se descartó publicar la app en Google Play; se distribuye solo por
[GitHub Releases](https://github.com/web-gdl/RadilloPlayerWave/releases) (última versión). Los
materiales de preparación de Play (`docs/PLAY_STORE.md`, `docs/play/`) quedan como referencia.

**0.24.0:** ajuste para encender o apagar la gráfica de sonido en la línea de tiempo;
visualizadores en proporción cuadrada en la portada.

**0.23.0:** interfaz revisada:
- Un solo color (el de la portada) en toda la app.
- «Favoritos ▶» como acción junto al engrane.
- Escena elegible por nombre en los ajustes del visualizador.
- Icono propio para «Mezcla».

**0.22.0:** los visualizadores toman el color de la portada, el mismo de los botones (nueva
paleta «Portada», por defecto).

**0.21.0:** nueva escena Barras modernas (líneas horizontales delgadas). Además, las Barras LED tienen movimiento natural: suben con el golpe, bajan a ritmo constante y el
LED de arriba se enciende poco a poco.

**0.20.1:** visualizador más fluido en el 8227L, sin tirones al ajustar la calidad y con versión
ligera fija. Las Barras LED ahora son clásicas: «SPECTRUM DISPLAY» con 10 bandas y LED redondos
verde/ámbar/rojo.

**0.20.0:** visualizadores reducidos a cuatro y rehechos: Barras LED (ecualizador Hi-Fi retro
verde/ámbar/rojo con pico y escala en dB), Radial, Onda y osciloscopio, y Terreno synthwave (malla
3D con sol retro).

**0.19.0:** «Reproduciendo» rediseñada: corazón de favorito en la portada (silueta / rojo), un toque
alterna portada y visualizador, dos cambian de visualizador y tres lo abren a pantalla completa;
engrane de ajustes sobre el visualizador (ya no hay sección «Visualizador» en la barra), progreso
dibujado como onda de sonido, un solo color activo y botones más grandes.

**0.18.0:** barra superior con el color dinámico de la portada (igual que el botón de reproducir),
botón «Favoritos» que reproduce tu lista, y el teclado de Buscar se esconde solo a los 1,5 s.

**0.17.0:** favoritos y listas a salvo: copia automática fuera de la app que se recupera sola al
reinstalar (aunque cambien los ids de las canciones o la USB no esté puesta), exportar/importar en
Ajustes, y la base de datos ya no se puede borrar sola al actualizar.

**0.16.1:** los títulos y artistas largos se desplazan como marquesina (en «Reproduciendo», mini
reproductor y visualizador).

**0.16.0:** el visualizador ya no da tirones ni congela la app en equipos modestos (la calidad se
ajusta en segundos, el dibujo no acapara la pantalla y la pantalla completa se dibuja con menos
píxeles). En «Reproduciendo», con el visualizador en el recuadro de la carátula, doble toque o
deslizar cambia de visualizador y un toque vuelve a la carátula.

**Funciones:** biblioteca de música local (canciones,
álbumes, artistas, carpetas y listas), favoritos, búsqueda, reproducción en segundo plano con
notificación y pantalla bloqueada, cola y mini reproductor, temporizador de apagado, acceso al
ecualizador del sistema (balance y fader en el estéreo), tema claro/oscuro con acento de
la carátula, disposición adaptada a pantallas anchas, y el visualizador con cinco escenas, modo
inmersivo, paletas, ajustes y gobernador de calidad. Pendiente de prueba en el equipo real por
parte de sus usuarios (ver la pantalla Diagnóstico).

**Dispositivo objetivo:** autoestéreo JCAC10003 / alps 8227L (ver arriba). La adaptación se describe
en `docs/TARGET_DEVICE.md` y avanza por fases (A: cimientos ✅ · B: visualizador en SurfaceView ✅ ·
C: UI en Vistas ✅ · D: coche). La app sigue funcionando en teléfonos y tabletas.

**APK:** cada *push* a `main` compila en GitHub Actions un APK **release** (R8, recursos
reducidos) y lo publica en **Releases**: <https://github.com/web-gdl/RadilloPlayerWave/releases/latest>
(archivo `RadilloPlayerWave.apk`; liga directa:
<https://github.com/web-gdl/RadilloPlayerWave/releases/latest/download/RadilloPlayerWave.apk>).
También queda como artefacto de la ejecución (**Actions ▸ ejecución ▸ Artifacts**), con 30 días
de caducidad. Para instalarlo en el equipo: descargar el archivo, abrirlo y aceptar la instalación
desde origen desconocido.

**Actualizar sin desinstalar:** desde la 0.16.0 todas las versiones van firmadas con la misma clave,
así que la nueva se instala **encima** de la anterior y conserva todo (favoritos, listas, cola,
ajustes). Solo si el equipo tiene una versión **anterior a la 0.16.0** (firmada con una clave
temporal) Android pide desinstalar una última vez. Para no perder nada aun así, desde la 0.17.0 los
favoritos y las listas se copian solos en `Documentos/RadilloPlayerWave/listas-y-favoritos.json` y
vuelven solos al reinstalar (en Android 11 o más nuevo: **Ajustes ▸ Importar favoritos y listas**).
Si ya tienes una versión anterior a la 0.17.0 con listas y debes desinstalarla, ver
[docs/ACTUALIZAR.md](docs/ACTUALIZAR.md).

**Firma:** la clave de release viaja cifrada en `keystore/radillo-release.jks.enc` y CI la descifra
con el secreto `RADILLO_KEYSTORE_PASSWORD`. Sin el secreto, el APK se firma con la clave de
depuración (el resumen de cada compilación indica cuál se usó).

## Requisitos

| Herramienta | Versión |
|---|---|
| Android Studio | Rabbit 1 (2026.2.1) o Quail 4 (2026.1.4): las únicas que admiten AGP 9.4 |
| JDK | 17 o superior (el JBR 21 que incluye Android Studio sirve) |
| Android SDK | Platform 37 y Build-Tools 36.0.0 (Android Studio los descarga al sincronizar) |
| Gradle | 9.6.0 (lo descarga el *wrapper*; no hay que instalarlo) |

## Abrir y compilar

1. Descomprime el proyecto y ábrelo en Android Studio con **File ▸ Open…** seleccionando la carpeta `RadilloPlayerWave`.
2. Acepta la sincronización de Gradle. La primera vez descarga el SDK que falte y las dependencias (varios minutos).
3. **Build ▸ Build App Bundle(s) / APK(s) ▸ Build APK(s)**, o desde terminal:

   ```bash
   ./gradlew :app:assembleRelease
   ```
   El APK queda en `app/build/outputs/apk/release/app-release.apk` (firmado con la clave de
   depuración si no se definen `RADILLO_KEYSTORE_PATH` y `RADILLO_KEYSTORE_PASSWORD`). Para el
   dispositivo objetivo usa siempre el **release**: el debug es varias veces más lento.
4. Instálalo en un dispositivo con depuración USB o arrástralo a un emulador.

Ejecutar las pruebas unitarias:

```bash
./gradlew test
```

## Estructura

```
app/         Actividad única, fragments XML + ViewBinding, navegación propia, recursos (estéreo 1024×534 y móvil)
core/        Modelos, perfil del dispositivo, carga de carátulas (RGB_565) y acento de carátula
data/        Biblioteca (MediaStore + Room), favoritos y listas (Room), ajustes (SharedPreferences)
player/      ExoPlayer, MediaSession, servicio, tap de PCM (audiotap), efectos (audiofx), temporizador
visualizer/  Análisis (FFT, bandas, onsets), motor, escenas sobre Canvas, SurfaceView con hilo de render
docs/        Arquitectura, dependencias y licencias, limitaciones, auditoría 0.9
```

La regla de dependencias es estricta: `visualizer` nunca depende de `player` ni de Media3.
Ver `docs/ARCHITECTURE.md`.

## Licencia

**Dominio público.** RadilloPlayerWave se entrega sin restricciones bajo
[The Unlicense](https://unlicense.org): cualquiera puede copiarlo, modificarlo, venderlo o
distribuirlo, con o sin atribución, para lo que quiera. Es un regalo para la humanidad.

Las bibliotecas de terceros que incluye el APK (AndroidX, Media3, Kotlin, Dagger Hilt, Coil, Material
Icons) conservan sus propias licencias, todas Apache 2.0; el inventario está en
`docs/DEPENDENCIES.md` y en la pantalla **Ajustes ▸ Licencias de terceros** de la app.

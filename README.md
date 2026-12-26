# Betfiender, la Nutria Rosa (NeoForge 1.21.1)

> **Estado:** el código, los recursos y los JSON están completos y sin errores de sintaxis, pero **no se ha compilado ni probado en el juego**. Si la compilación falla, copia el mensaje de error para corregirlo.

El diseño de la nutria es original (inspirado en el nombre "Betfiender"). Vista previa aproximada: `docs/vista_previa.png`.

## Qué incluye
| Función | Cómo funciona |
|---|---|
| Aparición | Ríos, océanos, pantanos y manglares; también orillas de lagos en bosques, taigas, llanuras y praderas |
| Domesticar | Clic derecho con golosina de pescado (75 %) o un pescado (33 %) |
| Sentarse / seguir | Clic derecho con la mano vacía (solo el dueño) |
| Curar / criar | Dale pescado; herida se cura, sana entra en modo cría |
| Animaciones | Caminar, correr, nadar, flotar boca arriba, sentarse, dormir, acicalarse y atacar |
| Regalos | Nadando cerca de ti pesca un regalo (pescado o concha rosa) y te lo trae; el primero tras unos 2 minutos, luego cada 5-10 |
| Dormir | De noche, en tierra o flotando |
| Combate | Te defiende; las salvajes cazan peces |

## Objetos y recetas (sin forma fija)
- **Golosina de pescado** (x2): bacalao crudo + bayas dulces
- **Concha rosa**: polvo de hueso + tinte rosa + arena. Úsala para respirar bajo el agua (60 s) y gracia de delfín (15 s)
- **Silbato de nutria**: concha rosa + lingote de hierro + hilo. Llama a tus nutrias en 64 bloques
- **Huevo generador**: pestaña creativa "Betfiender"

## Compilar en tu PC
1. Instala **JDK 21** (https://adoptium.net).
2. Descomprime el proyecto en una carpeta sin tildes ni espacios, por ejemplo `C:\mods\betfiender`.
3. Abre una terminal en esa carpeta y ejecuta:
   - Windows: `gradlew.bat build`
   - Linux/macOS: `chmod +x gradlew && ./gradlew build`
4. La primera vez descarga Gradle, NeoForge y Minecraft, así que necesita internet y paciencia.
5. El mod queda en `build/libs/betfiender-1.0.0.jar`.

Para probarlo sin instalarlo: `gradlew.bat runClient`. También puedes abrir la carpeta con IntelliJ IDEA.

## Compilar sin instalar nada (GitHub Actions)
1. Crea un repositorio y sube **el contenido** de la carpeta `betfiender`, incluida `.github/` (es una carpeta oculta; comprueba que se haya subido).
2. Entra en la pestaña **Actions**, abre la ejecución "Compilar mod" y descarga el artefacto `betfiender-jar`.

## Instalar
1. Abre Minecraft 1.21.1 vanilla una vez.
2. Descarga el instalador de **NeoForge 21.1.268 o posterior (21.1.x)** en https://neoforged.net y elige "Install client".
3. Copia el `.jar` en la carpeta `mods`:
   - Windows: `%appdata%\.minecraft\mods`
   - Linux: `~/.minecraft/mods`
   - macOS: `~/Library/Application Support/minecraft/mods`
4. Elige el perfil NeoForge y juega. En servidor, el `.jar` va en la carpeta `mods` del servidor y en la de cada jugador.

## Dónde va cada archivo
Ya están colocados; no tienes que mover nada.

```
betfiender/
├── build.gradle, settings.gradle, gradle.properties, gradlew*   compilación
├── gradle/wrapper/                                              Gradle
├── .github/workflows/build.yml                                  compilación en GitHub
├── tools/                        generador del modelo, texturas y sonidos
└── src/main/
    ├── templates/META-INF/neoforge.mods.toml                    ficha del mod
    ├── java/com/betfiender/nutria/
    │   ├── BetfienderMod.java    arranque, atributos y spawn
    │   ├── registry/             entidad, objetos, sonidos, pestaña
    │   ├── entity/               la nutria y su IA (ai/)
    │   ├── item/                 concha y silbato
    │   └── client/               modelo, animaciones y renderizado
    └── resources/
        ├── assets/betfiender/    texturas, sonidos, idiomas, modelos de objetos
        └── data/                 recetas, botín, biomas, etiquetas
```

## Personalizar
- **Sonidos:** son sintéticos y provisionales. Sustituye los `.ogg` (mono) en `assets/betfiender/sounds/nutria/` con los mismos nombres.
- **Texturas:** edita `textures/entity/nutria_rosa.png` (64x64).
- **Modelo:** cambia `PARTS` en `tools/generar_recursos.py` y ejecútalo (Python con numpy y Pillow, más ffmpeg). Sobrescribe modelo, texturas, iconos y sonidos, así que guarda antes tus ediciones.
- **Frecuencia de aparición:** `weight` en `data/betfiender/neoforge/biome_modifier/`.

## Lista de prueba
`/summon betfiender:nutria_rosa` · domesticar · sentar · nadar · esperar a la noche (`/time set night`) · silbato · atacar un zombi.
La aparición natural se nota sobre todo en **zonas nuevas** del mundo.

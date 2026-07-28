# ShootBossBunnyes

Juego de plataformas y acción estilo Megaman: tenés que derrotar a todos los jefes.
¡Es muy difícil! Rediseñado con una estética **neón synthwave**.

🎮 También disponible en Itch.io: https://leandrorodriguez.itch.io/shootbossbunnyes

---

## Requisitos

- **Java 17 o superior** (probado con JDK 25).
- No hace falta instalar Gradle: el wrapper (`gradlew`) descarga la versión correcta solo (Gradle 9.1.0).

## Cómo correr el juego

Desde la carpeta raíz del proyecto.

**PowerShell / CMD (Windows):**

```bash
.\gradlew.bat :desktop:run
```

**Git Bash / Linux / macOS:**

```bash
./gradlew :desktop:run
```

La primera vez tarda un poco más porque baja las dependencias; después arranca rápido.

## Generar un `.jar` ejecutable

Para armar un jar autocontenido (con todo adentro) que se pueda compartir o correr con doble clic:

```bash
.\gradlew.bat :desktop:jar
```

Queda en `desktop/build/libs/`. Se corre con:

```bash
java -jar desktop/build/libs/MegamanLibgdx.jar
```

## Cómo se juega

1. Arranca en la pantalla de **Login**: ingresá tu nombre y tocá **Actualizar**.
2. En el menú de título elegí **New Game**.
3. En la selección de nivel, tocá el nombre del nivel o la imagen del jefe para entrar.

### Controles (Desktop)

| Tecla | Acción |
|-------|--------|
| `A` | Mover a la izquierda |
| `D` | Mover a la derecha |
| `W` | Saltar |
| `Flecha derecha` | Disparar (fireball) |
| `Flecha abajo` | Deslizarse (slide) |
| `Flecha izquierda` | Agacharse |
| `Flecha arriba` | Poder de gravedad |

## Stack técnico

- **libGDX 1.14.2** — framework de juego.
- **Backend LWJGL3** (desktop).
- **Box2D** — física.
- **Gradle 9.1.0** (via wrapper) — build.
- Módulos: `core` (lógica del juego, compartida) y `desktop` (launcher LWJGL3).
  El módulo `android` está en el repo pero excluido del build (requiere Android SDK).

## Estructura del proyecto

```
core/       Lógica del juego (pantallas, sprites, física, HUD, tema visual)
  src/Tools/NeonTheme.java   Sistema de diseño neón (fondo, paleta, HUD, inputs)
desktop/    Launcher de escritorio (LWJGL3)
android/    Módulo Android (sin uso actualmente) + carpeta de assets
  assets/   Todos los recursos del juego (imágenes, audio, mapas, fuentes)
```

## Notas

- Los `WARNING` de consola (`Unsupported JNI version`, `Unsafe`, `restricted method`)
  son cosméticos: vienen de LWJGL 3.3.3 corriendo bajo Java 25 y no afectan el juego.
- El juego apunta a **60 FPS** independientemente del refresco del monitor, y la física
  corre a velocidad real a cualquier framerate.
- Para cerrar el juego: cerrá la ventana o `Ctrl+C` en la consola.

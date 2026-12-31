# ShootBossBunnyes

Plataformas de acción para escritorio con cuatro niveles y combates contra jefes. El jugador puede saltar, deslizarse, disparar y alterar la gravedad.

**Java · libGDX · Box2D · LWJGL3** · [Descargar en itch.io](https://leandrorodriguez.itch.io/shootbossbunnyes)

## Dos decisiones del motor

- **Física de paso fijo.** El [bucle de simulación](core/src/Screen/MainGameScreen.java#L516-L523) acumula el tiempo entre cuadros y ejecuta pasos de 1/60 s. Si un cuadro tarda 1/30 s, admite dos pasos de física. Se limita el tiempo acumulado tras una pausa.
- **Ciclo de vida de los enemigos.** Al retirar dos objetos consecutivos por índice, el segundo podía quedar pendiente un cuadro. Los cuatro niveles usan [un iterador compartido](core/src/Screen/EntityFrame.java) para liberar recursos y procesar cada objeto en orden. [Prueba de regresión](checks/EntityFrameCheck.java).

## Ejecutar

Con JDK 17 o superior y el wrapper de Gradle 9.1.0, ejecutar desde la raíz lo siguiente. En Windows reemplazá `./gradlew` por `.\gradlew.bat`.

```bash
./gradlew :desktop:run
```

Para compilar un JAR autocontenido con el mismo nombre que el de la distribución de itch.io, ejecutá estos comandos. La descarga publicada puede corresponder a una versión anterior.

```bash
./gradlew :desktop:jar
java -jar desktop/build/libs/desktop-1.0.jar
```

En macOS, el arranque directo del JAR requiere `java -XstartOnFirstThread -jar desktop/build/libs/desktop-1.0.jar`.

## Cómo jugar

Ingresá un nombre y presioná **Actualizar**. Elegí **New Game** y seleccioná un nivel.

| Tecla | Acción |
| --- | --- |
| A / D | Moverse |
| W | Saltar |
| → | Disparar |
| ↓ | Deslizarse |
| ← | Agacharse |
| ↑ | Activar el poder de gravedad |

## Estructura

La lógica y las pantallas están en [core](core/src). El [lanzador de escritorio](desktop) carga los recursos desde [android/assets](android/assets). La compilación de escritorio no requiere Android SDK.

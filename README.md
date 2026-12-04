# Trabajo final PSP · UD1-UD2 · PixelLote

Charla técnica sobre **procesos e hilos** para el módulo 0490, *Programación de Servicios y Procesos* (RA1 y RA2), con programas en C y Java y su salida real. Todo se ha resuelto con los datos de la **ficha B**.

## Contenido

| Carpeta / fichero | Qué hay |
|---|---|
| `C/` | Programas con `fork()`, `exec` y `wait()`, cada uno con su `*_salida.txt` |
| `Java/` | `ProcessBuilder`, hilos, condición de carrera, semáforo, ventana congelada y productor-consumidor, cada uno con su `*_salida.txt` |
| `PixelLote_PSP_presentacion_con_RA.pptx` | Presentación de la charla |
| `LEEME_GENERAL.txt`, `C/LEEME.txt`, `Java/LEEME.txt` | Compilación, ejecución, entorno de prueba y errores depurados |

## Ficha B

- **Planificación:** P1=4, P2=7, P3=2, P4=5 · Round Robin con quantum 3
- **Acertijo `fork()`:** `if (fork() > 0) { fork(); fork(); }` → 5 procesos
- **Hilos:** N=4, M=400.000 por hilo → valor esperado 1.600.000
- **Semáforo:** K=3 conversiones simultáneas
- **Bernstein:** S1 `a = b * 2` · S2 `c = b + 1` · S3 `b = 5`

## C (macOS o Linux)

```bash
cd C
gcc -Wall -Wextra -o fork fork.c         && ./fork
gcc -Wall -Wextra -o cuantos cuantos.c   && ./cuantos
gcc -Wall -Wextra -o lanzador lanzador.c && ./lanzador
```

| Programa | Qué demuestra |
|---|---|
| `fork.c` | El hijo trabaja con una copia de la memoria: el hijo ve `contador=101` y el padre sigue con `100` |
| `cuantos.c` | Acertijo de la ficha B: 5 procesos |
| `lanzador.c` | `fork()` + `execvp()` + `waitpid()`: `uname` termina con 0 y una orden inexistente con 127 |

## Java (JDK 21 o posterior)

```bash
cd Java
javac -encoding UTF-8 -Xlint:all *.java
java ProcessBuilderDemo
java HolaHilos
java Carrera
java SemaphoreFotos
java VentanaCongelada
java ProductorConsumidorCola
```

| Programa | Qué demuestra |
|---|---|
| `ProcessBuilderDemo` + `ConversorFoto` | Lanzar un proceso, pasarle datos por su entrada, leer su salida, recoger su código de salida y qué pasa si la orden no existe |
| `HolaHilos` | `Thread` y `Runnable`, `start()` frente a `run()`, `join()`, `getState()` y prioridades |
| `Carrera` | Condición de carrera con 4 × 400.000; `volatile`, `synchronized` y `AtomicInteger` |
| `SemaphoreFotos` | Nunca hay más de K=3 conversiones a la vez |
| `VentanaCongelada` | Tarea lenta en el EDT frente a un hilo trabajador con `SwingUtilities.invokeLater()` |
| `ProductorConsumidorCola` | Ejercicio opcional con `BlockingQueue` |

En la ventana congelada no hay salida de consola: su `.txt` describe lo que se ve en la prueba.

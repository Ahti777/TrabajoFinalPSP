import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Ficha B: crea N=4 hilos, uno por fotografía, pero el Semaphore limita a K=3 procesos
 * externos de conversión que pueden estar activos a la vez.
 */
public class SemaphoreFotos {
    private static final int NUM_FOTOS = 4; // Un hilo por cada foto
    private static final int MAX_CONVERSIONES = 3; // Como mucho 3 conversiones a la vez
    // Creo un semáforo que puede tener como máximo 3 hilos dentro a la vez
    private static final Semaphore SEMAFORO = new Semaphore(MAX_CONVERSIONES);
    private static final AtomicInteger ACTIVAS = new AtomicInteger(); // Cuento las conversiones que hay ahora mismo
    private static final AtomicInteger MAXIMO_OBSERVADO = new AtomicInteger(); // Guardo el máximo al que se ha llegado

    /** Devuelve la ruta del programa java que se está usando. */
    // Así el proceso hijo se lanza con la misma versión de Java que el padre
    private static String ejecutableJava() {
        // Si el sistema es Windows se llama java.exe, si no solo java
        String nombre = System.getProperty("os.name").toLowerCase().contains("win")
                ? "java.exe" : "java";
        return Path.of(System.getProperty("java.home"), "bin", nombre).toString(); // carpeta de Java + bin + java
    }

    // synchronized para que solo imprima un hilo a la vez y no se mezclen los mensajes
    private static synchronized void mostrar(String mensaje) {
        System.out.println(mensaje);
    }

    /** Lo ejecuta cada hilo: pide permiso, lanza el conversor y al acabar devuelve el permiso. */
    private static void convertir(String foto) {
        // Me apunto qué he cogido para saber qué tengo que soltar en el finally
        boolean permisoObtenido = false;
        boolean procesoContado = false;
        try {
            // Cojo un permiso. Si ya hay 3 hilos dentro, este se queda esperando aquí
            SEMAFORO.acquire();
            permisoObtenido = true;

            int activas = ACTIVAS.incrementAndGet(); // Sumo una conversión activa
            procesoContado = true;
            MAXIMO_OBSERVADO.accumulateAndGet(activas, Math::max); // Me quedo con el mayor entre el máximo y las activas, para comprobar si el semaforo funciona correctamente
            mostrar("INICIA " + foto + " | conversiones activas: " + activas);

            // Preparo el comando: java -cp <classpath> ConversorFoto
            ProcessBuilder pb = new ProcessBuilder(
                    ejecutableJava(),
                    "-cp",
                    System.getProperty("java.class.path"),
                    "ConversorFoto");
            pb.redirectErrorStream(true); // Junto los errores con la salida normal
            Process proceso = pb.start(); // Arranco el proceso hijo

            // Le paso al hijo el nombre de la foto. Al cerrar el flujo el hijo sabe que no le llega nada más
            try (BufferedWriter haciaHijo = new BufferedWriter(
                    new OutputStreamWriter(proceso.getOutputStream(), StandardCharsets.UTF_8))) {
                haciaHijo.write(foto);
                haciaHijo.newLine();
            }

            // Leo todo lo que escribe el hijo hasta que devuelve null (ha terminado de escribir)
            try (BufferedReader desdeHijo = new BufferedReader(
                    new InputStreamReader(proceso.getInputStream(), StandardCharsets.UTF_8))) {
                String linea;
                while ((linea = desdeHijo.readLine()) != null) {
                    mostrar("  " + linea);
                }
            }

            int codigo = proceso.waitFor(); // Espero a que el hijo acabe. 0 es que ha ido bien
            mostrar("TERMINA " + foto + " | código: " + codigo);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Vuelvo a marcar la interrupción para no perderla
            mostrar("Interrumpida la tarea de " + foto);
        } catch (IOException e) {
            mostrar("Error al iniciar/procesar " + foto + ": " + e.getMessage()); // Fallo al lanzar el proceso o al leer/escribir
        } finally {
            // Esto se hace siempre, haya error o no
            if (procesoContado) {
                int activas = ACTIVAS.decrementAndGet(); // Resto la conversión que acaba
                mostrar("Libera " + foto + " | conversiones activas: " + activas);
            }
            if (permisoObtenido) {
                SEMAFORO.release(); // Devuelvo el permiso para que pueda entrar otro hilo
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread[] hilos = new Thread[NUM_FOTOS];
        System.out.println("Fotos: " + NUM_FOTOS
                + " | máximo de conversiones simultáneas: " + MAX_CONVERSIONES);

        // Creo y arranco los 4 hilos. Arrancan todos, pero solo 3 pasan el acquire() y el cuarto espera
        for (int i = 0; i < NUM_FOTOS; i++) {
            String foto = "foto" + (i + 1) + ".jpg"; // foto1.jpg, foto2.jpg...
            hilos[i] = new Thread(() -> convertir(foto), "Hilo-" + foto);
            hilos[i].start();
        }

        // El main espera a que acaben todos antes de sacar el resumen
        for (Thread hilo : hilos) {
            hilo.join();
        }

        // Si el semáforo funciona, el máximo observado nunca pasa de 3
        System.out.println("\nTodas las fotografías han terminado.");
        System.out.println("Máximo de conversiones observado: " + MAXIMO_OBSERVADO.get());
        System.out.println("Límite configurado: " + MAX_CONVERSIONES);
    }
}

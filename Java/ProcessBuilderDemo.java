
import java.io.BufferedReader; // Para leer texto línea a línea
import java.io.BufferedWriter; // Para escribir texto
import java.io.IOException; // Error de entrada/salida (por ejemplo, si no se puede lanzar el proceso)
import java.io.InputStreamReader; // Convierte los bytes que llegan en texto
import java.io.OutputStreamWriter; // Convierte el texto en bytes para enviarlo
import java.nio.charset.StandardCharsets; // UTF-8, para que las tildes lleguen bien
import java.nio.file.Path; // Para montar la ruta del programa java
import java.util.List; // Para guardar la orden como una lista de palabras

public class ProcessBuilderDemo { // Creo la clase, se llama igual que el archivo

    /** Devuelve dónde está el programa java, para lanzar el hijo con el mismo Java que el padre. */
    private static String ejecutableJava() {
        // Si el sistema es Windows el programa se llama java.exe, si no solo java
        String nombre = System.getProperty("os.name").toLowerCase().contains("win")
                ? "java.exe" : "java";

        return Path.of( // Monto la ruta juntando trozos
                System.getProperty("java.home"), // La carpeta donde está instalado Java
                "bin", // Dentro, la carpeta bin
                nombre // Y dentro, el programa java
        ).toString(); // La devuelvo como texto
    }

    /** Lanza un proceso hijo (ConversorFoto), le pasa la foto y lee lo que responde. */
        private static void convertirFoto(String foto)
            throws IOException, InterruptedException { // Puede fallar al lanzar el proceso o al esperarlo

                System.out.println("\n[PADRE] Inicio de conversión: " + foto); // Aviso de qué foto voy a convertir

                // Preparo la orden, cada palabra va por separado. Es como escribir en la terminal:
                // java -cp <carpeta> ConversorFoto
                List<String> orden = List.of(
                ejecutableJava(), // El programa java
                "-cp", // Le digo que a continuación va la carpeta de las clases
                System.getProperty("java.class.path"), // La misma carpeta de clases que usa el padre
                "ConversorFoto" // El programa que quiero que ejecute el hijo
                /*
                Posición 0: el programa que se ejecuta
                Posición 1: a continuación le digo donde están las clases
                Posición 2: la carpeta dónde están las clases
                Posición 3: la clase que debe de arrancar
                */
        );

        Process proceso = new ProcessBuilder(orden) // Preparo el proceso con la orden (todavía no arranca)
                .redirectErrorStream(true) // Junto los errores del hijo con su salida normal, así los leo todos juntos
                .start(); // Arranco el proceso hijo. "proceso" es el mando para controlarlo

                // Le envío al hijo el nombre de la foto
                try (BufferedWriter haciaHijo = new BufferedWriter( // Pones un bolígrafo delante del traductor, que te da dos facilidades: 1. newLine(), para escribir un salto de línea fácilmente. y 2. Un búfer: guarda lo que escribes y lo envía de golpe, que es más eficiente.
                new OutputStreamWriter( // Pones un traductor delante del tubo: tú le das texto ("foto1.jpg") y él lo convierte en bytes.
                        proceso.getOutputStream(), // El "tubo" por el que escribo desde el padre la entrada del hijo / o sabe enviar bytes
                        StandardCharsets.UTF_8))) { // En UTF-8 para que no se rompan las tildes

                        haciaHijo.write(foto); // Escribo el nombre de la foto
                        haciaHijo.newLine(); // Añado un salto de línea, porque el hijo lee con readLine()

        } // Al cerrarse, el texto se envía de verdad y el hijo sabe que no le mando nada más

        // Leo lo que me responde el hijo
        try (BufferedReader desdeHijo = new BufferedReader( // El try cierra solo el lector al acabar
                new InputStreamReader( // Convierte los bytes que llegan en texto
                        proceso.getInputStream(), // El "tubo" por el que me llega lo que imprime el hijo
                        StandardCharsets.UTF_8))) { // En UTF-8

            String linea; // Aquí guardo cada línea que leo

            while ((linea = desdeHijo.readLine()) != null) { // Leo líneas hasta que el hijo deja de escribir (null)
                System.out.println("[HIJO] " + linea); // Muestro lo que ha dicho el hijo
            }
        }

        int codigo = proceso.waitFor(); // Espero a que el hijo termine. 0 = bien, otro número = error

        System.out.println("[PADRE] PID hijo: " + proceso.pid() // Muestro el número de proceso del hijo
                + " | código de salida: " + codigo); // y con qué código ha terminado
    }

    /** Prueba qué pasa si intento lanzar un programa que no existe. */
    private static void probarOrdenInexistente() {

        System.out.println("\n[PADRE] Probando una orden que no existe..."); // Aviso de la prueba

        try {
            new ProcessBuilder("orden_que_no_existe_pixel").start(); // Intento arrancar un programa que no existe

            System.out.println("La orden se ha iniciado (resultado inesperado)."); // No debería llegar aquí

        } catch (IOException e) { // Como no existe, el sistema no puede lanzarlo y salta este error

            System.out.println("No se pudo iniciar el proceso: "
                    + e.getClass().getSimpleName()); // Muestro el tipo de error (IOException)

            System.out.println("Mensaje del sistema: " + e.getMessage()); // Muestro el mensaje del sistema
        }
    }

    public static void main(String[] args) // Aquí empieza el programa
            throws IOException, InterruptedException {

        System.out.println("[PADRE] PID del programa principal: "
                + ProcessHandle.current().pid()); // Muestro el número de proceso del padre (este programa)

        convertirFoto("foto1.jpg"); // Lanzo un hijo para foto1. Sale bien (código 0)
        convertirFoto("foto2.png"); // Lanzo otro hijo para foto2. Sale bien (código 0)
        convertirFoto("foto_error.jpg"); // Lanzo otro hijo con la foto que provoca error. Termina con código 2

        probarOrdenInexistente(); // Pruebo a lanzar un programa que no existe
    }
}


import java.io.BufferedReader; // Para leer texto línea a línea
import java.io.IOException; // Error de entrada/salida
import java.io.InputStreamReader; // Convierte los bytes que llegan en texto
import java.nio.charset.StandardCharsets; // UTF-8, para que las tildes lleguen bien

/** Es el proceso hijo: recibe el nombre de una foto, "la convierte" y avisa de cómo ha ido. */
public class ConversorFoto { // Creo la clase, se llama igual que el archivo

    public static void main(String[] args) throws IOException { // Aquí empieza el programa hijo

        // Leo lo que me envía el padre
        try (BufferedReader entrada = new BufferedReader( // El try cierra solo el lector al acabar
                new InputStreamReader( // Convierte los bytes que llegan en texto
                        System.in, // Mi entrada estándar (stdin): es donde escribe el padre
                        StandardCharsets.UTF_8))) { // En UTF-8

            String foto = entrada.readLine(); // Leo una línea: el nombre de la foto que me manda el padre

            if (foto == null || foto.isBlank()) { // Si no me ha llegado nada o está vacío
                System.err.println(
                        "No se recibió el nombre de la fotografía."); // Aviso del error por la salida de errores (stderr)
                System.exit(1); // Termino con código 1 para que el padre sepa que ha fallado
            }

            if (foto.equals("foto_error.jpg")) { // Si es la foto preparada para fallar
                System.err.println(
                        "Error simulado al convertir " + foto); // Aviso del error por stderr
                System.exit(2); // Termino con código 2
            }

            try {
                Thread.sleep(500); // Hago como que convierto la foto: me quedo parado medio segundo

            } catch (InterruptedException e) { // Si alguien me interrumpe mientras espero
                Thread.currentThread().interrupt(); // Vuelvo a marcar la interrupción para no perderla
                System.err.println(
                        "Conversión interrumpida: " + foto); // Aviso del error por stderr
                System.exit(3); // Termino con código 3
            }

            System.out.println(
                    "Conversión terminada: " + foto); // Todo ha ido bien: lo escribo por stdout y el padre lo lee
        } // Aquí se cierra el lector. Al acabar main sin System.exit, el código de salida es 0
    }
}

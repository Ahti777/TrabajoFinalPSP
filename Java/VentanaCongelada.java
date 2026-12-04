import java.awt.FlowLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Ventana Swing para observar el bloqueo del hilo de interfaz y compararlo
 * con una tarea ejecutada en un hilo de trabajo.
 */
public class VentanaCongelada {

    /** Simula un trabajo pesado: el hilo que la llama se queda parado 5 segundos. */
    private static void tareaLenta() {
        try {
            Thread.sleep(5000); // 5000 ms = 5 segundos
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Vuelvo a marcar la interrupción para no perderla
        }
    }

    public static void main(String[] args) {
        // La interfaz se crea dentro del hilo de interfaz (EDT), por eso uso invokeLater
        SwingUtilities.invokeLater(() -> {
            // Creo la ventana y sus componentes
            JFrame ventana = new JFrame("PixelLote - prueba de interfaz");
            JLabel reloj = new JLabel("Hora: "); // Aquí se ve la hora en directo
            JLabel estado = new JLabel("Estado: listo"); // Aquí se ve lo que está pasando
            JButton botonMal = new JButton("Ejecutar en el hilo de interfaz (MAL)");
            JButton botonBien = new JButton("Ejecutar en segundo plano (BIEN)");

            // El reloj se actualiza cada 100 ms. Si se para, es que la ventana está bloqueada
            DateTimeFormatter formato = DateTimeFormatter.ofPattern("HH:mm:ss.S");
            Timer temporizador = new Timer(100,
                    e -> reloj.setText("Hora: " + LocalTime.now().format(formato)));
            temporizador.start();

            // Botón MAL: la tarea lenta se hace en el hilo de interfaz
            // Durante 5 segundos la ventana no se repinta ni responde, y el reloj se para
            botonMal.addActionListener(e -> {
                estado.setText("Estado: trabajando en el hilo de interfaz..."); // No llega a verse porque la ventana no se repinta
                tareaLenta();
                estado.setText("Estado: terminado; la ventana estuvo bloqueada");
            });

            // Botón BIEN: la tarea lenta se hace en otro hilo y la ventana sigue funcionando
            botonBien.addActionListener(e -> {
                estado.setText("Estado: trabajando en segundo plano...");
                Thread trabajador = new Thread(() -> {
                    tareaLenta(); // Solo se para el hilo trabajador
                    // La interfaz no se toca desde este hilo, le pido al hilo de interfaz que cambie el texto
                    SwingUtilities.invokeLater(
                            () -> estado.setText("Estado: terminado sin bloquear la ventana"));
                }, "Hilo-Trabajador"); // nombre del hilo
                trabajador.start();
            });

            ventana.setLayout(new FlowLayout()); // Pongo los componentes en fila
            ventana.add(reloj);
            ventana.add(botonMal);
            ventana.add(botonBien);
            ventana.add(estado);
            ventana.setSize(520, 180); // ancho y alto en píxeles
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Al cerrar la ventana termina el programa
            ventana.setLocationRelativeTo(null); // La centro en la pantalla
            ventana.setVisible(true); // La muestro
        });
    }
}

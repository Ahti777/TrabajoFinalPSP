import java.util.concurrent.ArrayBlockingQueue; // Una cola con tamaño fijo
import java.util.concurrent.BlockingQueue; // Cola que hace esperar a los hilos si está llena o vacía

/** Ejercicio opcional: productor-consumidor mediante BlockingQueue. */
// Un hilo mete fotos en la cola (productor) y otro las saca y las procesa (consumidor)
public class ProductorConsumidorCola { // Creo la clase, se llama igual que el archivo
    private static final int FIN = -1; // Número especial que significa "ya no hay más fotos"

    public static void main(String[] args) throws InterruptedException { // Aquí empieza el programa
        BlockingQueue<Integer> cola = new ArrayBlockingQueue<>(2); // Creo una cola donde caben como mucho 2 fotos

        Thread productor = new Thread(() -> { // Creo el hilo productor y le digo qué tiene que hacer
            try {
                for (int foto = 1; foto <= 5; foto++) { // Repito para las fotos 1, 2, 3, 4 y 5
                    cola.put(foto); // Meto la foto en la cola. Si está llena (2), espero hasta que haya hueco
                    System.out.println("Productor añade foto " + foto
                            + " | elementos en cola: " + cola.size()); // Muestro qué foto he metido y cuántas hay en la cola
                }
                cola.put(FIN); // Cuando acabo, meto el -1 para avisar al consumidor de que no hay más
            } catch (InterruptedException e) { // Si me interrumpen mientras espero en put()
                Thread.currentThread().interrupt(); // Vuelvo a marcar la interrupción para no perderla
            }
        }, "Productor"); // nombre del hilo

        Thread consumidor = new Thread(() -> { // Creo el hilo consumidor y le digo qué tiene que hacer
            try {
                while (true) { // Repito sin parar hasta que encuentre el aviso de fin
                    int foto = cola.take(); // Saco una foto de la cola. Si está vacía, espero hasta que llegue una
                    if (foto == FIN) { // Si lo que he sacado es el -1
                        break; // Salgo del bucle, ya no hay más fotos
                    }
                    System.out.println("Consumidor procesa foto " + foto); // Muestro qué foto estoy procesando
                    Thread.sleep(150); // Hago como que proceso la foto: me quedo parado 150 ms
                }
            } catch (InterruptedException e) { // Si me interrumpen mientras espero en take() o en sleep()
                Thread.currentThread().interrupt(); // Vuelvo a marcar la interrupción para no perderla
            }
        }, "Consumidor"); // nombre del hilo

        productor.start(); // Pongo en marcha el productor
        consumidor.start(); // Pongo en marcha el consumidor. Ahora trabajan los dos a la vez
        productor.join(); // El main espera a que acabe el productor
        consumidor.join(); // El main espera a que acabe el consumidor
        System.out.println("Productor y consumidor han terminado."); // Aviso de que ya ha terminado todo
    }
}

import java.util.concurrent.atomic.AtomicInteger; // Traigo AtomicInteger, un número que se puede sumar sin que los hilos se pisen

/**
 * Reproduce una condición de carrera y compara cuatro variantes:
 * sin protección, volatile, synchronized y AtomicInteger.
 * Realiza tres pruebas para poder registrar los resultados.
 */
public class Carrera { // Creo la clase, se llama igual que el archivo
    private static final int HILOS = 4; // Voy a usar 4 hilos
    private static final int VUELTAS_POR_HILO = 400_000; // Cada hilo suma 1 un total de 400.000 veces
    private static final int PRUEBAS = 3; // Repito todo el experimento 3 veces

    /** Una caja donde guardo los 4 contadores que voy a comparar. Todos empiezan en 0. */
    private static final class Contadores {
        int normal; // Contador sin ninguna protección, los hilos se pisan y se pierden sumas
        volatile int conVolatile; // Todos los hilos ven el número más nuevo, pero se siguen pisando y se pierden sumas
        int sincronizado; // Contador que voy a proteger con synchronized para que sume bien
        final Object cerrojo = new Object(); // Es la "llave": solo el hilo que la tiene puede sumar, los demás esperan
        final AtomicInteger atomico = new AtomicInteger(); // Contador especial que suma 1 de golpe, nadie se mete en medio
    }

    /** Crea los 4 hilos, cada uno suma 400.000 veces, y espera a que acaben. */
    // Recibo "incremento", que es la forma de sumar. Así uso el mismo método para los 4 contadores
    private static void lanzar(Runnable incremento) throws InterruptedException {
        Thread[] hilos = new Thread[HILOS]; // Hago un array para guardar los 4 hilos
        for (int i = 0; i < HILOS; i++) { // Repito 4 veces, una por hilo
            hilos[i] = new Thread(() -> { // Creo un hilo y le digo qué tiene que hacer
                for (int vuelta = 0; vuelta < VUELTAS_POR_HILO; vuelta++) { // Repite 400.000 veces
                    incremento.run(); // Suma 1 al contador que toque
                }
            }, "Contador-" + (i + 1)); // nombre del hilo: Contador-1, Contador-2...
            hilos[i].start(); // Pongo en marcha el hilo, ahora trabaja a la vez que los demás
        }
        for (Thread hilo : hilos) { // Recorro los 4 hilos
            hilo.join(); // El main espera a que este hilo acabe. Sin esto miraría los contadores antes de tiempo
        }
    }

    /** Hace una prueba: suma en los 4 contadores y muestra lo que ha salido. */
    private static void ejecutarPrueba(int numero) throws InterruptedException {
        Contadores c = new Contadores(); // Creo contadores nuevos, todos a 0
        int esperado = HILOS * VUELTAS_POR_HILO; // Lo que debería salir: 4 x 400.000 = 1.600.000

        lanzar(() -> c.normal++); // Los 4 hilos suman en el contador normal. Sale MENOS de lo esperado
        lanzar(() -> c.conVolatile++); // Los 4 hilos suman en el volatile. También sale MENOS
        lanzar(() -> { // Los 4 hilos suman en el sincronizado
            synchronized (c.cerrojo) { // El hilo coge la llave. Si la tiene otro, espera su turno
                c.sincronizado++; // Suma 1 sin que nadie le moleste
            } // Suelta la llave para que pase el siguiente. Sale BIEN
        });
        lanzar(c.atomico::incrementAndGet); // Los 4 hilos suman en el atómico, cada vez suma 1 de golpe. Sale BIEN
        // synchronized usa un candado: solo un hilo entra y los demás esperan bloqueados. Sirve para proteger cualquier bloque de código. 
        // AtomicInteger no bloquea: usa una instrucción del procesador (CAS) que suma 1 de golpe y, si coincide con otro hilo, reintenta al momento. Es más rápido, pero solo sirve para una variable.

        System.out.println("\nPRUEBA " + numero); // Escribo el número de prueba (\n deja una línea en blanco antes)
        System.out.println("Valor esperado: " + esperado); // Lo que debería salir
        System.out.println("Sin protección: " + c.normal); // Lo que ha salido sin protección
        System.out.println("Con volatile:   " + c.conVolatile); // Lo que ha salido con volatile
        System.out.println("synchronized:   " + c.sincronizado); // Lo que ha salido con synchronized
        System.out.println("AtomicInteger:  " + c.atomico.get()); // Lo que ha salido con AtomicInteger (get() lee el número)
    }

    public static void main(String[] args) throws InterruptedException { // Aquí empieza el programa
        System.out.println("Hilos: " + HILOS + " | Vueltas por hilo: " // Muestro cuántos hilos hay
                + VUELTAS_POR_HILO + " | Incrementos esperados: " // cuántas vueltas da cada uno
                + (HILOS * VUELTAS_POR_HILO)); // y el total. Los paréntesis hacen que primero multiplique
        System.out.println("Se realizan tres pruebas independientes."); // Aviso de que habrá 3 pruebas
        for (int prueba = 1; prueba <= PRUEBAS; prueba++) { // Repito para la prueba 1, 2 y 3
            ejecutarPrueba(prueba); // Hago la prueba
        }
        // Aviso final: los hilos no siempre se pisan, alguna vez podría salir bien por casualidad
        System.out.println("\nNota: una condición de carrera no garantiza que se pierdan "
                + "incrementos en todas las ejecuciones.");
    }
}

import java.util.concurrent.CountDownLatch;

/**
 * Demuestra la creación de los N=4 hilos de la ficha B de las dos formas:
 * 1) heredando de Thread (cuatro hilos);
 * 2) implementando Runnable y pasándolo a Thread (cuatro hilos).
 * También compara start() con run(), utiliza join(), observa estados reales
 * con getState() y configura prioridades distintas.
 */
public class HolaHilos {

    private static final int N_HILOS = 4;

    /** Primera forma: heredar de Thread y redefinir run(). */
    // Es el hilo que pone el sistema a ejecutar
    // Ya no podría heredar de nada más
    private static final class HiloFoto extends Thread { // Creo un hilo personalizado
        private final int numeroFoto; // Guardo el número de foto

        HiloFoto(int numeroFoto) {
            super("Thread-Foto-" + numeroFoto); // Le pongo nombre al hilo
            this.numeroFoto = numeroFoto; //guardo el número de la foto en la variable que guarda el hilo
        }

        @Override // De base run() no hace nada útil asique lo sobreescribo. 
        public void run() { 
            System.out.println(getName() + " convierte foto" + numeroFoto
                    + ".jpg en " + Thread.currentThread().getName()); // es el nombre del objeto hilo (super) + " convierte foto" + 
        }
    }

    /** Segunda forma: separar la tarea en una clase que implementa Runnable. */
    // Solo describe que se debe hacer, pero sin controlar los hilos
    // En uno le digo al hilo directamente que hacer pero otro me permite dar instrucciones y que lo haga cualquier hilo
    private static final class TareaFoto implements Runnable {
        private final int numeroFoto;

        TareaFoto(int numeroFoto) {
            this.numeroFoto = numeroFoto;
        }

        @Override
        public void run() {
            System.out.println(Thread.currentThread().getName()
                    + " ejecuta Runnable para foto" + numeroFoto + ".jpg");
        }
    }

    /*DEPENDIENDO DE LA IMPORTANCIA DEL HILO SE LO COLOCA AL PRINCIPIO FINAL O MEDIO, DEBIDO A QUE ES UN VECTOR
    LA PRIMERA POSICIÓN ES LA QUE MENOR PRIORIDAD TIENE
    LAS DEL MEDIO SON LAS DE PRIORIDAD MEDIA
    Y LA ÚLTIMA ES LA DE PRIORIDAD MÁS ALTA*/

    private static void configurarPrioridades(Thread[] hilos) {
        for (int i = 0; i < hilos.length; i++) {
            int prioridad;
            if (i == 0) { 
                prioridad = Thread.MIN_PRIORITY;
            } else if (i == hilos.length - 1) {
                prioridad = Thread.MAX_PRIORITY;
            } else {
                prioridad = Thread.NORM_PRIORITY;
            }
            hilos[i].setPriority(prioridad);
            System.out.println(hilos[i].getName() + " | prioridad="
                    + hilos[i].getPriority());
        }
        System.out.println("Las prioridades son orientativas; no garantizan el orden.");
    }


    private static void iniciarYEsperar(Thread[] hilos) throws InterruptedException {
        //pone en marcha los hilos, en este momento no actua la prioridad
        for (Thread hilo : hilos) {
            hilo.start();
        }
        // Sincroniza la velocidad de este hilo, si el hilo tarde el main espera y viceversa sin el uno acabaría antes que otro.
        for (Thread hilo : hilos) {
            hilo.join();
        }
        System.out.println("Han terminado los " + hilos.length + " hilos.\n");
    }

    /** Espera brevemente a que el hilo alcance el estado solicitado. */
    /* Main espera, comprobando una y otra vez, hasta que el hilo cambie al estado deseado (o se acabe el tiempo)*/
    private static boolean esperarEstado(Thread hilo, Thread.State estado,
                                         long tiempoMaximoMs) {
        long limite = System.currentTimeMillis() + tiempoMaximoMs;
        while (System.currentTimeMillis() < limite) {
            if (hilo.getState() == estado) {
                return true;
            }
            Thread.yield(); // Comprueba y no acapara la CPU con otros hilos, porque les cede el paso
        }
        return hilo.getState() == estado; //cuando ya ha temrinado el tiempo tiene una segunda oportunidad para demostrar su estado (esto en ese mismo isntante)
    }

    private static void demostrarEstados() throws InterruptedException {
        // CountDownLatch es un semáforo con el contador a 1, "en rojo"
        CountDownLatch ejecutando = new CountDownLatch(1);
        CountDownLatch detenerBucle = new CountDownLatch(1);
        CountDownLatch esperando = new CountDownLatch(1);
        CountDownLatch liberarEspera = new CountDownLatch(1);
        CountDownLatch durmiendo = new CountDownLatch(1);
        
        // Crea el objeto hilo, pero sin crear un hilo
        Thread hilo = new Thread(() -> {
            // Pone en "verde" el semaforo ejecutando
            ejecutando.countDown();
            // Cuando algo ponga en "verde" el semaforo detenerBucle,
            /*Pone en retención el hilo porque lo mete en un bucle que da vueltas hasta que se cambie el semáforo */
            while (detenerBucle.getCount() > 0) {
                Thread.onSpinWait(); //indicas al procesador que solo es para poner en espera
            }
            // Pone en "verde" el semaforo esperando
            esperando.countDown();
            try {
                liberarEspera.await(); // el hilo se duerme hasta que liberar espera esté en verde. Estado: Waiting
                durmiendo.countDown(); // pongo en verde durmiendo
                Thread.sleep(700);  // el hilo duerme 700ms
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Hilo-Estados"); //nombre del hilo
        
        // Activo el hilo
        System.out.println("ESTADOS DEL HILO (getState)");
        System.out.println("Antes de start(): " + hilo.getState()); // en que estado está antes de arrancar
        hilo.start();

        // Este trozo imprime el estado del hilo mientras está trabajando. En pantalla sale RUNNABLE.
        ejecutando.await();
        esperarEstado(hilo, Thread.State.RUNNABLE, 1000);
        System.out.println("Durante el bucle: " + hilo.getState());

        //Le da permiso al hilo para salir del bucle y después imprime que está esperando. En pantalla sale WAITING.
        detenerBucle.countDown();
        esperando.await();
        esperarEstado(hilo, Thread.State.WAITING, 1000);
        System.out.println("Esperando el permiso: " + hilo.getState());

        //Despierta al hilo y después imprime que está durmiendo con alarma. En pantalla sale TIMED_WAITING.
        liberarEspera.countDown();
        durmiendo.await();
        esperarEstado(hilo, Thread.State.TIMED_WAITING, 1000);
        System.out.println("Durante sleep(): " + hilo.getState());

        //Espera a que el hilo termine del todo y después imprime su estado. En pantalla sale TERMINATED.
        hilo.join();
        System.out.println("Después de join(): " + hilo.getState());
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Ficha B: N=" + N_HILOS + " hilos por cada modalidad.\n");

        // PRIMERA MODALIDAD: cuatro objetos que heredan de Thread.
        System.out.println("DEMO 1: N=4 usando herencia de Thread");
        Thread[] medianteThread = new Thread[N_HILOS];
        for (int i = 0; i < N_HILOS; i++) {
            medianteThread[i] = new HiloFoto(i + 1);
        }
        configurarPrioridades(medianteThread);
        iniciarYEsperar(medianteThread);

        // SEGUNDA MODALIDAD: cuatro objetos Thread que reciben tareas Runnable.
        System.out.println("DEMO 2: N=4 usando Runnable");
        Thread[] medianteRunnable = new Thread[N_HILOS];
        for (int i = 0; i < N_HILOS; i++) {
            Runnable tarea = new TareaFoto(i + 1);
            medianteRunnable[i] = new Thread(tarea, "Runnable-Foto-" + (i + 1));
        }
        configurarPrioridades(medianteRunnable);
        iniciarYEsperar(medianteRunnable);

        // run() llamado directamente NO crea un hilo nuevo.
        System.out.println("LLAMAR A run() DIRECTAMENTE");
        HiloFoto directo = new HiloFoto(99);
        directo.run();
        System.out.println("La llamada directa a run() se ejecutó en: "
                + Thread.currentThread().getName() + "\n");

        demostrarEstados();
    }
}


#include <stdio.h>      // printf(), perror(), fflush()
#include <stdlib.h>     // EXIT_SUCCESS, EXIT_FAILURE
#include <sys/types.h>  // Tipo pid_t
#include <sys/wait.h>   // waitpid(), WIFEXITED(), WEXITSTATUS()
#include <unistd.h>     // fork(), execvp(), getpid(), getppid(), _exit()

/*
 * Esta función:
 * 1. Crea un proceso hijo con fork().
 * 2. El hijo modifica su copia de una variable.
 * 3. El hijo ejecuta una orden del sistema con execvp().
 * 4. El padre espera con waitpid().
 * 5. El padre comprueba cómo ha terminado el hijo.
 */
static int lanzar_orden(char *const orden[]) {

    // Variable local que comienza valiendo 100.
    int contador = 100;

    // Mostramos el PID del padre y el valor inicial.
    printf("\n[PADRE] Antes de fork: PID=%ld | contador=%d\n",
           (long)getpid(), contador);

    // Fuerza a mostrar el texto inmediatamente.
    fflush(stdout);

    // Creamos un proceso hijo.
    pid_t pid = fork();

    // Si fork devuelve -1, significa que ha ocurrido un error.
    if (pid == -1) {
        perror("fork");
        return -1;
    }

    // Si fork devuelve 0, estamos dentro del proceso hijo.
    if (pid == 0) {

        // El hijo incrementa SU copia de contador.
        contador++;

        // Mostramos sus identificadores y su contador.
        printf("[HIJO] PID=%ld | PPID=%ld | copia del contador=%d\n",
               (long)getpid(), (long)getppid(), contador);

        // Indicamos qué orden va a ejecutar.
        printf("[HIJO] Voy a ejecutar: %s\n", orden[0]);

        fflush(stdout);

        // Sustituye el programa actual del hijo por la orden indicada.
        execvp(orden[0], orden);

        // IMPORTANTE:
        // Si execvp funciona, nunca llegamos aquí.
        // Solo se ejecuta si no ha podido lanzar la orden.
        perror(orden[0]);

        // Termina el hijo con código 127 (error al ejecutar la orden).
        _exit(127);
    }

    // Si llegamos aquí, estamos en el proceso padre.
    // fork devuelve al padre el PID del hijo que acaba de crear.
    printf("[PADRE] He creado el proceso hijo PID=%ld\n", (long)pid);

    fflush(stdout);

    // Variable donde waitpid guardará información sobre el final del hijo.
    int estado = 0;

    // El padre espera a que termine ESE proceso hijo.
    if (waitpid(pid, &estado, 0) == -1) {
        perror("waitpid");
        return -1;
    }

    // El padre conserva su contador en 100.
    printf("[PADRE] Tras waitpid: contador=%d\n", contador);

    // Comprobamos si el hijo terminó normalmente.
    if (WIFEXITED(estado)) {

        // Recuperamos el código de salida del hijo.
        int codigo = WEXITSTATUS(estado);

        printf("[PADRE] El hijo termino con codigo %d\n", codigo);

        return codigo;
    }

    // Comprobamos si el hijo terminó debido a una señal.
    if (WIFSIGNALED(estado)) {

        // Recuperamos el número de la señal que lo terminó.
        int senal = WTERMSIG(estado);

        printf("[PADRE] El hijo termino por la senal %d\n", senal);

        return 128 + senal;
    }

    // Si no se cumple ninguna de las condiciones anteriores,
    // mostramos que terminó de una manera no habitual.
    printf("[PADRE] El hijo termino en un estado no habitual\n");

    return -1;
}

int main(void) {

    // Primera orden: muestra información del sistema operativo.
    // NULL indica el final del array de argumentos.
    char *orden_correcta[] = {"uname", "-a", NULL};

    // Segunda orden: simulamos una orden que no existe.
    char *orden_inexistente[] = {"orden_inventada_pixel", NULL};

    printf("DEMOSTRACION: fork() + execvp() + waitpid()\n");
    printf("La variable contador empieza en 100 en cada prueba.\n");

    // Ejecutamos la primera orden.
    int codigo_correcto = lanzar_orden(orden_correcta);

    if (codigo_correcto < 0) {
        return EXIT_FAILURE;
    }

    printf("Codigo de uname: %d\n", codigo_correcto);

    // Ejecutamos la orden inexistente.
    int codigo_inexistente = lanzar_orden(orden_inexistente);

    if (codigo_inexistente < 0) {
        return EXIT_FAILURE;
    }

    printf("Codigo de la orden inexistente: %d\n", codigo_inexistente);

    // El programa principal termina correctamente.
    return EXIT_SUCCESS;
}

#include <stdio.h>
#include <stdlib.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <unistd.h>

int main(void) {
    int contador = 100;

    printf("[ANTES] Proceso principal PID=%ld\n", (long)getpid());
    fflush(stdout);

    pid_t pid = fork();
    if (pid == -1) {
        perror("fork");
        return EXIT_FAILURE;
    }

    if (pid == 0) {
        /* El hijo modifica su copia privada de la variable. */
        contador++;
        printf("[HIJO]  PID=%ld | PPID=%ld | contador=%d\n",
               (long)getpid(), (long)getppid(), contador);
        return EXIT_SUCCESS;
    }

    /* El padre espera a que termine el hijo. */
    if (waitpid(pid, NULL, 0) == -1) {
        perror("waitpid");
        return EXIT_FAILURE;
    }

    printf("[PADRE] PID=%ld | PPID=%ld | hijo=%ld | contador=%d\n",
           (long)getpid(), (long)getppid(), (long)pid, contador);

    return EXIT_SUCCESS;
}

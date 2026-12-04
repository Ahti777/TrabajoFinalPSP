#include <stdio.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <unistd.h>

int main(void) {
    /* Ficha B: esta expresión debe crear 5 procesos en total. */
    if (fork() > 0) {
        fork();
        fork();
    }

    printf("Soy el proceso PID=%ld | PPID=%ld\n",
           (long)getpid(), (long)getppid());
    fflush(stdout);

    /* Cada proceso espera a los hijos que haya creado. */
    while (wait(NULL) > 0) {
        /* Espera hasta que no queden hijos. */
    }

    return 0;
}

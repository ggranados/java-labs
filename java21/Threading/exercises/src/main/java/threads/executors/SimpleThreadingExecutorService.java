package threads.executors;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Ejemplo básico de ExecutorService: un pool de tres hilos ejecuta la misma
 * tarea tres veces de forma concurrente.
 *
 * Conceptos: Runnable, newFixedThreadPool(), submit(), shutdown(),
 * awaitTermination(), shutdownNow() e interrupción.
 *
 * Cierre ordenado: shutdown() deja de aceptar tareas; awaitTermination() espera
 * hasta 30 segundos a que terminen. Si no terminan, shutdownNow() intenta
 * interrumpirlas y se espera hasta 5 segundos más.
 *
 * Qué observar: el orden de las líneas impresas puede cambiar entre ejecuciones,
 * porque el planificador (scheduler) decide cuándo corre cada hilo.
 */
public class SimpleThreadingExecutorService {

    public static void main(String[] args) throws InterruptedException {
        Runnable task = () ->{
            for (int i = 1; i <= 5; i++){
                System.out.println("Iteration: " + i + " in thread: " + Thread.currentThread().getName());
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        } ;

        ExecutorService executor = Executors.newFixedThreadPool(3);

        executor.submit(task);
        executor.submit(task);
        executor.submit(task);

        executor.shutdown();

        executor.shutdown();

        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                executor.shutdownNow();

                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    System.out.println("Executor did not terminate");
                }
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        System.out.println("All threads finished execution");
    }
}

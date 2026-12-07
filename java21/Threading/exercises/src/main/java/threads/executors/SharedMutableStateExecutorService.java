package threads.executors;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

/**
 * Estado mutable compartido usando ExecutorService (pool de hilos).
 *
 * En vez de crear cada Thread a mano, se envían tareas a un pool que
 * administra y reutiliza los hilos.
 *
 * Atención: esta versión NO es thread-safe. Tiene dos problemas:
 *  1. increment() no está sincronizado: count++ son tres pasos (leer, sumar,
 *     escribir) y al intercalarse se pierden incrementos (condición de carrera).
 *  2. main no espera a las tareas: shutdown() no bloquea, así que el total
 *     puede imprimirse antes de que terminen.
 *
 * Qué observar: el total suele ser menor que 3_000_000 (incluso 0) y cambia
 * entre ejecuciones.
 *
 * Para corregirlo: hacer increment() synchronized (o usar AtomicInteger) y,
 * después de shutdown(), llamar a executor.awaitTermination(...).
 */
public class SharedMutableStateExecutorService {
    public static void main(String[] args) throws InterruptedException {

        long start = System.nanoTime();
        AtomicCounter  counter = new AtomicCounter();

        Runnable task = () -> {
            System.out.println("Incrementando desde el thread: " + Thread.currentThread().getName());
            IntStream.range(0,1000_000).forEach(i -> {
                counter.increment();
                }
            );
        };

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

        System.out.println("Total incrementado en contador: " + counter.getCount());
        long elapsed = System.nanoTime() - start;
        System.out.println("Elapsed: " + elapsed / 1_000_000 + " ms");
}


    public static class AtomicCounter{
        private final AtomicInteger count = new AtomicInteger(0);
        public void increment(){
            count.incrementAndGet();
        }
        public int getCount(){
            return count.get();
        }

    }
}

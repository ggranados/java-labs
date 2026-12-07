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
 * Las tres tareas (Runnable) comparten un mismo contador mutable, por lo que
 * necesita protección:
 *  1. Atomicidad: AtomicInteger.incrementAndGet() hace leer-sumar-escribir como
 *     un solo paso indivisible, así no se pierden incrementos.
 *  2. Espera: shutdown() no bloquea, así que main usa awaitTermination() antes
 *     de leer el total.
 *
 * Qué observar: el total es 3_000_000 si las tareas terminan dentro del tiempo
 * de espera. El orden de los mensajes de cada hilo puede cambiar.
 *
 * Comparar con SimpleThreadingExecutorAndCallables, que evita compartir estado.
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

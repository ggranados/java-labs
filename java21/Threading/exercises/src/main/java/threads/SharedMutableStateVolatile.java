package threads;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

/**
 * Contraejemplo: volatile NO basta para un contador.
 *
 * volatile garantiza visibilidad (cada lectura ve la última escritura), pero no
 * atomicidad. count++ sigue siendo leer, sumar y escribir.
 *
 * Qué observar: el total suele ser menor que 3_000_000 y cambia entre ejecuciones.
 */
public class SharedMutableStateVolatile {
    public static void main(String[] args) throws InterruptedException {

        long start = System.nanoTime();
        VolatileCounter counter = new VolatileCounter();

        Runnable task = () -> {
            System.out.println("Incrementando desde el thread: " + Thread.currentThread().getName());
            IntStream.range(0,1000_000).forEach(i -> {
                counter.increment();
                }
            );
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        Thread t3 = new Thread(task);

        t1.setName("t1");
        t2.setName("t2");
        t3.setName("t3");

        t1.start();
        t2.start();
        t3.start();

        t1.join();
        t2.join();
        t3.join();

        System.out.println("Total incrementado en contador: " + counter.getCount());
        long elapsed = System.nanoTime() - start;
        System.out.println("Elapsed: " + elapsed / 1_000_000 + " ms");
}


    public static class VolatileCounter {
        private volatile int count = 0;
        public void increment(){
            count++;
        }
        public int getCount(){
            return count;
        }
    }
}

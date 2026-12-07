package threads;

import java.util.stream.IntStream;

/**
 * Estado mutable compartido protegido con synchronized.
 *
 * Problema: count++ son tres pasos (leer, sumar, escribir). Si dos hilos los
 * intercalan, se pierden incrementos (condición de carrera).
 *
 * Solución aquí: exclusión mutua. Solo un hilo a la vez ejecuta increment().
 *
 * Comparar con SharedMutableStateVolatile y SharedMutableStateAtomic.
 */
public class SharedMutableStateSynchronized {
    public static void main(String[] args) throws InterruptedException {

        long start = System.nanoTime();
        Counter  counter = new Counter();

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


    public static class Counter{
        private int count = 0;
        public synchronized void increment(){
            count ++;
        }
        public int getCount(){
            return count;
        }
    }
}

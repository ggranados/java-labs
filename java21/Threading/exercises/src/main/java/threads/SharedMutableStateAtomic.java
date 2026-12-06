package threads;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

/**
 * Estado mutable compartido usando AtomicInteger.
 *
 * Las operaciones atómicas hacen leer-sumar-escribir como un solo paso
 * indivisible, apoyándose en instrucciones del procesador, sin locks (lock-free).
 *
 * Qué observar: el total es 3_000_000. Comparar el tiempo con la versión
 * synchronized; el resultado depende de la máquina y de la contención.
 */
public class SharedMutableStateAtomic {
    public static void main(String[] args) throws InterruptedException {

        // Medición simple para comparar las tres variantes. Incluye la creación de hilos,
        // los println y el calentamiento del JIT: es orientativa, no un benchmark riguroso
        // (para eso existe JMH).
        long start = System.nanoTime();
        AtomicCounter  counter = new AtomicCounter();

        // Cada hilo incrementa el MISMO contador un millón de veces.
        // Resultado esperado con 3 hilos: 3_000_000.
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

        // Los tres hilos compiten por actualizar el estado compartido.
        t1.start();
        t2.start();
        t3.start();

        // Esperar a todos antes de leer. Además, join() garantiza (happens-before)
        // que main ve todo lo que escribieron los hilos terminados.
        t1.join();
        t2.join();
        t3.join();

        System.out.println("Total incrementado en contador: " + counter.getCount());
        long elapsed = System.nanoTime() - start;
        System.out.println("Elapsed: " + elapsed / 1_000_000 + " ms");
}


    public static class AtomicCounter{
        // final: la referencia no cambia; el valor interno sí, de forma atómica.
        // AtomicInteger también garantiza visibilidad, igual que volatile.
        private final AtomicInteger count = new AtomicInteger(0);
        public void increment(){
            // Suma 1 de forma atómica. La idea base es CAS (compare-and-set): escribir solo
            // si el valor no cambió desde que se leyó; si cambió, reintentar.
            // Ideal para una sola variable. Para mantener consistentes varias a la vez,
            // usar synchronized o un Lock.
            count.incrementAndGet();
        }
        public int getCount(){
            return count.get();
        }
    }
}

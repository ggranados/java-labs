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

        // Medición simple para comparar las tres variantes. Incluye la creación de hilos,
        // los println y el calentamiento del JIT: es orientativa, no un benchmark riguroso
        // (para eso existe JMH).
        long start = System.nanoTime();
        Counter  counter = new Counter();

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


    // Clase thread-safe para este uso: el estado es privado y solo cambia
    // mediante un método sincronizado.
    public static class Counter{
        private int count = 0;
        // synchronized en un método de instancia toma el monitor (lock) de this.
        // Da atomicidad y visibilidad. Costo: los demás hilos deben esperar su turno.
        public synchronized void increment(){
            count ++;
        }
        // Sin synchronized: es seguro aquí porque se lee después de los join().
        // Si se leyera mientras otros hilos escriben, también debería sincronizarse.
        public int getCount(){
            return count;
        }
    }
}

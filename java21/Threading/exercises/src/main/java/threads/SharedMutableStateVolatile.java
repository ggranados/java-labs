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

        // Medición simple para comparar las tres variantes. Incluye la creación de hilos,
        // los println y el calentamiento del JIT: es orientativa, no un benchmark riguroso
        // (para eso existe JMH).
        long start = System.nanoTime();
        VolatileCounter counter = new VolatileCounter();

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


    public static class VolatileCounter {
        // volatile sirve, por ejemplo, para una bandera que un hilo escribe y otros leen.
        // No sirve cuando el nuevo valor depende del anterior.
        private volatile int count = 0;
        public void increment(){
            // Condición de carrera: t1 y t2 leen 10, ambos escriben 11 y se pierde un incremento.
            count++;
        }
        public int getCount(){
            return count;
        }
    }
}

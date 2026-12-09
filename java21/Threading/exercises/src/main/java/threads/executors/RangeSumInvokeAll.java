package threads.executors;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;
import java.util.stream.LongStream;

/**
 * Dividir y combinar con invokeAll(): la suma de 1 a 1_000_000 se reparte en tres
 * rangos que se calculan en un pool de tres hilos, y main suma los parciales.
 *
 * Conceptos: Callable, invokeAll(), Future, Future.state(), ExecutionException y
 * try-with-resources.
 *
 * Sin estado compartido: cada tarea trabaja sobre su propio rango y devuelve su
 * resultado. Los rangos son contiguos, sin solapes ni huecos.
 *
 * Comportamiento de invokeAll():
 *  - Bloquea hasta que todas las tareas terminan, así que después get() no espera.
 *  - Devuelve los Future en el mismo orden que la lista de tareas, aunque las
 *    tareas puedan ejecutarse y terminar en otro orden.
 *  - No lanza las excepciones de las tareas: el Future queda en estado FAILED y
 *    get() lanza ExecutionException, con la causa original en getCause().
 *
 * Qué observar: tres estados SUCCESS, los parciales en el orden de las tareas y
 * un total de 500_000_500_000.
 */
public class RangeSumInvokeAll {

    public static void main(String[] args) {
        try (ExecutorService executor = Executors.newFixedThreadPool(3)) {
            List<Callable<Long>> tasks = List.of(
                    sumRange(1, 333_333),
                    sumRange(333_334, 666_666),
                    sumRange(666_667, 1_000_000));
            List<Future<Long>> futures = executor.invokeAll(tasks);
            futures.forEach(f -> System.out.println(f.state()));


            long accumulated = futures.stream().mapToLong(f -> {
                try {
                    return f.get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                } catch (ExecutionException e) {
                    throw new RuntimeException(e);
                }
            }).peek(System.out::println).sum();

            System.out.println("Total accumulated: " + accumulated);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }


    }

    /**
     * Crea una tarea que suma los enteros de un rango.
     *
     * @param from primer número del rango, incluido
     * @param to   último número del rango, incluido
     * @return tarea que devuelve la suma del rango
     */
    public static Callable<Long> sumRange(int from, int to) {
        return () -> LongStream.rangeClosed(from, to).sum();
    }
}

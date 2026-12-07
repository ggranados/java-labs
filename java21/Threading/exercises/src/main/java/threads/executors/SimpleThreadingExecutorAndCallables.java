package threads.executors;

import java.util.concurrent.*;

/**
 * Cálculos independientes con Callable: un pool de tres hilos ejecuta tres veces
 * la suma de 1 a 1_000_000 y main combina los resultados.
 *
 * Conceptos: Callable, Future, get(), newFixedThreadPool(), submit() y
 * try-with-resources.
 *
 * Sin estado compartido: cada ejecución tiene su propia variable local res y
 * devuelve su resultado, así que no se necesita synchronized ni clases atómicas.
 * get() bloquea hasta que la tarea termina y garantiza que main vea el resultado.
 *
 * Se usa Long porque cada suma (500_000_500_000) no cabe en un int.
 *
 * Cierre: ExecutorService es AutoCloseable (desde Java 19). Al salir del
 * try-with-resources, incluso por una excepción, close() deja de aceptar tareas
 * y espera, sin límite de tiempo, a que terminen las ya enviadas.
 *
 * Qué observar: el total es siempre 1_500_001_500_000.
 */
public class SimpleThreadingExecutorAndCallables {

    public static void main(String[] args) throws InterruptedException {
        Callable<Long> task= () -> {
            long res = 0;
            for (int i = 1; i <= 1_000_000; i++){
                res += i;
            }
            return res;
        } ;

        long accumulated = 0L;
        try(ExecutorService executor = Executors.newFixedThreadPool(3)){

            Future<Long> f1 = executor.submit(task);
            Future<Long> f2 = executor.submit(task);
            Future<Long> f3 =executor.submit(task);
            accumulated = f1.get() + f2.get() + f3.get();

        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }

        System.out.println("Total accumulated: " + accumulated);
    }
}

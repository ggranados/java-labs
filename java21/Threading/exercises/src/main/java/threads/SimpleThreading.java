package threads;

/**
 * Ejemplo básico de hilos: tres hilos ejecutan la misma tarea de forma concurrente.
 *
 * Conceptos: Runnable, start(), sleep(), join() e interrupción.
 *
 * Qué observar: el orden de las líneas impresas puede cambiar entre ejecuciones,
 * porque el planificador (scheduler) decide cuándo corre cada hilo.
 */
public class SimpleThreading {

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

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        Thread t3 = new Thread(task);

        t1.setName("Thread 1");
        t2.setName("Thread 2");
        t3.setName("Thread 3");

        t1.start();
        t2.start();
        t3.start();

        t1.join();
        t2.join();
        t3.join();

        System.out.println("All threads finished execution");
    }
}

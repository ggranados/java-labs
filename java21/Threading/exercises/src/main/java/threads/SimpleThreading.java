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
        // Runnable describe QUÉ hacer; Thread es QUIEN lo ejecuta.
        // La misma instancia se puede compartir entre varios hilos. Aquí es seguro porque
        // la variable i es local: cada hilo tiene su propia copia en su pila.
        Runnable task = () ->{
            for (int i = 1; i <= 5; i++){
                System.out.println("Iteration: " + i + " in thread: " + Thread.currentThread().getName());
                // sleep() pausa solo el hilo actual; los demás siguen avanzando.
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    // Al lanzar InterruptedException se borra la marca de interrupción.
                    // Se restaura para que el código que llama pueda enterarse.
                    // Ojo: el for no revisa la marca, así que sigue iterando y el siguiente
                    // sleep() volverá a lanzar la excepción. Para detenerse, agregar un break.
                    Thread.currentThread().interrupt();
                }
            }
        } ;

        // Crear el objeto Thread todavía no inicia nada (estado NEW).
        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        Thread t3 = new Thread(task);

        // Un nombre descriptivo facilita leer logs y depurar.
        t1.setName("Thread 1");
        t2.setName("Thread 2");
        t3.setName("Thread 3");

        // start() crea un hilo nuevo y en él invoca run().
        // Llamar run() directamente ejecutaría la tarea en el hilo main, sin concurrencia.
        t1.start();
        t2.start();
        t3.start();

        // join() bloquea al hilo main hasta que el otro hilo termine.
        // Sin estos join(), el mensaje final podría imprimirse antes de tiempo.
        t1.join();
        t2.join();
        t3.join();

        System.out.println("All threads finished execution");
    }
}

package threads;

import java.util.stream.IntStream;

public class SharedMutableStateSynchronized {
    public static void main(String[] args) throws InterruptedException {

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

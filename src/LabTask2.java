public class LabTask2 {

    // Shared counter
    private static int counter = 0;

    // Object used for synchronization
    private static final Object lock = new Object();

    static class CounterThread extends Thread {
        @Override
        public void run() {
            for (int i = 0; i < 100; i++) {
                incrementCounter();
            }
        }

        // Synchronized increment to avoid race conditions
        private void incrementCounter() {
            synchronized (lock) {
                counter++;
            }
        }
    }

    public static void main(String[] args) {
        Thread t1 = new CounterThread();
        Thread t2 = new CounterThread();
        Thread t3 = new CounterThread();

        t1.start();
        t2.start();
        t3.start();

        try {
            t1.join();
            t2.join();
            t3.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Final counter value: " + counter);
        System.out.println("Expected value: 300");
    }
}



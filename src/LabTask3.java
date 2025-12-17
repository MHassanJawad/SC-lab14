import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class LabTask3 {

    // Shared thread-safe list
    private static final List<String> sharedList = new CopyOnWriteArrayList<>();

    static class WriterThread extends Thread {
        private final String name;

        WriterThread(String name) {
            this.name = name;
        }

        @Override
        public void run() {
            for (int i = 1; i <= 5; i++) {
                String value = name + "-item-" + i;
                sharedList.add(value);
                System.out.println(name + " added: " + value);
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    static class ReaderThread extends Thread {
        private final String name;

        ReaderThread(String name) {
            this.name = name;
        }

        @Override
        public void run() {
            for (int i = 0; i < 5; i++) {
                System.out.println(name + " sees list: " + sharedList);
                try {
                    Thread.sleep(60);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    public static void main(String[] args) {
        Thread writer1 = new WriterThread("Writer1");
        Thread writer2 = new WriterThread("Writer2");
        Thread reader1 = new ReaderThread("Reader1");
        Thread reader2 = new ReaderThread("Reader2");

        writer1.start();
        writer2.start();
        reader1.start();
        reader2.start();

        try {
            writer1.join();
            writer2.join();
            reader1.join();
            reader2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Final list content: " + sharedList);
    }
}



import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class LabTask4 {

    // Bank account class with thread-safe balance
    static class BankAccount {
        // Using AtomicInteger for atomic operations on balance
        private final AtomicInteger balance = new AtomicInteger(0);

        public BankAccount(int initialBalance) {
            balance.set(initialBalance);
        }

        public void deposit(int amount) {
            if (amount <= 0) return;
            int newBalance = balance.addAndGet(amount);
            System.out.println(Thread.currentThread().getName() +
                    " deposited " + amount + ", new balance: " + newBalance);
        }

        public void withdraw(int amount) {
            if (amount <= 0) return;

            // Simple synchronized block to avoid overdrawing during check-then-act
            synchronized (this) {
                int current = balance.get();
                if (current >= amount) {
                    int newBalance = balance.addAndGet(-amount);
                    System.out.println(Thread.currentThread().getName() +
                            " withdrew " + amount + ", new balance: " + newBalance);
                } else {
                    System.out.println(Thread.currentThread().getName() +
                            " tried to withdraw " + amount + " but insufficient funds. Current balance: " + current);
                }
            }
        }

        public int getBalance() {
            return balance.get();
        }
    }

    // Client thread performing random deposits and withdrawals
    static class ClientThread extends Thread {
        private final BankAccount account;
        private final Random random = new Random();

        public ClientThread(String name, BankAccount account) {
            super(name);
            this.account = account;
        }

        @Override
        public void run() {
            for (int i = 0; i < 10; i++) {
                boolean deposit = random.nextBoolean();
                int amount = 10 + random.nextInt(90); // 10 to 99

                if (deposit) {
                    account.deposit(amount);
                } else {
                    account.withdraw(amount);
                }

                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    public static void main(String[] args) {
        BankAccount account = new BankAccount(500);
        System.out.println("Initial balance: " + account.getBalance());

        Thread client1 = new ClientThread("Client-1", account);
        Thread client2 = new ClientThread("Client-2", account);
        Thread client3 = new ClientThread("Client-3", account);

        client1.start();
        client2.start();
        client3.start();

        try {
            client1.join();
            client2.join();
            client3.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Final balance: " + account.getBalance());
    }
}



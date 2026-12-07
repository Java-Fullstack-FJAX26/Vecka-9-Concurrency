import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class AtomicSolutionDemo {
    // Trådsäker atomär räknare
    private static final AtomicInteger counter = new AtomicInteger(0);

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== START DEMO 4: AtomicInteger ===");

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            
            Runnable incrementTask = () -> {
                for (int i = 0; i < 10_000; i++) {
                    counter.incrementAndGet(); // Atomär operation på CPU-nivå
                }
            };

            executor.submit(incrementTask);
            executor.submit(incrementTask);
        }

        // Garanterat 20 000 varje gång!
        System.out.println("Förväntat: 20000 | Faktiskt värde: " + counter.get());
    }
}
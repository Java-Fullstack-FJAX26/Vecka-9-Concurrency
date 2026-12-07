import java.util.concurrent.*;

public class VirtualThreadDemo {

    public static void main(String[] args) throws Exception {
        System.out.println("=== START DEMO 5: Virtual Threads (Java 21+) ===");

        long start = System.currentTimeMillis();

        // Skapa en trådpool som skapar en NY virtuell tråd för VARJE uppgift
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 1; i <= 10000; i++) {
                final int taskId = i;
                executor.submit(() -> {
                    Thread.sleep(1000); // Simulerar I/O-blockering
                    IO.println(taskId);
                    return taskId;
                });
            }
        } // Väntar in alla 1000 virtuella trådar

        long duration = System.currentTimeMillis() - start;
        System.out.println("1000 virtuella trådar exekverades på totalt: " + duration + " ms");
    }
}

import java.util.concurrent.*;

public class RaceConditionDemo {
    // Delat tillstånd som BÅDA trådarna kommer att ändra i
    private static int counter = 0;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== START DEMO 3: Race Condition ===");

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            
            // Task som ökar räknaren 10 000 gånger
            Runnable incrementTask = () -> {
                for (int i = 0; i < 10_000; i++) {
                    counter++; // INTE atomärt! (Läs -> Öka -> Skriv)
                }
            };

            // Starta två trådar parallellt mot samma variabel
            executor.submit(incrementTask);
            executor.submit(incrementTask);
        } // try-with-resources väntar tills båda trådarna kört klart

        // Förväntat resultat: 20 000
        // Faktiskt resultat: T.ex. 13 412 eller 18 905!
        System.out.println("Förväntat: 20000 | Faktiskt värde på counter: " + counter);
    }
}
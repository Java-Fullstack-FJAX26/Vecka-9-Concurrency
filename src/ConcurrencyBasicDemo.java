import java.util.concurrent.*;

public class ConcurrencyBasicDemo {

    public static void main(String[] args) throws Exception {
        IO.println("=== START DEMO 1: No Threads ===");   
        long start1 = System.currentTimeMillis();
        simulateApiCall("Tjänst A1 (Väder)", 1000);
        simulateApiCall("Tjänst B1 (Valuta)", 1000);
        simulateApiCall("Tjänst C1 (Nyheter)", 1000);
        long duration = System.currentTimeMillis() - start1;
        System.out.println("Total exekveringstid sekventiellt: " + duration + " ms");

        System.out.println("=== START DEMO 2: ExecutorService ===");
        
        // 1. Skapa en trådpool med 3 trådar
        try (ExecutorService executor = Executors.newFixedThreadPool(3)) {
            
            long start2 = System.currentTimeMillis();

            // 2. Definiera tre oberoende uppgifter (Callable returnerar ett resultat)
            Callable<String> task1 = () -> simulateApiCall("Tjänst A2 (Väder)", 1000);
            Callable<String> task2 = () -> simulateApiCall("Tjänst B2 (Valuta)", 1000);
            Callable<String> task3 = () -> simulateApiCall("Tjänst C2 (Nyheter)", 1000);

            // 3. Skicka uppgifterna till trådpoolen (exekveras i bakgrunden)
            Future<String> future1 = executor.submit(task1);
            Future<String> future2 = executor.submit(task2);
            Future<String> future3 = executor.submit(task3);

            // 4. Hämta resultaten (future.get() blockerar tills respektive tråd är klar)
            System.out.println(future1.get());
            System.out.println(future2.get());
            System.out.println(future3.get());

            duration = System.currentTimeMillis() - start2;
            System.out.println("Total exekveringstid parallellt: " + duration + " ms");
        }
    }

    private static String simulateApiCall(String name, int delayMs) throws InterruptedException {
        Thread.sleep(delayMs);
        return "Svar från " + name + " [Tråd: " + Thread.currentThread().getName() + "]";
    }
}
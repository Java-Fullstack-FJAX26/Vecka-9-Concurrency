# Workshop: Concurrency och Parallellism i Java

## Syfte och Lärandemål
Denna workshop ger dig praktisk erfarenhet av trådhantering och parallell exekvering i Java. Efter genomförd workshop ska du kunna:

* Använda `ExecutorService` för att exekvera oberoende uppgifter i bakgrundstrådar.
* Hantera asynkrona resultat och tidsmätning med `Callable` och `Future`.
* Identifiera och framkalla en *Race Condition* vid delat tillstånd.
* Åtgärda tillståndskrockar med atomära datatyper (`AtomicInteger`).
* Tillämpa virtuella trådar (`Virtual Threads`) i Java 21+ för storskalig exekvering.

---

## Övning 1: Från Sekventiell till Parallell Exekvering

### Bakgrund
När flera oberoende uppgifter (t.ex. nätverksanrop, databasfrågor eller beräkningar) körs sekventiellt i huvudtråden tvingas programmet vänta på att varje enskild uppgift ska bli klar innan nästa påbörjas. Genom att flytta uppgifterna till en `ExecutorService` kan de exekveras parallellt.

### Uppgift
1. Skapa en metod `simuleraHamtning(String kalla, int fordrojsningMs)` som sover i angivet antal millisekunder och returnerar en beskrivande textsträng.
2. Skriv en sekventiell lösning som anropar metoden tre gånger i rad med 1000 ms fördröjning per anrop. Mät totaltiden med `System.currentTimeMillis()`.
3. Gör om lösningen så att den använder en `ExecutorService` med en trådpool på 3 trådar (`Executors.newFixedThreadPool(3)`).
4. Skapa tre `Callable<String>`-uppgifter och skicka in dem till trådpoolen med `submit()`.
5. Hämta resultaten med `future.get()` och skriv ut dem.

### Förväntat resultat
* Sekventiell exekvering ska ta ca 3000 ms.
* Parallell exekvering ska ta ca 1000 ms.

### Reflektionsfråga
Vad händer om du ändrar trådpoolens storlek från 3 till 1 tråd? Varför?

---

## Övning 2: Identifiera och Framkalla en Race Condition

### Bakgrund
En *Race Condition* uppstår när två eller flera trådar samtidigt läser och modifierar samma delade variabel utan synkronisering. Eftersom operationer som `counter++` består av tre separata steg (Läs -> Öka -> Skriv) kan trådarnas operationer flätas samman på ett osäkert sätt.

### Uppgift
1. Skapa en klass med en statisk variabel `private static int counter = 0;`.
2. Skapa en `Runnable`-uppgift som i en loop ökar `counter` med 1 totalt 10 000 gånger.
3. Skapa en `ExecutorService` med 2 trådar.
4. Skicka in två instanser av uppgiften till trådpoolen så att båda trådarna exekverar loopen samtidigt.
5. Stäng trådpoolen och vänta tills båda trådarna är klara.
6. Skriv ut det slutgiltiga värdet på `counter`. Kör programmet flera gånger i rad.

### Förväntat resultat
Det slutgiltiga värdet kommer sannolikt inte att nå förväntade 20 000, utan variera vid varje körning (t.ex. 12 450, 16 890, 18 100).

### Reflektionsfråga
Varför blir inte summan 20 000 trots att koden i loopen exekverats exakt 20 000 gånger totalt?

---

## Övning 3: Trådsäkerhet med Atomära Datatyper

### Bakgrund
För att förhindra krockar vid delat tillstånd kan vi använda trådsäkra datatyper från paketet `java.util.concurrent.atomic`. En `AtomicInteger` garanterar att operationer som uppräkning sker atomärt (som en enda odelbar operation på hårdvarunivå).

### Uppgift
1. Bygg vidare på koden från Övning 2.
2. Ersätt `int counter` med `AtomicInteger counter = new AtomicInteger(0);`.
3. Ändra loopen så att den använder `counter.incrementAndGet()` i stället för `counter++`.
4. Exekvera programmet flera gånger och verifiera resultatet.

### Förväntat resultat
Slutresultatet ska blivit exakt 20 000 vid varje körning, oavsett hur många gånger programmet exekveras.

### Extrautmaning
Prova att lösa samma problem med ett `synchronized`-block i stället för `AtomicInteger`. Vad är skillnaden i läsbarhet och prestanda?

---

## Övning 4: Storskalig Exekvering med Virtuella Trådar (Java 21+)

### Bakgrund
Traditionella plattformstrådar mappar direkt mot operativsystemets trådar, vilket gör dem minneskritiska och dyra att skapa i tusental. Virtuella trådar (`Virtual Threads`) är lättviktsresurser som hanteras helt av JVM:en, vilket gör det möjligt att skala till tusentals samtida uppgifter.

### Uppgift
1. Skapa en slinga som startar 1 000 samtida uppgifter.
2. Använd `Executors.newVirtualThreadPerTaskExecutor()` som trådpool.
3. Låt varje uppgift sova i 1 000 ms och sedan returnera sitt uppgifts-ID.
4. Mät totaltiden för att exekvera alla 1 000 uppgifterna.

### Förväntat resultat
Alla 1 000 uppgifter slutförs på drygt 1 000 ms totalt utan att datorn kraschar eller får minnesbrist.

---

## Sammanfattande Checklista
Innan du avslutar workshopen, kontrollera att du kan förklara följande begrepp för en kollega:

1. Skillnaden mellan `Runnable` och `Callable`.
2. Vad `Future.get()` gör och varför den kan blockera exekveringen.
3. Vad som orsakar en `Race Condition`.
4. När det är lämpligt att använda `AtomicInteger`.
5. Fördelen med virtuella trådar jämfört med tradionella trådpooler.

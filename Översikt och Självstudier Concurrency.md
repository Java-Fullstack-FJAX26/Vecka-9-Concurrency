# Vecka 9: Concurrency & Kurssammanfattning

##  1. Veckoöversikt & Mål

Vecka 9 är kursens sista vecka. Den har två huvudsakliga syften:
1. **Teknisk fördjupning**: Introduktion till Javas parallelliseringsmodell (*Concurrency*), trådar, trådpooler och hantering av samtida tillstånd (*Race Conditions*).
2. **Projektavslutning & Examination**: Slutförande av Boilerroom-projektet, kodgranskning och förberedelse inför kursens individuella reflektion och muntliga validering.

### Koppling till Kursplanens Mål
* **Kunskapsmål (Mål 2)**: Redogöra för grunderna i Javas concurrency-modell med trådar och executors, samt för vad race conditions är, varför de uppstår och vilka risker de medför.
* **Färdighetsmål (Mål 10)**: Utveckla samtidiga Java-program med trådar och executors, och identifiera risk för race conditions i egen kod.

---

##  2. Självstudier – Vecka 9 (Struktur & Förslag)

*Observera: Använd detta avsnitt som struktur och anpassa källor och länkar efter era egna plattformar (Canvas, GitHub, osv.).*

###  Läsning (Förslag på ämnen & källor)

* **[Baeldung – ExecutorService, Callable och Future](https://www.baeldung.com/java-structured-concurrency)**
* **[Dev.java – Virtual Threads (Java 21+)](https://dev.java/learn/api/virtual-threads/)**: Orientering kring virtuella trådar (Project Loom) och hur de förenklar I/O-tung samtidighet.
* **[Baeldung - Concurrency vs parallellism](https://www.baeldung.com/cs/concurrency-vs-parallelism)** 

####  Reflektionsfrågor under läsningen
1. Varför är det rekommenderat att använda `ExecutorService` istället för att manuellt instansiera `new Thread()`?
2. Vad är en *Race Condition*, och varför kan den inträffa även om koden ser logisk ut vid första anblicken?
3. Vad skiljer gränssnittet `Runnable` från `Callable<T>`?

---

###  Video (Förslag på söktermer & avsnitt)
* **[Multithreading with Java](https://youtu.be/r_MbozD32eo?si=km8oZWjW3O1h0WbM)**
* **[Concurrency Playlist](https://youtube.com/playlist?list=PLL8woMHwr36EDxjUoCzboZjedsnhLP1j4&si=GZroFlo8DIeB0Myj)**: Java Concurrency Video playlist, för den som vill gräva djupare.

---


##  3. Teorikapitel: Javas Concurrency-modell (Kortfattad översikt)

### 3.1 Varför Concurrency?
Samtidighet (*Concurrency*) handlar om att låta ett program hantera flera uppgifter under överlappande tidsintervall. I moderna flerkärniga datorer är samtidighet avgörande av två skäl:
1. **Resursutnyttjande**: Om en tråd väntar på ett långsamt I/O-anrop (t.ex. läsa från en fil, databas eller externt API) kan processorn i stället utföra beräkningar för en annan tråd.
2. **Svarstider & Prestanda**: Beräkningstunga eller oberoende uppgifter kan delas upp och exekveras parallellt på olika processorkärnor.

```
Sekventiellt flöde (1 tråd):
[ Uppgift A (1s) ] -> [ Uppgift B (1s) ] -> [ Uppgift C (1s) ] = Totalt: 3s

Parallellt flöde (3 trådar):
Tråd 1: [ Uppgift A (1s) ] ┐
Tråd 2: [ Uppgift B (1s) ] ┼-> Totalt: ~1s
Tråd 3: [ Uppgift C (1s) ] ┘
```

---

### 3.2 Trådar och `ExecutorService`

#### Plattformstrådar (`java.lang.Thread`)
Traditionella Java-trådar är så kallade *plattformstrådar*. Varje plattformstråd mappas direkt 1:1 mot en operativsystemstråd (*kernel thread*). De har en egen stackstorlek (ofta ca 1 MB) och är resurskrävande att skapa och förstöra.

#### Trådpooler med `ExecutorService`
För att undvika prestandaförluster associerade med att skapa nya trådar manuellt introducerade Java 5 ramverket `java.util.concurrent`. Genom en `ExecutorService` återanvänds ett fast eller dynamiskt antal trådar:

```java
// Skapa en trådpool med 4 återanvändbara trådar
try (ExecutorService executor = Executors.newFixedThreadPool(4)) {
    // Skicka uppgifter till trådpoolen
    executor.submit(() -> System.out.println("Körs i trådpoolen!"));
} // executor.close() väntar in att alla uppgifter slutförs
```

#### `Runnable` kontra `Callable<T>` och `Future<T>`
* **`Runnable`**: Representerar ett jobb som utförs utan att returnera ett värde och kan inte kasta kontrollera undantag (`public void run()`).
* **`Callable<T>`**: Representerar ett jobb som returnerar ett resultat av typen `T` och kan kasta undantag (`public T call() throws Exception`).
* **`Future<T>`**: Ett handtag/löfte om ett resultat som beräknas i bakgrunden. Metoden `future.get()` blockerar exekveringen tills resultatet är färdigt.

---

### 3.3 Samtidighetsproblem: Delat tillstånd och Race Conditions

#### Shared Mutable State (Delat föränderligt tillstånd)
Det största hotet mot trådsäkerhet är när flera trådar samtidigt läser och modifierar samma variabler i minnet utan koordinering.

#### Race Condition (Kapplöpningsfel)
En *Race Condition* uppstår när programmets korrektaste eller utfall beror på den exakta, otidsbestämda ordningen som trådarna hinner exekvera på processorn.

Ett klassiskt exempel är operationen `counter++`:
1. **Läs**: Tråden läser nuvarande värde från RAM/Cache (t.ex. `42`).
2. **Modifiera**: Tråden ökar värdet med 1 i sitt lokala register (`43`).
3. **Skriv**: Tråden skriver tillbaka det nya värdet till minnet (`43`).

Om två trådar utför steg 1 samtidigt förloras den ena uppdateringen (*Lost Update*).

```
Tråd A: Läser 42 ───> Ökar till 43 ───────────────> Skriver 43
Tråd B: ───────> Läser 42 ───> Ökar till 43 ───> Skriver 43 (Överskrivning!)
Slutresultat: 43 (Borde varit 44)
```

---

### 3.4 Lösningar för Trådsäkerhet

För att uppnå trådsäkerhet finns tre primära strategier i Java:

#### 1. Atomära klasser (`java.util.concurrent.atomic`)
Klasser som `AtomicInteger`, `AtomicLong` och `AtomicReference` använder trådsäkra hårdvaruinstruktioner (*Compare-And-Swap / CAS*) för att utföra ändringar i ett enda obrytbart steg utan tunga lås:

```java
private AtomicInteger counter = new AtomicInteger(0);

public void increment() {
    counter.incrementAndGet(); // Atomär och trådsäker ökning
}
```

#### 2. Explicit synkronisering och lås
* **`synchronized`**: Nyckelord i Java som garanterar att endast en tråd i taget kan exekvera ett visst kodblock eller metod, samt tvingar tråden att korsa minnesbarriären (skriva/läsa direkt mot huvudminnet).
* **`ReentrantLock`**: Ett mer flexibelt lås i `java.util.concurrent.locks` som tillåter icke-blockerande låsförsök (`tryLock(timeout)`) för att förhindra dödlägen (*Deadlocks*).

#### 3. Immutabilitet (Oföränderlighet)
Det säkraste sättet att undvika samtida buggar är att göra data oföränderlig. Om ett objekt aldrig kan ändras efter sin konstruktion (t.ex. ett `Record` eller en `String`) kan ett obegränsat antal trådar läsa objektet samtidigt utan behov av lås eller synkronisering.

#### 4. Virtuella trådar (Java 21+ / Project Loom)
I Java 21 introducerades *Virtuella trådar*. Virtuella trådar är lätta användarrumstrådar (*user-space threads*) som hanteras direkt av JVM:en i stället för av operativsystemet. 
* En enda JVM kan köra miljontals virtuella trådar samtidigt utan minnesproblem.
* När en virtuell tråd blockeras på ett I/O-anrop kopplas den tillfälligt loss från sin bärartråd (*carrier thread*), vilket frigör resurser för andra beräkningar.
* Detta gör det möjligt att skriva enkel, blockerande kod som skalar extremt effektivt.

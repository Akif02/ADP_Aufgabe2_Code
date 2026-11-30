# ADP WiSe 26/27 – Aufgabe 2: Schriftliche Ausarbeitung

---

## Aufgabe 2.A2 – Verdoppelungstest & Laufzeitanalyse

### 1. Gemessene Verdoppelungstests (`ad2.a.DoublingTestList`)

Gemessen wurde jeweils ausschließlich die reine Iteration (`for (Integer x : list)`) gemittelt über mehrere Durchläufe nach JIT-Warmup (der Listenaufbau wird nicht mitgemessen).

#### `DoublyLinkedList` (Aufgabe 2.A1, Mittel über 5 Durchläufe)

| $N$ | $T(N)$ [ms] | $\text{Ratio} = \frac{T(N)}{T(N/2)}$ | $b = \log_2(\text{Ratio})$ | $\log_2(N)$ | $\log_2(T(N))$ |
| ---: | ---: | ---: | ---: | ---: | ---: |
| 1 000 | 0,703 | – | – | 9,966 | −0,508 |
| 2 000 | 2,667 | 3,79 | 1,92 | 10,966 | 1,415 |
| 4 000 | 10,712 | 4,02 | 2,01 | 11,966 | 3,421 |
| 8 000 | 42,180 | 3,94 | 1,98 | 12,966 | 5,398 |
| 16 000 | 171,795 | 4,07 | 2,03 | 13,966 | 7,425 |
| 32 000 | 695,710 | 4,05 | 2,02 | 14,966 | 9,442 |

#### `java.util.LinkedList` & `DoublyLinkedListFast` (Mittel über 20 Durchläufe)

| $N$ | `LinkedList` $T(N)$ [ms] | Ratio | $b$ | `DoublyLinkedListFast` $T(N)$ [ms] | Ratio | $b$ |
| ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 50 000 | 0,190 | – | – | 0,433 | – | – |
| 100 000 | 0,429 | 2,26 | 1,18 | 0,868 | 2,00 | 1,00 |
| 200 000 | 1,007 | 2,34 | 1,23 | 1,730 | 1,99 | 0,99 |
| 400 000 | 2,092 | 2,08 | 1,06 | 4,507 | 2,61 | 1,38 |
| 800 000 | 7,412 | 3,54 | 1,82 | 7,265 | 1,61 | 0,69 |
| 1 600 000 | 15,246 | 2,06 | 1,04 | 19,938 | 2,74 | 1,46 |

---

### 2. Doppelt logarithmische Darstellung & Steigung $b$

Die zugehörige doppelt logarithmische Darstellung liegt in [`loglog_2A2.svg`](loglog_2A2.svg):

![Doppelt logarithmische Darstellung 2.A2](loglog_2A2.svg)

Ablesen/Berechnen der Steigung $b$ aus dem eingependelten Bereich $N = 2\,000$ bis $N = 16\,000$ für `DoublyLinkedList`:
$$b = \frac{\log_2(T(16\,000)) - \log_2(T(2\,000))}{\log_2(16\,000) - \log_2(2\,000)} = \frac{7{,}425 - 1{,}415}{13{,}966 - 10{,}966} = \frac{6{,}010}{3{,}000} \approx \mathbf{2{,}003} \approx \mathbf{2}$$

Die Steigung von $\approx 2$ (Ratio $\approx 4$) bestätigt das **quadratische Laufzeitverhalten** $\Theta(N^2)$.
Bei `java.util.LinkedList` und `DoublyLinkedListFast` liegt die Ratio im Mittel bei $\approx 2$ (Steigung **$b \approx 1$**, also **lineare Laufzeit** $\Theta(N)$; einzelne Schwankungen ab ca. $400\,000$ Knoten entstehen durch CPU-Cache-Grenzen beim Pointer-Chasing).

---

### 3. Berechnung von $a$ und Prognose für den nächsten Verdoppelungsschritt

Aus $T(N) = a \cdot N^b$ ergibt sich mit dem Messpunkt $(N = 16\,000,\; T(16\,000) = 171{,}795\text{ ms})$:

- **Mit $b = 2{,}003$:**
  $$a = \frac{171{,}795}{16\,000^{2{,}003}} \approx \mathbf{6{,}512 \cdot 10^{-7}\text{ ms}}$$
  Prognose für den nächsten Verdoppelungsschritt $N = 32\,000$:
  $$T_{\text{progn}}(32\,000) = 6{,}512 \cdot 10^{-7} \cdot 32\,000^{2{,}003} \approx \mathbf{688{,}66\text{ ms}}$$
- **Mit gerundetem $b = 2$:**
  $$a = \frac{171{,}795}{16\,000^2} \approx \mathbf{6{,}711 \cdot 10^{-7}\text{ ms}} \implies T_{\text{progn}}(32\,000) = 6{,}711 \cdot 10^{-7} \cdot 32\,000^2 \approx \mathbf{687{,}18\text{ ms}}$$

**Vergleich mit dem Messwert:**
Gemessen wurden **$695{,}71\text{ ms}$**. Die Prognose weicht lediglich um **$-1{,}0\,\%$** (bzw. $-1{,}2\,\%$) vom tatsächlichen Messwert ab.

---

### 4. Ursache des $O(N^2)$-Verhaltens und Lösung (2.A2.5)

- **Ursache:** `DoublyLinkedList` erbt `iterator()` von `java.util.AbstractList`. Der geerbte Standard-Iterator merkt sich nur einen ganzzahligen Index `cursor` und ruft bei jedem `next()` intern `get(cursor++)` auf. Da `get(i)` in der verketteten Liste immer ab `head` bis Position `i` durchläuft ($i + 1$ Schritte), ergibt eine vollständige Iteration:
  $$\sum_{i=0}^{N-1} (i + 1) = \frac{N(N+1)}{2} \in \Theta(N^2).$$
- **Lösung (`DoublyLinkedListFast`):**
  1. **Überschreiben von `iterator()`:** Der eigene Iterator hält direkt eine Referenz `current` auf den aktuellen `Node` und bewegt sich bei jedem `next()` über `current = current.next` in **$O(1)$** weiter $\implies$ Gesamtiteration in **$\Theta(N)$**.
  2. **Optimierung von `getNode(int index)`:** Startet für `index < size / 2` bei `head.next` (vorwärts) und sonst bei `tail.prev` (rückwärts) $\implies$ maximal $\lfloor N/2 \rfloor$ Schritte pro Indexzugriff.

---

## Aufgabe 2.B1 (*) – Analyse 3-Wege-Merge-Sort für $N = 3^k$

Gegeben sei `ad_2_2.Merge3` für $N = 3^k$ ($k \ge 0$). Das Array wird rekursiv in 3 Teilarrays der Größe $N/3$ zerlegt und durch `merge` wieder zusammengefügt.

### 1. Anzahl der Vergleiche $C(N)$

Beim 3-Wege-Merge von 3 sortierten Blöcken der Gesamtlänge $N$:
- **Phase 1 (alle 3 Blöcke nicht leer):** Pro ausgegebenem Element sind **2 Vergleiche** nötig, um das Minimum der drei aktuellen Elemente zu finden.
- **Phase 2 (2 Blöcke nicht leer):** Pro Element **1 Vergleich**.
- **Phase 3 (1 Block übrig):** **0 Vergleiche** (nur Kopieren).

Im **Worst Case** läuft Phase 1 für $N - 2$ Elemente (bis der erste Block leer ist und in den anderen beiden noch je 1 Element steht), danach folgt 1 Vergleich in Phase 2 und 0 Vergleiche für das letzte Element:
$$C_{\text{merge}}(N) \le 2(N - 2) + 1 = 2N - 3 < 2N$$

Daraus folgt die Rekursionsgleichung (mit $C(1) = 0$):
$$C(N) \le 3 \cdot C\!\left(\frac{N}{3}\right) + (2N - 3)$$

Durch wiederholtes Einsetzen für $N = 3^k$ (über $k = \log_3 N$ Rekursionsebenen):
$$C(3^k) \le \sum_{i=0}^{k-1} 3^i \left(2 \cdot 3^{k-i} - 3\right) = 2k \cdot 3^k - 3 \sum_{i=0}^{k-1} 3^i = 2k \cdot 3^k - \frac{3}{2}(3^k - 1)$$
$$C(N) \le 2N \log_3 N - \frac{3}{2}(N - 1) \le \mathbf{2N \log_3 N} \approx 1{,}262\, N \log_2 N$$

*(Im Best Case wird zuerst ein kompletter Block mit $2 \cdot \frac{N}{3}$ Vergleichen geleert, dann der zweite mit $1 \cdot \frac{N}{3}$ Vergleichen und der dritte ohne Vergleiche kopiert: $C_{\text{best}}(N) = 3 C_{\text{best}}(N/3) + N = N \log_3 N \approx 0{,}631\, N \log_2 N$.)*

### 2. Anzahl der Arrayzugriffe $A(N)$

Pro `merge`-Aufruf auf $N$ Elementen in `ad_2_2.Merge3`:
1. **Kopieren nach `aux`:** $N$ Lesezugriffe auf `a` + $N$ Schreibzugriffe auf `aux` = **$2N$** Zugriffe.
2. **Vergleiche beim Mischen:** Pro Vergleich werden 2 Elemente aus `aux` gelesen $\implies$ im Worst Case $2 \cdot (2N - 3) = 4N - 6$ Zugriffe.
3. **Zurückschreiben nach `a`:** Für jedes der $N$ Elemente 1 Lesezugriff auf `aux` + 1 Schreibzugriff auf `a` = **$2N$** Zugriffe.

Gesamt pro Merge im Worst Case:
$$A_{\text{merge}}(N) \le 2N + (4N - 6) + 2N = 8N - 6 < 8N$$

Rekursionsgleichung mit $A(1) = 0$:
$$A(N) \le 3 \cdot A\!\left(\frac{N}{3}\right) + (8N - 6)$$

Aufgelöst für $N = 3^k$:
$$A(3^k) \le \sum_{i=0}^{k-1} 3^i \left(8 \cdot 3^{k-i} - 6\right) = 8k \cdot 3^k - 3(3^k - 1)$$
$$A(N) \le 8N \log_3 N - 3(N - 1) \le \mathbf{8N \log_3 N} \approx 5{,}047\, N \log_2 N$$

*(Hinweis: Durch den Rollenwechsel `src <-> dst` in `ad_2_2.Merge3Opt` entfallen die $2N$ Kopierzugriffe pro Ebene, womit die Obergrenze auf $\le 6N \log_3 N$ sinkt.)*

---

## Aufgabe 2.C1 – Messwerte & Beobachtungen (`ad_2.SortCompare` & `ad_2.SortDoublingAndTest`)

Alle Vergleiche wurden direkt über das offizielle Uni-Framework **`ad_2.SortCompare`** (mit `ad_2.Sorter` und Reflection über `ad_2.SortClassWrapper`) sowie über den darauf aufbauenden Verdoppelungstest **`ad_2.SortDoublingAndTest`** durchgeführt.

### 1. Direkte Laufzeitvergleiche mit `ad_2.SortCompare` ($N = 200\,000$, `repeat = 10`)

Da `ad_2.SortCompare` keinen separaten JIT-Warmup vor Lauf 1 ausführt, sind neben dem Gesamtmittel aller 10 Läufe auch die warmgelaufenen Läufe (ohne Kaltstart-Lauf 1 bzw. Läufe 1–2 bei `Merge3`) angegeben:

| `ad_2.SortCompare`-Vergleich | Ø alle 10 Läufe: Alg 1 [ms] | Ø alle 10 Läufe: Alg 2 [ms] | Faktor (gesamt) | Ø warmgelaufen: Alg 1 vs. Alg 2 [ms] | Faktor (warm) |
| :--- | ---: | ---: | ---: | ---: | ---: |
| `QUICKMEDIAN3` vs. `QUICK` | 65,52 | 71,66 | **1,09× schneller** | 59,17 vs. 69,68 *(Läufe 2–10)* | **1,18× schneller** |
| `QUICKMEDIAN5` vs. `QUICK` | 75,22 | 64,47 | **0,86× (langsamer)** | 68,31 vs. 62,11 *(Läufe 2–10)* | **0,91× (langsamer)** |
| `QUICKMEDIAN11` vs. `QUICK` | 70,46 | 66,56 | **0,94× (langsamer)** | 64,61 vs. 63,07 *(Läufe 2–10)* | **0,98× (langsamer)** |
| `MERGE3OPT` vs. `MERGE3` | 81,41 | 92,36 | **1,13× schneller** | 53,41 vs. 71,47 *(Läufe 3–10)* | **1,34× schneller** |

### 2. Verdoppelungstest (`ad_2.SortDoublingAndTest`, ms pro Lauf / Ratio, Mittel über 5 Läufe nach JIT-Warmup)

| $N$ | `QUICK` | `QUICKMEDIAN3` | `QUICKMEDIAN5` | `QUICKMEDIAN11` | `MERGE3` | `MERGE3OPT` |
| ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 16 000 | 3,43 (–) | 2,92 (–) | 3,29 (–) | 3,81 (–) | 2,90 (–) | 3,51 (–) |
| 32 000 | 7,06 (2,06) | 6,04 (2,07) | 6,52 (1,98) | 7,59 (1,99) | 6,56 (2,26) | 5,72 (1,63) |
| 64 000 | 16,42 (2,32) | 14,18 (2,35) | 15,02 (2,30) | 16,50 (2,18) | 15,56 (2,37) | 13,88 (2,43) |
| 128 000 | 51,32 (3,13) | 42,77 (3,02) | 42,17 (2,81) | 45,66 (2,77) | 44,46 (2,86) | 32,80 (2,36) |
| 256 000 | 135,95 (2,65) | 106,47 (2,49) | 112,17 (2,66) | 119,79 (2,62) | 105,16 (2,37) | 85,76 (2,61) |
| 512 000 | 353,95 (2,60) | 333,62 (3,13) | 310,54 (2,77) | 315,96 (2,64) | 247,67 (2,36) | 217,16 (2,53) |

### 3. Beobachtungen („Was beobachten Sie?“)

1. **Asymptotisches Verhalten:** Alle 6 Verfahren zeigen im Verdoppelungstest Ratios knapp über $2$ (typisch für $\Theta(N \log N)$; ab ca. $N \ge 128\,000$ leicht erhöht durch L2/L3-CPU-Cache-Grenzen bei großen `Double[]`-Arrays).
2. **Insertion-Sort-Cutoff ($\le 10$) + Median-von-3 (`ad_2_3.QuickMedian3`):** Erzielt den deutlichsten praktischen Gewinn gegenüber dem klassischen `ad_2_3.Quick` (im warmgelaufenen `SortCompare` ca. **1,18× schneller**, auch im Verdoppelungstest über alle Größen bis $256\,000$ klar vor `QUICK`). Der Cutoff eliminiert viele kleine Rekursionsaufrufe, und Median-von-3 verbessert die Partitionierung mit nur 2–3 Vergleichen ohne zusätzliche Vertauschungen.
3. **Median-von-5 (`ad_2_3.QuickMedian5`) & Median-von-11 (`ad_2_3.QuickMedian11`):**
   - Im direkten `SortCompare`-Vergleich (bei $N = 200\,000$) sind `QuickMedian5` und `QuickMedian11` wegen des Sortier-Overheads der 5 bzw. 11 Stichproben pro Partitionierung meist **langsamer** als `QuickMedian3` und sogar leicht langsamer als `Quick` (Faktor $0{,}91\times$ bzw. $0{,}98\times$ warmgelaufen).
   - Insbesondere auf kleineren Teilarrays knapp oberhalb von `CUTOFF = 10` (z. B. Länge 11–30) steht der Aufwand zum Bestimmen und Sortieren von 11 Stichproben in keinem günstigen Verhältnis zur Teilarray-Größe. Erst bei sehr großen Arrays ($N = 512\,000$) im voll warmgelaufenen Verdoppelungstest zahlt sich die etwas bessere Pivot-Balance gegenüber dem unoptimierten `Quick` wieder leicht aus.
4. **Kaltstart-Effekt in `ad_2.SortCompare`:** Im jeweils ersten Lauf von `ad_2.SortCompare` ist das zuerst aufgerufene Verfahren oft langsamer, weil der JVM-JIT-Compiler Klassenladen, `StdRandom.shuffle` und die Vergleichsschleifen erst während des ersten Laufs kompiliert.
5. **Vergleich `ad_2_2.Merge3Opt` vs. `ad_2_2.Merge3`:** Durch Cutoff ($\le 7$), Bereits-sortiert-Prüfung und Rollenwechsel `src <-> dst` ist `Merge3Opt` im warmgelaufenen `SortCompare` **ca. 1,34× schneller** (ca. 25 % weniger Laufzeit) als `Merge3` und liegt im Verdoppelungstest ab $N \ge 32\,000$ durchgängig vor `Merge3`.

---

## Aufgabe 2.D1 – Heap-Sort

**Ausgangsarray ($N = 15$, 1-indiziert):**

| Index | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 | 12 | 13 | 14 | 15 |
| :---: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: |
| Wert | H | A | F | E | N | G | E | B | U | R | T | S | T | A | G |

### Phase 1: Optimierter Bottom-Up-Aufbau eines binären Max-Heaps

Es wird `sink(k, 15)` für alle inneren Knoten von $k = \lfloor 15/2 \rfloor = 7$ abwärts bis $k = 1$ ausgeführt (Blätter $8 \dots 15$ sind bereits triviale Heaps):

1. **`sink(7)`** (`7:E`, Kinder `14:A`, `15:G`): tausche `7 <-> 15` (`E <-> G`)
   `H A F E N G G B U R T S T A E`
2. **`sink(6)`** (`6:G`, Kinder `12:S`, `13:T`): tausche `6 <-> 13` (`G <-> T`)
   `H A F E N T G B U R T S G A E`
3. **`sink(5)`** (`5:N`, Kinder `10:R`, `11:T`): tausche `5 <-> 11` (`N <-> T`)
   `H A F E T T G B U R N S G A E`
4. **`sink(4)`** (`4:E`, Kinder `8:B`, `9:U`): tausche `4 <-> 9` (`E <-> U`)
   `H A F U T T G B E R N S G A E`
5. **`sink(3)`** (`3:F`, Kinder `6:T`, `7:G`):
   - tausche `3 <-> 6` (`F <-> T`)
   - weiter bei `6:F` (Kinder `12:S`, `13:G`): tausche `6 <-> 12` (`F <-> S`)
   `H A T U T S G B E R N F G A E`
6. **`sink(2)`** (`2:A`, Kinder `4:U`, `5:T`):
   - tausche `2 <-> 4` (`A <-> U`)
   - weiter bei `4:A` (Kinder `8:B`, `9:E`): tausche `4 <-> 9` (`A <-> E`)
   `H U T E T S G B A R N F G A E`
7. **`sink(1)`** (`1:H`, Kinder `2:U`, `3:T`):
   - tausche `1 <-> 2` (`H <-> U`)
   - weiter bei `2:H` (Kinder `4:E`, `5:T`): tausche `2 <-> 5` (`H <-> T`)
   - weiter bei `5:H` (Kinder `10:R`, `11:N`): tausche `5 <-> 10` (`H <-> R`)

**Fertiger Max-Heap:** `U T T E R S G B A H N F G A E`

```text
                  1:U
          /                 \
       2:T                   3:T
     /     \               /     \
   4:E     5:R           6:S     7:G
   / \     / \           / \     / \
 8:B 9:A 10:H 11:N     12:F 13:G 14:A 15:E
```

### Phase 2: Die ersten 3 Schritte von Heap-Sort

Je Schritt: Wurzel `a[1]` mit dem letzten Heap-Element `a[n]` tauschen, `n--`, anschließend `sink(1, n)` ausführen. *(Bei zwei gleich großen Kindern bleibt gemäß `less(a[2k], a[2k+1])` das linke Kind gewählt.)*

1. **Schritt 1:**
   - Tausche `a[1]=U` mit `a[15]=E`, setze `n = 14`.
   - `sink(1, 14)` für `E`: `1 <-> 2` (`E <-> T`), `2 <-> 5` (`E <-> R`), `5 <-> 11` (`E <-> N`).
   - **Zustand:** Heap `[T R T E N S G B A H E F G A]` | Sortiert `[U]`
2. **Schritt 2:**
   - Tausche `a[1]=T` mit `a[14]=A`, setze `n = 13`.
   - `sink(1, 13)` für `A`: `1 <-> 3` (`A <-> T`), `3 <-> 6` (`A <-> S`), `6 <-> 13` (`A <-> G`).
   - **Zustand:** Heap `[T R S E N G G B A H E F A]` | Sortiert `[T U]`
3. **Schritt 3:**
   - Tausche `a[1]=T` mit `a[13]=A`, setze `n = 12`.
   - `sink(1, 12)` für `A`: `1 <-> 3` (`A <-> S`), `3 <-> 6` (`A <-> G`), `6 <-> 12` (`A <-> F`).
   - **Zustand:** Heap `[S R G E N F G B A H E A]` | Sortiert `[T T U]`

---

## Aufgabe 2.D2 – Weitere Anwendungen von Priority Queues

### 1. Die $M$-kleinsten Elemente aus einem Eingabestrom von $N$ Elementen (analog zu `ad_2_4.TopM`)

- **Bezug zum Uni-Code (`ad_2_4.TopM` / `ad_2_4.TopM2`):** `ad_2_4.TopM` bestimmt die **$M$-größten** Elemente eines Stroms mit einer **`ad_2_4.MinPQ`** der Kapazität $M + 1$, indem bei `pq.size() > M` stets das kleinste Element per `delMin()` verworfen wird.
- **Datenstruktur für die $M$-kleinsten Elemente:** Spiegelbildlich wird eine **Max-Priority-Queue (`ad_2_4.MaxPQ` bzw. `ad_2_4.MaxPQHeap`)** auf Basis eines binären Max-Heaps mit Kapazität $M + 1$ verwendet.
  *(Es wird bewusst eine **Max**-PQ eingesetzt, weil beim Eintreffen eines neuen Elements stets das **größte** der aktuell gemerkten $M$ Elemente effizient bestimmt und verdrängt werden muss.)*
- **Ablauf:**
  1. Erzeuge eine leere `MaxPQ` mit Kapazität $M + 1$.
  2. Lies jedes Element $x$ des Eingabestroms sequenziell ein:
     - Füge $x$ per `pq.insert(x)` ein.
     - Falls `pq.size() > M`: entferne das größte Element per `pq.delMax()` *(alternativ vorher Vergleich mit `pq.max()`, um unnötige Einfügungen zu sparen)*.
  3. Nach dem Durchlauf enthält die `MaxPQ` genau die **$M$-kleinsten Elemente** des Stroms (und kann wie in `ad_2_4.TopM` über einen `Stack` sortiert ausgegeben werden).
- **Komplexität:**
  - **Laufzeit:** **$O(N \log M)$** (statt $O(N \log N)$ für vollständiges Sortieren).
  - **Speicherbedarf:** **$O(M)$** (unabhängig von $N$).

---

### 2. Externes Sortieren (Daten passen nicht vollständig in den Hauptspeicher – vgl. `ad_2_4.MultiWay`)

- **Verfahren:** **Externer $K$-Wege-Merge-Sort (External Merge Sort)**.
- **Datenstrukturen & Algorithmen (Bezug zu `ad_2_4.MultiWay` & `ad_2_4.IndexMinPQ`):**
  - **Phase 1 (Run-Erzeugung):** Schneller In-Memory-Sortieralgorithmus (z. B. **Quick-Sort** oder **Merge-Sort**) zum Sortieren speichergroßer Blöcke (Chunks).
  - **Phase 2 ($K$-Wege-Mischen wie in `ad_2_4.MultiWay`):** Eine **indizierte Min-Priority-Queue (`ad_2_4.IndexMinPQ`)** der Größe $K$, die zu jedem der $K$ vorsortierten Eingabeströme (`In[] streams`) das aktuell kleinste Element samt Strom-Index verwaltet, kombiniert mit Ein-/Ausgabepuffern im RAM.
- **Ablauf:**
  1. **Aufteilen und Vorsortieren (Runs erzeugen):**
     - Lies jeweils so viele Datensätze in den Hauptspeicher, wie hineinpassen (Blockgröße $B$).
     - Sortiere den Block im RAM und schreibe ihn als vorsortierte Teildatei (**Run**) auf den Sekundärspeicher.
     - Wiederhole, bis die gesamte Datenquelle in $K = \lceil N / B \rceil$ sortierte Runs zerlegt ist.
  2. **$K$-Wege-Merge mit `ad_2_4.IndexMinPQ` (vgl. `ad_2_4.MultiWay.merge(In[] streams)`):**
     - Öffne alle $K$ Runs (ggf. mehrstufig, falls $K$ größer ist als die mögliche Anzahl gleichzeitiger Eingabepuffer) und lade das jeweils erste Element jedes Runs mit seinem Index $i \in \{0, \dots, K-1\}$ per `pq.insert(i, streams[i].readString())` in die `IndexMinPQ`.
     - Solange `!pq.isEmpty()`:
       1. Gib `pq.minKey()` in den Ausgabepuffer aus und entnimm den zugehörigen Run-Index per `int index = pq.delMin()`.
       2. Ist Run `index` noch nicht leer (`!streams[index].isEmpty()`), lies das nächste Element nach und füge es per `pq.insert(index, ...)` wieder in die `IndexMinPQ` ein.
- **Komplexität:**
  - **CPU-Zeit der Merge-Phase:** **$O(N \log K)$** (jede Entnahme/Einfügung in die `IndexMinPQ` kostet $O(\log K)$).
  - **Hauptspeicherbedarf:** **$O(K)$** für die `IndexMinPQ` plus konstante Puffergrößen (passt vollständig in den RAM).
  - **I/O-Verhalten:** Sequenzielles Lesen/Schreiben der Runs (pro Merge-Pass genau ein vollständiger Lese- und Schreibdurchlauf).

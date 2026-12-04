# Лаборатори №12: Загварт суурилсан тест ба мини model checker

**F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)**

| | |
|---|---|
| **Овог нэр** | А. Төгөлдөр |
| **Оюутны код** | B242270001 |

### Орчин (`results/env.txt`)

Бүх ажиллуулалтыг Windows 11 дээрх **WSL2 (Ubuntu)** орчинд, Java 17-оор хийсэн.

```
$ java -version
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)

$ mvn -version
Apache Maven 3.9.12
Maven home: /usr/share/maven
Java version: 17.0.21.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.18.33.2-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

### Ажиллуулах

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
mvn clean test                       # бүх тест (шилжилтийн тест + checker)
mvn test -Dtest=ExplorerTest         # зөвхөн bounded model checker
```

---

## Хэсэг A: FSM (Mermaid)

`GumballMachine.java`-ийн толгойн спецификациас зурсан. Шилжилт 13 (IDLE 4, READY 5, SOLD_OUT 4) + эхлэлийн 2.
Үл тоомсорлогдох шилжилтүүдийг өөр рүүгээ буцах сумаар, буцаах утгыг `(true)` / `(false)`-оор тэмдэглэв.
`refill(n)` [n ≤ 0] нь бүх төлөвт `false` буцааж юу ч өөрчлөхгүй (хүснэгтэд тусад нь нэг мөрөөр).

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs+=n (true)

    READY --> READY : insertCoin / илүү зоос буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана, hasCoin=false (true)
    READY --> READY : refill(n) [n > 0] / gumballs+=n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs+=n (true)
```

Инвариантууд (бүх төлөвт үнэн байх ёстой):

- **I1:** `gumballs >= 0`
- **I2:** `state == SOLD_OUT  <=>  gumballs == 0`
- **I3:** `hasCoin == true  <=>  state == READY`

---

## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

Тест файл: [`src/test/java/mn/edu/must/sqat/GumballMachineTest.java`](src/test/java/mn/edu/must/sqat/GumballMachineTest.java).
Шилжилт бүрд нэг тест: эх төлөвт хүргэх богино бэлтгэл → event → очих төлөв, буцаах утга, `gumballs`, `dispensed`-ийг assert хийнэ.

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| S1 | `[*]` | `new GumballMachine(n)` | n > 0 | IDLE | `init_positiveGumballs_toIdle` |
| S2 | `[*]` | `new GumballMachine(n)` | n == 0 | SOLD_OUT | `init_zeroGumballs_toSoldOut` |
| 1 | IDLE | `insertCoin` | — | READY | `idle_insertCoin_toReady` |
| 2 | IDLE | `ejectCoin` | — | IDLE (false) | `idle_ejectCoin_ignored` |
| 3 | IDLE | `turnCrank` | — | IDLE (false) | `idle_turnCrank_ignored` |
| 4 | IDLE | `refill(n)` | n > 0 | IDLE | `idle_refill_staysIdle` |
| 5 | READY | `insertCoin` | — | READY (false) | `ready_insertCoin_ignored` |
| 6 | READY | `ejectCoin` | — | IDLE | `ready_ejectCoin_toIdle` |
| 7 | READY | `turnCrank` | gumballs > 1 | IDLE | `ready_turnCrank_manyLeft_toIdle` |
| 8 | READY | `turnCrank` | gumballs == 1 | SOLD_OUT | `ready_turnCrank_lastOne_toSoldOut` |
| 9 | READY | `refill(n)` | n > 0 | READY | `ready_refill_staysReady` |
| 10 | SOLD_OUT | `insertCoin` | — | SOLD_OUT (false) | `soldOut_insertCoin_rejected` |
| 11 | SOLD_OUT | `ejectCoin` | — | SOLD_OUT (false) | `soldOut_ejectCoin_ignored` |
| 12 | SOLD_OUT | `turnCrank` | — | SOLD_OUT (false) | `soldOut_turnCrank_ignored` |
| 13 | SOLD_OUT | `refill(n)` | n > 0 | IDLE | `soldOut_refill_toIdle` |
| — | дурын | `refill(n)` | n ≤ 0 | өөрчлөлтгүй (false) | `any_refillNonPositive_noChange` |

Ажиллуулалт (`results/mvn-test-B.txt`):

```
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

**Юу батлав / юу баталж чадахгүй вэ.** 16 тест бүгд ногоон гарсан. Энэ нь загварын 13 шилжилт, 2 эхлэл бүрийг дор хаяж нэг удаа гүйцэтгэхэд машин зөв төлөв рүү шилжиж, зөв утга буцааж, бохины тоог зөв өөрчилж байгааг баталж байна.
Гэхдээ тест бүр зөвхөн нэг шилжилтийг богино бэлтгэлээс шалгадаг, `hasCoin` талбарыг ч assert хийгээгүй. Тиймээс олон шилжилтийн дараалсан нийлбэрийн дараа инвариантууд (I1–I3) хадгалагдаж байгааг баталж чадахгүй. Шилжилтийн 100% хамралт нь «алдаагүй» гэсэн үг биш.

---

## Хэсэг C: Мини bounded model checker

Checker: [`src/test/java/mn/edu/must/sqat/ExplorerTest.java`](src/test/java/mn/edu/must/sqat/ExplorerTest.java) — JUnit тест.
Event-үүд `insertCoin, ejectCoin, turnCrank, refill(2)`, эхний бохь `{0, 1, 3}`, гүнийг 0-ээс 5 хүртэл **өсгөж** (iterative deepening) бүх дарааллыг гүйцэтгээд эцсийн төлөв дээр I1–I3-ийг шалгана.
Зөрчил олдсон ч хайлтыг зогсоохгүй, харин эхний олдсон (= хамгийн богино) сөрөг жишээг хадгална. Төгсгөлд нь `assertEquals(4095, checked)` ба `assertEquals(0, violating)` хийнэ.

Ажиллуулалт: `mvn test -Dtest=ExplorerTest 2>&1 | tee results/checker-bug.txt` → **BUILD FAILURE**

```
гүн 0: 1 дараалал x 3 эхлэл, зөрчилтэй 0
гүн 1: 4 дараалал x 3 эхлэл, зөрчилтэй 0
гүн 2: 16 дараалал x 3 эхлэл, зөрчилтэй 1
гүн 3: 64 дараалал x 3 эхлэл, зөрчилтэй 7
гүн 4: 256 дараалал x 3 эхлэл, зөрчилтэй 35
гүн 5: 1024 дараалал x 3 эхлэл, зөрчилтэй 153
Шалгасан нийт гүйцэтгэл (гүн 0-5): 4095
Хоосон бус дараалал: 4092
Зөрчилтэй дараалал: 196
Хамгийн богино сөрөг жишээ: эхний бохь=1, дараалал=[insertCoin -> turnCrank], зөрчил=I3 (state=SOLD_OUT, hasCoin=true, gumballs=0)
```

| Үзүүлэлт | Утга |
|---|---|
| Шалгасан нийт гүйцэтгэл | **4095** (хоосон дарааллыг тоолохгүй бол 4092) |
| Зөрчилтэй дараалал | **196** |
| Хамгийн богино сөрөг жишээ | `new GumballMachine(1)` → `insertCoin` → `turnCrank` |
| Зөрчигдсөн инвариант | **I3** (`state=SOLD_OUT`, гэтэл `hasCoin=true`) |

**Хэсэг B яагаад алдсан бэ?** Энэ дараалал нь яг B-гийн `ready_turnCrank_lastOne_toSoldOut` тесттэй ижил (1 бохь → insertCoin → turnCrank). Тест нь энэ шилжилтийг гүйцэтгэсэн ч зөвхөн `state`, буцаах утга, `gumballs`, `dispensed`-ийг шалгасан бөгөөд `hasCoin`-ийг огт assert хийгээгүй. Тиймээс алдаатай төлөвт орсон ч ногоон гарсан.
Шилжилтийн хамралт нь «шилжилт бүр нэг удаа гүйсэн» гэдгийг л баталдаг; checker харин БҮХ төлөвийн БҮХ талбарын хоорондын хамаарлыг (инвариант) бүх богино дараалал дээр шалгасан тул олсон.

---

## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

### D1: Регресс тест (засварын ӨМНӨ — улаан)

Сөрөг жишээг `GumballMachineTest`-д энгийн JUnit тест болгож нэмсэн:

```java
@Test
void regression_lastGumball_soldOut_mustNotKeepCoin() {
    GumballMachine m = new GumballMachine(1);
    assertTrue(m.insertCoin());
    assertTrue(m.turnCrank());
    assertEquals(SOLD_OUT, m.getState());
    assertEquals(0, m.getGumballs());
    assertFalse(m.hasCoin(), "I3: SOLD_OUT төлөвт hasCoin=false байх ёстой");
}
```

`mvn test -Dtest=GumballMachineTest 2>&1 | tee results/mvn-test-regression-red.txt` → **BUILD FAILURE**:

```
[ERROR]   GumballMachineTest.regression_lastGumball_soldOut_mustNotKeepCoin:187 I3: SOLD_OUT төлөвт hasCoin=false байх ёстой ==> expected: <false> but was: <true>
[ERROR] Tests run: 17, Failures: 1, Errors: 0, Skipped: 0
```

Сөрөг жишээг ажиглахад `turnCrank()` дотор сүүлийн бохь гарч `SOLD_OUT` болох `else` салбарт `hasCoin = false` «мартагдсан» байна (зөвхөн `gumballs > 0` салбарт л зоосыг цэвэрлэдэг).

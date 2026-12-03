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

# Лаборатори №12 — Загварт суурилсан тест ба мини model checker

**Оюутан** Л.Мөнхжин /B242270094/
**Хичээл** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест

## Ажиллуулсан орчин

`java -version`

```text
openjdk version "21.0.10" 2026-01-20
OpenJDK Runtime Environment Homebrew (build 21.0.10)
OpenJDK 64-Bit Server VM Homebrew (build 21.0.10, mixed mode, sharing)
```

`mvn -version`

```text
Apache Maven 3.9.12 (848fbb4bf2d427b72bdb2471c22fced7ebd9a7a1)
Maven home: /opt/homebrew/Cellar/maven/3.9.12/libexec
Java version: 21.0.10, vendor: Homebrew, runtime: /opt/homebrew/Cellar/openjdk@21/21.0.10/libexec/openjdk.jdk/Contents/Home
Default locale: en_MN, platform encoding: UTF-8
OS name: "mac os x", version: "27.2.1", arch: "aarch64", family: "mac"
```

## A. Бохь зарагч машины төлөвийн загвар

`IDLE` төлөвт машин зоос хүлээн авна. `READY` төлөвт зоос орсон тул хэрэглэгч зоосоо буцаан авах эсвэл бохь авах боломжтой. `SOLD_OUT` төлөвт бохь дууссан байна.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / зоос авна (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)<br/>turnCrank / үл тоомсорлоно (false)<br/>refill(n) [n > 0] / нөөц нэмнэ (true)

    READY --> READY : insertCoin / илүү зоос буцаана (false)<br/>refill(n) [n > 0] / нөөц нэмнэ (true)
    READY --> IDLE : ejectCoin / зоос буцаана (true)<br/>turnCrank [gumballs > 1] / бохь олгоно (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / сүүлийн бохийг олгоно (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоос буцаана (false)<br/>ejectCoin / үл тоомсорлоно (false)<br/>turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / нөөц нэмнэ (true)
```

Диаграмд 13 шилжилт, эхлэлийн 2 нөхцөл бий. Ижил эхлэл, төгсгөлтэй шилжилтүүд нэг сум дээр тус тусын мөрөөр шошгологдсон. `turnCrank` амжилттай болоход нөөц нэгээр хорогдож, олгосон бохины тоо нэгээр нэмэгдэн, орсон зоос зарцуулагдана. `refill(n)` нь `n <= 0` үед `false` буцааж, машины төлөв болон утгууд хэвээр үлдэнэ. Машиныг сөрөг нөөцөөр эхлүүлэхэд `IllegalArgumentException` шиднэ.

### Инвариантууд

| Инвариант | Нөхцөл |
| --- | --- |
| I1 | `gumballs >= 0` |
| I2 | `state == SOLD_OUT` байх нь `gumballs == 0` байхтай эквивалент. |
| I3 | `hasCoin == true` байх нь `state == READY` байхтай эквивалент. |

## B. Шилжилтийн 100% хамралттай тест

| № | Эх төлөв | Event | Guard | Очих төлөв | JUnit тест |
| --- | --- | --- | --- | --- | --- |
| Э1 | Эхлэл | `new GumballMachine(n)` | `n > 0` | `IDLE` | `startsIdleWithPositiveStock` |
| Э2 | Эхлэл | `new GumballMachine(n)` | `n == 0` | `SOLD_OUT` | `startsSoldOutWithZeroStock` |
| 1 | `IDLE` | `insertCoin` | — | `READY` | `insertCoinMovesIdleToReady` |
| 2 | `IDLE` | `ejectCoin` | — | `IDLE` | `ejectCoinIsIgnoredInIdle` |
| 3 | `IDLE` | `turnCrank` | — | `IDLE` | `turnCrankIsIgnoredInIdle` |
| 4 | `IDLE` | `refill(n)` | `n > 0` | `IDLE` | `positiveRefillIncreasesStockInIdle` |
| 5 | `READY` | `insertCoin` | — | `READY` | `insertCoinRejectsExtraCoinInReady` |
| 6 | `READY` | `ejectCoin` | — | `IDLE` | `ejectCoinMovesReadyToIdle` |
| 7 | `READY` | `turnCrank` | `gumballs > 1` | `IDLE` | `turnCrankMovesReadyToIdleWhenStockRemains` |
| 8 | `READY` | `turnCrank` | `gumballs == 1` | `SOLD_OUT` | `turnCrankMovesReadyToSoldOutAfterLastGumball` |
| 9 | `READY` | `refill(n)` | `n > 0` | `READY` | `positiveRefillIncreasesStockInReady` |
| 10 | `SOLD_OUT` | `insertCoin` | — | `SOLD_OUT` | `insertCoinReturnsCoinInSoldOut` |
| 11 | `SOLD_OUT` | `ejectCoin` | — | `SOLD_OUT` | `ejectCoinIsIgnoredInSoldOut` |
| 12 | `SOLD_OUT` | `turnCrank` | — | `SOLD_OUT` | `turnCrankIsIgnoredInSoldOut` |
| 13 | `SOLD_OUT` | `refill(n)` | `n > 0` | `IDLE` | `positiveRefillMovesSoldOutToIdle` |

[`mvn clean test`-ийн гаралт](results/mvn-test-B.txt) дээр **15 тест ажиллаж, 0 тест унасан, 0 алдаа гарсан, 0 тест алгассан**. Эхлэлийн хоёр нөхцөл болон 13 шилжилтийн сонгосон оролт бүрд очих төлөв, нөөц, олгосон бохины тоо ба үйлдлийн буцаах утга хүлээлттэй таарсан. `hasCoin` талбарын утга болон өөр үйлдлийн дарааллуудын инвариантууд эдгээр assert-ын хамрах хүрээнээс гадуур үлдсэн.

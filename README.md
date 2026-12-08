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

## C. Хязгаарлагдмал гүнтэй бүрэн хайлт

`ExplorerTest` нь `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)` үйлдлээр зохиож болох бүх дарааллыг гүн 0-ээс 5 хүртэл өсгөж шалгана. Дараалал бүрийг эхний нөөц 0, 1, 3 гэсэн гурван шинэ машин дээр ажиллуулж, төгсгөлд I1–I3-ыг шалгасан. Богино дарааллууд тусдаа шалгагддаг учраас урт дарааллуудын бүх угтвар энэ хайлтад багтана.

[`checker-bug.txt`](results/checker-bug.txt)-д **4095 дарааллаас 196** нь инвариант зөрчсөн. Checker бүх дарааллаа шалгаж дуусаад `0` зөрчил хүлээсэн assertion дээр унасан.

Хамгийн богино сөрөг жишээнд машин **1 бохьтой** эхлээд `insertCoin → turnCrank` үйлдлүүдийг хийнэ. `turnCrank()` сүүлийн бохийг олгосны дараа `state == SOLD_OUT`, `gumballs == 0`, `dispensed == 1` боловч `hasCoin == true` хэвээр байжээ. Ингэснээр `hasCoin == true` байх нь `state == READY` байхтай эквивалент гэсэн **I3** зөрчигдөнө. B-ийн `turnCrankMovesReadyToSoldOutAfterLastGumball` тест ижил үйлдлийг хийсэн боловч зөвхөн буцаах утга, төлөв, нөөц, олгосон тоог шалгасан тул ногоон гарсан.

## D. Регресс тест ба засвар

### D1. Засварын өмнөх улаан тест

`sellingLastGumballClearsCoin` тест нэг бохьтой машинд `insertCoin → turnCrank` дарааллыг ажиллуулж `SOLD_OUT` төлөв, 0 үлдэгдэл, 1 олгосон бохь, `hasCoin == false` нөхцөлийг шалгасан. [Засварын өмнөх гаралт](results/mvn-test-regression-red.txt)-д **16 тестээс 1 нь унасан**. Шинэ тестийн `assertFalse(machine.hasCoin())` нь `false` хүлээсэн ч `true` утга авсан.

### D2. Засвар ба дахин шалгалт

`turnCrank()` бохь амжилттай олгох бүрдээ `hasCoin = false` болгож зоосыг зарцуулна. Үлдэгдлээс хамаарч `IDLE` эсвэл `SOLD_OUT` төлөвийг сонгохоос өмнө энэ үйлдэл хийгдэнэ.

```diff
         gumballs--;
         dispensed++;
+        hasCoin = false;
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

- [Засварын дараах checker](results/checker-clean.txt) **4095 дарааллыг шалгаж, 0 зөрчил** илрүүлсэн.
- [Эцсийн `mvn clean test`](results/mvn-test-final.txt) дээр `GumballMachineTest`-ийн **16 тест**, `ExplorerTest`-ийн **1 тест**, нийт **17 тест** ажиллаж, бүгд тэнцсэн. D1-д унасан регресс тест эцсийн ажиллуулалтаар тэнцсэн.

Гүн 5-ын үр дүн нь эхний нөөц 0, 1, 3 болон сонгосон дөрвөн үйлдлээс бүрдэх, хамгийн ихдээ таван алхамтай дараалалд I1–I3 зөрчилгүйг тогтооно. Үүнээс урт дараалал, эхний нөөцийн бусад утга, `refill(2)`-оос өөр дүүргэлт болон бусад шинжүүдийг тусад нь шалгах шаардлагатай.

## Дүгнэлт

FSM-ийн шилжилт бүрээс тусдаа JUnit тест гаргаснаар аль guard болон үйлдлийг ямар жишээ шалгасныг хүснэгтээс харж болно. Шилжилтийн тестүүд сонгосон жишээ бүрийн очих төлөв, буцаах утга, нөөц, олгосон тоог Java хэрэгжүүлэлт дээр баталсан. Checker үйлдлийн дараалал бүрийн дараа I1–I3-ыг шалгаж, B шатны assert-уудын хамрах хүрээнээс гадуур байсан зоосны төлөвийн алдааг илрүүлсэн. Хамгийн богино сөрөг жишээг регресс тест болгосноор ижил алдаа давтагдвал JUnit шууд илрүүлнэ. TLA+ дээр анхны төлөв, шилжилтийн дүрэм, инвариантуудыг тусдаа формаль загвар болгон тодорхойлдог. TLC нь төгсгөлөг загварт хүрч болох төлөвүүдээр хайж, инвариант болон явцын шинжүүдийг шалгаж чадна. Энэ нь лабораторийн C хэсгийн хайлтыг илүү олон төлөв, хувьсагчтай системд хэрэглэж, зөрчилтэй үйлдлийн дарааллыг гарган оношлох боломж өгнө. [TLA+ ба TLC-ийн тайлбар](https://lamport.azurewebsites.net/tla/tools.html?unhideBut=hide-tlc&unhideDiv=tlc)

Тестийн код, тайланг бэлтгэхэд Codex ашигласан. `results/` дэх файлууд нь шат бүрд Maven-ээр бодитоор ажиллуулж хадгалсан гаралтууд юм.

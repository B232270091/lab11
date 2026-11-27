# Лаборатори 11 — Mutation testing (PIT)

- **Овог нэр:** Ган-Оргил
- **Оюутны код:** B232270091
- **Хичээл:** F.CSA313 Программ хангамжийн чанарын баталгаа ба тест
- **Орчин:** Windows 11, Git Bash

`java -version`

```text
openjdk version "25.0.4.1" 2026-08-18 LTS
OpenJDK Runtime Environment Temurin-25.0.4.1+1 (build 25.0.4.1+1-LTS)
OpenJDK 64-Bit Server VM Temurin-25.0.4.1+1 (build 25.0.4.1+1-LTS, mixed mode, sharing)
```

`mvn -version` (jansi сангийн WARNING мөрүүдийг хассан)

```text
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: C:\Users\enhta\Desktop\lab2\.tools\apache-maven-3.9.9
Java version: 25.0.4.1, vendor: Eclipse Adoptium, runtime: C:\Program Files\Eclipse Adoptium\jdk-25.0.4.101-hotspot
Default locale: en_US, platform encoding: UTF-8
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## Ажиллуулах

```sh
mvn clean verify
mvn test-compile org.pitest:pitest-maven:mutationCoverage
```

JaCoCo-гийн тайлан `target/site/jacoco/`, PIT-ийн тайлан `target/pit-reports/` дотор гарна.

## Эхний хэмжилт

![JaCoCo эхний тайлан](images/jacoco-start.png)

| Хэмжүүр | Утга |
|---|---|
| Line coverage (JaCoCo) | 25/25 (100%) |
| Branch coverage (JaCoCo) | 38/41 |
| Mutation coverage (PIT) | 63 мутантаас 17 killed (27%) |

PIT-ийн мөр: `>> Generated 63 mutations Killed 17 (27%)`
([pit-start.txt](results/pit-start.txt), [mvn-verify-start.txt](results/mvn-verify-start.txt), [jacoco-start.csv](results/jacoco-start.csv))

JaCoCo дээр бүх мөр ногоон харагдсан ч PIT-ийн кодод оруулсан 63 өөрчлөлтийн 46-г нь тестүүд огт анзаарсангүй.
Line coverage зөвхөн мөр ажилласан эсэхийг хэлдэг бол mutation coverage тухайн мөр буруу ажиллахад тест унах эсэхийг хэлдэг.
Тестийн кодыг харахад `assertNotNull`, `assertTrue(муж)` шалгалтууд буруу үр дүнг ч зөвшөөрч байсан тул хоёр тоо ингэтлээ зөрсөн байна.

## Хэсэг A — амьд үлдсэн мутантууд

Эхний тайланд 46 мутант SURVIVED байсан. Ижил шалтгаантайг нэг мөрөнд нэгтгэв, хаалтад тоог бичлээ.
PIT-ийн тайлбар дахь `removed conditional - replaced comparison check with true/false`-ийг богиносгож `removed conditional (true/false)` гэж бичсэн.

| Мөр | Мутаци (PIT-ийн тайлбар) | Ангилал | Үндэслэл | Арга хэмжээ |
|---|---|---|---|---|
| 20 | changed conditional boundary ×2 (`< 0` → `<= 0`, `> 100` → `>= 100`) | Тест дутуу | 0 эсвэл 100 оноо өгөхөд алдаа шидэх болж зан төлөв өөрчлөгдөнө. | `letterGrade(0)`, `letterGrade(100)` |
| 23–26 | changed conditional boundary ×4 (`>=` → `>`) | Тест дутуу | Яг 90, 80, 70, 60 оноо нэг шат доош үнэлэгдэнэ. | 90/89.99, 80/79.99, 70/69.99, 60/59.99 |
| 23–26 | removed conditional (true) ×4, removed conditional (false) ×4 | Тест дутуу | Өөр үсгэн дүн буцаах боловч `assertNotNull` үүнийг ялгахгүй. | `assertEquals` яг үсгээр |
| 23–27 | replaced return value with "" ×5 | Тест дутуу | Хоосон мөр нь `null` биш тул одоогийн шалгалтыг давдаг ч буруу үр дүн. | `assertEquals` яг үсгээр |
| 36 | Changed switch default to be first case ×1 | Тест дутуу | Үсгэн дүн өөр салаа руу орж голч өөрчлөгдөнө. | Бүх үсгэн дүнгийн голчийг яг утгаар шалгах |
| 38, 40 | Replaced double addition with subtraction ×2 | Тест дутуу | B, D дүнгийн оноо хасагдсан ч нийлбэр нь 0–4 мужид үлдсэн. | Нэг дүнтэй массивын голч яг 3.0, 1.0 |
| 44 | replaced double return with 0.0d ×1 | Тест дутуу | Голч үргэлж 0 болно, 0 нь мужид багтдаг. | `assertEquals` яг голчоор |
| 48 | changed conditional boundary ×2 (`gpa < 0` → `<= 0`, `credits < 0` → `<= 0`) | Тест дутуу | Хүчинтэй 0 голч, 0 кредит дээр алдаа шиднэ. | `scholarship(0, …)`, `scholarship(…, 0, …)` |
| 48 | removed conditional (true) ×1 (`gpa < 0` шалгалт алга болсон) | Тест дутуу | Сөрөг голчийг хүлээж авах болно. | `scholarship(-0.01, …)` алдаа шидэх тест |
| 51 | removed conditional - replaced equality check with false ×1, with true ×1 | Тест дутуу | Зөрчилтэй оюутанд тэтгэлэг олгох эсвэл зөрчилгүйд олгохгүй болно. | `hasViolation` true, false үед яг утга |
| 52–54 | changed conditional boundary ×5 (`>=` → `>`) | Тест дутуу | Яг 3.8/15, 3.4/12, 3.0 дээр доод шатны тэтгэлэг гарна. | Зааг бүрийн яг утга болон нэг алхам доорх утга |
| 52–54 | removed conditional (true) ×5, removed conditional (false) ×5 | Тест дутуу | Нөхцөл хангаагүй хүн авах эсвэл хангасан хүн авахгүй, гэхдээ хариу 0–100 мужид л байна. | 100, 70, 50, 0-ийг `assertEquals`-ээр, нөхцөл тус бүрийг дангаар нь зөрчих |
| 52–54 | replaced int return with 0 ×3 | Тест дутуу | 100, 70, 50-ийн оронд 0 буцна. | `assertEquals` яг хувиар |

Equivalent гэж үзэх мутант эндээс олдсонгүй: мөр бүр дээр хариуг нь өөрчлөх оролт байна.

## Хэсэг B — тестүүдийг хүчтэй болгосон нь

### B1: assertion-ууд

Эхний ээлжид оролтын утгуудыг хэвээр үлдээж, `assertNotNull` болон `assertTrue(муж)`-ийг яг утгын `assertEquals` болгосон.

`>> Generated 63 mutations Killed 45 (71%)` — [pit-B1.txt](results/pit-B1.txt)

Үлдсэн 18 мутант бүгд 20, 23–26, 48, 52–54-р мөрийн нөхцөлүүд дээр байна.
Нийлбэр, буцаах утгын мутантууд унасан боловч заагийг шалгасан оролт алга тул `>=` → `>` мэт өөрчлөлт амьд хэвээр.

### B2: зааг утгын тестүүд

Нэмсэн зүйлс:

- `letterGrade`: 90/89.99, 80/79.99, 70/69.99, 60/59.99, 0, 100, мөн -0.01 ба 100.01 дээр алдаа
- `gpa`: A, B, C, D, F бүрийг нэг дүнтэй массиваар, дээр нь таван дүнтэй холимог голч
- `scholarship`: 3.8/15, 3.4/12, 3.0 заагууд, нөхцөл тус бүр дангаараа дутсан тохиолдол, gpa 0 ба 4, credits 0, -0.01 ба 4.01 дээр алдаа

`>> Generated 63 mutations Killed 63 (100%)` — [pit-B2.txt](results/pit-B2.txt)

### Гурван хэмжилтийн явц

| Хэмжилт | Killed | Survived | Mutation coverage | Test strength | Файл |
|---|---|---|---|---|---|
| Эхлэл | 17 | 46 | 27% | 27% | [pit-start.txt](results/pit-start.txt) |
| B1-ийн дараа | 45 | 18 | 71% | 71% | [pit-B1.txt](results/pit-B1.txt) |
| B2-ийн дараа (эцсийн) | 63 | 0 | 100% | 100% | [pit-B2.txt](results/pit-B2.txt) |

![PIT эцсийн тайлан](images/pit-final.png)

## Хэсэг C — гараар хийсэн мутант

### 1. `gpa >= 3.8` → `gpa > 3.8`

`ScholarshipCalculator.java`-ийн 52-р мөрийг гараар өөрчлөөд `mvn test` ажиллуулсан. 41 тестээс 1 нь унав.

- Унасан тест: `ScholarshipCalculatorTest.scholarship_returnsExactPercent` — 2 дахь мөр (`gpa=3.8, credits=15`)
- Алдааны мөр: `ScholarshipCalculatorTest.scholarship_returnsExactPercent:83 expected: <100> but was: <70>`
- Бүтэн гаралт: [mvn-test-manual-mutant.txt](results/mvn-test-manual-mutant.txt)

Дараа нь `git restore src/main`-ээр буцаасан. Мутацитай код commit-д ороогүй.

### 2. Equivalent мутант

31-р мөрөнд:

```java
if (scores == null || scores.length == 0)   // эх код
if (scores == null || scores.length <= 0)   // мутант
```

Java-д массивын урт хэзээ ч сөрөг байдаггүй тул `length <= 0` үнэн байх цорын ганц тохиолдол нь `length == 0` юм.
Ямар ч оролтод хоёр хувилбар ижил ажиллах учраас үүнийг унагаах тест бичих боломжгүй (мутанттайгаар `mvn test` ажиллуулахад 41 тест бүгд давсан).

## Дүгнэлт

Coverage нь тест кодын аль мөр, салааг ажиллуулсныг хэмждэг, харин үр дүнг зөв шалгасан эсэхийг хэмждэггүй.
Энэ лабын эхний багц Line 100%-тай байсан ч mutation coverage нь ердөө 27% байсан.
Assertion-уудыг яг утгаар шалгадаг болгоход оролт нэмэлгүйгээр 71% хүрсэн.
Үлдсэн 18 мутант бүгд нөхцөл дээр байсан бөгөөд зааг утга, тэдгээрийн хөрш утгыг нэмсний дараа унаж, оноо 100% болов.
Эндээс сайн тестэд зөв сонгосон оролт, нарийн assertion хоёулаа хэрэгтэйг ойлголоо.
AI-аар бичүүлсэн тест олон мөрийг дайраад ногоон гарч болох ч assertion нь сул, эсвэл зааг утгыг орхисон байж мэднэ.
Тиймээс тестийг хэн бичсэнээс үл хамааран mutation score-оор шалгаж, амьд үлдсэн мутант бүрийг нэг бүрчлэн үзэх нь зүйтэй.

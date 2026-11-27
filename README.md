# Лаборатори 11 — Mutation testing (PIT)

- **Овог нэр:** Н.Ган-Оргил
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

Тестүүд бүх мөрийг ажиллуулж байгаа ч кодод оруулсан 63 өөрчлөлтийн 46-г нь анзаарсангүй.
Line coverage зөвхөн мөр ажилласан эсэхийг хэлдэг бол mutation coverage тухайн мөр буруу ажиллахад тест унах эсэхийг хэлдэг.
Энд `assertNotNull`, `assertTrue(муж)` шалгалтууд буруу үр дүнг ч зөвшөөрч байгаа учраас хоёр тоо ингэтлээ зөрсөн.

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

Оролтын утгуудыг хэвээр үлдээж, `assertNotNull` болон `assertTrue(муж)`-ийг яг утгын `assertEquals` болгосон.

`>> Generated 63 mutations Killed 45 (71%)` — [pit-B1.txt](results/pit-B1.txt)

Үлдсэн 18 мутант бүгд 20, 23–26, 48, 52–54-р мөрийн нөхцөлүүд дээр байна.
Нийлбэр, буцаах утгын мутантууд унасан боловч заагийг шалгасан оролт алга тул `>=` → `>` мэт өөрчлөлт амьд хэвээр.

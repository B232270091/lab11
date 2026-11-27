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

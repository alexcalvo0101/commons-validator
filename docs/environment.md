# Environment

Recorded on 2026-11-30 on Alex's machine (report section 2.6).

## Summary

| Item | Version |
| --- | --- |
| Library under test | Apache Commons Validator **1.11.0** (tag `rel/commons-validator-1.11.0`, branch `project`) |
| Parent POM | `commons-parent` 103 |
| Compiled for | Java 8 (`maven.compiler.source/target = 1.8`) |
| JDK | Eclipse Temurin 21.0.13+9 (LTS) |
| Maven | Apache Maven 3.10.1 |
| JUnit | JUnit Jupiter 5.14.3 (`commons.junit.version`) |
| JaCoCo | 0.8.15 (`commons.jacoco.version`) |
| Git | 2.44.0.windows.1 |
| OS | Windows 11 (10.0, amd64) |
| Default locale / time zone | es_ES / America/New_York |

## `java -version`

```
openjdk version "21.0.13" 2026-10-20 LTS
OpenJDK Runtime Environment Temurin-21.0.13+9 (build 21.0.13+9-LTS)
OpenJDK 64-Bit Server VM Temurin-21.0.13+9 (build 21.0.13+9-LTS, mixed mode, sharing)
```

## `mvn -v`

```
Apache Maven 3.10.1 (3afd8084b5629f80b97750906a719879ed4cd283)
Maven home: C:\Users\aleja\Downloads\apache-maven-3.10.1-bin\apache-maven-3.10.1
Java version: 21.0.13, vendor: Eclipse Adoptium, runtime: C:\Program Files\Eclipse Adoptium\jdk-21.0.13.9-hotspot
Default locale: es_ES, platform encoding: UTF-8, time zone: America/New_York
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## Release

```
$ git describe --tags
rel/commons-validator-1.11.0

$ mvn -q -N help:evaluate -Dexpression=project.version -DforceStdout
1.11.0
```

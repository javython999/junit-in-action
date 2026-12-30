[3부 여러 도구를 활요하여 JUnit 5 사용하기](../CHAPTER3.md)
# 11장 Gradle 6로 실행하는 JUnit 테스트
## 11.1 Gradle 살펴보기
Gradle은 프로젝트 설정 파일을 Groovy를 기반으로 한 DSL로 작성한다.

## 11.2 Gradle 프로젝트 설정하기
```shell
gradle init
```
이 명령은 gradle 마법사를 실행시킨다.

## 11.3 Gradle 플러그인 활용하기
Gradle 플러그인은 태스트의 집합을 말한다.
Gradle에는 스크립트 플러그인과 바이너리 플러그인이라는 두 가지 플러그인이 있다.

* 스크립트 플러그인
    * 로컬 팔일 시스템이나 원격에서 정의한 스크립트를 적용할 때 사용
* 바이너리 플러그인
    * 클래스로 구현되어 컴파일된 JAR 형태로 배포되는 플러그인 (Java, Groovy, Kotlin 등으로 작성)
    * `java`, `application`, `jacoco` 같은 Gradle 내장 플러그인이 여기에 해당하며, 외부 플러그인도 저장소에서 내려받아 사용
    * 플러그인 ID로 적용한다.
      ```groovy
      plugins {
          id 'java'
      }
      ```
    * 적용하면 관련 태스크(`compileJava`, `test`, `jar` 등)와 설정 규칙이 프로젝트에 추가된다.
    * 로직을 여러 프로젝트에서 재사용하고 버전 관리하기 쉬워 스크립트 플러그인보다 복잡한 빌드 로직에 적합

## 11.4 Gradle 프로젝트 만들고 JUnit 5로 테스트하기
```groovy
plugins {
    // 자바 개발을 위한 플러그인
    id 'java'
    
    // CLI 애플리케이션 개발을 위한 플러그인
    id 'application'
}

repositories {
    // 중앙 저장서로 jcenter를 사용
    // 어떤 저장소든지 등록 가능
    jcenter()
}

dependencies {
    testImplementation 'org.junit.jupiter:junit-jupiter-api:5.7.0'
    testCompileOnly 'org.junit.jupiter:junit-jupiter-engine:5.7.0'
}

application {
    // 애플리케이션의 메인 클래스
    mainClassName = 'com.example.Main'
}

test {
    // 단위 테스트에 사용하기 위한 JUnit Platform
    useJUnitPlatform()
}
```

## 11.5 Gradle과 Maven 비교하기
* Maven: 오래됐으며, 신뢰할 수 있는 도구
* Gradle: 빌드 속도가 빠르고, 플러그인을 통해 다양한 기능을 확장할 수 있다.

## 정리
* Gradle 플러그인을 알아보았다.
* 빌드 도구의 관점에서 Gradle과 Maven을 비교해보았다.
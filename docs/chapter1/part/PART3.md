[1부 JUnit](../CHAPTER1.md)
# 3장 JUnit 아키텍처
## 3.1 소프트웨어 아키텍처의 개념과 중요성
```
아키텍처는 나중에 변경하기 어렵다. 그래서 가능한 한 작아야 한다. -마틴 파울러
```
소프트웨어 아키텍처란 소프트웨어 시스템의 기본구조를 말한다.
소프트웨어 시스템 구조는 `소프트웨어 요소`, `소프트웨어 요소 간의 관계`, `요소와 관계를 이루는 속성`들로 구성된다.

### 3.1.1 첫 번째 이야기: 전화번호부
전화번호부를 만들어 출간하는 두 회사가 있었다.
두 회사가 만드는 전화번호부는 모양, 크기, 가격이 같았다.
A회사는 경쟁사 것보다 작게 개선했다.
사람들은 작은 책을 큰 책위에 올려 두곤 한다.
고객들은 맨 위에 놓인 작은 전화번호부만 사용하고 큰 전화번호부는 단 한번도 쓰지 않았다.
JUnit 4와 비교할 때 JUnit 5의 아키텍처가 달라진 점이다.
즉, 즉은 것이 더 낫다.

### 3.1.2 두 번째 이야기: 운동화 제조 업체
한 회사가 생산 비용이 낮은 지역에서 운동화를 제조하기 시작했다.
회사는 생상원가가 낮아지기를 기대했다. 그러나 운동화 도난 사건이 잦아 예상치 못한 손실이 매우 컸다.
회사는 추가 비용 없이 손실을 줄일 방법이 필요했다.
왼쪽 신발과 오른쪽 신발을 서로 다른 공장에서 생상하게 했다.
운동화 절도는 급격하게 감소했다.
JUnit 4에서 JUnit 5로 바뀌면서 JUnit이 모듈화를 추구한 것과 일맥상통한다.
전체 테스트 프레임워크를 불러오는 대신 특정 모듈만 사용한다면 시간과 메모리를 절약할 수 있다.

## 3.2 JUnit 4 아키텍처
### 3.2.1 JUnit 4 모놀리식 아키텍처
JUnit 4는 단순한 모놀리식 아키텍처를 가지고 있다.
JUnit 4의 모든 기능은 jar 파일 한 개 안에 들어있다.

### 3.2.2 JUnit 4 runner
JUnit 4 `runner`는 JUnit 4 추상 클래스 `Runner`를 상속한 클래스다.
JUnit 4 `runner`는 JUnit 테스트의 실행을 담당한다.
JUnit 4의 추상 클래스인 `Runner`를 상속받아서 메서드를 재정의하고 리플렉션을 활용하여 사용자 정의 runner를 만들 수 있다.
비록 이러한 방식은 캡슐화를 저해하지만 JUnit 4에서 사용자 정의 기능을 추가하는 거의 유일한 방법이었다.

### 3.2.3 JUnit 4 rule
JUnit 4 `rule`은 테스트 메서드 호출을 가로채는(interceptor) 컴포넌트다.
JUnit 4 `rule`을 사용해서 테스트 메서드가 실행되기 전후에 다른 작업을 수행할 수 있다.

### 3.2.4 JUnit 4 아키텍처의 단점
모든 개발자가 똑같은 jar 파일을 사용하고, 빌드도구와 IDE가 JUnit 4와 밀접하게 결합되었기 때문에 JUnit 4의 인기와 단순성이 되려 JUnit 4의 발전 가능성을 저해하게 되었다.
이러한 문제를 해결하기 위해 새로운 아키텍처와 그에 발 맞춘 API가 생겨났고 더 작고 모듈화된 JUnit에 대한 요구가 생겨났다.
이러한 요구는 JUnit 5의 탄생과 맞물렸다.

## 3.3 JUnit 5 아키텍처
### 3.3.1 JUnit 5 모듈성
JUnit 5는 다양한 빌드 도구와 IDE를 사용하는 프로그램적 클라이언트와 상호작용할 수 있도록 설계되어야 했다.
요구되는 사항들은 아래와 같이 논리적으로 분리되었다.

* 개발자가 주로 사용하는 테스트를 작성하기 위한 API
* 테스트를 발견하고 실행하는데 사용되는 메커니즘
* IDE나 빌드 도구와 쉽게 상호작용하고 테스트를 구동할 수 있는 API

그 결과 JUnit 5는 세 개의 모듈로 나뉘었다.
* `JUnit Platform`: JVM 위에서 테스트 프레임워크를 구동하기 위한 기반이 되는 플랫폼이다. 콘솔, IDE, 빌드 도구에서 테스트를 구동할 수 있는 API도 제공한다.
* `JUnit Jupiter`: JUnit 5에서 테스트와 extension을 만들 수 있도록 프로그래밍 모델과 확장 모델을 결합한 것이다.
* `JUnit Vintage`: JUnit Platform에서 JUnit 4와 JUnit 3 테스트를 실행할 수 있도록 지원하는 모듈이다.

### 3.3.2 JUnit 5 Platform
* `junit-platform-commons`: JUnit의 내부 공통 라이브러리다. 외부 사용을 권장하지 않는다.
* `junit-platform-console`: 콘솔에서 JUnit Platform의 테스트를 발견하고 실행할 수 있도록 지원한다.
* `junit-platform-console-standalone`: 모든 의존성이 포함되어있는 실행 가능한 jar 파일이다. 콘솔에서 JUnit Platform을 구동할 수 있는 커맨드 라인 자바 애플리케이션 콘솔 런처에 사용한다.
* `junit-platform-engine`: 테스트 엔진용 public API다. 
* `junit-platform-launcher`: 테스트 계획을 구성하고 실행하기 위한 public API로 일반적으로 IDE나 빌드 도구에서 사용한다.
* `junit-platform-runner`: JUnit 4 환경의 JUnit Platform에서 테스트와 테스트 묶음을 실행하기 위한 runner다.
* `junit-platform-suite-api`: JUnit Platform에서 테스트 묶음을 구성하기 위한 애노테이션을 갖고 있다.
* `junit-platform-surefire-provider`: Maven Surefire를 사용하여 JUnit Platform에서 테스트를 발견하고 실행할 수 있게 한다.
* `junit-platform-gradle-plugin`: Gradle을 사용하여 JUnit Platform에서 테스트를 발견하고 실행할 수 있게 한다.

### 3.3.3 JUnit 5 Jupiter
애노테이션, 클래스, 메서드를 비롯하여 JUnit 5 테스트를 작성하기 위한 프로그래밍 모델과 Extension API를 통해 JUnit 5 extension을 작성하기 위한 확장 모델로 이루어져 있다.

* junit-jupiter-api: JUnit 5 테스트나 extension 작성을 위한 JUnit Jupiter API다.
* junit-jupiter-engine: 런타임에만 사용하는 JUnit Jupiter 테스트 엔진 구현체다.
* junit-jupiter-params: JUnit Jupiter에서 파라미터를 사용한 테스트를 지원한다.
* junit-jupiter-migrationsupport: JUnit 4에서 JUnit Jupiter로 전환을 지원하며 JUnit 4 rule을 실행하는 데 사용한다.

### 3.3.4 JUnit 5 Vintage
JUnit Vintage는 JUnit Platform에서 JUnit 4와 JUnit 3 기반 테스트를 실행하기 위한 Test Engine을 제공한다.

### 3.3.5 JUnit 5 내부 아키텍처 구성도
```mermaid
flowchart TB
    subgraph JUnit5["JUnit 5"]
        Vintage["Vintage"]
        Jupiter["Jupiter"]
        Platform["Platform"]
        
        Vintage --> Platform
        Jupiter --> Platform
    end

    Tool["IDE/빌드 도구"]
    Tool ---> Platform
    
    Legacy["JUnit 3 / JUnit 4 테스트"] --> Vintage
    JUnit5Test["JUnit 5 테스트"] --> Jupiter

    3rdParty["서드 파티 테스트"] --> 3rdPartyLibrary
    3rdPartyLibrary["서드 파티 라이브러리"]
    3rdPartyLibrary ---> Platform
```

## 정리
* JUnit 5 아키텍처는 모듈이 분리되어 있으며 `JUnit-Platform`, `JUnit-Jupiter`, `JUnit-Vintage`로 구성되어 있다.
* JUnit Platform은 JVM에서 테스트 프레임워크를 구동하기 위한 기반으로 기능했으며 콘솔, IDE, 빌드 도구에서 테스트를 구동하기 위한 API를 제공했다.
* JUnit Jupiter는 JUnit 5 테스트를 작성하기 위한 프로그래밍 모델과 extension을 작성하기 위한 확장 모델로 구성되어 있다.
* JUnit Vintage는 JUnit Platform에서 JUnit 4와 JUnit 3 기반 테스트를 실행하기 위한 테스트 엔진으로 이전 버전과의 호환성을 보장하기 위해 사용한다.
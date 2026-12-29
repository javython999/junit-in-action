[3부 여러 도구를 활요하여 JUnit 5 사용하기](../CHAPTER3.md)
# 10장 Maven 3로 실행하는 JUnit 테스트
## 10.1 Maven 프로젝트 만들기
```shell
mvn archetype:generate -DgroupId=com.example -DartifactId=junit-example -DarchetypeArtifactId=maven-artifact-mojo
```

## 10.2 Maven 플러그인 활용하기
```shell
mvn clean
```
이 명령은 Maven이 정리 단계를 거치게 하고 정리 단계와 관련한 모든 플러그인, 특히 생성된 프로젝트 파일이 위치한 target/ 폴더를 삭제하는 `maven-clean-plugin`을 호출한다.

### 10.2.1 Maven compiler 플러그인
```shell
mvn compile
```
이 명령은 Maven이 컴파일 단계와 관련한 모든 플러그인을 실행하게 한다.(`maven-compiler-plugin을 호출한다.`)

### 10.2.1 Maven Surefire 플러그인
```shell
mvn clean test
```
`maven-surefire-plugin`은 단위 테스트를 실행하는데 사용된다.
이 명령으로 테스트 단계를 실행할 수 있다.

### 10.2.1 Maven으로 JUnit 리포트 만들기
```shell
mvn surefile-report:report
```
이 명령은 Maven이 소스 파일을 컴파일하고 테스트한 다음 `Surefire` 플러그인을 호출하여 일반 텍스트 형식과 XML 형식 리포트를 생성하게 한다.
그 후 `sure-fire-report` 플러그인은 `target/surefire-reports` 디렉터리의 모든 XML 리포트를 HTML로 변환하여 `target/site` 디렉터리에 생성한다.

## 10.3 한 번에 모아보기
10.1 ~ 10.2 내용과 동일

## 10.4 Maven의 과제
Maven의 장점은 사고의 프레임을 만들어 둔 뒤 개발자가 그 프레임 안에서 사고할 수 있도록 유도하는 것이다.
그러나 자신마의 방식으로 작업을 수행하고 빌드하려는 개발자에게는 다양한 시도를 못하게 막는다는 문제로 작용할 수 있다.

## 정리
* Maven의 기본 개념과 개발 환경에서 사용하여 소스 코드를 빌드하는 방법을 알아보았다.
* 선언적 방식으로 의존성을 `pom.xml` 파일에 추가하여 Maven 스타일로 프로젝트 의존성을 관리하는 방법을 알아보았다.
* 여러 가지 Maven 플러그인을 사용했다.
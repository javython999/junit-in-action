[1부 JUnit](../CHAPTER1.md)
# 1장 JUnit 시작하기
## 1.1 프로그램이 제대로 동작하는지 증명하기
단위 테스트는 주로 메서드가 API 계약 조건을 잘 따르고 있는지 검사한다.
메서드는 메서드를 호출한 함수가 특정 참조 또는 원시 값을 전달했을 때 적절한 참조 또는 원시 값을 반환해야 한다.
메서드는 API 계약을 이행할 수 없다면 테스트에서 예외가 발생해야 하며 이 때 메서드는 계약을 위반했다고 할 수 있다.

## 1.2 밑바닥부터 시작하기
```java
public class Calculator {
    public double add(double number1, double number2) {
        return number1 + number2;
    }
}
```
단위 테스트의 핵심 원칙은 `"프로그램 기능에는 자동화된 테스트가 수반되어야 한다."`이다.
방금 코드는 계산기의 주요 기능을 구현한 것인데 해당 구현이 제대로 작동하는지 증명할 수 있는 자동화된 테스트가 누락 된 것이다.

그러나 이 시점에서 테스트를 해보기에는 문제가 있다. double 타입 값 두개를 입력할 수 있는 유저 인터페이스도 없다.
double 타입 값 두 개를 입력 받은 다음 계산 결과를 출력하는 프로그램을 만들 수는 있지만,
이런 경우 숫자와 그 결과를 일일이 입력하는 개발자의 능력도 테스트 대상이 된다.

테스트는 반복적으로 실행되어야 하므로 그 노력 또한(문서, 자동화 등) 보존되어야 한다.
그래서 메서드를 작성한 순간 해당 메서드가 제대로 동작한다는 것을 알 수 있어야 한다.
더욱 중요한 것은 애플리케이션의 다른 기능을 추가할 때 또는 이후에 애플리케이션을 수정할 때마다 해당 메서드가 여전히 잘 작동하는지 알 수 있어야 한다. 결국 이러한 요구사항을 모두 만족하려면 add 메서드에 대한 간단한 테스트 프로그램을 작성해야 한다.

```java
public class CalculatorTest {
    public static void main(String[] args) {
        Calculator calculator = new Calculator();
        double result = calculator.add(10, 50);
        if (result != 60) {
            System.out.println("Bad result: " + result);
        }
    }
}
```
개발자가 따로 값을 입력할 필요는 없지만, 오류 메시지는 사람이 눈으로 확인해야 한다.
그러면 다시, 코드를 테스트하는 것이 아니라 코드를 테스트하는 개발자의 능력을 테스트하는 것이 된다.

```java
public class CalculatorTest {
    private int errors = 0;

    public void add() {
        Calculator calculator = new Calculator();
        double result = calculator.add(10, 50);
        if (result != 60) {
            throw new IllegalStateException("Bad result: " + result);
        }
    }

    public static void main(String[] args) {
        CalculatorTest test = new CalculatorTest();
        try {
            test.add();
        } catch (Throwable e) {
            test.errors++;
            e.printStackTrace();
        }
        
        if (test.errors > 0) {
            throw new IllegalStateException("Test failed with " + test.errors + " errors");
        }
    }
}
```
작을 클래스를 테스트하는 데에도 테스트를 실행하고 그 결과를 관리하기 위해 만든 스켈레톤의 도움을 받았다는 것을 느낄 수 있었다. 애플리케이션이 복잡해지고 테스트가 애플리케이션에 점차적으로 개입하게 되면, 테스트 프레임워크를 계속 만들어 나가고 보수하는 일이 개발자에게 부담이 될 수 있다.

### 1.2.1 단위테스트 프레임워크 이해하기
단위 테스트에는 프레임워크가 따라야 하는 몇 가지 모범 사례가 있다.
* 단위 테스트는 다른 단위 테스트와 독립적으로 실행되어야 한다.
* 프레임워크는 각 단위 테스트의 오류를 파악하여 알려 주어야 한다.
* 어떤 테스트를 실행할지 쉽게 정의할 수 있어야 한다.

### 1.2.2 단위 테스트 추가하기
프로그램이 어떤 테스트를 실행해야 하는지 어떻게 알 수 있을까? 테스트를 등록하는 절차가 필요해 보인다.
JUnit 팀이 해결방안을 제시했다. JUnit은 이미 테스트를 발견하는 방법을 지원한다.
테스트마다 각각의 클래스 인스턴스와 클래스 로더 인스턴스를 사용하고, 테스트마다 각각의 오류를 보고하게 만들어 놨다. JUnit 팀은 프레임워크를 설계할 때 세 가지 구체적인 목표를 정의 했다.
* 프레임워크는 유용한 테스트를 작성하는 데 도움이 되어야 한다.
* 프레임워크는 시간이 지나도 그 가치를 유지하는 테스트를 만드는 데 도움이 되어야 한다.
* 프레임워크는 코드를 재사용하여 테스트를 작성하는 비용을 낮추는 데 도움이 되어야 한다.
* 

## 1.3 JUnit 설치하기
```xml
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter-api</artifactId>
    <version>5.6.0</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter-engine</artifactId>
    <version>5.6.0</version>
    <scope>test</scope>
</dependency>

<build>
    <plugins>
        <plugin>
            <artifactId>maven-surefire-plugin</artifactId>
            <version>2.22.2</version>
        </plugin>
    </plugins>
</build>
```

```gradle
dependencies {
    testImplementation 'org.junit.jupiter:junit-jupiter-api'
    testRuntimeOnly 'org.junit.jupiter:junit-jupiter-engine'
}

test {
    useJUnitPlatform()
}
```

### 1.4 JUnit을 활용하여 테스트하기
JUnit에는 테스트를 쉽게 작성하고 실행할 수 있는 여러 가지 기능이 있다.

* 부수 효과를 방지할 목적으로 단위 테스트 각각에 대해 별도로 만들어진 테스트 클래스 인스턴스와 클래스 로더
* 자원 초기화나 자원 정리에 자주 쓰이는 JUnit 애노테이션: `@BeforeEach`, `BeforeAll` `@AfterEach`, `@AfterAll`, `@Before`, `@BeforeClass`, `@After`, `@AfterClass`
* 테스트 결과를 쉽게 확인할 수 있는 다양한 단언문 메서드
* Maven이나 Gradle과 같은 빌드 도구와 IntelliJ IDEA, Eclipse 등 IDE와의 통합

```java
class CalculatorTest { // 1
    @Test // 2
    void add() {
        Calculator calculator = new Calculator(); // 3
        double result = calculator.add(10, 50);   // 4
        assertThat(result).isEqualTo(60);         // 5
    }
}
```
1. 테스트 클래스를 정의 한다. 클래스명에 `Test`를 접미사를 붙이는 것이 관행이다.
2. `@Test` 애노테이션을 달아 해당 메서드가 단위 테스트 메서드임을 나타냈다.
3. 테스트 대상 객체를 생성하여 테스트를 시작한다.
4. 테스트할 메서드를 호출하고 사전에 정의한 두 값을 파라미터로 전달하여 테스트를 수행한다.
5. 테스트 결과를 확인한다.

### 정리
* 자동화된 단위 테스트를 사용함으로써 새로운 코드가 잘 작동하고 기존 테스트가 실패하지 않는지 반복해서 확인할 수 있다.
* 테스트가 추가되고 복잡해지면서 테스트를 작성하고 유지 보수하는 것이 점차 어려워진다는 것을 이해했다.
* 단위 테스트를 더 쉽게 만들고, 수정하고, 실행할 수 있게 해주는 프레임워크인 JUnit을 알아보았다.
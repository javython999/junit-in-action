[1부 JUnit](../CHAPTER1.md)
# 4장 JUnit 4에서 JUnit 5로 전환하기
## 4.1 JUnit4에서 JUnit5로 전환 과정
1. 의존성 교체
2. JUnit 4 애노테이션을 JUnit 5 애노테이션으로 교체한다.
3. 테스트 클래스와 메서드를 교체한다.
4. JUnit 4 rule과 runner를 JUnit 5의 확장 모델로 교체한다.

* JUnit 4는 자바 5 이상을 요구한다.
* JUnit 5는 자바 8 이상을 요구한다.

결과적으로 프로젝트에 사용되는 자바 버전을 갱신하는 것을 포함할 수도 있다.

## 4.2 JUnit4에서 JUnit5로 전화하는 데 필요한 의존성
```xml
<dependency>
    <groupId>org.junit.vintage</groupId>
    <artifactId>junit-vintage-engine</artifactId>
    <version>5.6.0</version>
    <scope>test</scope>
</dependency>
```
* JUnit 5 Vintage를 활용한다면 JUnit 4 의존성에 추이적으로 접근할 수 있다.
* JUnit Vintage 의존성을 적용한 다음 진행해야 하는 전환 작업은 JUnit 4 애노테이션을 JUnit 5 Jupiter 애노테이션으로 교체하는 것이다.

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
```
* JUnit 5를 사용하여 테스트를 작성하기 위해서는 junit-jupiter-api와 junit-jupiter-engine 의존성을 추가해야 한다.

## 4.3 JUnit 5 애노테이션, 클래스, 메서드
### 4.3.1 JUnit 4와 JUnit 5에서 비슷하게 사용하는 애노테이션, 클래스, 메서드
* 애노테이션
|JUnit 4  |JUnit 5     |
|---------------------------|-------------------------|
|@BeforeClass, @AfterClass  |@BeforeAll, @AfterAll    |
|@Before, @After  |@BeforeEach, @AfterEach    |
|@Ignore  |@Disabled    |
|@Category  |@Tag    |

* 단언문
|JUnit 4  |JUnit 5     |
|-----------------------------------|-------------------------------------------------------------------------|
|Assert 클래스를 사용한다.  |Assertions 클래스를 사용한다.    |
|단언문 메시지는 첫 번째 파라미터에 적는다.  |단언문 메시지는 마지막 파라미터에 적는다.    |
|assertThat 메서드를 사용할 수 있다.  |assertThat 메서드를 지원하지 않는다. assertAll과 assertThrows 메서드가 추가 되었다.|

* 가정문
|JUnit 4  |JUnit 5     |
|------------------------------------------------------|--------------------------------------------------------|
|Assume 클래스를 사용한다.  |Assumptions 클래스를 사용한다.    |
|assumeNotNull, assumeNoException 메서드를 사용할 수 있다.  |assumeNotNull, assumeNoException 메서드를 사용할 수 없다.    |


* JUnit 4의 기능을 사용한 테스트 클래스
```java
public class Junit4Test {
    private static ResourceForAllTests resourceForAllTests;
    private SUT systemUnderTest;
    
    @BeforeClass
    public static void setUpClass() {
        resourceForAllTests = new ResourceForAllTests("테스트를 위한 리소스");
    }
    
    @AfterClass
    public static void tearDownClass() {
        resourceForAllTests.close();
    }
    
    @Before
    public void setUp() {
        systemUnderTest = new SUT("테스트 대상 시스템");
    }
    
    @After
    public void tearDown() {
        systemUnderTest.close();
    }
    
    @Test
    public void testRegularWork() {
        boolean canReceiveRegularWork = systemUnderTest.receiveRegularWork();
        assertTrue(canReceiveRegularWork);
    }

    @Test
    public void testAdditionalWork() {
        boolean canReceiveAdditionalWork = systemUnderTest.canReceiveAdditionalWork();
        assertFalse(canReceiveAdditionalWork);
    }
    
    @Test
    @Ignore
    public void ignore() {
        assertEquals("2 is not equal to 1", 2, 1)
    }
}
```

```java
public class Junit5Test {
    private static ResourceForAllTests resourceForAllTests;
    private SUT systemUnderTest;
    
    @BeforeAll
    static void setUpClass() {
        resourceForAllTests = new ResourceForAllTests("테스트를 위한 리소스");
    }
    
    @AfterAll
    static void tearDownClass() {
        resourceForAllTests.close();
    }
    
    @BeforeEach
    void setUp() {
        systemUnderTest = new SUT("테스트 대상 시스템");
    }
    
    @AfterEach
    void tearDown() {
        systemUnderTest.close();
    }
    
    @Test
    void testRegularWork() {
        boolean canReceiveRegularWork = systemUnderTest.receiveRegularWork();
        assertTrue(canReceiveRegularWork);
    }

    @Test
    void testAdditionalWork() {
        boolean canReceiveAdditionalWork = systemUnderTest.canReceiveAdditionalWork();
        assertFalse(canReceiveAdditionalWork);
    }
    
    @Test
    @Disabled
    void ignore() {
        assertEquals("2 is not equal to 1", 2, 1)
    }
}
```

### 4.3.2 JUnit 4의 @Category와 JUnit 5의 @Tag
그룹화 작업을 위해 JUnit 4에서 `@Category`를 사용한다며, JUnit 5에서는 `@Tag`를 사용한다.
JUnit 4의 `@Category`를 사용하기 위해 인터페이스를 선언하고 이 인터페이스는 `@Category`의 파라미터로 사용한다.

```java
public interface IndividualTests {}

public interface RepositoryTests {}
```
```java
public class Junit4CustomerTest {
    private String CUSTOMER_NAME = "John Smith";
    
    @Category(IndividualTests.class)
    @Test
    public void testCustomer() {
        Customer customer = new Customer(CUSTOMER_NAME);
        assertEquals(CUSTOMER_NAME, customer.getName());
    }
}
```
* 메서드에 `@Category`를 사용하면 메서드를 특정 카테고리에 포함시킬 수 있다.

```java
@Category({IndividualTests.class, RepositoryTests.class})
public class Junit4CustomerRepositoryTest {
    private String CUSTOMER_NAME = "John Smith";
    private CustomerRepository customerRepository = new CustomerRepsitory();

    @Test
    public void nonExistence() {
        boolean exists = customerRepository.contians(CUSTOMER_NAME);
        assertFalse(exists);
    }
    
    @Test
    public void customerPersistence() {
        customerRepository.persist(new Customer(CUSTOMER_NAME));
        assertTrue(customerRepository.contians(CUSTOMER_NAME));
    }
}
```
* 클래스에 `@Category`를 사용하면 클래스에 포함된 모든 메서드를 특정 카테고리에 포함시킬 수 있다.

```java
// `@RunWith(Categories.class)를 달아 특정한 runner로 테스트를 실행하도록 지정했다.
@RunWith(Categories.class)
// 실행 테스트의 카테고리를 지정했다.
@Categories.IncludeCategory(IndividualTests.calss)
// JUnit4CustomerTest.class, Junit4CustomerRepositoryTest.class에 해당 애노테이션이 달린 테스트를 찾아 실행한다.
@Suite.SuiteClasses({ JUnit4CustomerTest.class, Junit4CustomerRepositoryTest.class})
public class JUnitIndividualTestsSuit {}
```

```java
// `@RunWith(Categories.class)를 달아 특정한 runner로 테스트를 실행하도록 지정했다.
@RunWith(Categories.class)
// 제외 카테고리를 지정했다.
@Categories.excludeCategory(RepositoryTest.calss)
// JUnit4CustomerTest.class, Junit4CustomerRepositoryTest.class에 해당 애노테이션이 달린 테스트를 찾아 실행한다.
@Suite.SuiteClasses({ JUnit4CustomerTest.class, Junit4CustomerRepositoryTest.class})
public class JUnitExcludeRepositoryTestsSuit {}
```

```java
@Tag("individual")
public class JUnit5CustomerTest {
    private String CUSTOMER_NAME = "John Smith";
    
    @Test
    void testCustomer() {
        Customer customer = new Customer(CUSTOMER_NAME);
        assertEquals(CUSTOMER_NAME, customer.getName());
    }
}
```

```java
@Tag("repository")
public class Junit5CustomerRepositoryTest {
    private String CUSTOMER_NAME = "John Smith";
    private CustomerRepository customerRepository = new CustomerRepsitory();

    @Test
    public void nonExistence() {
        boolean exists = customerRepository.contians(CUSTOMER_NAME);
        assertFalse(exists);
    }
    
    @Test
    public void customerPersistence() {
        customerRepository.persist(new Customer(CUSTOMER_NAME));
        assertTrue(customerRepository.contians(CUSTOMER_NAME));
    }
}

```

### 4.3.3 Hamcrest 매처 기능 전환하기

```java
public class JUnit4HamcrestListTest {
    private List<String> values;

    @Before
    public void setUp() {
        values = new ArrayList<>();
        values.add("Oliver");
        values.add("Jack");
        values.add("Harry");
    }
    
    @Test
    public void listWithHamcrest() {
        assertThat(values, hasSize(3));
        assertThat(values, hasItem(anyOf(equalTo("Oliver"), equalTo("Jack"), equalTo("Harry"))));
        assertThat("리스트의 순서에 맞게 객체를 포함하고 있는지 검증", values, contains("Oliver", "Jack", "Harry"));
        assertThat("리스트의 순서에 상관없이 객체를 포함하고 있는지 검증", values, containsInAnyOrder("Jack", "Harry", "Oliver"));
    }
}
```
```java
public class JUnit5HamcrestListTest {
    private List<String> values;

    @BeforeEach
    public void setUp() {
        values = new ArrayList<>();
        values.add("Oliver");
        values.add("Jack");
        values.add("Harry");
    }
    
    @Test
    public void listWithHamcrest() {
        assertThat(values, hasSize(3));
        assertThat(values, hasItem(anyOf(equalTo("Oliver"), equalTo("Jack"), equalTo("Harry"))));
        assertThat("리스트의 순서에 맞게 객체를 포함하고 있는지 검증", values, contains("Oliver", "Jack", "Harry"));
        assertThat("리스트의 순서에 상관없이 객체를 포함하고 있는지 검증", values, containsInAnyOrder("Jack", "Harry", "Oliver"));
    }
}
```

### 4.3.4 JUnit 4의 rule과 JUnit 5의 확장 모델
JUnit 4 rule은 메서드가 실행될 때 호출을 가로채고 메서드 실행 전후에 추가 작업을 수행할 수 있는 JUnit 4 컴포넌트다.

```java
public class Calculator {
    public double sqrt(double x) {
        if (x < 0) {
            throw new IllegalArgumentException("음수의 제곱근을 구할 수 없다.");
        }
        
        return Math.sqrt(x);
    }
    
    public double divide(double x, double y) {
        if (y == 0) {
            throw new ArithmeticException("0으로 나눌 수 없다.");
        }
        
        return x / y;
    }
}
```

```java
public class JUnit4RuleExceptionTester {
    @Rule
    public ExpectedException expectedException = ExpectedException.none();
    
    private Calculator calculator = new Calculator();
    
    @Test
    public void expectIllegalArgumentException() {
        expectedException.expect(IllegalArgumentException.class);
        expectedException.expectMessage("음수의 제곱근을 구할 수 없다.");
        
        calculator.sqrt(-1);
    }

    @Test
    public void expectArithmeticException() {
        expectedException.expect(ArithmeticException.class);
        expectedException.expectMessage("0으로 나눌 수 없다.");

        calculator.divide(1, 0);
    }
}

```

```java
public class JUnit5RuleExceptionTester {
    private Calculator calculator = new Calculator();
    
    @Test
    public void expectIllegalArgumentException() {
        Throwable throwable = assertThrows(IllegalArgumentException.class, () -> calculator.sqrt(-1));
        
        assertEquals("음수의 제곱근을 구할 수 없다.", throwable.getMessage());
    }
    
    @Test
    public void expectArithmeticException() {
        Throwable throwable = assertThrows(ArithmeticException.class, () -> calculator.divide(1, 0));

        assertEquals("0으로 나눌 수 없다.", throwable.getMessage());
    }
}

```

### 4.3.5 사용자 정의 rule을 extension으로 전환하기

```java
public class CustomRule implements TestRule {
    private Statement base;
    private Description description;

    @Override
    public Statement apply(Statement base, Description description) {
        this.base = base;
        this.description = description;
        return new CustomStatement(base, description);
    }
}
```

```java
import java.beans.Statement;

public class CustomStatement extends Statement {
    private Statement base;
    private Description description;

    public CustomStatement(Statement base, Description description) {
        this.base = base;
        this.description = description;
    }
    
    @Override
    public void evaluate() throws Throwable {
        System.out.println(this.getClass().getSimpleName() + " " + description.getMethodName() + " has started");
        
        try {
            base.evaluate();
        } finally {
            System.out.println(this.getClass().getSimpleName() + " " + description.getMethodName() + " has finished");
        }
    }
}
```
```java
public class JUnit4CustomRuleTester {
    @Rule
    public CustomRule myRule = new CustomRule();
    
    @Test
    public void myCustomRuleTest() {
        System.out.println("Call of a test method");
    }
}

```
* JUnit 5에서는 사용자 정의 extension으로 테스트 클래스오 ㅏ테스트 메서드의 동작을 확장하고 개발자들이 JUnit 4 rule과 유사한 효과를 누릴 수 있도록 했다.
```java
public class CustomExtension implements AfterEachCallback, BeforeEachCallBack {
    @Override
    public void beforeEach(ExtensionContext extensionContext) throws Exception {
        System.out.println(this.getClass().getSimpleName() + " " + extensionContext.getDisplayName() + " has started");
    }

    @Override
    public void afterEach(ExtensionContext extensionContext) throws Exception {
        System.out.println(this.getClass().getSimpleName() + " " + extensionContext.getDisplayName() + " has finished");
    }
}
```

## 정리
* JUnit 4에서 JUnit 5로 단계별로 전환하고 프로세스를 간단한 표로 요약했다.
* JUnit 4의 단일 의존성에서 JUnit 5의 다중 의존성을 사용하는 것으로 변경하여 필요한 의존성만 사용할 수 있게 했다.
* JUnit 4와 JUnit 5에서 동일한 효과를 갖는 주석, 클래스, 메서드를 비교했다.
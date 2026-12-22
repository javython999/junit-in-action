[1부 JUnit](../CHAPTER1.md)
# 2장 JUnit 핵심 살펴보기
## 2.1 핵심 애노테이션
```java
class CalculatorTest {
    @Test
    void add() {
        Calculator calculator = new Calculator();
        double result = calculator.add(10, 50);
        assertThat(result).isEqualTo(60);
    }
}
```
* 테스트 클래스: 클래스, 정적 멤버 클래스, 하나 이상의 테스트 메서드를 포함하는 `@Nested` 애노테이션이 붙은 내부 클래스를 말한다.
    * 테스트 클래스는 추상 클래스일 수 없으며 단일한 생성자를 가지고 있어야 한다.
    * 생성자는 파라미터가 아예 없거나 런타임에 의존성 주입으로 동적으로 리졸브 할 수 있는 파라미터만 사용할 수 있다.
* 테스트 메서드: `@Test`, `@RepeatedTest`, `@ParameterizedTest`, `@TestFactory`, `@TestTemplate` 애노테이션이 붙은 메서드
    * 테스트 메서드는 추상 메서드일 수 없으며 반환 값을 가질 수 없다.
* 생애 주기 메서드(life cycle method): `@BeforeEach`, `@AfterEach`, `@BeforeAll`, `@AfterAll` 애노테이션이 붙은 메서드.

JUnit은 테스트 메서드의 격리성을 보장하고 테스트 코드에서 의도치 않은 부수 효과를 방지하기 위해, `@Test` 메서드를 호출 하기 전에 테스트 클래스 인스턴스를 매번 새로 만든다.
테스트 클래스에 `@TestInstance(Lifecycle.PER_CLASS)` 애노테이션을 추가하면 JUnit 5는 동일한 테스트 인스턴스를 가지고 클래스에 있는 모든 테스트 메서드를 실행한다.

```java
public class SUTTest {
    private static ResourceForAllTests resourceForAllTests;
    private SUT systemUnderTest;

    /**
     * `@BeforeAll` 애노테이션이 붙은 메서드는 전체 테스트가 실행되기 전에 한 번 실행된다.
     * `@BeforeAll` 애노테이션이 붙은 메서드는 테스트 클래스에 `@TestInstance(Lifecycle.PER_CLASS)` 없다면 정적(static)으로 선언해야 한다.
     */
    @BeforeAll
    static void setUpClass() {
        resourceForAllTests = new ResourceForAllTests("테스트를 위한 리소스");
    }

    /**
     * `@AfterAll` 애노테이션이 붙은 메서드는 전체 테스트가 실행된 후에 한 번 실행된다.
     * `@AfterAll` 애노테이션이 붙은 메서드는 테스트 클래스에 `@TestInstance(Lifecycle.PER_CLASS)` 없다면 정적(static)으로 선언해야 한다.
     */
    @AfterAll
    static void tearDownClass() {
        resourceForAllTests.close();
    }

    /**
     * `@BeforeEach` 애노테이션이 붙은 메서드는 각 테스트가 실행되기 전에 실행된다.
     */
    @BeforeEach
    void setUp() {
        systemUnderTest = new SUT("테스트 대상 시스템");
    }

    /**
     * `@AfterEach` 애노테이션이 붙은 메서드는 각 테스트가 실행된 후에 실행된다.
     */
    @AfterEach
    void tearDown() {
        systemUnderTest.close();
    }

    
    @Test
    void canReceiveRegularWork() {
        assertThat(systemUnderTest.canReceiveRegularWork()).isTrue();
    }

    @Test // 5
    void additionalWork() {
        assertThat(systemUnderTest.canReceiveAdditionalWork()).isFalse();
    }
}
```

### 2.1.1. @DisplayName
```java
/**
 * `@DisplayName` 애노테이션은 테스트 클래스, 테스트 메서드에 사용할 수 있다.
 * 테스트 목적을 알려 줄 수 있는 완전한 문장 수준으로 적는 것이 일반적이다.
 */
@DisplayName("Test class showing the @DisplayName annotation.")
public class DisplayNameTest {
    private Talk talk = new Talk();

    @Test
    @DisplayName("says hello.")
    void hello() {
        assertThat(talk.hello()).isEqualTo("Hello");
    }

    @Test
    @DisplayName("@DisplayName은 이모지도 사용 가능하다. 😊")
    void talk() {
        assertThat(talk.talk()).isEqualTo("Talk");
    }
}
```


### 2.1.2. @Disabled
```java

/**
 * `@Disabled` 애노테이션은 테스트 클래스나 테스트 메서드에서 사용할 수 있다.
 * @Disabled를 붙인 테스트 클래스나 테스트 메서드는 비활성화되므로 테스트가 실행되지 않는다.
 */
@Disabled("기능 개발 중")
public class DisabledTest {
    private SUT systemUnderTest = new SUT("target system");

    @Test
    @Disabled
    void regularWork() {
        assertThat(systemUnderTest.canReceiveRegularWork()).isTrue();
    }

    @Test
    @Disabled("기능 개발 중")
    void additionalWork() {
        assertThat(systemUnderTest.canReceiveAdditionalWork()).isFalse();
    }
}
```

## 2.2 중첩 테스트
```java
public class NestedTestsTest {
    private static final String FIRST_NAME = "John";
    private static final String LAST_NAME = "Doe";
    
    /**
     * NestedTestsTest와 BuilderTest는 중첩 테스트로 결합되어있다.
     */
    @Nested
    class BuilderTest {
        private String MIDDLE_NAME = "Michael";

        @Test
        void customBuilder() {
            LocalDate becomeCustomer = LocalDate.of(2026, 1, 1);

            Customer customer = Customer.builder(Gender.MALE, FIRST_NAME, LAST_NAME)
                    .middleName(MIDDLE_NAME)
                    .becomeCustomer(becomeCustomer).build();

            assertAll(() -> {
                assertThat(customer.getGender()).isEqualTo(Gender.MALE);
                assertThat(customer.getFirstName()).isEqualTo(FIRST_NAME);
                assertThat(customer.getMiddleName()).isEqualTo(MIDDLE_NAME);
                assertThat(customer.getLastName()).isEqualTo(LAST_NAME);
                assertThat(customer.getBecomeCustomer()).isEqualTo(becomeCustomer);
            });
        }
    }
}
```

## 2.3 태그를 사용한 테스트
```java
@Tag("individual")
public class CustomerTest {
    private String CUSTOMER_NAME = "John Doe";

    @Test
    void customer() {
        Customer customer = new Customer(CUSTOMER_NAME);
        Assertions.assertThat(customer.getName()).isEqualTo(CUSTOMER_NAME);
    }
}

```
```java
@Tag("repository")
public class CustomerRepositoryTest {
    private String CUSTOMER_NAME = "John Doe";
    private CustomerRepository customerRepository = new CustomerRepository();

    @Test
    void nonExistence() {
        boolean exists = customerRepository.contains(CUSTOMER_NAME);
        assertThat(exists).isFalse();
    }

    @Test
    void persistence() {
        customerRepository.persist(new Customer(CUSTOMER_NAME));
        boolean exists = customerRepository.contains(CUSTOMER_NAME);
        assertThat(exists).isTrue();
    }
}
```
```xml
<plugin>
    <artifactId>junit-platform-surefire-plugin</artifactId>
    <version>2.22.2</version>
    <groups>individual</groups>
    <excludedGroups>repository</excludedGroups>
</plugin>
```
```gradle
test {
    useJUnitPlatform {
        includeTags 'individual'
        excludeTags 'repository'
    }
}
```

## 2.4 단언문
```java
public class AssertAllTest {
    @Test
    @DisplayName("기본적으로 테스트 대상 시스템은 검증하지 않는다.")
    void testSystemNotverified() {
        SUT systemUnderTest = new SUT("target system");

        assertAll("테스트 대상 시스템을 검증하지 않았는지 확인",
                () -> assertThat(systemUnderTest.getSystemName()).isEqualTo("target system"),
                () -> assertThat(systemUnderTest.isVerified()).isFalse()
        );

    }

    @Test
    @DisplayName("테스트 대상 시스템을 검증한다.")
    void testSystemUnderVerification1() {
        SUT systemUnderTest = new SUT("target system");
        systemUnderTest.verify();

        assertAll("테스트 대상 시스템을 검증했는지 확인",
                () -> assertThat(systemUnderTest.getSystemName()).isEqualTo("target system"),
                () -> assertThat(systemUnderTest.isVerified()).isTrue()
        );
    }

    @Test
    @DisplayName("테스트 대상 시스템을 검증한다.")
    void testSystemUnderVerification2() {
        SUT systemUnderTest = new SUT("target system");
        systemUnderTest.verify();

        assertTrue(systemUnderTest.isVerified(), "테스트 대상 시스템을 검증했는지 확인");
    }

    @Test
    @DisplayName("테스트 대상 시스템을 검증하지 않았다")
    void testSystemNotUnderVerification3() {
        SUT systemUnderTest = new SUT("테스트 대상 시스템");

        assertFalse(systemUnderTest.isVerified(), "테스트 대상 시스템을 검증하지 않았는지 확인");
    }

    @Test
    @DisplayName("테스트 대상 시스템은 현재 작업이 없다")
    void testNoJob() {
        SUT systemUnderTest = new SUT("테스트 대상 시스템");

        assertNull(systemUnderTest.getCurrentJob(), "테스트 대상 시스템은 현재 작업이 없는지 확인");
    }
    
}
```
* assertTrue: 조건이 참인지 검증한다.
* assertFalse: 조건이 거짓인지 검증한다.
* assertNull: 객체가 존재하는지 검증한다.

```java
public class AssertTimeoutTest {
    private SUT systemUnderTest = new SUT("테스트 대상 시스템");

    @Test
    @DisplayName("작업을 마칠 때까지 기다리는 assertTimeout 메서드")
    void timeout() {
        systemUnderTest.addJob(new Job("1"));
        assertTimeout(Duration.ofMillis(500), () -> systemUnderTest.run(200));
    }

    @Test
    @DisplayName("시간이 지나면 작업을 중지시키는 assertTimeoutPreemptively 메서드")
    void testTimeoutPreemptively() {
        systemUnderTest.addJob(new Job("Job 1"));
        assertTimeoutPreemptively(Duration.ofMillis(500), () -> systemUnderTest.run(200));
    }
}
```
* assertTimeout: executable 객체가 작업을 마칠 때까지 기다린다.
* assertTimeoutPreemptively: 시간이 지나면 executable 객체를 중지시킨다.

```java
public class AssertThrows {
    private SUT systemUnderTest = new SUT("테스트 대상 시스템");

    @Test
    @DisplayName("예외가 발생하는지 검증한다.")
    void expectedException() {
        assertThatThrownBy(() -> systemUnderTest.run()).isInstanceOf(NoJobException.class);
    }

    @Test
    @DisplayName("예외가 발생하고 예외에 대한 참조가 유지되는지 검증한다.")
    void catchException() {
        Throwable thrown = catchThrowable(() -> systemUnderTest.run());
        assertThat(thrown.getMessage()).isEqualTo("실행할 작업이 없습니다!");
    }
}
```

## 2.5 가정문
```java
public class AssumptionsTest {
    private static String EXPECTED_JAVA_VERSION = "21";
    private static TestEnvironment environment = new TestEnvironment(
            new JavaSpecification(System.getProperty("java.vm.specification.version")),
            new OperationSystem(System.getProperty("os.name"), System.getProperty("os.arch"))
    );

    private SUT systemUnderTest = new SUT();

    /**
     * OS 환경이 Windows라는 가정을 만족하지 않을 경우 테스트가 실행되지 않는다.
     */
    @BeforeEach
    void setUp() {
        assumeTrue(environment.isWindows());
    }

    /**
     * Java 버전이 예상한 버전과 일치하는 경우 테스트가 실행된다.
     */
    @Test
    void noJobToRun() {
        assumingThat(
                () -> environment.getJavaVersion().equals(EXPECTED_JAVA_VERSION),
                () -> assertFalse(systemUnderTest.hasJobToRun())
        );
    }

    /**
     * 아키텍처가 amd64인 경우 테스트가 실행된다.
     */
    @Test
    void jobToRun() {
        assumeTrue(environment.isAmd64Architecture());
        systemUnderTest.run(new Job());

        assertTrue(systemUnderTest.hasJobToRun());
    }
}
```

## 2.6 JUnit 5의 의존성 주입
JUnit 5부터는 생성자와 메서드에서 파라미터를 가질 수 있도록 허용하지만, 의존성 주입으로 해결해야 한다.
JUnit 5에는 세 개의 리졸버가 기본으로 내장되어있다.

### 2.6.1 TestInfoParameterResolver
`TestInfoParameterResolver`를 사용하면 테스트 클래스 생성자나 테스트 메서드에서 `TestInfo` 객체를 파라미터로 사용할 수 있다.
`TestInfo`는 현재 실행중인 테스트 컨테이너에 관한 저보를 제공하기 위해 사용한다.

```java
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TestInfoTest {
    
    TestInfoTest(TestInfo testInfo) {
        assertEquals("TestInfoTest", testInfo.getDisplayName());
    }

    @BeforeEach
    void setUp(TestInfo testInfo) {
        String displayName = testInfo.getDisplayName();
        assertTrue(displayName.equals("display name of the method") || displayName.equals("getNameOfTheMethod(TestInfo)"));
    }

    @Test
    void getNameOfTheMethod(TestInfo testInfo) {
        assertEquals("getNameOfTheMethod(TestInfo)", testInfo.getDisplayName());
    }

    @Test
    @DisplayName("display name of the method")
    void getNameOfTheMethodWithDisplayNameAnnotation(TestInfo testInfo) {
        assertEquals("display name of the method", testInfo.getDisplayName());
    }
}

```

### 2.6.2 TestReporterParameterResolver
`TestReporterParameterResolver`를 사용하면 테스트 클래스 생성자나 테스트 메서드에서 `TestReporter` 객체를 파라미터로 사용할 수 있다. `TestReporter` 객체는 현재 실행되는 테스트에 추가적인 정보를 제공할 때 사용한다.

```java
public class TestReporterTest {
    @Test
    void reportSingleValue(TestReporter testReporter) {
        testReporter.publishEntry("single value");
    }

    @Test
    void reportKeyValuePair(TestReporter testReporter) {
        testReporter.publishEntry("key", "value");
    }

    @Test
    void reportMultipleValues(TestReporter testReporter) {
        HashMap<String, String> values = new HashMap<>();
        values.put("user", "john");
        values.put("password", "secret");
        testReporter.publishEntry(values);
    }
}
```

### 2.6.3 RepetitionInfoParameterResolver
`RepetitionInfoParameterResolver`는 `@RepeatedTest`, `@BeforeEach`, `@AfterEach` 애노테이션이 달린 메서드의 파라미터가 `RepeatitionInfo` 타입일 때 `RepetitionInfo` 인스턴스를 리졸브하는 역할을 한다.
`RepeatitionInfo`는 `@RepeatedTest` 애노테이션이 달린 테스트에 대한 현재 반복 인덱스와 총 반복 횟수에 대한 정보를 가지고 있다.

## 2.7 반복 테스트
`@RepeatedTest` 애노테이션을 사용하여 반복 횟수를 지정한 후 해당 횟수만큼 테스트를 반복할 수 있다.
현재 `@RepeatedTest` 애노테이션이 지원하는 플레이스 홀더는 다음과 같다.
* `{displayName}`: `@ReapeatedTest` 애노테이션이 붙은 메서드의 디스플레이 네임
* `{currentRepetition}`: 현재 반복 인덱스
* `{totalRepetitions}`: 총 반복 횟수

```java
public class RepeatedTestsTest {
    private static Set<Integer> integerSet = new HashSet<>();
    private static List<Integer> integerList = new ArrayList<>();

    @RepeatedTest(value = 5, name = "{displayName} {currentRepetition}/{totalRepetitions}")
    @DisplayName("test add operation")
    void addNumber() {
        Calculator calculator = new Calculator();
        assertEquals(2, calculator.add(1, 1), "1 + 1 should equal 2");
    }

    @RepeatedTest(value = 5, name = "the list contains {currentRepetition} elements(s), the set cointains 1 element")
    void addingToCollection(TestReporter testReporter, RepetitionInfo repetitionInfo) {
        integerSet.add(1);
        integerList.add(repetitionInfo.getCurrentRepetition());

        testReporter.publishEntry("Repetition number", String.valueOf(repetitionInfo.getCurrentRepetition()));

        assertEquals(1, integerSet.size());
        assertEquals(repetitionInfo.getCurrentRepetition(), integerList.size());
    }
}
```

## 2.8 파라미터를 사용한 테스트
하나의 테스트를 다양한 파라미터를 가지고 여러 번 실행하게 해주는 기능이다.

```java
public class ParameterizedWithValueSourceTest {
    private WordCounter wordCounter = new WordCounter();

    @ParameterizedTest
    @ValueSource(strings = {"Check three parameters", "JUnit in action"})
    void wordInSentence(String sentence) {
        assertEquals(3, wordCounter.countWords(sentence));
    }
}
```
* `@ValueSource` 애노테이션을 사용하면 문자열 배열을 입력 값으로 지정할 수 있다.

```java
public class ParameterizedWithEnumSourceTest {
    private WordCounter wordCounter = new WordCounter();

    /**
     * `@ParameterizedTest`를 파라미터를 사용한 테스트임을 명시
     * `@EnumSource`의 대상을 Sentences enum 클래스로 지정
     */
    @ParameterizedTest
    @EnumSource(Sentences.class)
    void wordsInSentence(Sentences sentences) {
        assertEquals(3, wordCounter.countWords(sentences.value()));
    }

    /**
     * `@ParameterizedTest`를 파라미터를 사용한 테스트임을 명시
     * `@EnumSource`의 대상을 Sentences enum 클래스로 지정 및 인스턴스를 JUNIT_IN_ACTION, THREE_PARAMETERS로 한정
     */
    @ParameterizedTest
    @EnumSource(value = Sentences.class, names = {"JUNIT_IN_ACTION", "THREE_PARAMETERS"})
    void selectedWordsInSentence(Sentences sentences) {
        assertEquals(3, wordCounter.countWords(sentences.value()));
    }

    /**
     * `@ParameterizedTest`를 파라미터를 사용한 테스트임을 명시
     * `@EnumSource`의 대상을 Sentences enum 클래스로 지정 및 전달할 인스턴스 중 THREE_PARAMETERS를 제외
     */
    @ParameterizedTest
    @EnumSource(value = Sentences.class, mode = EnumSource.Mode.EXCLUDE, names = {"THREE_PARAMETERS"})
    void excludeWordsInSentence(Sentences sentences) {
        assertEquals(3, wordCounter.countWords(sentences.value()));
    }

    enum Sentences {
        JUNIT_IN_ACTION("JUnit in Action"),
        SOME_PARAMETERS("Check some parameters"),
        THREE_PARAMETERS("Check three parameters");

        private final String sentence;

        Sentences(String sentence) {
            this.sentence = sentence;
        }

        public String value() {
            return sentence;
        }
    }
}

```
* `@EnumSource`를 사용하면 파라미터에 열거형(enum)을 사용할 수 있다.

```java
public class ParameterizedWithCsvSourceTest {
    private WordCounter wordCounter = new WordCounter();

    /**
     * `@ParameterizedTest`를 파라미터를 사용한 테스트임을 명시
     * `@CsvSource`를 사용하여 CSV 문자열을 파라미터로 제공함을 명시
     * 테스트 메서드 파라미터에 CSV 문자열의 첫 번째 열은 예상 결과이고, 두 번째 열은 문장임을 명시
     */
    @ParameterizedTest
    @CsvSource({"2, Unit testing", "3, JUnit in action", "4, Write solid java code"})
    void wordsInSentence(int expected, String sentence) {
        assertEquals(expected, wordCounter.countWords(sentence));
    }
}
```
* `@CsvSource` 애노테이션을 사용하여 CSV 형식으로 파라미터를 제공할 수도 있다.

```java
public class ParameterizedWithCsvFileSourceTest {
    private WordCounter wordCounter = new WordCounter();

    /**
     * `@ParameterizedTest`를 파라미터를 사용한 테스트임을 명시
     * `@CsvFileSource` 애노테이션을 사용하여 classpath에 있는 csv 파일을 파라미터의 소스로 사용할 수 있다.
     */
    @ParameterizedTest
    @CsvFileSource(resources = "/word_counter.csv")
    void wordsInSentence(int expected, String sentence) {
        assertEquals(expected, wordCounter.countWords(sentence));
    }
}
```
* `@CsvFileSource` 애노테이션을 사용하여 classpath에 있는 csv 파일을 파라미터의 소스로 사용할 수 있다.

## 2.9 동적 테스트
JUnit 5는 런타임에 테스트를 생성할 수 있는 동적 프로그래밍 모델을 도입했다.
팩터리 메서드(factory method)를 작성하면 프레임워크가 런타임에 실행할 테스트를 생성한다.
팩터리 메서드에 `@TestFactory` 애노테이션을 달면 된다.
`@TestFactory` 메서드는 일반적인 테스트가 아니라 테스트를 생성하는 팩터리다.
`@TestFactory` 메서드가 반환할 수있는 대상은 다음과 같다.
* `DynamicNode`: 추상 클래스, DynamicContainer나 DynamicTest가 DynamicNode를 상속하였고, 인스턴스화가 가능한 구체 클래스다
* `DynamicNode` 객체의 배열
* `DynamicNode` 객체의 스트림
* `DynamicNode` 객체의 컬렉션
* `DynamicNode` 객체의 Iterable
* `DynamicNode` 객체의 반복자(Iterator)

```java
public class DynamicTestsTest {
    private PositiveNumberPredicate predicate = new PositiveNumberPredicate();

    /**
     * 전체 테스트 시작전에 실행된다.
     */
    @BeforeAll
    static void setUpClass() {
        System.out.println("@BeforeAll method");
    }

    /**
     * 전체 테스트 종료 후에 실행된다.
     */
    @AfterAll
    static void tearDownClass() {
        System.out.println("@AfterAll method");
    }

    /**
     * `@TestFactory` 메서드가 실행되기 전에 실행된다.
     */
    @BeforeEach
    void setUp() {
        System.out.println("@BeforeEach method");
    }

    /**
     * `@TestFactory` 메서드가 실행 후에 실행된다.
     */
    @AfterEach
    void tearDown() {
        System.out.println("@AfterEach method");
    }

    @TestFactory
    Iterator<DynamicTest> positiveNumberPredicateTestCase() {
        return Arrays.asList(
            dynamicTest("negative number", () -> assertFalse(predicate.check(-1))),
            dynamicTest("zero", () -> assertFalse(predicate.check(0))),
            dynamicTest("positive number", () -> assertTrue(predicate.check(1)))
        ).iterator();
    }
}
```

## 2.10 Hamcrest 매처 사용하기
```java
public class HamcrestListTest {
    private List<String> values;

    @BeforeEach
    void setUp() {
        values = new ArrayList<>();
        values.add("John");
        values.add("Michael");
        values.add("Edwin");
    }

    @Test
    @DisplayName("Hamcrest를 사용하지 않아 실패 정보를 자세히 표현하지 못하는 테스트")
    void ListWithoutHamcrest() {
        assertEquals(3, values.size());
        assertTrue(values.contains("Oliver") || values.contains("Jack") || values.contains("Harry"));
    }

    @Test
    @DisplayName("Hamcrest를 사용해서 자세한 실패 정보를 나타내는 테스트")
    void ListWithHamcrest() {
        assertThat(values, hasSize(3));
        assertThat(values, hasItem(anyOf(equalTo("Oliver"), equalTo("Jack"), equalTo("Harry"))));
        assertThat("리스트의 순서에 맞게 객체를 포함하고 있는지 검증", values, contains("Oliver", "Jack", "Harry"));
        assertThat("리스트의 순서에 상관없이 객체를 포함하고 있는지 검증", values, containsInAnyOrder("Jack", "Harry", "Oliver"));
    }
}
```
* ListWithoutHamcrest
```
Expected :true
Actual   :false
<Click to see difference>

org.opentest4j.AssertionFailedError: expected: <true> but was: <false>
	at org.junit.jupiter.api.Assertions.assertTrue(Assertions.java:190)
	at com.errday.junit.chapter1.part2.hamcrest.HamcrestListTest.ListWithoutHamcrest(HamcrestListTest.java:30)

```
* ListWithHamcrest - 실패 정보를 자세히 확인할 수 있다.
```
Expected: a collection containing ("Oliver" or "Jack" or "Harry")
     but: mismatches were: [was "John", was "Michael", was "Edwin"]
java.lang.AssertionError: 
Expected: a collection containing ("Oliver" or "Jack" or "Harry")
     but: mismatches were: [was "John", was "Michael", was "Edwin"]
	at org.hamcrest.MatcherAssert.assertThat(MatcherAssert.java:20)
	at org.hamcrest.MatcherAssert.assertThat(MatcherAssert.java:6)
	at com.errday.junit.chapter1.part2.hamcrest.HamcrestListTest.ListWithHamcrest(HamcrestListTest.java:37)

```

* 읽기 쉬운 검증 코드 + 실패 원인이 바로 보이는 메시지
```java
public class HamcrestMatchersTest {
    private static String FIRST_NAME = "John";
    private static String LAST_NAME = "Smith";
    private static Customer CUSTOMER = new Customer(FIRST_NAME, LAST_NAME);

    @Test
    @DisplayName("Hamcrest is, anyOf, allOf 매처를 사용한 테스트")
    void hamcrestIs() {
        int price1 = 1;
        int price2 = 1;
        int price3 = 2;

        assertThat(1, is(price1));
        assertThat(1, anyOf(is(price1), is(price3)));
        assertThat(2, allOf(is(price1), is(price3)));
    }

    @Test
    @DisplayName("nullValue 매처를 사용한 테스트")
    void testNull() {
        assertThat(null, nullValue());
    }

    @Test
    @DisplayName("notNullValue 매처를 사용한 테스트")
    void testNotNull() {
        assertThat(CUSTOMER, notNullValue());
    }

    @Test
    @DisplayName("hasProperty 매처를 사용한 테스트")
    void testHasProperty() {
        assertThat(CUSTOMER, allOf(
                hasProperty("firstName"),
                hasProperty("lastName")
        ));
    }
}
```

## 정리
* 단언문, 가정문과 관련한 핵심적인 JUnit 5 클래스를 알아보았다.
* JUnit 5에서 제공하는 메서드와 애노테이션을 살펴보았다.
* JUnit 5 테스트의 생애 주기를 이해했다.
* `@Nested` 애노테이션을 사용한 중첩 테스트와 `@Tag` 애노테이션을 사용한 테스를 작성했다.
* 테스트 클래스 생성자나 테스트 메서드에서 파라미터를 사용하여 의존성을 주입해 보았다.
* 파라미터 리졸버를 사용해 테스트에 파라미터를 적용했다.
* `@RepeatedTest` 애노테이션을 활용해 반복 테스트를 구현했다.
* `@ParameterizedTest` 애노테이션을 활용해 다양한 파라미터를 사용한 테스트를 구현했다.
* `@TestFactory` 애노테이션을 활용해 런타임에 생성되는 동적 테스트를 구현했다.
* Hamcrest 매처를 사용하여 단언문을 간명하게 만들었다.
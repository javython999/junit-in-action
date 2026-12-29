[2부 다양한 테스트 전략](../CHAPTER2.md)
# 9장 컨테이너를 활용한 테스트
## 9.1 일반적인 단위 테스트의 한계
```java
public class SampleServlet extends HttpServlet {
    public boolean isAuthenticated(HttpServletRequest request) {
        HttpSession session = request.getSession();

        if (session == null) {
            return false;
        }

        String authenticationAttribute = (String) session.getAttribute("authenticated");

        return Boolean.parseBoolean(authenticationAttribute);
    }
}
```
컨테이너가 런타임에 `HttpServletRequest` 같은 객체를 생성하고 관리하는 한 일반적인 JUnit만으로는 해당 객체를 테스트하기 어렵다.

## 9.2 모의 객체를 활용한 테스트
```java
public class TestSampleServletWithEasyMock {
    private SampleServlet servlet;
    private HttpServletRequest mockHttpServletRequest;
    private HttpSession mockHttpSession;

    @BeforeEach
    void setUp() {
        servlet = new SampleServlet();
        mockHttpServletRequest = createStrictMock(HttpServletRequest.class);
        mockHttpSession = createStrictMock(HttpSession.class);
    }

    @AfterEach
    void tearDown() {
        // verify를 호출해 모의 객체가 사전에 정의한 모든 기대를 만족했는지 검증한다.
        verify(mockHttpServletRequest);
        verify(mockHttpSession);
    }

    @Test
    void isAuthenticatedAuthenticated() {
        // EasyMock API를 사용해 기대를 선언한다.
        expect(mockHttpServletRequest.getSession(eq(false)))
                .andReturn(mockHttpSession);

        expect(mockHttpSession.getAttribute(eq("authenticated")))
                .andReturn("true");

        // replay를 호출해 선언을 완료한다.
        replay(mockHttpServletRequest);
        replay(mockHttpSession);

        assertThat(servlet.isAuthenticated(mockHttpServletRequest)).isTrue();
    }

    @Test
    void isAuthenticatedNotAuthenticated() {
        expect(mockHttpSession.getAttribute(eq("authenticated")))
                .andReturn("false");

        expect(mockHttpServletRequest.getSession(eq(false)))
                .andReturn(mockHttpSession);

        replay(mockHttpSession);
        replay(mockHttpServletRequest);

        assertThat(servlet.isAuthenticated(mockHttpServletRequest)).isFalse();
    }

    @Test
    void isAuthenticatedNoSession() {
        expect(mockHttpServletRequest.getSession(eq(false)))
                .andReturn(null);

        replay(mockHttpServletRequest);
        replay(mockHttpSession);

        assertThat(servlet.isAuthenticated(mockHttpServletRequest)).isFalse();
    }
}
```

## 9.3 컨테이너 활용하기
`SampleServlet` 클래스를 테스트하기 위해 `HttpServletRequest`와 `HttpSession` 객체를 가지고 있는 컨테이너를 직접 사용한다.
실제 컨테이너에서 필요한 객체와 메서드에 직접 접근할 수 있다.
이렇게 컨테이너에서 테스트를 배포하고 실행하는 메커니즘을 컨테이너를 활용한 테스트(in-container testing)라고 한다.

### 9.3.1 컨테이너를 활요한 테스트 구현 전략
컨테이너를 활용한 테스트를 구현하는 방법은 서버 측과 클라이언트 측 두 가지 접근 방식으로 나뉜다.

```mermaid
flowchart TB
    subgraph jvm["컨테이너 JVM"]
        target["테스트 대상"]
        testClass1["테스트 클래스"]
        target <--> testClass1
    end
    
    testClass2["테스트 클래스"]
    client["클라이언트"]
    
    client --> testClass2
    testClass2 -- "프로토콜" --> jvm
```
1. 테스트가 패키징되어 컨테이너와 클라이언트에 배포되면 JUnit runner가 클라이언트에서 테스트를 실행한다.
2. 클라이언트는 HTTP와 같은 프로토콜을 통해 연결을 맺고 서버 측으로 동일한 테스트를 호출한다.
3. 서버 측의 테스트는 `HttpServletRequest`, `HttpSession` 같은 일반적으로 많이 사용하는 객체로 도메인 객체를 테스트 한다.
4. 테스트 결과는 IDE나 Maven이 수집할 수 있다.

### 9.3.2 컨테이너를 활용한 테스트 프레임워크
컨테이너를 활용한 테스트는 컨테이너와 상호작용해야 하는 코드를 테스트하거나 이전 절에서 사용한 `HttpSevletRequest`와 같은 컨테이너 객체를 테스트가 직접 만들지 못할 때 유용하다.

## 9.4 스텁, 모의 객체, 컨테이너 테스트 비교하기
### 9.4.1 스텁 평가
* 장점
    * 만들기 쉽고 이해가 쉽다.
    * 그 자체로 강력하다.
    * 거친테스트에 적합하다.
* 단점
    * 상태를 확인하기 위해 특별한 방법이 필요하다.
    * 가짜로 만들어 낸 객체의 동작까지는 테스트하지 않는다.
    * 복잡한 상호작용을 따라가기 위해 너무 많은 시간이 든다.
    * 코드를 변경할 때마다 추가적인 유지 보수가 필요하다.

### 9.4.2 모의 객체 평가
* 장점
    * 테스트를 실행하기 위해 굳이 컨테이너를 구동할 필요가 없다.
    * 테스트를 빠르게 설정하고 실행할 수 있다.
    * 세밀한 단위 테스트가 가능하다.
* 단점
    * 컨테이너와 컴포넌트, 컴포넌트 간의 상호작용을 테스트할 수는 없다.
    * 컴포넌트의 배포는 테스트하지 못한다.
    * 모의할 API에 대한 충분한 도메인 지식이 필요한데, 특히 외부 라이브러리에 관해서는 지식을 습득하기 쉽지 않을 수 있다.
    * 대상 컨테이너에서 코드가 실행되리라는 확신을 주지 못한다.
    * 지나치게 세밀한 테스트만 작성되어 테스트 코드가 인터페이스로 가득 차 버릴 수 있다.
    * 스텁과 마찬가지로 소스 코드가 변경되면 유지 보수가 필요하다.

### 9.4.3 컨테이너를 활용한 테스트 평가
* 단점
    * 특별한 도구가 필요하다.
    * IDE 지원이 나쁘다.
    * 실행 시간이 너무 길다.
    * 구성하기가 복잡하다.

## 9.5 Arquillian으로 테스트 하기
`Arquillian`은 자바로 컨테이너를 활용한 테스트를 실행하기 위해 사용하는 프레임워크다.
`Arquillian`은 세 가지 요소로 구성된다.

1. JUnit 같은 테스트 runner
2. WildFly, Tomcat, GlassFish, Jetty 등의 컨테이너
3. 컨테이너 리소스나 빈을 테스트 클래스에 주입하는 테스트 인리처(test enricher)

```java
@Getter
@AllArgsConstructor
public class Passenger {
    private String identifier;
    private String name;
}
```

```java
@Getter
public class Flight {
    private String flightNumber;
    private int seats;

    @Getter(AccessLevel.NONE)
    private Set<Passenger> passengers;

    public Flight(String flightNumber, int seats) {
        this.flightNumber = flightNumber;
        this.seats = seats;
        this.passengers = new HashSet<>();
    }

    public void setSeats(int seats) {
        if (passengers.size() > seats) {
            throw new RuntimeException("현재 승객 수 보다 적은 좌석을 설정할 수 없습니다.");
        }
        this.seats = seats;
    }

    public int getNumberOfPassengers() {
        return passengers.size();
    }

    public boolean addPassenger(Passenger passenger) {
        if (passengers.size() >= seats) {
            throw new RuntimeException("좌석 수보다 더 많은 승객을 추가할 수 없습니다.");
        }
        return passengers.add(passenger);
    }

    public boolean removePassenger(Passenger passenger) {
        return passengers.remove(passenger);
    }

    @Override
    public String toString() {
        return "Flight " + getFlightNumber();
    }
}
```

```java
public class FlightBuilderUtil {
    private FlightBuilderUtil() {}

    public static Flight buildFlightFromCsv() throws IOException {
        Flight flight = new Flight("AA1234", 20);

        try (BufferedReader reader = new BufferedReader(new FileReader("src/test/resources/flight.csv"))) {
            String line = null;

            do {
                line = reader.readLine();
                if (line != null) {
                    String[] parts = line.split(";");
                    Passenger passenger = new Passenger(parts[0].trim(), parts[1].trim());
                    flight.addPassenger(passenger);
                }
            } while (line != null);
        }

        return flight;
    }
}
```

```java
@ExtendWith(ArquillianExtension.class)
public class FlightWithPassengerTest {

    @Deployment
    public static JavaArchive createDeployment() {
        return ShrinkWrap.create(JavaArchive.class)
                .addClasses(Flight.class, Passenger.class, FlightProducer.class, FlightBuilderUtil.class)
                .addAsManifestResource(EmptyAsset.INSTANCE, "beans.xml");
    }

    @Inject
    private Flight flight;

    @Test
    void numberOfSeatsCannotBeExceeded() {
        assertThat(flight.getNumberOfPassengers()).isEqualTo(20);
        assertThatThrownBy(() -> flight.addPassenger(new Passenger("1", "Michael Johnson")))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void addRemovePassengers() {
        flight.setSeats(21);
        Passenger additionalPassenger = new Passenger("2", "Michael Johnson");

        flight.addPassenger(additionalPassenger);
        assertThat(flight.getNumberOfPassengers()).isEqualTo(21);

        flight.removePassenger(additionalPassenger);
        assertThat(flight.getNumberOfPassengers()).isEqualTo(20);
    }
}

```

```java
// Flight에는 기본 생성자가 없어 CDI가 직접 만들 수 없으므로 producer로 주입한다.
@Dependent // 빈 beans.xml은 CDI 4에서 annotated 모드라 빈 정의 애너테이션이 필요하다
public class FlightProducer {

    @Produces
    public Flight createFlight() throws IOException {
        return FlightBuilderUtil.buildFlightFromCsv();
    }
}
```

## 정리
* 모의 객체의 한계와 단위 테스트의 한계를 알아보았다.
* 컨테이너를 활용한 테스트의 필요성과 방법을 알아보았다.
* 스텁, 모의 객체, 컨테이너를 활용한 테스트를 비교하여 장단점을 평가했다.
* 컨테이너의 종류에 상관없이 통합 테스트 프레임워크인 `Aquillian`을 활용하여 통합 테스트를 구현했다.
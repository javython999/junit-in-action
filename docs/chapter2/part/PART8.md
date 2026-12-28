[2부 다양한 테스트 전략](../CHAPTER2.md)
# 8장 모의 객체로 테스트하기
## 8.1 모의 객체란 무엇인가
모의 객체는 테스트가 가짜로 만든 클래스의 모든 비즈니스 로직을 제어하도록 하는 껍데기이다.
모의 객체는 비즈니스 로직의 일부만을 다른 부분과 격리해 테스트하는 데 적합하다.
스텁의 행동은 러타임에 따라 달라지지 않는다. 반면 모의 객체에서 사전에 정의된 동작은 없으며 대신 테스트를 실행하는 중에 모의 객체가 수행할 행동을 기대할 수 있다.

## 8.2 모의 객체를 활요해 단위 테스트하기
```java
@Getter
@AllArgsConstructor
public class Account {
    private String accountId;
    private Long balance;

    public void debit(long amount) {
        this.balance -= amount;
    }

    public void credit(long amount) {
        this.balance += amount;
    }
}
```
```java
public interface AccountManager {
    Account findAccountForUser(String userId);
    
    void updateAccount(Account account);
}
```
```java
@AllArgsConstructor
public class AccountService {
    private AccountManager accountManager;

    public void transfer(String senderId, String beneficiaryId, long amount) {
        Account sender = accountManager.findAccountForUser(senderId);
        Account beneficiary = accountManager.findAccountForUser(beneficiaryId);

        sender.debit(amount);
        beneficiary.credit(amount);

        accountManager.updateAccount(sender);
        accountManager.updateAccount(beneficiary);
    }
}
```
```java
public class MockAccountManager implements AccountManager {
    private Map<String, Account> accounts = new HashMap<>();

    public void addAccount(String userId, Account account) {
        accounts.put(userId, account);
    }

    @Override
    public Account findAccountForUser(String userId) {
        return accounts.get(userId);
    }

    @Override
    public void updateAccount(Account account) {

    }
}
```
모의 객체를 작성할 때 가장 중요한 규칙은 모의 객체가 비즈니스 로직을 가져서는 안 된다는 것이다.
모든 로직을 가지고 있는 스텁과 반대된다.
모의 객체에 비즈니스 로직을 넣지 않으면 좋은 점이 두 가지 있다.
1. 모의 객체를 만들기가 쉬워진다.
2. 모의 객체는 빈 껍데기이므로 모의 객체를 테스트할 필요가 없다.
```java
class TestAccountServiceTest {
    @Test
    void transfer() {
        Account sender = new Account("1", 200L);
        Account beneficiary = new Account("2", 100L);

        MockAccountManager manager = new MockAccountManager();
        manager.addAccount("1", sender);
        manager.addAccount("2", beneficiary);

        AccountService accountService = new AccountService(manager);
        accountService.transfer("1", "2", 50);

        assertThat(sender.getBalance()).isEqualTo(150L);
        assertThat(beneficiary.getBalance()).isEqualTo(150L);
    }
}
```

## 8.3 모의 객체를 활용해 리팩터링하기
```java
public class DefaultAccountManager1 implements AccountManager {
    private static final Log log = LogFactory.getLog(DefaultAccountManager1.class);


    @Override
    public Account findAccountForUser(String userId) {
        log.debug("Getting account for user [" + userId + "]");
        ResourceBundle bundle = PropertyResourceBundle.getBundle("technical");
        String sql = bundle.getString("FIND_ACCOUNT_FOR_USER");
        
        // some code logic to load a user account using JDBC
        return null;
    }

    @Override
    public void updateAccount(Account account) {

    }
}
```
예제에는 두 가지 문제가 있다.
1. Log 객체를 클래스 내부에서 생성
2. PropertyResourceBundle도 같은 상황이다.

훌륭한 설계 전략은 클래스 안에서 객체를 직접 생성하는 것이 아니라 비즈니스 로직과 직접 관계없는 객체를 파라미터로 전달하는 것이다.
궁극적으로 로거나 구성 관련 컴포넌트는 여러 곳에서 사용할 수 있도록 최상위 수준으로 올라가야 한다.

### 8.3.1 리팩터링 예제
```java
public class DefaultAccountManager2 implements AccountManager {
    private Log log;
    private Configuration configuration;

    public DefaultAccountManager2() {
        this(LogFactory.getLog(DefaultAccountManager2.class), new DefaultConfiguration("technical"));
    }

    public DefaultAccountManager2(Log log, Configuration configuration) {
        this.log = log;
        this.configuration = configuration;
    }

    @Override
    public Account findAccountForUser(String userId) {
        log.debug("Getting account for user [" + userId + "]");
        configuration.getSql("FIND_ACCOUNT_FOR_USER");

        // some code logic to load a user account using JDBC
        return null;
    }

    @Override
    public void updateAccount(Account account) {

    }
}
```
1. `PropertyResourceBundle`를 사용하지 않기 위해 새로운 `Configuration` 필드를 사용
    * 상대적으로 모의하기 쉬운 인터페이스를 사용할 수 있으므로 코드를 더 유연하게 만들 수 있다.
    * `Configuration` 객체를 구현하는 것으로 우리가 원하는 작업을 수행할 수 있다.
2. `DefaultAccountManager2` 클래스는 호출자가 외부에서 제어할 수 있게 되었다.

### 8.3.2 리팩터링 시 고려 사항
```java
public void testFindAccountByUser() {
    MockLog log = new MockLog();
    MockConfiguration configuration = new MockConfiguration();
    configuration.setSQL("SELECT * ....");
    DefaultAccountManager2 accountManager = new DefaultAccountManager2(log, configuration);
    
    Account account = accountManager.findAccountForUser("test");
    ...
}
```
```
제어의 역전을 적용하는 것은 클래스가 직접 책임지지 않는 객체를 내부에서 생성하는 것이 아니라 외부에서 의존성을 통해 주입하는 것을 의미한다.
```
제어의 역전을 잘 활용하면 단위 테스트를 쉽게 작성할 수 있다.
테스트 대상 코드의 로깅이나 설정과 관련한 동작을 완벽하게 제어할 수 있다.
결과적으로 코드가 유연해졌으며 다양한 로깅이나 설정을 사용할 수 있게 되었다.

단위 테스트 작성의 핵심은 유연성이다. 테스트를 먼저 작성해야 나중에 코드를 유연하게 만들기 위해 리팩터링하는 데 비용이 많이 들지 않는다.


## 8.4 HTTP 연결 모의하기
### 8.4.1 모의 객체 정의하기
```mermaid
flowchart TB
    webClient["테스트 대상 웹 클라이언트"]
    mock["모의 객체"]
    case["테스트 케이스"]

    webClient -- "메서드 호출" --> mock
    case -- "실제 객체를 모의 객체로 바꿔치기" --> webClient
    case -- "테스트 실행" --> webClient
    case -- "모의 객체 생성, 동작을 모의하기" --> mock
    
```
모의 객체를 사용할 때 의존성 주입을 활용하지 않는다면 실제 클래스를 모의 객체로 바꾸기 어려울 수 있다.


### 8.4.2 예제 메서드 테스트하기
```java
public class WebClient {
    public String getContent(URL url) {
        StringBuffer content = new StringBuffer();
        
        try {
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            InputStream is = connection.getInputStream();
            byte[] buffer = new byte[2048];
            int count;
            while (-1 != (count = is.read(buffer))) {
                content.append(new String(buffer, 0, count));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        
        return content.toString();
    }
}
```

### 8.4.3 첫 번째 시도: 쉬운 리팩터링 기법
```java
public class WebClient1 {
    public String getContent(URL url) {
        StringBuffer content = new StringBuffer();
        
        try {
            // createHttpURLConnection 메서드를 호출하여 HTTP 연결을 생성한다.
            HttpURLConnection connection = createHttpURLConnection(url);
            InputStream is = connection.getInputStream();

            byte[] buffer = new byte[2048];
            int count;
            while (-1 != (count = is.read(buffer))) {
                content.append(new String(buffer, 0, count));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        
        return content.toString();
    }

    protected HttpURLConnection createHttpURLConnection(URL url) throws IOException {
        return (HttpURLConnection) url.openConnection();
    }
}
```
```java
public class TestWebClientMock {
    @Test
    void getContentOk() throws MalformedURLException {
        MockHttpURLConnection mockHttpURLConnection = new MockHttpURLConnection();
        mockHttpURLConnection.setExpectedInputStream(new ByteArrayInputStream("It works".getBytes()));

        /**
         * createHttpURLConnection 메서드가 모의로 만든 MockHttpURLConnection 객체를 반환하도록 TestTableWebClient를 설정한다.
         */
        TestableWebClient client = new TestableWebClient();
        client.setHttpURLConnection(mockHttpURLConnection);
        String content = client.getContent(URI.create("http://localhost").toURL());

        assertThat(content).isEqualTo("It works");
    }

    /**
     * WebClient1 클래스를 상속하고 createHttpURLConnection 메서드를 재정의하는 테스트 헬퍼 클래스를 작성한다.
     */
    private class TestableWebClient extends WebClient1 {
        private HttpURLConnection connection;

        public void setHttpURLConnection(HttpURLConnection connection) {
            this.connection = connection;
        }

        public HttpURLConnection createHttpURLConnection(URL url)
                throws IOException {
            return this.connection;
        }
    }
}
```
이 기법은 테스트하기 쉬운 객체를 만드는 수단으로써는 유용하다.
그러나 여기서 멈추면 우리가 테스트하고자 하는 대상과 비슷하기는 하지만 같지는 않은 무엇인가를 테스트하는 정도에서 끝나버린다.

테스트 대상 코드를 완벽하게 제어하며, 코드를 개선하고, 더 테스트 친화적이게 만들려는 것이다.

### 8.4.4 두 번째 시도: 클래스 팩터리를 사용한 리팩터링
```java
public interface ConnectionFactory {
    InputStream getData() throws Exception;
}
```
```java
public class WebClient2 {
    public String getContent(ConnectionFactory connectionFactory) {
        StringBuffer content = new StringBuffer();
        
        try (InputStream is = connectionFactory.getData()) {
            byte[] buffer = new byte[2048];
            int count;
            while (-1 != (count = is.read(buffer))) {
                content.append(new String(buffer, 0, count));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        
        return content.toString();
    }
}
```
```java
public class HttpURLConnectionFactory implements ConnectionFactory {
    private URL url;

    public HttpURLConnectionFactory(URL url) {
        this.url = url;
    }

    @Override
    public InputStream getData() throws Exception {
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        return connection.getInputStream();
    }
}
```
```java
public class MockConnectionFactory implements ConnectionFactory {
    private InputStream inputStream;


    public MockConnectionFactory(InputStream inputStream) {
        this.inputStream = inputStream;
    }

    @Override
    public InputStream getData() {
        return inputStream;
    }
}
```
모의 객체에는 어떠한 비즈니스 로직도 들어 있지 않으며 외부에서 완벽하게 제어할 수 있다.

```java
public class TestWebClient {
    @Test
    void getContentOk() {
        MockConnectionFactory mockConnectionFactory = new MockConnectionFactory(new ByteArrayInputStream("It works".getBytes()));

        WebClient2 client = new WebClient2();
        String content = client.getContent(mockConnectionFactory);

        assertThat(content).isEqualTo("It works");
    }
}
```

## 8.5 모의 객체를 트로이 목마로 사용하기
모의 객체는 모의 객체를 호출하는 클래스가 인식하지 못하는 상태에서 실제 객체를 대체한다.
모의 객체를 관찰자로 사용하여 테스트 대상 객체가 호출하는 메서드를 모니터링 할 수 있기 때문이다.

```java
public class MockInputStream extends InputStream {
    private String buffer;
    private int position = 0;
    private int closeCount = 0;

    public void setBuffer(String buffer) {
        this.buffer = buffer;
    }

    /**
     * read 메서드가 반환해야 하는 내용을 모의했다.
     */
    @Override
    public int read() throws IOException {
        if (position == this.buffer.length()) {
            return -1;
        }

        return buffer.charAt(position++);
    }

    /**
     * close 메서드가 호출된 횟수를 센다.
     * @throws IOException
     */
    public void close() throws IOException {
        closeCount++;
        super.close();
    }

    public void verify() throws AssertionError {
        if (closeCount != 1) {
            throw new AssertionError("close() was not called exactly once");
        }
    }
}
```
## 8.6 모의 객체 프레임워크 사용해 보기
### 8.6.1 EasyMock
`EasyMock`은 모의 객체를 사용하기 위한 유용한 클래스를 제공하는 오픈 소스 프레임워크다.

```xml
<dependency>
    <groupId>org.easymock</groupId>
    <artifactId>easymock</artifactId>
    <version>5.7.0</version>
</dependency>
<dependency>
    <groupId>org.easymock</groupId>
    <artifactId>easymockclassextension</artifactId>
    <version>3.2</version>
</dependency>
```

```java
class TestAccountServiceEasyMock {
    private AccountManager mockAccountManager;

    @BeforeEach
    public void setUp() {
        // createMock() 메서드를 호출하여 원하는 클래스의 모의 객체를 생성
        mockAccountManager = createMock("mockAccountManager", AccountManager.class);
    }

    @AfterEach
    public void tearDown() {
        // 기대에 대한 검증을 수행한다.
        verify(mockAccountManager);
    }

    @Test
    void transfer() {
        Account sender = new Account("1", 200L);
        Account beneficiary = new Account("2", 100L);

        // 기대를 정의한다.
        // 메서드 반환 타입이 void인 경우 모의 객체에서 간단하게 호출할 수 있다.
        mockAccountManager.updateAccount(sender);
        mockAccountManager.updateAccount(beneficiary);
        
        // 메서드가 어떤 객체든 반환할 때 expect()나 andReturn()을 사용한다.
        expect(mockAccountManager.findAccountForUser("1")).andReturn(sender);
        expect(mockAccountManager.findAccountForUser("2")).andReturn(beneficiary);

        // 기대 정의가 끝나면 replay를 호출한다.
        replay(mockAccountManager);
        
        AccountService accountService = new AccountService(mockAccountManager);
        accountService.transfer("1", "2", 50);

        assertThat(sender.getBalance()).isEqualTo(150L);
        assertThat(beneficiary.getBalance()).isEqualTo(150L);
    }
}
```
```java
public class TestWebClientEasyMock {
    private ConnectionFactory connectionFactory;
    private InputStream inputStream;

    @BeforeEach
    void setUp() {
        connectionFactory = createMock("connectionFactory", ConnectionFactory.class);
        inputStream = createMock("inputStream", InputStream.class);
    }

    @AfterEach
    void tearDown() {
        verify(connectionFactory);
        verify(inputStream);
    }

    @Test
    void getContentOk() throws Exception {
        expect(connectionFactory.getData()).andReturn(inputStream);
        expect(inputStream.read(isA(byte[].class))).andAnswer(() -> {
            byte[] data = "Works!".getBytes();
            System.arraycopy(data, 0, (byte[]) getCurrentArguments()[0], 0, data.length);
            return data.length;
        });
        expect(inputStream.read(isA(byte[].class))).andReturn(-1);

        inputStream.close();

        replay(connectionFactory);
        replay(inputStream);

        WebClient2 client = new WebClient2();
        String content = client.getContent(connectionFactory);

        assertThat(content).isEqualTo("Works!");
    }

}
```
### 8.6.2 JMock
```xml
<dependency>
    <groupId>org.jmock</groupId>
    <artifactId>jmock-junit5</artifactId>
    <version>2.13.1</version>
</dependency>
<dependency>
    <groupId>org.jmock</groupId>
    <artifactId>jmock-legacy</artifactId>
    <version>2.13.1</version>
</dependency>
```

```java
class TestAccountServiceJmock {

    /**
     * JUnit 5에서는 프로그래밍 방식으로 확장을 등록할 수 있다.
     * JMock의 경우 `JUnit5Mockery` 인스턴스 필드에 `@RegisterExtension` 애노테이션을 추가하는 것으로 확장을 등록한다.
     */
    @RegisterExtension
    private Mockery context = new JUnit5Mockery();
    private AccountManager mockAccountManager;

    /**
     * 모의하기 위한 mockAccountManager 인스턴스 필드를 선언한다.
     */
    @BeforeEach
    void setUp() {
        mockAccountManager = context.mock(AccountManager.class);
    }

    @Test
    void transfer() {
        Account sender = new Account("1", 200L);
        Account beneficiary = new Account("2", 100L);

        // `Expectations` 객체를 생성하여 기대를 선언한다.
        context.checking(new Expectations() {
            {
                oneOf(mockAccountManager).findAccountForUser("1");
                will(returnValue(sender));
                oneOf(mockAccountManager).findAccountForUser("2");
                will(returnValue(beneficiary));

                oneOf(mockAccountManager).updateAccount(sender);
                oneOf(mockAccountManager).updateAccount(beneficiary);
            }
        });


        AccountService accountService = new AccountService(mockAccountManager);
        accountService.transfer("1", "2", 50);

        assertThat(sender.getBalance()).isEqualTo(150L);
        assertThat(beneficiary.getBalance()).isEqualTo(150L);
    }
}
```
```java
public class TestWebClientJmock {
    @RegisterExtension
    private Mockery context = new JUnit5Mockery() {
        {
            setImposteriser(ClassImposteriser.INSTANCE);
        }
    };

    @Test
    void getContentOk() throws Exception {
        ConnectionFactory mockConnectionFactory = context.mock(ConnectionFactory.class);
        InputStream mockStream = context.mock(InputStream.class);

        context.checking(new Expectations() {
            {
                oneOf(mockConnectionFactory).getData();
                will(returnValue(mockStream));

                oneOf(mockStream).read(with(any(byte[].class)));
                will(new CustomAction("buffer 채우기") {
                    @Override
                    public Object invoke(Invocation invocation) {
                        byte[] data = "Works!".getBytes();
                        System.arraycopy(data, 0, (byte[]) invocation.getParameter(0), 0, data.length);
                        return data.length;
                    }
                });
                oneOf(mockStream).read(with(any(byte[].class)));
                will(returnValue(-1));

                oneOf(mockStream).close();
            }
        });

        WebClient2 client = new WebClient2();
        String content = client.getContent(mockConnectionFactory);

        assertThat(content).isEqualTo("Works!");
    }

}
```

### 8.6.3 Mockito
```xml
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-junit-jupiter</artifactId>
    <version>5.25.0</version>
</dependency>
```
```java
// `@ExtendWith()`는 테스트 클래스나 테스트 메서드에 대한 확장을 등록하는 데 사용한다.
@ExtendWith(MockitoExtension.class)
class TestAccountServiceMockito {

    // 모의 객체를 만든다.
    @Mock
    private AccountManager mockAccountManager;

    @Test
    void transfer() {
        Account sender = new Account("1", 200L);
        Account beneficiary = new Account("2", 100L);

        // 테스트 메서드에서 모의 객체 메서드를 엄격하게 호출하지 못하도록 lenient 메서드를 사용한다.
        // lenient 메서드가 없다면 동일한 findAccountForUser 메서드에 대해 기대를 하나밖에 선언할 수 없는데, 현재는 두 개의 기대가 필요한 상황이다.
        // when 메서드를 사용하여 모의 객체가 수행할 동작을 기대한다.
        Mockito.lenient()
                .when(mockAccountManager.findAccountForUser("1"))
                .thenReturn(sender);

        Mockito.lenient()
                .when(mockAccountManager.findAccountForUser("2"))
                .thenReturn(beneficiary);

        AccountService accountService = new AccountService(mockAccountManager);
        accountService.transfer("1", "2", 50);

        assertThat(sender.getBalance()).isEqualTo(150L);
        assertThat(beneficiary.getBalance()).isEqualTo(150L);
    }
}
```
```java
@ExtendWith(MockitoExtension.class)
public class TestWebClientMockito {

    @Mock
    private ConnectionFactory connectionFactory;

    @Mock
    private InputStream inputStream;

    @Test
    void getContentOk() throws Exception {
        when(connectionFactory.getData()).thenReturn(inputStream);
        when(inputStream.read(any(byte[].class))).thenAnswer(inv -> {
            byte[] data = "Works!".getBytes();
            System.arraycopy(data, 0, inv.getArgument(0, byte[].class), 0, data.length);
            return data.length;
        }).thenReturn(-1);


        WebClient2 client = new WebClient2();
        String content = client.getContent(connectionFactory);

        assertThat(content).isEqualTo("Works!");
    }

}
```
## 정리
* 모의 객체에 대해 알아보았다.
* 모의 객체를 사용할 때 긍정적인 효과를 알아보았다.
* 세 가지 모의 객체 프레임워크인 `EasyMock`, `JMock`, `Mockito`를 알아보았다.
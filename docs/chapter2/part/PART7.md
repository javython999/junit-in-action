[2부 다양한 테스트 전략](../CHAPTER2.md)
# 7장 스텁을 활용한 거친 테스트
## 7.1 스텁 살펴보기
스텁은 실제 코드 혹은 아직 구현되지 않은 코드의 동작을 가정하기 위한 장치이다.
애플리케이션에서 빠진 부분을 빈틈없이 채워주는 역할을 한다.

* 스텁을 활용하기 좋은 경우
    * 기존 시스템이 너무 복잡하고 깨지기 쉬워 수정이 어려울 때
    * 소스 코드가 통제할 수 없는 외부 환경에 의존하고 있을 때
    * 파일 시스템, 서버, 데이터베이스 같은 외부 시스템을 완전히 교체해야할 때
    * 하위 시스템 간 통합 테스트 같은 거친 테스트를 수행해야 할 때
* 스텁을 활용하기 어려운 경우: 이런 상황에서는 스텁보다 모의 객체를 사용하는 것이 좋다.
    * 실패의 원인을 밝힐 수 있는 정확한 에러 메시지를 확인하기 위해 세밀한 테스트가 필요할 때
    * 코드 전체가 아니라 일부분만 격리해 테스트를 수행해야 할 때

비즈니스 로직이 복잡하다면 스텁이 적합하지 않다.
* 스텁은 작성하기가 까다로워 스텁 자체를 디버깅해야 하는 일이 종종 생긴다.
* 스텁이 복잡해져서 유지 보수하기가 어려울 수 있다.
* 스텁은 세밀한 단위 테스트에 적합하지 않을 수 있다.
* 테스트에 따라 다른 스텁을 만들어야 할 수도 있다.

## 7.2 스텁으로 HTTP 연결 테스트 하기

```java
public class WebClient {
    public String getContent(URL url) {
        StringBuffer content = new StringBuffer();

        try {
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            
            InputStream inputStream = connection.getInputStream();
            byte[] buffer = new byte[2048];
            int count;
            
            while (-1 != (count = inputStream.read(buffer))) {
                content.append(new String(buffer, 0, count));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);            
        }
        
        return content.toString();
    }
}

```
### 7.2.1 무엇을 스텁으로 대체할 것인가
WebClient 클래스를 단위 테스트할 수 있도록 개발 플랫폼에 구동 가능한 서버가 있어야 한다.
내장 웹 서버를 사용하면 이를 쉽게 해결할 수 있다.

### 7.2.2 Jetty를 내장 웹 서버로 활용하기
```java
public class JettySample {
    public static void main(String[] args) throws Exception {
        Server server = new Server(8081);

        Context root = new Context(server, "/");
        root.setResourceBase("./src/main/resources");
        root.setHandler(new ResourceHandler());

        server.setStopAtShutdown(true);
        server.start();
    }
}
```

## 7.3 스텁으로 웹 서버 리소스 만들기
### 7.3.1 첫 번째 스텁 설정하기
```java
public class TestWebClient {
    private static Server server;
    private WebClient client = new WebClient();

    @BeforeAll
    public static void setUp() throws Exception {
        server = new Server(8081);

        Context contentContext = new Context(server, "/testGetContentOk");
        contentContext.setHandler(new TestGetContentOkHandler());

        Context contentErrorContext = new Context(server, "/testGetContentError");
        contentErrorContext.setHandler(new TestGetContentErrorHandler());

        Context contentNotFoundContext = new Context(server, "/testGetContentNotFound");
        contentNotFoundContext.setHandler(new TestGetContentNotFoundHandler());

        server.setStopAtShutdown(true);
        server.start();
    }

    @AfterAll
    public static void tearDown() throws Exception {
        server.stop();
    }

    @Test
    void testGetContentOk() throws MalformedURLException {
        String content = client.getContent(URI.create("http://localhost:8081/").toURL());
        assertThat(content).isEqualTo("It works");
    }

    private static class TestGetContentOkHandler extends AbstractHandler {
        @Override
        public void handle(String target, HttpServletRequest request, HttpServletResponse response, int dispatch) throws IOException, ServletException {
            ((Request) request).setHandled(true); // Jetty 6: handled 표시가 없으면 404를 반환한다
            response.setStatus(200);
            response.setContentType("text/plain");
            response.getWriter().print("It works");
        }
    }

    private static class TestGetContentErrorHandler extends AbstractHandler {
        @Override
        public void handle(String target, HttpServletRequest request, HttpServletResponse response, int dispatch) throws IOException, ServletException {
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
    }

    private static class TestGetContentNotFoundHandler extends AbstractHandler {
        @Override
        public void handle(String target, HttpServletRequest request, HttpServletResponse response, int dispatch) throws IOException, ServletException {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
```

### 7.3.2 첫 번째 스텁 테스트 되짚어 보기
비즈니스 로직뿐만 아니라 HttpURLConnection 클래스를 통해 코드 외부에 있는 HTTP 연결 부분도 테스트 했다.
하지만 복잡하다는 문제가 있다.
애플리케이션이 바뀌면 스텁도 달라져야하고 설정도 바뀌어야 한다.
상황에 맞는 스텁을 전부 다르게 만들어야하는 것도 사실이다.

명심할 점은 스텁은 단순하게 만들어야 하며, 애플리케이션 개발에 들이는 것만큼의 노력을 스텁을 테스트하고 유지 보수하는데 들여서는 안된다는 것이다.


## 7.4 스텁으로 HTTP 연결 만들기
### 7.4.1 사용자 정의 URL 프로토콜 핸들러 생성하기
```java
public class TestWebClientRefactor {
    /**
     * 스텁으로 사용할 `StubStreamHandlerFactory` 객체를 설정한다.
     */
    @BeforeAll
    public static void setUp() throws Exception {
        URL.setURLStreamHandlerFactory(new StubStreamHandlerFactory());
    }


    @Test
    void testGetContentOk() throws MalformedURLException {
        WebClient client = new WebClient();
        String content = client.getContent(URI.create("http://localhost:8081/").toURL());
        assertThat(content).isEqualTo("It works");
    }

    /**
     * `StubHttpURLConnection` 인스턴스를 반환한다.
     */
    private static class StubHttpURLStreamHandler extends URLStreamHandler {

        @Override
        protected URLConnection openConnection(URL url) {
            return new StubHttpURLConnection(url);
        }

    }

    /**
     * 또 다른 스텁인 `StubHttpURLConnection` 인스턴스를 반환한다.
     */
    private static class StubStreamHandlerFactory implements URLStreamHandlerFactory {


        @Override
        public URLStreamHandler createURLStreamHandler(String protocol) {
            return new StubHttpURLStreamHandler();
        }

    }
}
```

### 7.4.2 HttpURLConnection 스텁 생성하기
```java
public class StubHttpURLConnection extends HttpURLConnection {
    private boolean isInput = true;

    public StubHttpURLConnection(URL url) {
        super(url);
    }

    @Override
    public InputStream getInputStream() throws IOException {
        if (!isInput) {
            throw new ProtocolException("Cannot read from URLConnection" + " if doInput=false (call setDoInput(true))");
        }
        ByteArrayInputStream readStream = new ByteArrayInputStream(new String("It works").getBytes());
        return readStream;
    }

    @Override
    public void connect() throws IOException {
    }

    @Override
    public void disconnect() {
    }

    @Override
    public boolean usingProxy() {
        return false;
    }
}
```

### 7.4.3 HTTP 연결을 스텁으로 대체한 테스트 수행하기
웹 리소스를 스텁으로 만드는 것보다 HTTP 연결을 스텁으로 만드는 것이 쉽다.
HTTP 연결을 스텁으로 만들면 통합 테스트는 할 수는 없다. 그러나 `WebClient` 클래스의 통합 테스트는 할 수 있다.의 비즈니스 로직에 대한 단위 테스트를 쉽게 만들 수 있다.

## 정리
* 언제 스텁을 사용해야 하는지 살펴보았다.
    * 복잡하거나 깨지기 쉬운 기존 시스템을 수정하기 어려울 때
    * 개발자가 제어할 수 없는 환경에 의존해야 할 때
    * 외부 시스템을 전면적으로 교체해야할 때
    * 거친 테스트를 해야할 때
* 언제 스텁을 사용하면 안 되는지 살펴보았다.
    * 실패의 구체적인 에러 메시지를 받기 위해서 세밀한 테스트가 필요할 때
    * 코드의 일부분을 격리해 테스트를 수행하고자 할 때


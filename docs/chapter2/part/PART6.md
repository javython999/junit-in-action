[2부 다양한 테스트 전략](../CHAPTER2.md)
# 6장 테스트 품질
## 6.1 테스트 커버리지 측정하기

### 6.1.1 테스트 커버리지란 무엇인가
테스트 묶음을 실행하는 동안 호출되는 애플리케이션의 메서드나 코드 줄의 수를 가지고 나타낸 백분율이다.
테스트 커버리지가 높은 프로그램에서는 테스트를 실행할 때 보통 더 많은 코드가 실행된다.
테스트 커버리자가 낮은 프로그램보다 발견되지 않은 버그가 더 적을 수 있다.

### 6.1.2 코드 커버리지를 측정하는 도구
* IntelliJ - Run with Coverage
* JaCoCo(Java Code Coverage) 플러그인

## 6.2 테스트하기 쉬운 코드 작성하기
### 6.2.1 public API는 정보 제공자와 정보 사용자 간의 계약이다
`public` 메서드는 일반적으로 서로의 존재를 알지 못하는 컴포넌트, 오픈 소스 프로젝트, 사용 제품 등 애플리케이션의 연결지점이 된다.
`public` 메서드의 시그니처를 함부러 변경하지 말아야 한다.

### 6.2.2 의존성 줄이기
테스트 케이스는 단순해야 한다.
다른 클래스에 많이 의존하는 경우, 테스트하기가 매우 목잡해지며 복잡한 모의 객체를 만들어야 할 수도 있다.

의존성을 줄이려면 메서드를 분리해야 한다. 특히 객체를 인스턴스화하는 메서드(주로 팩터리 메서드)와 비즈니스 로직을 갖고 있는 메서드를 분리하는 것이 중요하다.

```java
class Vehicle {
    Driver d = new Driver();
    boolean hasDriver = true;
    
    private void setHasDriver(boolean hasDriver) {
        this.hasDriver = hasDriver;
    }
}
```
`Vehicle` 객체가 생성될 때 `Driver` 객체도 같이 만들어진다.
두 가지 객체가 강하게 결합되어 있고 `Vehicle` 클래스가 `Driver` 클래스에 의존하는 문제가 있다.
이럴 때는 `Driver` 객체를 `Vehicle` 클래스에 전달하는 방식으로 해결할 수 있다.

```java
class Vehicle {
    Driver d;
    boolean hasDriver = true;
    
    Vehicle(Driver d) {
        this.d = d;
    }
    
    private setHasDriver(boolean hasDriver) {
        this.hasDriver = hasDriver;
    }
}
```
모의 `Driver` 객체를 생성하고 `Vehicle` 객체 생성시 모의 객체를 `Vehicle`에 전달할 수 있다.
이를 `의존성 주입(dependency injection)`이라고 한다.
의존성이 필요한 시점에 그에 맞는 의존성을 전달하는 것이다.

### 6.2.3 간단한 생성자 만들어 보기
클래스를 특정 상태로 설정하는 것은 별도의 작업으로 분리해야 한다.
```java
class Car {
    private int maxSpeed;
    
    Car() {
        this.maxSpeed = 180;
    }
}
```

```java
class Car {
    private int maxSpeed;
    
    public void setMaxSpeed(int maxSpeed) {
        this.maxSpeed = maxSpeed;
    }
}
```

### 6.2.4 데메테르 법칙 따르기
최소 지식의 법칙으로도 알려져 있는 데메테르 법칙은 클래스는 알아야 할 만큼의 정보만 가져야 한다는 것이다.

```
가까운 친구와 이야기하라 또는 낯선 이와 이야기하지 말라.
```

* 데메테르 법칙 위반 사례
```java
class Car {
    private Driver driver;
    
    Car(Context context) {
        this.driver = context.getDriver();
    }
}

```

* 개선
```java
class Car {
    private Driver driver;
    
    Car(Driver driver) {
        this.driver = driver;
    }
}

```
```java
Car car = new Car(context.getDriver());
```
객체를 요구하되 개겣 안에서 다시 찾지 않으며 현재 애플리케이션이 꼭 필요한 객체만 요청한다.
이것이 데메테르 법칙의 핵심이다.

### 6.2.5 숨은 의존성과 전역 상태 피하기
전역 상태는 매우 주의해서 관리해야 한다. 전역 상태를 공유하는 것은 때때로 의도하지 않은 결과를 만들어 낸다.

```java
public class Reservation {
    public void makeReservation() {
        manager.initDatabase();
        // manager는 이미 초기화된 전역 DBManager에 대한 참조를 가진다.
        // 비즈니스 로직 ...
    }
}
```

```java
public void makeReservation() {
    Reservation reservation = new Reservation();
    reservation.makeReservation();
}
```
`DBManager` 객체가 전역 상태에 해당한다.
`Reservation`에 대한 문서가 없다면 개발자는 `Reservation` 클래스가 `manager`에 의존한다는 사실을 알 수 없다.

```java
public void makeReservation() {
    DBManager manager = new DBManager();
    Reservation reservation = new Reservation(manager);
    reservation.makeReservation();
} 
```
`Reservation` 객체는 `DBManager` 객체를 가지고 만들어 진다.
전역 상태는 되도록 피하는게 좋다. 전역 객체에 대한 접근을 허용하면 단순히 전역 객체에만 접근을 공유하는 것이 아니라 그 전역 객체가 참조하는 모든 객체를 공유하게 되기 때문이다.

### 6.2.6 제네릭 메서드 사용하기
정적 코드를 남발하거나, 애플리케이션을 개발 시 다형성을 활용하지 못하면 애플리케이션뿐만 아니라 테스트에도 문제가 생긴다.
다형성을 활용하지 않는다는 것은 애플리케이션과 테스트 모두에서 코드를 재사용하지 않는다는 뜻이기 때문이다.
결론적으로 파라미터에 구체적인 타입을 명시해야하는 정적 유틸 메서드가 있다면 반드시 제네릭을 사용해야 한다.

```java
public static Set union(Set s1, Set s2) {
    Set result = new HashSet(s1);
    result.addAll(s2);
    return result;
}
```
이 메서드는 컴파일은 되지만 두 가지 경고를 출력한다.
```java
HashSet(Collection<? extends E>) as a member of raw type HashSet
Set result = new HashSet(s1);
             ^

HashSet(Collection<? extends E>) as a member of raw type HashSet
result.addAll(s2);
              ^
```

메서드를 타입 체크로부터 안전하게 하고 경고를 없애려면 세 set(파라미터 두개와 반환 값 하나)에 대해 타입 파라미터를 선언한 다음, 메서드에서 타입 파라미터를 사용하면 된다.
```java
public static <E> Set<E> union(Set<E> s1, Set<E> s2) {
    Set<E> result = new HashSet<>(s1);
    result.addAll(s2);
    return result;
}
```
제네릭 메서드를 사용하면 컴파일 시 경고가 뜨지도 않고 타입 안정성이 보장되며, 사용 및 테스트 하기가 쉽다.

### 6.2.7 상속보다는 합성 활용하기
상속보다는 합성이 테스트하기 쉽다.
런타임에 상속 구조를 변경할 수는 없지만 객체를 다르게 합성하는 것이 가능하기 때문이다.
결국 목표는 런타임 시 코드를 최대한 유연하게 만드는 것이다.
합성을 사용하면 객체의 상태를 변화시키는 게 쉬워지고 테스트하기 쉬워진다.

상위 클래스와 하위 클래스가 동일한 개발자의 제어하에 있는 패키지 내에 있다면 상속을 활용하는게 바람직하다.
그러나 패키지 밖의 구체 클래스를 상속하는 것은 위험할 수 있다.

클래스 B가 클래스 A를 상속해야 한다면 두 클래스 간에 `IS-A` 관계가 있어야 한다.

### 6.2.8 분기문보다는 다형성 활용하기
```java
public class DocumentPrinter {
    public void printDocument() {
        switch (documet.getDocumentType()) {
            case WORD_DOCUMENT:
                printWordDocument();
                break;
            case PDF_DOCUMENT:
                printPdfDocument();
                break;
            case TEXT_DOCUMENT:
                printTextDocument();
                break;
            default:
                printBinaryDocument();
                break;
        }
    }
}
```

```java
public class DocumentPrinter {
    public void printDocument(Document document) {
        document.printDocument();
    }
}

public abstract class Document {
    public abstract void printDocument();
}

public class WordDocument extends Document {
    @Override
    public void printDocument() {
        // ...
    }
}

public class PdfDocument extends Document {
    @Override
    public void printDocument() {
        // ...
    }
}

public class TextDocument extends Document {
    @Override
    public void printDocument() {
        // ...
    }
}
```

## 6.3 TDD
### 6.3.1 개발 주기에 적응하기
통념적인 개발 주기는 다음과 같다.
1. 코드를 작성한다.
2. 테스트를 한다.
3. 반복한다.

TDD를 따를 개발자는 약간 다른 주기를 갖는다.
1. 테스트를 한다.
2. 코드를 작성한다.
3. 리팩터링 한다.
4. 반복한다.

TDD로 개발할 때는 다음과 같은 장점이 있다.
* 목적이 분명한 코드를 작성할 수 있고, 개발자는 애플리케이션이 필요로 하는 것을 정확하게 개발했다는 확신을 얻을 수 있다.
* 새로운 기능을 더 빨리 적용할 수 있다.
* 테스트는 정상적으로 작동하는 기존 코드에 버그가 생기는 것을 방지할 수 있다.
* 테스트는 개발 문서의 역할을 한다.

### 6.3.2 TDD 2단계 수행하기
리팩터링은 소프트웨어의 외적 동작을 바꾸지 않고 내부적인 구조만 개선함으로써 시스템을 변경하는 과정을 말한다.
이때 외적 동작이 바뀌지 않았다는 것을 증명하기 위해서 테스트를 사용한다.

* 새 코드를 작성하기 전에 실패하는 테스트를 먼저 작성한다.
* 테스트를 통과하는 가장 단순한 코드를 작성한다.

## 6.4 행위 주도 개발
BDD의 철학은 비즈니스 전략, 요구 사항, 목표가 개발을 주도하며, 이것들이 시나리오로 구체화된 다음에야 IT 솔루션이 만들어진다는 것이다.
BDD는 사용자의 문제를 직접적으로 해결하는 소프트웨어를 만드는 데 기여한다.
BDD 방법론을 잘 따르면 정말 중요한 것이 무엇인지 고민하고 그에 집중하는 방식으로 소스 코드를 작성할 수 있다.

## 6.5 돌연변이 테스트 수행하기
돌연변이 분석, 돌연변이 프로그램이라고도 하는 돌연변이 테스트는 새 테스트를 설계하고 기존 테스트의 품질을 평가하는 데 사용한다.
돌연변이는 +를 -로 바꾸는 등 기존 연산자를 다른 연산자로 바꾸거나 if와 else의 내용을 바꾸는 등 일부 조건을 뒤집는 덩의 돌연변이 연산으로 만든다.
만약 돌연변이 테스트를 통과한다면 테스트가 잘못된 것으로 간주할 수 있다.

## 6.6 개발 주기 내에서 테스트 하기
* 개발 단계에서 비즈니스 로직에 대해 단위 테스트를 실행한다.
* 통합 단계에서는 일반적으로 자동화된 빌드를 수행하여 애플리케이션을 패키징하고 배포한다. 그 다음 단위 테스트와 기능 테스트를 수행한다.
* 인수/부하 테스트 단계에서는 통합 단계에서 실행한 것과 동일한 테스트를 수행한다. 또한 이때는 소프트웨어의 성능과 견고함을 확인하기 위해서 부하 테스트를 추가적으로 실행하기도 한다.

## 정리
* 테스트의 품질을 검증하기 위해 단위 테스트를 어떻게 사용할 수 있는지 확인했다.
* 테스트하기 쉬운 코드를 만드는 방법을 알아보았다.
* 품질에 초점을 둔 소프트웨어 개발 프로세스인 TDD와 BDD를 알아보았다.
* 돌연변이 테스트에 대해 알아보았다.

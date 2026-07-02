# Spring 비동기 처리 예제 코드 학습 가이드

이 프로젝트는 [Spring 비동기 처리하기](https://calm-individual-12a.notion.site/Spring-36cc6b70982880ecaad5c2d19d124a1a) 학습자료를 따라가며 작성한 예제 코드입니다.

목표는 단순히 코드를 실행하는 것이 아니라, `@Async`가 어떤 조건에서 동작하는지, 어떤 스레드 풀을 쓰는지, 이벤트/예외/컨텍스트 전파가 비동기 처리에서 왜 중요해지는지 코드로 확인하는 것입니다.

## 먼저 실행해 보기

```bash
./gradlew test
./gradlew bootRun
```

애플리케이션이 실행되면 기본 주소는 `http://localhost:8080`입니다.

H2 콘솔은 `http://localhost:8080/h2`에서 확인할 수 있고, JDBC URL은 `jdbc:h2:mem:test`입니다.

## 전체 학습 순서

아래 순서대로 읽으면 Notion 학습자료의 흐름과 프로젝트 코드가 가장 자연스럽게 이어집니다.

| 순서 | 학습자료 주제 | 먼저 볼 코드 | 중점적으로 볼 것 |
| --- | --- | --- | --- |
| 1 | Spring 비동기 처리 개요 및 `@Async` 소개 | `ExampleMain.java` | `ThreadLocal` 값이 스레드마다 분리된다는 점 |
| 2 | `@Async` 활용 | `AsyncConfiguration.java`, `AsyncLoggingService.java`, `LoggingService.java` | `@EnableAsync`, Spring 프록시, 기본 Executor |
| 3 | 동기 처리와 비동기 처리 비교 | `NotificationController.java`, `NotificationService.java`, `LoggingController.java` | 오래 걸리는 작업을 기다리는 경우와 기다리지 않는 경우 |
| 4 | `TaskExecutor`와 `ThreadPoolTaskExecutor` | `AsyncConfiguration.java` | core/max pool size, queue, rejected policy, 스레드 이름 |
| 5 | Spring Event 기반 비동기 처리 | `MemberService.java`, `MemberRegisteredEvent.java`, `MemberRegisteredEventListener.java` | 이벤트 발행, `@EventListener`, `@TransactionalEventListener` |
| 6 | 비동기 예외 처리 | `CustomAsyncExceptionHandler.java`, `MemberService.java`, `PaymentRetryService.java` | `void @Async` 예외와 `CompletableFuture` 예외의 차이 |
| 7 | Task Decorator | `MdcTaskDecorator.java`, `TransactionContextTaskDecorator.java`, `CompositeTaskDecorator.java` | `ThreadLocal` 기반 컨텍스트를 비동기 스레드로 넘기는 방법 |
| 8 | WebClient 비동기 HTTP 통신 | `WebClientConfiguration.java`, `BasicApiService.java`, `UserResponse.java` | 요청 구성과 실행 시점, `Mono` 반환 |
| 9 | 실전 패턴 및 모범 사례 | `PaymentRetryService.java`, `RetryConfiguration.java`, `application.yml` | 재시도, 복구, 모니터링 메트릭 |

## 1. 비동기가 왜 필요한지 이해하기

먼저 `src/main/java/com/codeit/bespringexampleasync/ExampleMain.java`를 봅니다.

이 파일은 Spring 없이 순수 Java만으로 `ThreadLocal`의 특징을 보여 줍니다. 메인 스레드에서 `threadLocal.set("Main-Thread")`를 호출해도, 새로 만든 스레드에서는 같은 값을 읽지 못합니다.

이 예제를 먼저 보는 이유는 `@Async`도 결국 다른 스레드에서 코드를 실행하기 때문입니다. 요청 스레드에 있던 MDC, 트랜잭션 리소스, 보안 컨텍스트 같은 값이 비동기 스레드로 자동 전달되지 않는다는 점을 이해해야 뒤의 `TaskDecorator` 예제가 자연스럽게 읽힙니다.

중점 질문:

- 왜 새 스레드에서 `threadLocal.get()` 결과가 `null`일까?
- `@Async`로 실행되는 메서드도 이와 같은 문제를 겪을까?
- 로그의 `userId` 같은 값은 어떻게 다른 스레드로 넘길 수 있을까?

## 2. `@Async` 기본 동작 보기

다음 파일을 순서대로 봅니다.

1. `src/main/java/com/codeit/bespringexampleasync/config/AsyncConfiguration.java`
2. `src/main/java/com/codeit/bespringexampleasync/service/AsyncLoggingService.java`
3. `src/main/java/com/codeit/bespringexampleasync/service/LoggingService.java`
4. `src/main/java/com/codeit/bespringexampleasync/controller/LoggingController.java`

`AsyncConfiguration`의 `@EnableAsync`가 있어야 Spring이 `@Async`를 인식합니다. `AsyncLoggingService.asyncLog()`는 `@Async`가 붙어 있으므로 호출한 스레드에서 바로 실행되지 않고, 설정된 Executor의 스레드에서 실행됩니다.

여기서 중요한 포인트는 `LoggingService`가 `AsyncLoggingService`를 별도 Bean으로 주입받아 호출한다는 점입니다. `@Async`는 Spring 프록시를 거쳐야 동작하므로 같은 클래스 내부에서 자기 자신의 메서드를 직접 호출하면 기대처럼 비동기로 실행되지 않을 수 있습니다.

실행해 볼 API:

```bash
curl "http://localhost:8080/logging?userId=codeit"
```

관찰할 것:

- 로그에 찍히는 스레드 이름이 요청 스레드와 비동기 스레드에서 어떻게 다른지 확인합니다.
- `application.yml`의 로그 패턴에 `userId=%X{userId}`가 있습니다.
- `MdcTaskDecorator` 설정 덕분에 비동기 로그에서도 `userId`가 유지되는지 확인합니다.

## 3. 동기 호출과 비동기 호출 비교하기

다음 파일을 봅니다.

1. `src/main/java/com/codeit/bespringexampleasync/controller/NotificationController.java`
2. `src/main/java/com/codeit/bespringexampleasync/service/NotificationService.java`

`NotificationService.sendNotification()`은 `Thread.sleep(15000)`으로 오래 걸리는 알림 전송을 흉내 냅니다. 이 메서드 자체에는 `@Async`가 없기 때문에 Controller에서 직접 호출하면 HTTP 응답도 그만큼 늦어집니다.

실행해 볼 API:

```bash
curl -X POST "http://localhost:8080/notify?message=hello"
```

관찰할 것:

- 요청 후 응답이 바로 오지 않고 약 15초 정도 기다립니다.
- 같은 `NotificationService`라도 비동기 이벤트 리스너 안에서 호출하면 요청 스레드가 직접 기다리지 않습니다.
- 비동기 처리는 모든 코드를 빠르게 만드는 기술이 아니라, 오래 걸리는 작업을 다른 실행 흐름으로 분리하는 기술입니다.

## 4. Executor와 스레드 풀 설정 읽기

핵심 파일은 `src/main/java/com/codeit/bespringexampleasync/config/AsyncConfiguration.java`입니다.

이 프로젝트에는 두 종류의 Executor가 있습니다.

| Bean 이름 | 용도 | 주요 설정 |
| --- | --- | --- |
| `cpuTaskExecutor` | 기본 `@Async` 실행기, CPU 작업 예시 | core 4, max 8, queue 50 |
| `ioTaskExecutor` | I/O 작업용 실행기 예시 | core 2, max 4, queue 100 |

중점적으로 볼 메서드:

- `cpuTaskExecutor()`
- `ioTaskExecutor()`
- `getAsyncExecutor()`
- `getAsyncUncaughtExceptionHandler()`

특히 `getAsyncExecutor()`가 `cpuTaskExecutor()`를 반환하므로, 이름을 지정하지 않은 `@Async`는 기본적으로 `cpuTaskExecutor`를 사용합니다. 반대로 `@Async("cpuTaskExecutor")`처럼 이름을 지정하면 해당 Bean을 명시적으로 사용합니다.

모니터링 관련 설정도 함께 봅니다.

```yaml
management:
  endpoints:
    web:
      exposure:
        include: ["health", "info", "metrics", "threaddump"]
```

확인해 볼 Actuator API:

```bash
curl "http://localhost:8080/actuator/metrics/custom.executor.active.count"
curl "http://localhost:8080/actuator/metrics/custom.executor.queue.size"
curl "http://localhost:8080/actuator/metrics/custom.executor.pool.size"
```

## 5. Spring Event와 비동기 후속 처리 보기

다음 순서로 봅니다.

1. `src/main/java/com/codeit/bespringexampleasync/member/controller/MemberController.java`
2. `src/main/java/com/codeit/bespringexampleasync/member/service/MemberService.java`
3. `src/main/java/com/codeit/bespringexampleasync/member/event/MemberRegisteredEvent.java`
4. `src/main/java/com/codeit/bespringexampleasync/member/event/MemberRegisteredEventListener.java`
5. `src/main/java/com/codeit/bespringexampleasync/utils/EmailSender.java`
6. `src/main/java/com/codeit/bespringexampleasync/service/NotificationService.java`

회원 생성 흐름은 다음과 같습니다.

1. `MemberController.postMember()`가 요청 DTO를 `Member` Entity로 바꿉니다.
2. `MemberService.createMember()`가 회원을 저장합니다.
3. 저장된 회원 ID와 나이를 담아 `MemberRegisteredEvent`를 발행합니다.
4. `MemberRegisteredEventListener`의 여러 리스너가 후속 작업을 처리합니다.

실행해 볼 API:

```bash
curl -X POST "http://localhost:8080/members" \
  -H "Content-Type: application/json" \
  -d '{"name":"codeit","email":"codeit@example.com","password":"1234","age":19}'
```

중점적으로 볼 리스너:

| 메서드 | 애너테이션 | 의미 |
| --- | --- | --- |
| `handleMemberRegistered` | `@TransactionalEventListener(phase = AFTER_COMMIT)`, `@Async("cpuTaskExecutor")` | 회원 저장 트랜잭션이 커밋된 뒤 알림 처리 |
| `handleMemberRegisteredEmailSend` | `@EventListener`, `@Async`, `@Order(1)` | 회원 가입 이메일을 기본 Executor에서 비동기로 처리 |
| `handleMemberRegisteredNotifyByAge` | `@EventListener(condition = "#event.age < 20")`, `@Async` | 나이가 20세 미만일 때만 실행 |
| `handleMemberRegisteredNotifyKafkaEvent` | `@EventListener` | Kafka 같은 외부 메시징 확장 지점 |

여기서 가장 중요한 비교는 `@EventListener`와 `@TransactionalEventListener`입니다. 일반 이벤트 리스너는 이벤트 발행 시점에 반응하고, `AFTER_COMMIT` 리스너는 트랜잭션이 성공적으로 커밋된 뒤에 반응합니다.

## 6. 비동기 예외 처리 확인하기

다음 파일을 봅니다.

1. `src/main/java/com/codeit/bespringexampleasync/handler/CustomAsyncExceptionHandler.java`
2. `src/main/java/com/codeit/bespringexampleasync/config/AsyncConfiguration.java`
3. `src/main/java/com/codeit/bespringexampleasync/member/service/MemberService.java`
4. `src/main/java/com/codeit/bespringexampleasync/member/controller/MemberController.java`

`void`를 반환하는 `@Async` 메서드는 호출자에게 예외를 돌려줄 방법이 없습니다. 그래서 `AsyncUncaughtExceptionHandler`가 필요합니다. 이 프로젝트에서는 `CustomAsyncExceptionHandler`가 메서드명, 예외 타입, 예외 메시지, 파라미터를 로그로 남깁니다.

반면 `CompletableFuture`를 반환하는 `@Async` 메서드는 예외가 Future에 담깁니다. `MemberService.deleteMember()`는 일부러 `NullPointerException`이 나도록 작성된 실습 코드입니다.

실행해 볼 API:

```bash
curl -X DELETE "http://localhost:8080/members"
```

관찰할 것:

- `deleteMember()`는 `CompletableFuture<String>`를 반환합니다.
- Controller에서 `data.join()`을 호출하므로 비동기 작업이 끝날 때까지 기다립니다.
- 비동기 작업 중 발생한 예외가 `join()` 시점에 다시 드러납니다.

## 7. Spring Retry와 복구 흐름 보기

다음 파일을 봅니다.

1. `src/main/java/com/codeit/bespringexampleasync/config/RetryConfiguration.java`
2. `src/main/java/com/codeit/bespringexampleasync/service/PaymentRetryService.java`
3. `src/main/java/com/codeit/bespringexampleasync/controller/PaymentController.java`

`RetryConfiguration`의 `@EnableRetry`가 있어야 `@Retryable`과 `@Recover`가 동작합니다. `PaymentRetryService.processPayment()`는 80% 확률로 실패하도록 만들어져 있어 재시도 로그를 관찰하기 좋습니다.

실행해 볼 API:

```bash
curl -X POST "http://localhost:8080/payments?amount=10000"
```

중점적으로 볼 것:

- `@Retryable(value = RuntimeException.class, maxAttempts = 3)`
- `@Backoff(delay = 2000, multiplier = 2)`
- 모든 재시도 실패 후 실행되는 `@Recover fallback(...)`
- `@Async`와 `@Retryable`이 함께 붙었을 때 실제 처리가 요청 스레드 밖에서 진행된다는 점

## 8. TaskDecorator로 컨텍스트 전파 이해하기

다음 순서로 봅니다.

1. `src/main/java/com/codeit/bespringexampleasync/decorator/MdcTaskDecorator.java`
2. `src/main/java/com/codeit/bespringexampleasync/decorator/TransactionContextTaskDecorator.java`
3. `src/main/java/com/codeit/bespringexampleasync/decorator/CompositeTaskDecorator.java`
4. `src/main/java/com/codeit/bespringexampleasync/config/AsyncConfiguration.java`

`TaskDecorator`는 Executor가 실제 작업을 실행하기 전에 `Runnable`을 한 번 감싸는 장치입니다. 이 프로젝트에서는 요청 스레드의 MDC 값을 비동기 스레드에 복사하고, 작업이 끝난 뒤 정리하는 흐름을 보여 줍니다.

특히 `MdcTaskDecorator`를 집중해서 보면 좋습니다.

1. `decorate()`가 호출되는 시점에는 아직 원래 요청 스레드입니다.
2. 그 시점의 `MDC.getCopyOfContextMap()` 결과를 복사해 둡니다.
3. 비동기 스레드에서 실제 작업을 실행하기 직전에 `MDC.setContextMap(...)`으로 값을 심습니다.
4. 작업이 끝나면 `MDC.clear()`로 반드시 정리합니다.

`CompositeTaskDecorator`는 여러 데코레이터를 하나로 묶기 위한 예제입니다. `ThreadPoolTaskExecutor`에는 TaskDecorator를 하나만 지정할 수 있기 때문에, 여러 컨텍스트 전파 작업이 필요할 때 이런 형태가 유용합니다.

## 9. WebClient 비동기 HTTP 통신 보기

다음 파일을 봅니다.

1. `src/main/java/com/codeit/bespringexampleasync/config/WebClientConfiguration.java`
2. `src/main/java/com/codeit/bespringexampleasync/webclient/BasicApiService.java`
3. `src/main/java/com/codeit/bespringexampleasync/webclient/UserResponse.java`

`WebClientConfiguration`은 공통 `baseUrl`과 JSON 헤더를 가진 `WebClient` Bean을 등록합니다. `BasicApiService`는 이 WebClient로 GET/POST 요청을 구성하는 예제입니다.

중점적으로 볼 것:

- `getUserById()`는 요청을 구성한 `RequestHeadersSpec`을 반환할 뿐, 아직 실제 요청을 실행하지 않습니다.
- `createUser()`는 JSON 요청 본문을 `bodyValue(payload)`로 설정합니다.
- `getUser()`는 `retrieve().bodyToMono(UserResponse.class)`로 응답을 `Mono<UserResponse>`로 변환합니다.
- `Mono`는 비동기 결과를 표현하며, 호출자가 구독하거나 WebFlux 체인에 연결해야 실제 요청이 수행됩니다.

## 복습 체크리스트

아래 질문에 답할 수 있으면 이 예제의 핵심 흐름을 잘 이해한 것입니다.

- `@EnableAsync`가 없으면 `@Async`는 어떻게 될까?
- `@Async` 메서드를 같은 클래스 내부에서 직접 호출하면 왜 문제가 될 수 있을까?
- Executor를 지정하지 않은 `@Async`는 어떤 스레드 풀을 사용할까?
- `void @Async` 메서드의 예외와 `CompletableFuture @Async` 메서드의 예외는 어디서 확인할까?
- `@EventListener`와 `@TransactionalEventListener(phase = AFTER_COMMIT)`의 차이는 무엇일까?
- MDC 값은 왜 비동기 스레드로 자동 전달되지 않을까?
- `TaskDecorator`에서 작업이 끝난 뒤 `MDC.clear()`를 해야 하는 이유는 무엇일까?
- `@Retryable`의 `maxAttempts`와 `@Recover`는 어떤 관계일까?
- WebClient에서 요청을 구성하는 코드와 실제 실행을 트리거하는 코드는 어떻게 다를까?

## 추천 복습 방식

처음 복습할 때는 코드를 한 번에 모두 보려고 하지 말고, API 하나를 실행한 뒤 관련 파일만 빠르게 확인해주세요.

1. `/logging`을 실행하고 `@Async`, Executor, MDC 전파를 확인합니다.
2. `/notify`를 실행하고 동기 호출이 응답 시간을 어떻게 늦추는지 확인합니다.
3. `/members`를 실행하고 이벤트 발행과 비동기 리스너 흐름을 확인합니다.
4. `DELETE /members`를 실행하고 `CompletableFuture` 예외 흐름을 확인합니다.
5. `/payments`를 실행하고 Retry와 Recover 로그를 확인합니다.
6. 마지막으로 WebClient 코드를 읽으며 외부 HTTP 통신을 비동기 흐름으로 다루는 방법을 정리합니다.

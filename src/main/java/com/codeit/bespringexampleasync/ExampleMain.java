package com.codeit.bespringexampleasync;

/**
 * ThreadLocal의 특성을 확인하기 위한 순수 Java 예제입니다.
 *
 * <p>Spring의 MDC, TransactionSynchronizationManager처럼 "현재 스레드에만 묶이는 값"을
 * 이해하면 {@code @Async}에서 왜 컨텍스트 전파가 필요한지 이해하기 쉬워집니다.</p>
 */
public class ExampleMain {
    // ThreadLocal은 같은 변수처럼 보여도 스레드마다 별도의 저장 공간을 가집니다.
    private static final ThreadLocal<String> threadLocal = new ThreadLocal<>();

    public static void main(String[] args) throws InterruptedException {
        // 이 값은 main 메서드를 실행하는 메인 스레드의 ThreadLocal 저장소에만 들어갑니다.
        threadLocal.set("Main-Thread");

        new Thread(() -> {
            try {
                Thread.sleep(1000);
                System.out.println("새로운 스레드에서 정보 조회");
                // 새로 만든 스레드의 ThreadLocal 저장소에는 값을 넣은 적이 없으므로 null이 출력됩니다.
                System.out.println(threadLocal.get());
            } catch (InterruptedException e) {
                // 예제 코드라 RuntimeException으로 감싸지만, 실제 서비스에서는 인터럽트 상태 복구도 고려합니다.
                throw new RuntimeException(e);
            }
        }).start();
        System.out.println("메인 스레드에서 정보 조회");
        // 값을 넣은 바로 그 스레드에서 조회하므로 "Main-Thread"가 출력됩니다.
        System.out.println(threadLocal.get());
        // 새 스레드의 출력이 끝나기 전에 JVM이 종료되지 않도록 잠시 기다립니다.
        Thread.sleep(2000);
    }
}

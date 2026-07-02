package com.codeit.bespringexampleasync.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * void를 반환하는 {@code @Async} 메서드에서 발생한 예외를 처리하는 클래스입니다.
 *
 * <p>{@code CompletableFuture}나 {@code Future}를 반환하면 호출자가 결과 객체를 통해
 * 예외를 확인할 수 있지만, void 비동기 메서드는 호출자에게 예외를 돌려줄 통로가 없습니다.
 * 그래서 Spring은 {@link AsyncUncaughtExceptionHandler}를 통해 예외를 넘겨줍니다.</p>
 */
@Component
@Slf4j
public class CustomAsyncExceptionHandler implements AsyncUncaughtExceptionHandler {
    @Override
    public void handleUncaughtException(Throwable ex, Method method, Object... params) {
        // 어느 비동기 메서드에서, 어떤 인자로 실행하다 실패했는지 로그에 남깁니다.
        // 비동기 예외는 호출 스레드의 try-catch로 잡히지 않기 때문에 별도 로그가 특히 중요합니다.
        log.error("[Async 예외 발생]");
        log.error("예외가 발생한 메서드 명: {}", method.getName());
        log.error("예외 타입: {}", ex.getClass().getSimpleName());
        log.error("예외 메시지: {}", ex.getMessage());
        log.error("매개변수: {}", Arrays.toString(params));
    }
}

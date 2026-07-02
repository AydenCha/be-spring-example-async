package com.codeit.bespringexampleasync.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * {@code @Async}의 가장 기본적인 동작을 보여 주는 서비스입니다.
 *
 * <p>Spring Bean의 public 메서드에 {@code @Async}를 붙이면 Spring 프록시가 호출을 가로채고,
 * 실제 메서드 실행을 Executor에 제출합니다. 호출자는 메서드 실행이 끝날 때까지 기다리지 않고
 * 즉시 다음 로직을 이어갈 수 있습니다.</p>
 */
@Service
@Slf4j
public class AsyncLoggingService {
    // Executor 이름을 지정하지 않았기 때문에 AsyncConfiguration#getAsyncExecutor()의 기본 Executor를 사용합니다.
    @Async
    public void asyncLog() {
        // 로그의 스레드 이름을 보면 요청 스레드가 아니라 cpuExecutor-* 스레드에서 실행되는지 확인할 수 있습니다.
        log.info("비동기 로직을 수행합니다.");
    }

    // @Async도 내부적으로는 이런 Runnable 작업을 Executor에 넘겨 실행한다고 이해하면 쉽습니다.
    // 현재 필드는 개념 설명용 예제이며, 실제 로직에서는 asyncLog() 메서드를 사용합니다.
    Runnable task = () -> {
        log.info("비동기 로직을 수행합니다.");
    };
}

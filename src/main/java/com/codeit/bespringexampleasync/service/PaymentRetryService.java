package com.codeit.bespringexampleasync.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 비동기 실행과 Spring Retry를 함께 사용하는 결제 예제 서비스입니다.
 *
 * <p>외부 결제 서버는 네트워크 오류나 일시적 장애가 발생할 수 있습니다.
 * {@code @Retryable}은 지정한 예외가 발생했을 때 메서드를 다시 시도하고,
 * 모든 시도가 실패하면 {@code @Recover} 메서드로 복구 흐름을 넘깁니다.</p>
 */
@Service
@Slf4j
public class PaymentRetryService {

    /**
     * 결제 처리를 시도합니다.
     *
     * <p>{@code @Async} 때문에 호출자는 이 메서드가 끝날 때까지 기다리지 않습니다.
     * {@code @Retryable} 때문에 RuntimeException이 발생하면 최대 3번까지 재시도합니다.
     * backoff는 재시도 사이의 대기 시간을 뜻하며, 여기서는 2초 대기 후 다음 대기 시간이 2배씩 늘어납니다.</p>
     */
    @Retryable(
            value = RuntimeException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2)
    )
    @Async
    public void processPayment(int amount) {
        log.info("결제 시도 시작");
        // 실패 가능성이 있는 외부 결제 API 호출을 흉내 냅니다.
        simulateApiCall();
        // simulateApiCall()에서 예외가 발생하지 않은 경우에만 성공 로그가 남습니다.
        log.info("결제 성공! 총 결제금액은: {}", amount);
    }

    /**
     * 모든 재시도가 실패했을 때 실행되는 복구 메서드입니다.
     *
     * <p>{@code @Recover} 메서드는 첫 번째 파라미터로 실패 예외를 받고,
     * 그 뒤에는 원래 {@code @Retryable} 메서드의 파라미터를 같은 순서로 받을 수 있습니다.</p>
     */
    @Recover
    public void fallback(RuntimeException e, int amount) {
        log.error("[fallback 메서드 실행] 결제가 실패했습니다 금액은: {}", amount);
        log.error("에러 메시지: {}", e.getMessage());
    }

    private void simulateApiCall() {
        // 80% 확률로 실패시켜 재시도와 fallback 흐름을 쉽게 관찰할 수 있게 한 예제입니다.
        if(Math.random() < 0.8) {
            throw new RuntimeException("결제 서버 호출 실패");
        }
    }
}

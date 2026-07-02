package com.codeit.bespringexampleasync.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;

/**
 * Spring Retry 기능을 켜는 설정 클래스입니다.
 *
 * <p>{@link EnableRetry}가 있어야 {@code @Retryable}, {@code @Recover}가 붙은
 * 메서드를 Spring이 프록시로 감싸고, 실패 시 재시도/복구 로직을 적용합니다.</p>
 */
@Configuration
@EnableRetry
public class RetryConfiguration {
}

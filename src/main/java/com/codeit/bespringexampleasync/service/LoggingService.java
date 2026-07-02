package com.codeit.bespringexampleasync.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 요청 처리 중 MDC 값이 비동기 메서드로 전파되는지 확인하는 서비스입니다.
 *
 * <p>{@link MDC}는 로그에 사용자 ID 같은 진단 정보를 붙이기 위해 사용합니다.
 * MDC도 ThreadLocal 기반이므로, 별도 스레드에서 실행되는 {@code @Async} 메서드에는
 * 기본적으로 값이 넘어가지 않습니다. 이 프로젝트에서는 {@code MdcTaskDecorator}가
 * 그 값을 복사해 주도록 설정되어 있습니다.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class LoggingService {
    // @Async가 붙은 메서드는 같은 클래스 내부에서 직접 호출하면 프록시를 거치지 않습니다.
    // 그래서 별도 Bean인 AsyncLoggingService로 분리해 Spring 프록시가 호출을 가로챌 수 있게 합니다.
    private final AsyncLoggingService loggingService;

    public void processRequest(String userId) {
        // 현재 요청을 처리하는 스레드의 MDC에 userId를 저장합니다.
        // 로그 패턴에 MDC 값이 포함되어 있다면 이후 로그에 userId가 함께 찍힙니다.
        MDC.put("userId", userId);
        log.info("요청 처리 시작");

        // @Async 메서드를 호출하므로 실제 로그 작업은 Executor의 다른 스레드에서 실행됩니다.
        // MdcTaskDecorator가 없다면 이 비동기 로그에서 userId를 읽지 못합니다.
        loggingService.asyncLog();

        // 비동기 작업 완료를 기다리지 않고 바로 다음 줄로 진행됩니다.
        log.info("요청 처리 완료");
    }
}

package com.codeit.bespringexampleasync.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 알림 전송처럼 시간이 오래 걸리는 작업을 흉내 내는 서비스입니다.
 *
 * <p>이 클래스의 메서드 자체에는 {@code @Async}가 붙어 있지 않습니다.
 * 따라서 Controller에서 직접 호출하면 요청 스레드가 15초 동안 기다립니다.
 * 반대로 {@code @Async}가 붙은 이벤트 리스너 안에서 호출하면 이미 비동기 스레드 안에서 실행됩니다.</p>
 */
@Service
@Slf4j
public class NotificationService {

    public void sendNotification(String message) {
        try {
            // 외부 알림 서버 호출, 문자 발송 API 호출처럼 오래 걸리는 I/O 작업을 Thread.sleep으로 표현합니다.
            Thread.sleep(15000);
            log.info("Sending notification to {}", message);
        } catch (InterruptedException e) {
            // 학습용 예제라 단순 출력하지만, 실무에서는 로그를 남기고 Thread.currentThread().interrupt() 복구를 고려합니다.
            e.printStackTrace();
        }
    }
}

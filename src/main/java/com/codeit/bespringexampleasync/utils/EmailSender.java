package com.codeit.bespringexampleasync.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 이메일 발송을 흉내 내는 단순 유틸리티 Bean입니다.
 *
 * <p>실제 메일 서버를 연동하지 않고도 "오래 걸리는 외부 작업"을 관찰할 수 있도록
 * Thread.sleep으로 지연을 만들고 로그만 남깁니다.</p>
 */
@Component
@Slf4j
public class EmailSender {

    public void sendEmail(String to, String subject, String body) {
        try {
            // SMTP 서버 호출이나 외부 이메일 API 호출에 걸리는 시간을 표현합니다.
            Thread.sleep(10000);
            log.info("Sending email to: {}, subject: {}, body: {}", to, subject, body);
        } catch (InterruptedException e) {
            // 학습용 예제라 단순 출력합니다. 운영 코드라면 interrupt 상태 복구와 로깅을 함께 처리합니다.
            e.printStackTrace();
        }
    }
}

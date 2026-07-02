package com.codeit.bespringexampleasync.controller;

import com.codeit.bespringexampleasync.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 알림 전송 API 예제입니다.
 *
 * <p>현재 NotificationService#sendNotification에는 {@code @Async}가 없으므로,
 * 이 Controller를 직접 호출하면 응답이 15초 정도 지연됩니다.
 * 비동기 처리의 필요성을 체감하기 위한 동기 호출 예제로 볼 수 있습니다.</p>
 */
@RestController
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/notify")
    public ResponseEntity<String> send(@RequestParam String message) {
        // 직접 호출이므로 sendNotification이 끝날 때까지 현재 HTTP 요청 스레드가 대기합니다.
        notificationService.sendNotification(message);
        return ResponseEntity.ok("알람 전송 요청을 완료했습니다.");
    }
}

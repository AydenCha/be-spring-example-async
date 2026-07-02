package com.codeit.bespringexampleasync.controller;

import com.codeit.bespringexampleasync.service.LoggingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * MDC 값이 비동기 스레드까지 전달되는지 확인하기 위한 테스트용 API입니다.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/logging")
public class LoggingController {
    private final LoggingService loggingService;

    /**
     * 예: GET /logging?userId=codeit
     */
    @GetMapping
    public ResponseEntity getProcess(@RequestParam String userId) {
        // userId를 MDC에 넣고, 그 상태로 @Async 로그 메서드를 호출하는 흐름을 시작합니다.
        loggingService.processRequest(userId);
        return ResponseEntity.ok().build();
    }
}

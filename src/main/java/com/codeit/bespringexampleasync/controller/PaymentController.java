package com.codeit.bespringexampleasync.controller;

import com.codeit.bespringexampleasync.service.PaymentRetryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 결제 요청을 받아 비동기 재시도 서비스로 넘기는 Controller입니다.
 *
 * <p>HTTP 요청은 Controller에서 시작되지만, 실제 결제 처리는
 * {@link PaymentRetryService#processPayment(int)}의 {@code @Async} 덕분에 별도 스레드에서 진행됩니다.</p>
 */
@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentRetryService paymentRetryService;

    /**
     * 예: POST /payments?amount=10000
     */
    @PostMapping
    public ResponseEntity postPayment(@RequestParam int amount) {
        // 비동기 메서드 호출이므로 결제 성공/실패를 기다리지 않고 즉시 200 OK 응답을 만들 수 있습니다.
        paymentRetryService.processPayment(amount);
        return ResponseEntity.ok().build();
    }
}

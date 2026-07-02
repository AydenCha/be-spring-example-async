package com.codeit.bespringexampleasync.member.event;

import com.codeit.bespringexampleasync.member.repository.MemberRepository;
import com.codeit.bespringexampleasync.service.NotificationService;
import com.codeit.bespringexampleasync.utils.EmailSender;
import jakarta.persistence.Entity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 회원 가입 이벤트를 받아 후속 작업을 수행하는 리스너 모음입니다.
 *
 * <p>회원 저장 자체와 이메일/알림/카프카 발행 같은 후속 작업을 분리하면
 * 핵심 트랜잭션은 단순하게 유지하고, 오래 걸리는 작업은 비동기로 넘길 수 있습니다.</p>
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MemberRegisteredEventListener {
    private final MemberRepository memberRepository;
    private final NotificationService notificationService;
    private final EmailSender emailSender;
    // private final KafkaTemplate<String, String> kafkaTemplate;

    /**
     * 회원 생성 트랜잭션이 성공적으로 커밋된 뒤 알림을 보내는 리스너입니다.
     *
     * <p>AFTER_COMMIT을 사용하면 DB 저장이 확정된 뒤에 후속 작업을 시작할 수 있습니다.
     * {@code @Async("cpuTaskExecutor")} 덕분에 실제 알림 작업은 요청 스레드가 아닌
     * cpuTaskExecutor의 스레드에서 실행됩니다.</p>
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Async("cpuTaskExecutor")
    public void handleMemberRegistered(MemberRegisteredEvent event) {
        // 커밋 이후에 실행되므로 새 트랜잭션/조회 관점에서 저장된 회원을 다시 읽을 수 있습니다.
        // 예제라 Optional#get()을 바로 사용하지만, 실제 코드에서는 값이 없을 때의 처리를 해 주는 편이 안전합니다.
        String name = memberRepository.findById(event.getMemberId()).get().getName();
        String message = String.format("member created: %s", name);
        notificationService.sendNotification(message);
    }

    /**
     * 회원 가입 축하 이메일을 보내는 일반 이벤트 리스너입니다.
     *
     * <p>{@code @EventListener}는 이벤트가 발행되면 호출됩니다.
     * 여기에 {@code @Async}가 함께 붙어 있어 실제 이메일 발송은 기본 Executor에서 비동기로 실행됩니다.
     * {@code @Order(1)}은 리스너 호출 순서를 지정하지만, 비동기 작업의 완료 순서까지 보장하지는 않습니다.</p>
     */
    @EventListener
    @Async
    @Order(1)
    public void handleMemberRegisteredEmailSend(MemberRegisteredEvent event) {
        try {
            // 예제에서는 필요한 값을 각각 조회합니다. 실제 코드에서는 한 번 조회한 Member를 재사용하는 편이 효율적입니다.
            String name = memberRepository.findById(event.getMemberId()).get().getName();
            String email = memberRepository.findById(event.getMemberId()).get().getEmail();
            String subject = String.format("%s님 회원가입을 축하드립니다.", name);
            String body = String.format("%s님 회원가입을 축하드립니다. %n 앞으로 우리 서비스를 잘 이용해주세요.", name);
            emailSender.sendEmail(email, subject, body);
        } catch (Exception e) {
            // void @Async 메서드에서 던진 예외는 호출자에게 직접 전달되지 않고 AsyncUncaughtExceptionHandler로 넘어갑니다.
            throw new RuntimeException("예외 전가 시작");
        }
    }

    /**
     * 이벤트 객체의 age 값이 20보다 작을 때만 실행되는 조건부 이벤트 리스너입니다.
     *
     * <p>SpEL 조건식 {@code #event.age < 20}으로 특정 이벤트만 필터링할 수 있습니다.</p>
     */
    @EventListener(condition = "#event.age < 20")
    @Async
    @Order(2)
    public void handleMemberRegisteredNotifyByAge(MemberRegisteredEvent event) {
        // 20세 미만 회원에게만 필요한 후속 처리를 분리할 수 있다는 점을 보여 줍니다.
        String name = memberRepository.findById(event.getMemberId()).get().getName();
        log.info("청소년 회원 가입 완료, 이름은: {}", name);
    }

    /**
     * Kafka 같은 메시지 브로커로 이벤트를 넘기는 구조를 보여 주기 위한 자리입니다.
     */
    @EventListener
    public void handleMemberRegisteredNotifyKafkaEvent(MemberRegisteredEvent event) {
        // 외부 시스템으로 이벤트를 발행하면 다른 서비스가 회원 가입 사실을 비동기적으로 처리할 수 있습니다.
        // kafkaTemplate.send("토픽명", event);
    }
}

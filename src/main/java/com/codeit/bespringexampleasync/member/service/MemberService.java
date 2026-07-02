package com.codeit.bespringexampleasync.member.service;

import com.codeit.bespringexampleasync.member.entity.Member;
import com.codeit.bespringexampleasync.member.event.MemberRegisteredEvent;
import com.codeit.bespringexampleasync.member.repository.MemberRepository;
import com.codeit.bespringexampleasync.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

/**
 * 회원 도메인의 비즈니스 로직을 담당하는 서비스입니다.
 *
 * <p>클래스에 {@link Transactional}이 붙어 있으므로 public 메서드는 기본적으로 트랜잭션 안에서 실행됩니다.
 * 회원 저장 후 이벤트를 발행하면, 이벤트 리스너 쪽에서 일반 {@code @EventListener}와
 * {@code @TransactionalEventListener}의 차이를 확인할 수 있습니다.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {
    private final MemberRepository memberRepository;
    // Spring의 애플리케이션 이벤트를 발행하는 객체입니다.
    // 이벤트 발행자는 리스너를 직접 호출하지 않고, "이런 일이 발생했다"고 Spring에 알려 줍니다.
    private final ApplicationEventPublisher publisher;

    public Member createMember(Member member) {
        // @Transactional 덕분에 save와 이벤트 발행은 같은 트랜잭션 경계 안에서 실행됩니다.
        Member savedMember = memberRepository.save(member);

        // 회원 가입 이벤트 발행.
        // 일반 @EventListener는 이벤트 발행 시점에 반응하고,
        // @TransactionalEventListener(phase = AFTER_COMMIT)는 트랜잭션 커밋 이후에 반응합니다.
        publisher.publishEvent(new MemberRegisteredEvent(savedMember.getId(), savedMember.getAge()));

        return savedMember;
    }

    /**
     * CompletableFuture를 반환하는 {@code @Async} 예제입니다.
     *
     * <p>void 비동기 메서드와 달리, CompletableFuture를 반환하면 호출자가 future.join()/get()으로
     * 결과나 예외를 직접 확인할 수 있습니다. 아래 코드는 의도적으로 NullPointerException을 발생시켜
     * 비동기 예외가 Future에 담기는 흐름을 관찰하기 위한 예제입니다.</p>
     */
    @Async
    public CompletableFuture<String> deleteMember(UUID memberId) {
//            Thread.sleep(3000);
            // 일부러 null을 사용해 예외를 발생시키는 실습 코드입니다.
            String str = null;
            String result = str.toUpperCase();
            return CompletableFuture.completedFuture(result);
    }
}

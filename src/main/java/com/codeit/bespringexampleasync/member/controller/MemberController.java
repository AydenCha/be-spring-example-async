package com.codeit.bespringexampleasync.member.controller;

import com.codeit.bespringexampleasync.member.dto.MemberDto;
import com.codeit.bespringexampleasync.member.entity.Member;
import com.codeit.bespringexampleasync.member.service.MemberService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

/**
 * 회원 생성/삭제 요청을 받는 REST Controller입니다.
 *
 * <p>회원 생성은 트랜잭션 안에서 저장한 뒤 이벤트를 발행하고,
 * 삭제 메서드는 {@code CompletableFuture}를 통해 비동기 결과를 기다리는 예제로 사용됩니다.</p>
 */
@RestController
@RequestMapping("/members")
@Slf4j
public class MemberController {
    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping
    public ResponseEntity postMember(@RequestBody MemberDto.Post body) {
        // 요청 DTO를 JPA Entity로 변환합니다.
        // 예제에서는 Controller에서 직접 변환하지만, 규모가 커지면 별도 Mapper를 두기도 합니다.
        Member member = new Member();
        member.setName(body.getName());
        member.setEmail(body.getEmail());
        member.setPassword(body.getPassword());
        member.setAge(body.getAge());

        // createMember 내부에서 DB 저장과 회원 가입 이벤트 발행이 함께 일어납니다.
        Member savedMember = memberService.createMember(member);
        return ResponseEntity.ok(savedMember);
    }

    @DeleteMapping
    public ResponseEntity deleteMember() {
            // @Async 메서드는 CompletableFuture를 즉시 반환합니다.
            // 다만 아래에서 join()을 호출하므로, 이 Controller 응답은 비동기 작업이 끝날 때까지 기다립니다.
            CompletableFuture<String> data =
                    memberService.deleteMember(UUID.randomUUID());
            // join()은 완료 결과를 꺼내고, 비동기 작업 중 예외가 발생하면 CompletionException으로 감싸서 던집니다.
            String response = data.join();
            return ResponseEntity.ok().build();
    }

}

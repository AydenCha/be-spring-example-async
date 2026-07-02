package com.codeit.bespringexampleasync.member.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

/**
 * 회원 가입이 완료되었음을 애플리케이션 내부에 알리는 이벤트 객체입니다.
 *
 * <p>이벤트에는 후속 작업에 필요한 최소 정보만 담습니다.
 * 리스너는 memberId로 DB를 다시 조회하거나, age를 조건식에 사용해 필요한 작업만 실행할 수 있습니다.</p>
 */
@AllArgsConstructor
@Getter
public class MemberRegisteredEvent {
    // 새로 생성된 회원의 식별자입니다. 리스너가 회원 정보를 다시 조회할 때 사용합니다.
    private UUID memberId;
    // 조건부 이벤트 리스너에서 20세 미만 여부를 판단하기 위해 함께 전달합니다.
    private int age;
}

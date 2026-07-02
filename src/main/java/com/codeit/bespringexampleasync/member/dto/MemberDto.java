package com.codeit.bespringexampleasync.member.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * 회원 API에서 사용하는 DTO(Data Transfer Object)를 모아 둔 클래스입니다.
 *
 * <p>DTO는 HTTP 요청/응답에 필요한 데이터 모양을 표현합니다.
 * JPA Entity를 그대로 외부에 노출하지 않고 DTO를 두면 API 계약과 DB 모델을 분리하기 쉽습니다.</p>
 */
public class MemberDto {
    /**
     * 회원 생성 요청 본문에 들어오는 값입니다.
     */
    @Getter
    @Setter
    @NoArgsConstructor
    public static class Post {
       // 요청 JSON의 name 필드와 매핑됩니다.
       private String name;
       // 요청 JSON의 email 필드와 매핑됩니다.
       private String email;
       // 요청 JSON의 password 필드와 매핑됩니다.
       private String password;
       // 요청 JSON의 age 필드와 매핑됩니다.
       private int age;
    }

    /**
     * 회원 응답으로 내려줄 수 있는 값입니다.
     *
     * <p>비밀번호처럼 외부에 노출하면 안 되는 값은 응답 DTO에 포함하지 않습니다.</p>
     */
    @Getter
    @Setter
    @NoArgsConstructor
    public static class Response {
        private UUID id;
        private String name;
        private String email;
    }
}

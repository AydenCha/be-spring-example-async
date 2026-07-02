package com.codeit.bespringexampleasync.member.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * 데이터베이스의 회원 테이블과 매핑되는 JPA Entity입니다.
 *
 * <p>{@link Entity}가 붙은 클래스는 JPA가 관리 대상 엔티티로 인식합니다.
 * 이 객체를 Repository에 저장하면 필드 값이 테이블의 컬럼으로 매핑됩니다.</p>
 */
@Entity
@NoArgsConstructor
@Getter
@Setter
public class Member {
    // 기본 키입니다. GenerationType.UUID를 사용해 UUID 값을 자동 생성합니다.
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // nullable = false는 DB 컬럼에 NOT NULL 제약을 걸겠다는 뜻입니다.
    @Column(nullable = false)
    private String name;

    // unique = true는 같은 이메일을 가진 회원이 중복 저장되지 않도록 DB 유니크 제약을 둡니다.
    @Column(nullable = false, unique = true)
    private String email;

    // 예제 단순화를 위해 문자열로 저장하지만, 실제 서비스에서는 반드시 해시 처리한 비밀번호를 저장해야 합니다.
    @Column(nullable = false)
    private String password;

    // 이벤트 조건 분기에 사용할 나이 정보입니다.
    @Column(nullable = false)
    private int age;
}

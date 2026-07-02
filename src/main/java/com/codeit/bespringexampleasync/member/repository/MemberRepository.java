package com.codeit.bespringexampleasync.member.repository;

import com.codeit.bespringexampleasync.member.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Member Entity에 대한 기본 CRUD를 제공하는 Spring Data JPA Repository입니다.
 *
 * <p>{@link JpaRepository}를 상속하면 save, findById, findAll, deleteById 같은 메서드가
 * 구현 없이 자동으로 제공됩니다. 두 번째 제네릭 타입 {@link UUID}는 Member의 ID 타입입니다.</p>
 */
public interface MemberRepository extends JpaRepository<Member, UUID> {
}

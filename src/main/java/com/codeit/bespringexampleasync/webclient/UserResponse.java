package com.codeit.bespringexampleasync.webclient;

/**
 * WebClient가 받은 사용자 JSON 응답을 매핑할 record DTO입니다.
 *
 * <p>record는 불변 데이터 운반 객체를 간단히 만들 수 있는 Java 문법입니다.
 * {@code id}, {@code name}, {@code email} 필드와 생성자, getter 역할의 접근자가 자동 생성됩니다.</p>
 */
record UserResponse(String id, String name, String email) {}

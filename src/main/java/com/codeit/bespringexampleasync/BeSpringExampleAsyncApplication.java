package com.codeit.bespringexampleasync;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot 애플리케이션의 시작점입니다.
 *
 * <p>{@link SpringBootApplication}은 컴포넌트 스캔, 자동 설정, 설정 클래스 등록을
 * 한 번에 켜는 메타 애너테이션입니다. 이 클래스가 있는 패키지
 * {@code com.codeit.bespringexampleasync} 하위의 Controller, Service, Configuration 등이
 * 자동으로 Bean으로 등록됩니다.</p>
 */
@SpringBootApplication
public class BeSpringExampleAsyncApplication {

    public static void main(String[] args) {
        // 내장 톰캣을 띄우고 Spring ApplicationContext를 생성합니다.
        SpringApplication.run(BeSpringExampleAsyncApplication.class, args);
    }

}

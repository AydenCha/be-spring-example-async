package com.codeit.bespringexampleasync.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * WebClient를 공통 설정으로 만들어 Spring Bean으로 등록합니다.
 *
 * <p>WebClient는 Spring WebFlux에서 제공하는 HTTP 클라이언트입니다.
 * 비동기/논블로킹 방식으로 응답을 다룰 수 있고, 이 예제에서는 외부 API 요청 모양을
 * 연습하기 위해 기본 URL과 기본 헤더를 한 곳에 모아 둡니다.</p>
 */
@Configuration
public class WebClientConfiguration {

    /**
     * 애플리케이션 어디서든 주입받아 재사용할 WebClient Bean입니다.
     *
     * <p>Builder는 Spring Boot가 자동 구성해 주며, 여기서 지정한 기본값은
     * 이 WebClient로 보내는 모든 요청에 공통 적용됩니다.</p>
     */
    @Bean
    public WebClient webClient(WebClient.Builder builder) {
        return builder
                // 상대 경로("/users/1")로 요청하면 이 주소를 기준으로 URI가 만들어집니다.
                .baseUrl("http://localhost:8080")
                // 요청 본문이 JSON이라는 기본 Content-Type 헤더입니다.
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                // 서버에게 JSON 응답을 기대한다는 Accept 헤더입니다.
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}

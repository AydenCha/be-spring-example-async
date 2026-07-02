package com.codeit.bespringexampleasync.webclient;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriBuilder;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.Map;

/**
 * WebClient로 HTTP 요청을 구성하고 실행하는 방법을 보여 주는 서비스입니다.
 *
 * <p>WebClient는 요청을 "구성"하는 단계와 실제로 "실행"하는 단계가 나뉩니다.
 * {@code retrieve()}, {@code exchangeToMono()}, {@code block()}, 구독 같은 실행 트리거가 있어야
 * 실제 네트워크 요청이 발생합니다.</p>
 */
@Service
@RequiredArgsConstructor
public class BasicApiService {

    // WebClientConfiguration에서 Bean으로 등록한 공통 WebClient입니다.
    // baseUrl, 기본 JSON 헤더가 이미 설정된 상태로 주입됩니다.
    private final WebClient customWebClient;

    /**
     * GET /users/{id}?fields=basic&active=true
     * - path 변수와 query 파라미터를 함께 설정하는 예제입니다.
     *
     * <p>반환 타입이 RequestHeadersSpec이므로 아직 요청을 실행하지 않고,
     * "이런 GET 요청을 보낼 준비가 되었다"는 빌더 상태를 돌려줍니다.</p>
     */
    public WebClient.RequestHeadersSpec<?> getUserById(String id) {
        return customWebClient
                .get() // HTTP GET
                // 람다 안에서 UriBuilder를 사용하면 path variable과 query parameter를 안전하게 조립할 수 있습니다.
                .uri(uriBuilder -> buildUserDetailUri(uriBuilder, id))
                .header("X-Trace-Id", "TRACE-" + System.currentTimeMillis()); // 개별 요청 헤더
    }

    // UriBuilder를 사용하여 경로/쿼리를 안전하게 조립합니다.
    private URI buildUserDetailUri(UriBuilder builder, String id) {
        return builder
                .path("/users/{id}") // path 변수 자리표시자 사용
                .queryParam("fields", "basic") // ?fields=basic
                .queryParam("active", true)      // &active=true
                .build(Map.of("id", id));        // {id} 바인딩
    }

    public WebClient.RequestHeadersSpec<?> createUser(String name, String email) {
        // 요청 본문으로 보낼 DTO입니다. bodyValue에 넘기면 Jackson이 JSON으로 직렬화합니다.
        CreateUserRequest payload = new CreateUserRequest(name, email);

        return customWebClient
                .post() // HTTP POST
                .uri("/users") // baseUrl + "/users"로 최종 요청 URL이 만들어집니다.
                .contentType(MediaType.APPLICATION_JSON) // 이 요청의 본문 타입 지정
                .bodyValue(payload) // Jackson으로 JSON 직렬화
                // 요청마다 필요한 헤더는 여기처럼 개별로 추가할 수 있습니다.
                .header("X-Request-Source", "console");
    }

    /**
     * POST /users 요청 본문을 표현하는 내부 DTO입니다.
     */
    @Data
    @AllArgsConstructor
    static class CreateUserRequest {
        private String name;
        private String email;
    }

    /**
     * GET 요청을 실행하고 JSON 응답을 UserResponse로 변환하는 예제입니다.
     *
     * <p>{@link Mono}는 "나중에 0개 또는 1개의 값이 도착할 비동기 결과"를 표현합니다.
     * 이 메서드는 Mono를 반환할 뿐이고, 호출자가 subscribe/block 하거나 WebFlux 체인에 연결해야
     * 실제 요청이 수행됩니다.</p>
     */
    public Mono<UserResponse> getUser(String userId) {
        return customWebClient
                .get() // HTTP GET 요청 생성
                .uri("/users/{id}", userId)
                .retrieve() // 응답 상태 검사 및 추출 준비
                .bodyToMono(UserResponse.class); // JSON → UserResponse 변환
    }
}

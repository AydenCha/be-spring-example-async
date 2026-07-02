//package com.codeit.bespringexampleasync.handler;
//
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.scheduling.annotation.AsyncConfigurer;
//
// 이 파일은 "람다로 간단히 AsyncUncaughtExceptionHandler를 등록하는 방법"을 보여 주는 예시입니다.
// 현재 프로젝트에서는 CustomAsyncExceptionHandler Bean과 AsyncConfiguration#getAsyncUncaughtExceptionHandler()
// 조합을 사용하고 있으므로, 중복 설정을 피하기 위해 전체 코드를 주석 처리해 두었습니다.
//
//@Configuration
//@Slf4j
//public class AsyncExceptionHandlerConfig implements AsyncConfigurer {
//    @Override
//    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
//        // void @Async 메서드에서 예외가 발생하면 Spring이 이 람다를 호출합니다.
//        return (ex, method, params) -> {
//            log.error("[Async Exception] Method: {}, message: {}", method.getName(), ex.getMessage());
//        };
//    }
//}

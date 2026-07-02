package com.codeit.bespringexampleasync.decorator;

import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;

import java.util.Map;

/**
 * 요청 스레드의 MDC 값을 비동기 작업 스레드로 복사하는 데코레이터입니다.
 *
 * <p>MDC는 로그에 userId, traceId 같은 부가 정보를 자동으로 붙일 때 자주 쓰며,
 * 내부적으로 ThreadLocal을 사용합니다. ThreadLocal 값은 스레드마다 분리되기 때문에
 * {@code @Async}로 다른 스레드에서 실행하면 기본적으로 값이 보이지 않습니다.</p>
 */
public class MdcTaskDecorator implements TaskDecorator {
    @Override
    public Runnable decorate(Runnable runnable) {

        // decorate는 작업이 Executor에 제출되는 시점에 호출됩니다.
        // 이때는 아직 요청을 처리하던 원래 스레드이므로, 현재 MDC 값을 복사해 둘 수 있습니다.
        Map<String, String> contextMap = MDC.getCopyOfContextMap();

        return () -> {
            try {
                // 실제 비동기 작업이 시작되기 직전에, 복사해 둔 MDC 값을 작업 스레드에 설정합니다.
                if(contextMap != null) {
                    MDC.setContextMap(contextMap);
                }
                runnable.run();
            } finally {
                // 스레드 풀의 스레드는 재사용됩니다. 정리하지 않으면 다음 작업 로그에 이전 요청 정보가 섞일 수 있습니다.
                MDC.clear();
            }
        };
    }
}

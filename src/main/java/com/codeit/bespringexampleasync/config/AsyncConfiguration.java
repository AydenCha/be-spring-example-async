package com.codeit.bespringexampleasync.config;

import com.codeit.bespringexampleasync.decorator.CompositeTaskDecorator;
import com.codeit.bespringexampleasync.decorator.MdcTaskDecorator;
import com.codeit.bespringexampleasync.decorator.TransactionContextTaskDecorator;
import com.codeit.bespringexampleasync.handler.CustomAsyncExceptionHandler;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 애플리케이션 전역의 비동기 실행 환경을 설정하는 클래스입니다.
 *
 * <p>{@link EnableAsync}가 있어야 Spring이 {@code @Async} 애너테이션을 인식하고,
 * 대상 메서드를 별도 스레드에서 실행하도록 프록시를 만들어 줍니다.
 * {@link AsyncConfigurer}를 구현하면 기본 Executor와 비동기 예외 처리기를 직접 지정할 수 있습니다.</p>
 */
@Configuration
@EnableAsync
public class AsyncConfiguration implements AsyncConfigurer {
    // Micrometer가 제공하는 메트릭 저장소입니다. 아래 Gauge 등록에 사용합니다.
    private final MeterRegistry meterRegistry;
    // void를 반환하는 @Async 메서드에서 밖으로 던져진 예외를 처리할 핸들러입니다.
    private final CustomAsyncExceptionHandler exceptionHandler;

    public AsyncConfiguration(MeterRegistry meterRegistry, CustomAsyncExceptionHandler exceptionHandler) {
        this.meterRegistry = meterRegistry;
        this.exceptionHandler = exceptionHandler;
    }

    /**
     * CPU를 주로 사용하는 작업에 배정할 스레드 풀입니다.
     *
     * <p>메서드에 {@code @Async("cpuTaskExecutor")}처럼 Bean 이름을 지정하면
     * 이 Executor가 사용됩니다. 이름을 생략한 {@code @Async}는 아래
     * {@link #getAsyncExecutor()}가 반환하는 기본 Executor를 사용합니다.</p>
     */
    @Bean(name = "cpuTaskExecutor")
    public TaskExecutor cpuTaskExecutor() {
        // Spring이 제공하는 ThreadPoolTaskExecutor는 java.util.concurrent.ThreadPoolExecutor를
        // Spring Bean으로 쉽게 설정할 수 있게 감싼 클래스입니다.
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 기본 스레드 개수입니다. 작업이 들어오면 우선 corePoolSize만큼 스레드를 유지합니다.
        executor.setCorePoolSize(4);
        // 큐가 가득 찼을 때 최대 maxPoolSize까지 스레드를 늘려 동시에 처리합니다.
        executor.setMaxPoolSize(8);
        // 모든 core 스레드가 바쁠 때 새 작업이 잠시 대기하는 큐의 용량입니다.
        executor.setQueueCapacity(50);
        // core 개수를 초과해 만들어진 스레드가 놀고 있을 때 유지되는 시간(초)입니다.
        executor.setKeepAliveSeconds(60);
        // 로그에서 어떤 Executor가 실행했는지 구분하기 쉽도록 스레드 이름 접두어를 붙입니다.
        executor.setThreadNamePrefix("cpuExecutor-");
        // 큐도 가득 차고 스레드도 max까지 늘어난 상황에서 새 작업이 들어오면,
        // 요청한 스레드가 직접 실행합니다. 예외로 버리는 대신 호출자에게 부하를 되돌리는 전략입니다.
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 비동기 스레드는 원래 요청 스레드와 다르므로 ThreadLocal 기반 값이 자동으로 넘어가지 않습니다.
        // TaskDecorator를 통해 MDC, 트랜잭션 리소스 같은 컨텍스트를 작업 실행 전후에 복사/정리합니다.
        executor.setTaskDecorator(new CompositeTaskDecorator(
                List.of(new MdcTaskDecorator(), new TransactionContextTaskDecorator())
        ));

        // active.count: 현재 실제로 작업을 수행 중인 스레드 수입니다.
        Gauge.builder("custom.executor.active.count", executor, ThreadPoolTaskExecutor::getActiveCount)
                .description("현재 활성된 스레드 수")
                .register(meterRegistry);

        // queue.size: 아직 실행되지 못하고 대기열에 쌓여 있는 작업 수입니다.
        Gauge.builder("custom.executor.queue.size", executor, ThreadPoolTaskExecutor::getQueueSize)
                .description("작업 대기열(큐)에 대기중인 task 수")
                .register(meterRegistry);

        // pool.size: 현재 생성되어 있는 전체 스레드 수입니다. active.count와는 다를 수 있습니다.
        Gauge.builder("custom.executor.pool.size", executor, ThreadPoolTaskExecutor::getPoolSize)
                .description("현재 스레드 풀 크기")
                .register(meterRegistry);

        // @Bean으로 등록된 ThreadPoolTaskExecutor는 Spring Bean 생명주기에서 초기화됩니다.
        return executor;
    }

    /**
     * 외부 API 호출, 파일 처리처럼 대기 시간이 긴 I/O 작업에 사용할 스레드 풀입니다.
     *
     * <p>CPU 작업보다 큐를 크게 잡아 대기 중인 요청을 더 많이 받을 수 있게 했습니다.
     * 실제 서비스에서는 작업 성격과 서버 리소스에 맞춰 수치를 조정해야 합니다.</p>
     */
    @Bean(name = "ioTaskExecutor")
    public TaskExecutor ioTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 기본 스레드 개수
        executor.setCorePoolSize(2);
        // 동시에 실행 가능한 최대 스레드 개수
        executor.setMaxPoolSize(4);
        // I/O 작업은 대기 시간이 길 수 있어 CPU Executor보다 큐 용량을 크게 둔 예시입니다.
        executor.setQueueCapacity(100);
        // 유휴 스레드 유지 시간(초)
        executor.setKeepAliveSeconds(160);
        // 스레드 이름 접두어 설정
        executor.setThreadNamePrefix("ioExecutor-");
        // 작업 거부 정책 추가 설정
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 명시적으로 초기화합니다. @Bean 생명주기에서도 초기화되지만 예제로 호출해 둔 형태입니다.
        executor.initialize();
        return executor;
    }

    /**
     * void를 반환하는 {@code @Async} 메서드는 호출자에게 예외를 전달할 Future가 없습니다.
     * 이 메서드가 반환하는 핸들러가 그런 예외를 로그로 남기는 역할을 합니다.
     */
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return exceptionHandler;
    }

    /**
     * Executor 이름을 지정하지 않은 {@code @Async} 메서드가 사용할 기본 Executor입니다.
     */
    @Override
    public Executor getAsyncExecutor() {
        return cpuTaskExecutor();
    }
}

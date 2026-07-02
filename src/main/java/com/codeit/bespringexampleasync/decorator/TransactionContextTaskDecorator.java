package com.codeit.bespringexampleasync.decorator;

import org.apache.logging.log4j.ThreadContext;
import org.springframework.core.task.TaskDecorator;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.HashMap;
import java.util.Map;

/**
 * 현재 스레드에 묶여 있는 트랜잭션 리소스를 비동기 작업 스레드에도 바인딩하는 예제입니다.
 *
 * <p>Spring의 트랜잭션 동기화 정보 역시 ThreadLocal 기반으로 관리됩니다.
 * 그래서 다른 스레드에서 실행되는 {@code @Async} 작업은 원래 트랜잭션 컨텍스트를
 * 자동으로 공유하지 않습니다. 이 클래스는 그 구조를 학습하기 위한 데코레이터입니다.</p>
 *
 * <p>실무에서는 트랜잭션 리소스를 다른 스레드로 직접 넘기는 방식이 위험할 수 있습니다.
 * 보통은 비동기 작업 안에서 새 트랜잭션을 열거나, 커밋 이후 이벤트를 사용하는 식으로
 * 경계를 명확히 잡습니다.</p>
 */
public class TransactionContextTaskDecorator implements TaskDecorator {

    @Override
    public Runnable decorate(Runnable runnable) {
        // 기존 스레드에서 트랜잭션에 바인딩된 리소스를 복사합니다.
        // 예를 들어 현재 트랜잭션이 사용하는 EntityManager/Connection 같은 리소스가 여기에 들어갈 수 있습니다.
        Map<Object, Object> context = new HashMap<>(TransactionSynchronizationManager.getResourceMap());
        // 현재 스레드에 실제 트랜잭션이 활성화되어 있었는지 확인하는 값입니다.
        // 이 예제에서는 흐름 확인용으로 남아 있고, 아래 로직에서 직접 사용하지는 않습니다.
        boolean wasActive = TransactionSynchronizationManager.isActualTransactionActive();

        return () -> {
            try {
                // 실행 전 선행작업: 복사해 둔 리소스를 새 비동기 스레드의 ThreadLocal에 다시 바인딩합니다.
                context.forEach((k, v) -> TransactionSynchronizationManager.bindResource(k, v));
                runnable.run();
            } finally {
                // 작업이 끝나면 반드시 해제해야 합니다. 스레드 풀 스레드는 재사용되므로 정리가 중요합니다.
                context.keySet().forEach(k -> TransactionSynchronizationManager.unbindResource(k));
            }
        };
    }
}

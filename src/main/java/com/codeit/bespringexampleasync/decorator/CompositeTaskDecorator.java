package com.codeit.bespringexampleasync.decorator;

import org.springframework.core.task.TaskDecorator;

import java.util.List;

/**
 * 여러 TaskDecorator를 하나처럼 묶어 주는 데코레이터입니다.
 *
 * <p>ThreadPoolTaskExecutor에는 TaskDecorator를 하나만 지정할 수 있습니다.
 * MDC 전파, 트랜잭션 컨텍스트 전파처럼 여러 전처리/후처리가 필요할 때
 * 이 클래스가 순서대로 감싸서 하나의 Runnable로 만들어 줍니다.</p>
 */
public class CompositeTaskDecorator implements TaskDecorator {
    // 적용할 데코레이터 목록입니다. AsyncConfiguration에서 순서를 정합니다.
    private final List<TaskDecorator> taskDecorators;

    public CompositeTaskDecorator(List<TaskDecorator> taskDecorators) {
        this.taskDecorators = taskDecorators;
    }

    @Override
    public Runnable decorate(Runnable runnable) {
        // 뒤에서 앞으로 감싸면 List.of(A, B)일 때 최종 실행 흐름은 A -> B -> 실제 작업 -> B 정리 -> A 정리가 됩니다.
        // 즉, 목록의 앞에 있는 데코레이터가 가장 바깥쪽 래퍼가 됩니다.
        for(int i = taskDecorators.size() - 1; i >= 0; i--) {
            runnable = taskDecorators.get(i).decorate(runnable);
        }
        return runnable;
    }
}

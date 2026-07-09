package com.example.freshmarket.common.entity;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

class BaseEntityPerformanceTest {

    private static final int WARMUP_ITERATIONS = 200_000;
    private static final int MEASURE_ITERATIONS = 2_000_000;

    // Hibernate 프록시 지원(HibernateProxy instanceof 체크) 없이, 흔히 보는 방식대로만 구현한 "일반적인" 엔티티
    static class PlainEntityFixture {
        private Long id;

        Long getId() {
            return id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            PlainEntityFixture that = (PlainEntityFixture) o;
            return getId() != null && Objects.equals(getId(), that.getId());
        }

        @Override
        public int hashCode() {
            return getClass().hashCode();
        }
    }

    static class BaseEntityFixture extends BaseEntity {
    }

    @Test
    void BaseEntity의_equals_hashCode는_일반_엔티티와_비교해_성능_저하가_크지_않다() {
        BaseEntityFixture baseA = withId(1L);
        BaseEntityFixture baseB = withId(1L);
        PlainEntityFixture plainA = withPlainId(1L);
        PlainEntityFixture plainB = withPlainId(1L);

        // 워밍업으로 JIT 컴파일을 유도해 측정 노이즈를 줄인다
        exerciseBase(baseA, baseB, WARMUP_ITERATIONS);
        exercisePlain(plainA, plainB, WARMUP_ITERATIONS);

        long baseNanos = exerciseBase(baseA, baseB, MEASURE_ITERATIONS);
        long plainNanos = exercisePlain(plainA, plainB, MEASURE_ITERATIONS);
        double ratio = (double) baseNanos / plainNanos;

        System.out.printf(
                "BaseEntity: %d ns (%d회), Plain: %d ns (%d회), ratio: %.2fx%n",
                baseNanos, MEASURE_ITERATIONS, plainNanos, MEASURE_ITERATIONS, ratio
        );

        // HibernateProxy를 가려내기 위한 instanceof 체크가 추가돼도, 일반 엔티티 대비
        // 몇 배씩 느려지는 수준의 회귀는 없어야 한다 (측정 노이즈를 감안해 넉넉한 배수로 검증한다).
        assertThat(ratio).isLessThan(5.0);
    }

    private static BaseEntityFixture withId(Long id) {
        BaseEntityFixture entity = new BaseEntityFixture();
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }

    private static PlainEntityFixture withPlainId(Long id) {
        PlainEntityFixture entity = new PlainEntityFixture();
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }

    private static long exerciseBase(BaseEntityFixture a, BaseEntityFixture b, int iterations) {
        long start = System.nanoTime();
        boolean equalsSink = false;
        int hashSink = 0;
        for (int i = 0; i < iterations; i++) {
            equalsSink ^= a.equals(b);
            hashSink += a.hashCode();
        }
        consume(equalsSink, hashSink);
        return System.nanoTime() - start;
    }

    private static long exercisePlain(PlainEntityFixture a, PlainEntityFixture b, int iterations) {
        long start = System.nanoTime();
        boolean equalsSink = false;
        int hashSink = 0;
        for (int i = 0; i < iterations; i++) {
            equalsSink ^= a.equals(b);
            hashSink += a.hashCode();
        }
        consume(equalsSink, hashSink);
        return System.nanoTime() - start;
    }

    // JIT이 미사용 결과라 판단해 루프 자체를 제거(dead code elimination)하지 않도록 계산 결과를 소비한다
    private static void consume(boolean equalsSink, int hashSink) {
        if (System.identityHashCode(new Object()) == 0 && equalsSink && hashSink == 0) {
            throw new IllegalStateException("unreachable");
        }
    }
}

package com.example.freshmarket.common.entity;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class BaseEntityTest {

    static class Fixture extends BaseEntity {
    }

    static class OtherFixture extends BaseEntity {
    }

    private static Fixture withId(Long id) {
        Fixture entity = new Fixture();
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }

    @Test
    void 자기_자신과는_같다() {
        Fixture entity = withId(1L);

        assertThat(entity).isEqualTo(entity);
    }

    @Test
    void null과_비교하면_다르다() {
        Fixture entity = withId(1L);

        assertThat(entity).isNotEqualTo(null);
    }

    @Test
    void 저장되지_않아_id가_없는_서로_다른_인스턴스는_같지_않다() {
        Fixture entity1 = new Fixture();
        Fixture entity2 = new Fixture();

        assertThat(entity1).isNotEqualTo(entity2);
    }

    @Test
    void 같은_id를_가진_같은_타입의_서로_다른_인스턴스는_같다() {
        // 같은 DB row를 가리키는 서로 다른 Java 객체를 시뮬레이션한다.
        Fixture entity1 = withId(1L);
        Fixture entity2 = withId(1L);

        assertThat(entity1).isEqualTo(entity2);
    }

    @Test
    void id가_다르면_같지_않다() {
        Fixture entity1 = withId(1L);
        Fixture entity2 = withId(2L);

        assertThat(entity1).isNotEqualTo(entity2);
    }

    @Test
    void id가_같아도_실제_타입이_다르면_같지_않다() {
        Fixture entity1 = withId(1L);
        OtherFixture entity2 = new OtherFixture();
        ReflectionTestUtils.setField(entity2, "id", 1L);

        assertThat(entity1).isNotEqualTo(entity2);
    }

    @Test
    void 같은_객체의_hashCode는_항상_같다() {
        Fixture entity = withId(1L);

        assertThat(entity.hashCode()).isEqualTo(entity.hashCode());
    }

    @Test
    void 영속화로_id가_null에서_값으로_바뀌어도_hashCode는_변하지_않는다() {
        // hashCode가 id 기반이면 저장 전 Set/Map에 넣은 엔티티가
        // 저장 후 해시가 바뀌어 버킷을 잃어버리므로, 이를 방지하는지 검증한다.
        Fixture entity = new Fixture();
        int hashBeforeSave = entity.hashCode();

        ReflectionTestUtils.setField(entity, "id", 1L);
        int hashAfterSave = entity.hashCode();

        assertThat(hashAfterSave).isEqualTo(hashBeforeSave);
    }
}

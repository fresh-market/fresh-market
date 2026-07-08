package com.example.freshmarket.common.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Table;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

// FreshMarketApplication의 @EntityScan이 modules 패키지로 범위를 좁혀놨기 때문에,
// 이 테스트만의 로컬 @Entity 픽스처(BaseEntityFixture)를 스캔하려면 별도로 명시해야 한다.
@DataJpaTest
@EntityScan(basePackages = {
        "com.example.freshmarket.common.entity",
        "com.example.freshmarket.modules"
})
@TestPropertySource(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class BaseEntityIntegrationTest {

    @Entity
    @Table(name = "base_entity_fixture")
    static class BaseEntityFixture extends BaseEntity {
    }

    @Autowired
    private EntityManager entityManager;

    @Test
    void 같은_DB_row를_가리키는_서로_다른_자바_객체는_같은_엔티티로_취급된다() {
        BaseEntityFixture saved = new BaseEntityFixture();
        entityManager.persist(saved);
        entityManager.flush();
        Long id = saved.getId();
        entityManager.detach(saved);

        BaseEntityFixture found1 = entityManager.find(BaseEntityFixture.class, id);
        entityManager.detach(found1);
        BaseEntityFixture found2 = entityManager.find(BaseEntityFixture.class, id);

        assertThat(found1).isNotSameAs(found2);
        assertThat(found1).isEqualTo(found2);
    }

    @Test
    void 서로_다른_row로_저장된_엔티티는_같지_않다() {
        BaseEntityFixture entity1 = new BaseEntityFixture();
        BaseEntityFixture entity2 = new BaseEntityFixture();

        entityManager.persist(entity1);
        entityManager.persist(entity2);
        entityManager.flush();

        assertThat(entity1).isNotEqualTo(entity2);
    }

    @Test
    void 초기화되지_않은_Hibernate_프록시와_비교해도_같은_row면_같다() {
        BaseEntityFixture saved = new BaseEntityFixture();
        entityManager.persist(saved);
        entityManager.flush();
        Long id = saved.getId();
        entityManager.clear();

        BaseEntityFixture proxy = entityManager.getReference(BaseEntityFixture.class, id);
        assertThat(Hibernate.isInitialized(proxy)).isFalse();
        assertThat(proxy.getClass()).isNotEqualTo(BaseEntityFixture.class);
        entityManager.detach(proxy);

        BaseEntityFixture loaded = entityManager.find(BaseEntityFixture.class, id);

        assertThat(proxy).isNotSameAs(loaded);
        assertThat(loaded).isEqualTo(proxy);
        assertThat(Hibernate.isInitialized(proxy)).isFalse();
    }
}

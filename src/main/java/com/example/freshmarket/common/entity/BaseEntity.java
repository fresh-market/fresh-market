package com.example.freshmarket.common.entity;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.hibernate.proxy.HibernateProxy;

import java.util.Objects;

@Getter
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        // Hibernate 프록시(지연 로딩된 연관관계)의 런타임 클래스는 실제 엔티티 클래스가 아니라
        // 동적으로 생성된 서브클래스이므로, getClass()로 바로 비교하면 같은 row라도 다르다고 판정된다.
        // getHibernateLazyInitializer().getPersistentClass()는 프록시 생성 시점에 저장된 메타데이터만
        // 읽을 뿐 초기화(DB 조회)를 유발하지 않으므로 안전하게 실제 영속 클래스로 풀어서 비교할 수 있다.
        if (effectiveClass(this) != effectiveClass(o)) return false;
        BaseEntity that = (BaseEntity) o;
        // 필드를 직접 비교하면 Hibernate 프록시에서 초기화되지 않은 값을 볼 수 있으므로 항상 getter를 통해 비교한다.
        // id가 없는(영속화 전) 엔티티는 동일성을 판단할 기준이 없으므로 항상 다른 것으로 취급한다.
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    // id는 영속화 시점에 null -> 생성된 PK로 바뀐다. hashCode를 id 기반으로 두면
    // 저장 전 Set/Map에 넣은 엔티티가 저장 후 해시가 바뀌어 버킷을 잃어버린다.
    // 그래서 절대 바뀌지 않는 클래스 기준 고정값을 쓴다(분산이 나빠지는 대신 버킷 유실을 막는다).
    // 프록시와 실제 엔티티가 같다고 판정되는 이상, 둘의 hashCode도 같아야 하므로 여기도 effectiveClass로 통일한다.
    @Override
    public int hashCode() {
        return effectiveClass(this).hashCode();
    }

    private static Class<?> effectiveClass(Object o) {
        if (o instanceof HibernateProxy proxy) {
            return proxy.getHibernateLazyInitializer().getPersistentClass();
        }
        return o.getClass();
    }
}

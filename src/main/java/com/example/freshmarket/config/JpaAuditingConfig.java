package com.example.freshmarket.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

// BaseEntity의 @CreatedDate(및 향후 @LastModifiedDate)가 실제로 채워지려면
// AuditingEntityListener를 동작시키는 @EnableJpaAuditing이 어딘가엔 있어야 함.
// 지금까지 이게 없어서 created_at이 항상 null로 insert되다가 NOT NULL 제약에 걸렸음.
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}

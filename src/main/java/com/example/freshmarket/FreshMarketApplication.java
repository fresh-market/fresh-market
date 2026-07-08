package com.example.freshmarket;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;

// modules 패키지로 스캔 범위를 명시하지 않으면, 테스트 클래스패스에 함께 존재하는
// 테스트 전용 @Entity 픽스처(예: common.entity의 테스트 픽스처)까지 엔티티로 스캔되어
// 실제 마이그레이션 스키마에는 없는 테이블을 요구하며 @SpringBootTest 컨텍스트 로딩이 깨질 수 있다.
@EntityScan(basePackages = "com.example.freshmarket.modules")
@SpringBootApplication
public class FreshMarketApplication {

    public static void main(String[] args) {
        SpringApplication.run(FreshMarketApplication.class, args);
    }

}

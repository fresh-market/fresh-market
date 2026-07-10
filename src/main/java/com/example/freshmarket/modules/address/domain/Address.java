package com.example.freshmarket.modules.address.domain;

import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// Todo: 회원 배송지 담당 팀원의 실제 엔티티가 아직 없어 order F11 개발을 위해 만든 버전입니다.
// 담당 팀원 엔티티가 나오면 이 파일과 합치거나 교체해주세요. (V1__init_schema.sql address 테이블 기준)
@Entity
@Table(name = "address")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AttributeOverride(name = "id", column = @Column(name = "address_id"))
public class Address extends BaseMutableTimeEntity {

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Column(nullable = false, length = 50)
    private String recipient;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(nullable = false, length = 10)
    private String zipcode;

    @Column(name = "road_address", nullable = false, length = 255)
    private String roadAddress;

    @Column(name = "detail_address", length = 255)
    private String detailAddress;

    @Column(name = "is_default", nullable = false)
    private boolean isDefault = false;

    @Builder
    private Address(Long memberId, String recipient, String phone, String zipcode,
                     String roadAddress, String detailAddress, boolean isDefault) {
        this.memberId = memberId;
        this.recipient = recipient;
        this.phone = phone;
        this.zipcode = zipcode;
        this.roadAddress = roadAddress;
        this.detailAddress = detailAddress;
        this.isDefault = isDefault;
    }
}

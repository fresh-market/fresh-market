package com.example.freshmarket.address.repository;

import com.example.freshmarket.address.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Todo: 회원 배송지 담당 팀원 개발 위해 order F11 개발용으로 임시 생성: merge할때 실제 코드로 합치시면 됩니다.
public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findAllByMemberId(Long memberId);
}

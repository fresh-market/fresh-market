package com.example.freshmarket.product.repository;

import com.example.freshmarket.product.Product;
import org.springframework.data.jpa.repository.JpaRepository;

// Todo: 상품팀 개발 위해 order F11 개발용으로 임시 생성: merge할때 상품팀 코드로 합치시면 됩니다.
public interface ProductRepository extends JpaRepository<Product, Long> {
}

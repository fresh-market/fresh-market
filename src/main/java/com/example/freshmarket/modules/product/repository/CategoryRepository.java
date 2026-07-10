package com.example.freshmarket.modules.product.repository;

import com.example.freshmarket.modules.product.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
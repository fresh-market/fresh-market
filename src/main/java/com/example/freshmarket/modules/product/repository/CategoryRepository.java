package com.example.freshmarket.modules.product.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.freshmarket.modules.product.domain.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    Long findIdByName(String name);
}

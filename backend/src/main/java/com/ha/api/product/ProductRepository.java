package com.ha.api.product;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findAllByActiveTrueOrderByIdAsc();
    List<Product> findAllByActiveTrueAndCategoryIgnoreCaseOrderByIdAsc(String category);
    List<Product> findDistinctCategoriesByActiveTrue();
}
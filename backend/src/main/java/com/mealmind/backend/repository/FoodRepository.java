package com.mealmind.backend.repository;

import com.mealmind.backend.entity.Food;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodRepository extends JpaRepository<Food, Long> {

    List<Food> findAllByOrderByNameAsc();

    List<Food> findByNameContainingIgnoreCaseOrderByNameAsc(String query);
}

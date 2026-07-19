package com.example.repository;

import com.example.entity.FoodEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodJpaRepository extends JpaRepository<FoodEntity, String> {

  List<FoodEntity> findAllByOrderByTypeAsc();

  List<FoodEntity> findByTypeContainingIgnoreCaseOrNameContainingIgnoreCaseOrderByTypeAsc(
      String typeKeyword,
      String nameKeyword
  );
}

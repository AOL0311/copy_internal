package com.example.dao;

import com.example.bean.FoodResponse;
import com.example.entity.FoodEntity;
import com.example.repository.FoodJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class FoodDaoImpl implements FoodDao {

  private final FoodJpaRepository foodJpaRepository;

  public FoodDaoImpl(FoodJpaRepository foodJpaRepository) {
    this.foodJpaRepository = foodJpaRepository;
  }

  @Override
  public FoodResponse findByFoodType(String foodType) {
    return foodJpaRepository.findById(foodType)
        .map(this::toResponse)
        .orElse(null);
  }

  @Override
  public List<FoodResponse> findAll() {
    return foodJpaRepository.findAllByOrderByTypeAsc()
        .stream()
        .map(this::toResponse)
        .toList();
  }

  @Override
  public List<FoodResponse> search(String keyword) {
    String text = keyword == null ? "" : keyword.trim();
    return foodJpaRepository
        .findByTypeContainingIgnoreCaseOrNameContainingIgnoreCaseOrderByTypeAsc(text, text)
        .stream()
        .map(this::toResponse)
        .toList();
  }

  @Override
  public int upsert(String foodType, String name, Integer price) {
    FoodEntity entity = foodJpaRepository.findById(foodType)
        .orElse(new FoodEntity(foodType, null, null));
    entity.setName(name);
    entity.setPrice(price);
    foodJpaRepository.save(entity);
    return 1;
  }

  @Override
  public int delete(String foodType) {
    if (!foodJpaRepository.existsById(foodType)) {
      return 0;
    }
    foodJpaRepository.deleteById(foodType);
    return 1;
  }

  private FoodResponse toResponse(FoodEntity entity) {
    return new FoodResponse(entity.getType(), entity.getName(), entity.getPrice());
  }
}

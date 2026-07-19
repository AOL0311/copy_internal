package com.example.service;

import com.example.bean.FoodRequest;
import com.example.bean.FoodResponse;
import com.example.cache.Cacheable;
import com.example.dao.FoodDao;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FoodServiceImpl implements FoodService {

  private final FoodDao foodDao;

  public FoodServiceImpl(FoodDao foodDao) {
    this.foodDao = foodDao;
  }

  @Override
  public String saveOrUpdate(String foodType, FoodRequest request) {
    if (foodType == null || foodType.isBlank() || request == null) {
      return "invalid";
    }

    FoodResponse existing = foodDao.findByFoodType(foodType);
    int result = foodDao.upsert(foodType, request.getName(), request.getPrice());

    if (result > 0) {
      return existing == null ? "inserted" : "updated";
    }
    return "failed";
  }

  @Override
  public boolean delete(String foodType) {
    if (foodType == null || foodType.isBlank()) {
      return false;
    }
    return foodDao.delete(foodType) > 0;
  }

  @Override
  @Cacheable("food-query-one")
  public FoodResponse queryOne(String foodType) {
    if (foodType == null || foodType.isBlank()) {
      return null;
    }
    return foodDao.findByFoodType(foodType);
  }

  @Override
  @Cacheable("food-query-all")
  public List<FoodResponse> queryAll() {
    return foodDao.findAll();
  }

  @Override
  @Cacheable("food-query-search")
  public List<FoodResponse> search(String keyword) {
    return foodDao.search(keyword);
  }
}


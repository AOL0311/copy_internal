package com.example.service;

import com.example.bean.FoodRequest;
import com.example.bean.FoodResponse;
import com.example.dao.FoodDao;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FoodServiceImpl implements FoodService {

  private final FoodDao foodDao;

  public FoodServiceImpl(FoodDao foodDao) {
    this.foodDao = foodDao;
  }

  @Override
  @Caching(evict = {
      @CacheEvict(value = "foodAll", allEntries = true, condition = "#result == 'inserted' || #result == 'updated'"),
      @CacheEvict(value = "foodOne", allEntries = true, condition = "#result == 'inserted' || #result == 'updated'"),
      @CacheEvict(value = "foodSearch", allEntries = true, condition = "#result == 'inserted' || #result == 'updated'")
  })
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
  @Caching(evict = {
      @CacheEvict(value = "foodAll", allEntries = true, condition = "#result"),
      @CacheEvict(value = "foodOne", allEntries = true, condition = "#result"),
      @CacheEvict(value = "foodSearch", allEntries = true, condition = "#result")
  })
  public boolean delete(String foodType) {
    if (foodType == null || foodType.isBlank()) {
      return false;
    }
    return foodDao.delete(foodType) > 0;
  }

  @Override
  @Cacheable(value = "foodOne", key = "#foodType", unless = "#result == null")
  public FoodResponse queryOne(String foodType) {
    if (foodType == null || foodType.isBlank()) {
      return null;
    }
    return foodDao.findByFoodType(foodType);
  }

  @Override
  @Cacheable(value = "foodAll")
  public List<FoodResponse> queryAll() {
    return foodDao.findAll();
  }

  @Override
  @Cacheable(value = "foodSearch", key = "#keyword == null ? '' : #keyword.trim().toLowerCase()")
  public List<FoodResponse> search(String keyword) {
    return foodDao.search(keyword);
  }
}


package com.example.dao;

import com.example.bean.FoodResponse;

import java.util.List;

public interface FoodDao {
  FoodResponse findByFoodType(String foodType);

  List<FoodResponse> findAll();

  List<FoodResponse> search(String keyword);

  int upsert(String foodType, String name, Integer price);

  int delete(String foodType);
}


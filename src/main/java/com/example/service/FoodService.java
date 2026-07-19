package com.example.service;

import com.example.bean.FoodRequest;
import com.example.bean.FoodResponse;

import java.util.List;

public interface FoodService {
  String saveOrUpdate(String foodType, FoodRequest request);

  boolean delete(String foodType);

  FoodResponse queryOne(String foodType);

  List<FoodResponse> queryAll();

  List<FoodResponse> search(String keyword);
}

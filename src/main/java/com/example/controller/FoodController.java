package com.example.controller;

import com.example.bean.ApiResponse;
import com.example.bean.FoodRequest;
import com.example.bean.FoodResponse;
import com.example.service.FoodService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class FoodController {

  private final FoodService foodService;

  public FoodController(FoodService foodService) {
    this.foodService = foodService;
  }

  @GetMapping("/health")
  public ResponseEntity<String> health(){
    return ResponseEntity.ok("正常");
  }

  @PostMapping(
      value = "/foodType/{foodType}",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  public ApiResponse<String> upsert(@PathVariable String foodType, @RequestBody FoodRequest request) {
    String result = foodService.saveOrUpdate(foodType, request);
    return new ApiResponse<>(true, result, result);
  }

  @DeleteMapping(value = "/foodType/{foodType}", produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResponse<String> delete(@PathVariable String foodType) {
    boolean deleted = foodService.delete(foodType);
    return new ApiResponse<>(deleted, deleted ? "deleted" : "not_found", String.valueOf(deleted));
  }

  @GetMapping(value = "/foodType", produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResponse<Object> queryAll() {
    return new ApiResponse<>(true, "ok", foodService.queryAll());
  }

  @GetMapping(value = "/foodType/{foodType}", produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResponse<Object> queryOne(@PathVariable String foodType) {
    FoodResponse food = foodService.queryOne(foodType);
    return new ApiResponse<>(food != null, food != null ? "ok" : "not_found", food);
  }

  @GetMapping(value = "/search/{keyword}", produces = MediaType.APPLICATION_JSON_VALUE)
  public ApiResponse<Object> search(@PathVariable String keyword) {
    return new ApiResponse<>(true, "ok", foodService.search(keyword));
  }
}


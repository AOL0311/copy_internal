package com.example.bean;

public class FoodResponse {
  private String foodType;
  private String name;
  private Integer price;

  public FoodResponse() {
  }

  public FoodResponse(String foodType, String name, Integer price) {
    this.foodType = foodType;
    this.name = name;
    this.price = price;
  }

  public String getFoodType() {
    return foodType;
  }

  public void setFoodType(String foodType) {
    this.foodType = foodType;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public Integer getPrice() {
    return price;
  }

  public void setPrice(Integer price) {
    this.price = price;
  }
}


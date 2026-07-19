package com.example.bean;

public class FoodRequest {
  private String name;
  private Integer price;

  public FoodRequest() {
  }

  public FoodRequest(String name, Integer price) {
    this.name = name;
    this.price = price;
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


package com.example.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "HW_FOOD_DATA_27149")
public class FoodEntity {

  @Id
  @Column(name = "TYPE", nullable = false)
  private String type;

  @Column(name = "NAME")
  private String name;

  @Column(name = "PRICE")
  private Integer price;

  public FoodEntity() {
  }

  public FoodEntity(String type, String name, Integer price) {
    this.type = type;
    this.name = name;
    this.price = price;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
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

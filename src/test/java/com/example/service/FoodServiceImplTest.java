package com.example.service;

import com.example.bean.FoodRequest;
import com.example.bean.FoodResponse;
import com.example.dao.FoodDao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FoodServiceImplTest {

  @Mock
  private FoodDao foodDao;

  @InjectMocks
  private FoodServiceImpl foodService;

  @Test
  void saveOrUpdateShouldReturnInvalidWhenFoodTypeIsBlank() {
    FoodRequest request = new FoodRequest("Apple", 50);

    String result = foodService.saveOrUpdate("   ", request);

    assertEquals("invalid", result);
    verifyNoInteractions(foodDao);
  }

  @Test
  void saveOrUpdateShouldReturnInsertedWhenRecordDoesNotExist() {
    FoodRequest request = new FoodRequest("Apple", 50);
    when(foodDao.findByFoodType("fruit")).thenReturn(null);
    when(foodDao.upsert("fruit", "Apple", 50)).thenReturn(1);

    String result = foodService.saveOrUpdate("fruit", request);

    assertEquals("inserted", result);
  }

  @Test
  void saveOrUpdateShouldReturnUpdatedWhenRecordExists() {
    FoodRequest request = new FoodRequest("Banana", 40);
    when(foodDao.findByFoodType("fruit")).thenReturn(new FoodResponse("fruit", "Old", 30));
    when(foodDao.upsert("fruit", "Banana", 40)).thenReturn(1);

    String result = foodService.saveOrUpdate("fruit", request);

    assertEquals("updated", result);
  }

  @Test
  void deleteShouldReturnFalseWhenFoodTypeIsBlank() {
    boolean result = foodService.delete(" ");

    assertFalse(result);
    verifyNoInteractions(foodDao);
  }

  @Test
  void deleteShouldReturnTrueWhenDaoDeletesOneRow() {
    when(foodDao.delete("fruit")).thenReturn(1);

    boolean result = foodService.delete("fruit");

    assertTrue(result);
    verify(foodDao).delete("fruit");
  }

  @Test
  void queryOneShouldReturnNullWhenFoodTypeIsBlank() {
    FoodResponse result = foodService.queryOne(" ");

    assertNull(result);
    verifyNoInteractions(foodDao);
  }

  @Test
  void queryAllShouldReturnDaoResult() {
    List<FoodResponse> expected = List.of(
        new FoodResponse("fruit", "Apple", 50),
        new FoodResponse("drink", "Tea", 30)
    );
    when(foodDao.findAll()).thenReturn(expected);

    List<FoodResponse> actual = foodService.queryAll();

    assertEquals(2, actual.size());
    assertEquals("Apple", actual.get(0).getName());
  }

  @Test
  void searchShouldDelegateToDao() {
    List<FoodResponse> expected = List.of(new FoodResponse("fruit", "Apple", 50));
    when(foodDao.search("app")).thenReturn(expected);

    List<FoodResponse> actual = foodService.search("app");

    assertEquals(1, actual.size());
    assertEquals("fruit", actual.get(0).getFoodType());
    verify(foodDao).search("app");
  }
}

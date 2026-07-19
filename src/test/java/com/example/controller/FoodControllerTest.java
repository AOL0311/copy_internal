package com.example.controller;

import com.example.bean.FoodRequest;
import com.example.bean.FoodResponse;
import com.example.service.FoodService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FoodController.class)
class FoodControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @MockBean
  private FoodService foodService;

  @Test
  void healthShouldReturnOk() throws Exception {
    mockMvc.perform(get("/health"))
        .andExpect(status().isOk())
        .andExpect(content().string("正常"));
  }

  @Test
  void upsertShouldReturnApiResponse() throws Exception {
    FoodRequest request = new FoodRequest("Apple", 50);
    when(foodService.saveOrUpdate(eq("fruit"), any(FoodRequest.class))).thenReturn("inserted");

    mockMvc.perform(post("/foodType/fruit")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true))
        .andExpect(jsonPath("$.message").value("inserted"))
        .andExpect(jsonPath("$.data").value("inserted"));
  }

  @Test
  void deleteShouldReturnNotFoundWhenServiceReturnsFalse() throws Exception {
    when(foodService.delete("fruit")).thenReturn(false);

    mockMvc.perform(delete("/foodType/fruit"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.message").value("not_found"))
        .andExpect(jsonPath("$.data").value("false"));
  }

  @Test
  void queryAllShouldReturnList() throws Exception {
    when(foodService.queryAll()).thenReturn(List.of(new FoodResponse("fruit", "Apple", 50)));

    mockMvc.perform(get("/foodType"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true))
        .andExpect(jsonPath("$.message").value("ok"))
        .andExpect(jsonPath("$.data[0].foodType").value("fruit"));
  }

  @Test
  void queryOneShouldReturnNotFoundWhenServiceReturnsNull() throws Exception {
    when(foodService.queryOne("fruit")).thenReturn(null);

    mockMvc.perform(get("/foodType/fruit"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.message").value("not_found"))
        .andExpect(jsonPath("$.data").isEmpty());
  }

  @Test
  void searchShouldReturnList() throws Exception {
    when(foodService.search("app")).thenReturn(List.of(new FoodResponse("fruit", "Apple", 50)));

    mockMvc.perform(get("/search/app"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true))
        .andExpect(jsonPath("$.message").value("ok"))
        .andExpect(jsonPath("$.data[0].name").value("Apple"));
  }
}

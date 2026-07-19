package com.example.dao;

import com.example.bean.FoodResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;

@Repository
public class FoodDaoImpl implements FoodDao {

  private static final String SQL_FIND_ONE =
      "SELECT TYPE, NAME, PRICE FROM HW_FOOD_DATA_27149 WHERE TYPE = ?";

  private static final String SQL_FIND_ALL =
      "SELECT TYPE, NAME, PRICE FROM HW_FOOD_DATA_27149 ORDER BY TYPE";

  private static final String SQL_SEARCH =
      "SELECT TYPE, NAME, PRICE FROM HW_FOOD_DATA_27149 " +
      "WHERE UPPER(TYPE) LIKE UPPER(?) OR UPPER(NAME) LIKE UPPER(?) ORDER BY TYPE";

  private static final String SQL_UPDATE =
      "UPDATE HW_FOOD_DATA_27149 SET NAME = ?, PRICE = ? WHERE TYPE = ?";

  private static final String SQL_INSERT =
      "INSERT INTO HW_FOOD_DATA_27149 (TYPE, NAME, PRICE) VALUES (?, ?, ?)";

  private static final String SQL_DELETE =
      "DELETE FROM HW_FOOD_DATA_27149 WHERE TYPE = ?";

  private final JdbcTemplate jdbcTemplate;

  private final RowMapper<FoodResponse> foodRowMapper = (rs, rowNum) -> new FoodResponse(
      rs.getString("TYPE"),
      rs.getString("NAME"),
      rs.getObject("PRICE") == null ? null : rs.getInt("PRICE")
  );

  public FoodDaoImpl(DataSource dataSource) {
    this.jdbcTemplate = new JdbcTemplate(dataSource);
  }

  @Override
  public FoodResponse findByFoodType(String foodType) {
    List<FoodResponse> list = jdbcTemplate.query(SQL_FIND_ONE, foodRowMapper, foodType);
    if (list.isEmpty()) {
      return null;
    }
    return list.get(0);
  }

  @Override
  public List<FoodResponse> findAll() {
    return jdbcTemplate.query(SQL_FIND_ALL, foodRowMapper);
  }

  @Override
  public List<FoodResponse> search(String keyword) {
    String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
    return jdbcTemplate.query(SQL_SEARCH, foodRowMapper, like, like);
  }

  @Override
  public int upsert(String foodType, String name, Integer price) {
    int updated = jdbcTemplate.update(SQL_UPDATE, name, price, foodType);
    if (updated > 0) {
      return updated;
    }
    return jdbcTemplate.update(SQL_INSERT, foodType, name, price);
  }

  @Override
  public int delete(String foodType) {
    return jdbcTemplate.update(SQL_DELETE, foodType);
  }
}

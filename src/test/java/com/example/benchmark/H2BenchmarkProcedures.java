package com.example.benchmark;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class H2BenchmarkProcedures {

  private H2BenchmarkProcedures() {
  }

  public static Integer spGetPrice(Connection connection, String type) throws SQLException {
    try (PreparedStatement ps = connection.prepareStatement(
        "SELECT PRICE FROM BENCH_FOOD WHERE TYPE = ?"
    )) {
      ps.setString(1, type);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return rs.getInt(1);
        }
        return null;
      }
    }
  }
}

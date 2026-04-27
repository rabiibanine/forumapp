package com.rabii.forumapp.backend;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper {
  private static final String URL = "jdbc:postgresql://localhost:5432/forum_app_db";
  private static final String USER = "forum_user";
  private static final String PASSWORD = "123321";

  private Connection connect() throws SQLException {
    return DriverManager.getConnection(URL, USER, PASSWORD);
  }

  // Authenticates or registers the user and returns their database ID
  public int loginOrRegisterUser(String username, String email, String role) {
    String checkSql = "SELECT id FROM users WHERE username = ? AND email = ?";
    String insertSql = "INSERT INTO users (username, email, role) VALUES (?, ?, ?) RETURNING id";

    try (Connection conn = connect()) {
      // Check if user exists
      try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
        checkStmt.setString(1, username);
        checkStmt.setString(2, email);
        ResultSet rs = checkStmt.executeQuery();
        if (rs.next()) return rs.getInt("id");
      }

      // If not, create new user
      try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
        insertStmt.setString(1, username);
        insertStmt.setString(2, email);
        insertStmt.setString(3, role);
        ResultSet rs = insertStmt.executeQuery();
        if (rs.next()) return rs.getInt("id");
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return -1;
  }

  public void createPost(int userId, String title, String message) {
    String sql = "INSERT INTO posts (title, message, user_id) VALUES (?, ?, ?)";
    try (Connection conn = connect();
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setString(1, title);
      pstmt.setString(2, message);
      pstmt.setInt(3, userId);
      pstmt.executeUpdate();
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }

  public List<String> getAllPosts() {
    List<String> posts = new ArrayList<>();
    String sql =
        "SELECT p.title, p.message, u.username, u.role FROM posts p JOIN users u ON p.user_id ="
            + " u.id ORDER BY p.id DESC";

    try (Connection conn = connect();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {
      while (rs.next()) {
        String formattedPost =
            String.format(
                "[%s] %s: %s\n%s",
                rs.getString("role"),
                rs.getString("username"),
                rs.getString("title"),
                rs.getString("message"));
        posts.add(formattedPost);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return posts;
  }
}

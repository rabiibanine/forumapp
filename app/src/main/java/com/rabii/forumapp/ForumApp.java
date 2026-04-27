package com.rabii.forumapp;

import com.rabii.forumapp.backend.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ForumApp extends Application {

  private Stage window;
  private Scene loginScene, forumScene;
  private DatabaseHelper dbHelper = new DatabaseHelper();
  private int currentUserId = -1;

  public static void main(String[] args) {
    launch(args);
  }

  @Override
  public void start(Stage primaryStage) {
    window = primaryStage;
    window.setTitle("Minimal JavaFX Forum");

    createLoginScene();

    window.setScene(loginScene);
    window.show();
  }

  private void createLoginScene() {
    VBox layout = new VBox(10);
    layout.setPadding(new Insets(20));

    Label header = new Label("Forum Login");
    header.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

    TextField usernameInput = new TextField();
    usernameInput.setPromptText("Username");

    TextField emailInput = new TextField();
    emailInput.setPromptText("Email");

    ComboBox<String> roleDropdown = new ComboBox<>();
    roleDropdown.getItems().addAll("Student", "Professor");
    roleDropdown.setValue("Student"); // Default value

    Button loginButton = new Button("Enter Forum");
    Label errorLabel = new Label();
    errorLabel.setStyle("-fx-text-fill: red;");

    loginButton.setOnAction(
        e -> {
          String username = usernameInput.getText();
          String email = emailInput.getText();
          String role = roleDropdown.getValue();

          if (username.isEmpty() || email.isEmpty()) {
            errorLabel.setText("Please fill all fields.");
            return;
          }

          currentUserId = dbHelper.loginOrRegisterUser(username, email, role);
          if (currentUserId != -1) {
            createForumScene(); // Generate forum scene only after login
            window.setScene(forumScene);
          } else {
            errorLabel.setText("Database error occurred.");
          }
        });

    layout
        .getChildren()
        .addAll(header, usernameInput, emailInput, roleDropdown, loginButton, errorLabel);
    loginScene = new Scene(layout, 300, 250);
  }

  private void createForumScene() {
    VBox layout = new VBox(10);
    layout.setPadding(new Insets(20));

    Label header = new Label("Create a Post");
    header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

    TextField titleInput = new TextField();
    titleInput.setPromptText("Post Title");

    TextArea messageInput = new TextArea();
    messageInput.setPromptText("Type your message here...");
    messageInput.setPrefRowCount(3);

    Button postButton = new Button("Submit Post");

    Label feedHeader = new Label("Forum Feed");
    feedHeader.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

    ListView<String> postList = new ListView<>();
    refreshPosts(postList);

    postButton.setOnAction(
        e -> {
          String title = titleInput.getText();
          String message = messageInput.getText();

          if (!title.isEmpty() && !message.isEmpty()) {
            dbHelper.createPost(currentUserId, title, message);
            titleInput.clear();
            messageInput.clear();
            refreshPosts(postList);
          }
        });

    layout.getChildren().addAll(header, titleInput, messageInput, postButton, feedHeader, postList);
    forumScene = new Scene(layout, 400, 500);
  }

  private void refreshPosts(ListView<String> postList) {
    postList.getItems().clear();
    postList.getItems().addAll(dbHelper.getAllPosts());
  }
}

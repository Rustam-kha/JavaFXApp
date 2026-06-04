package ui;

import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.effect.DropShadow;
import javafx.util.Duration;
import service.LoginService;
import main.App;

public class LoginUI {
    
    private App app;
    private PauseTransition notificationTimer;
    
    public LoginUI(App app) {
        this.app = app;
    }
    
    public Scene createScene() {
        BorderPane mainContainer = new BorderPane();
        mainContainer.setStyle("-fx-background-color: #667eea;");
        
        VBox centerContent = createCenterContent();
        mainContainer.setCenter(centerContent);
        
        HBox footerSection = createFooterSection();
        mainContainer.setBottom(footerSection);
        
        Scene scene = new Scene(mainContainer);
        
        // ========== ADD THIS CODE AT THE END ==========
        // Make scene fill the stage
        scene.widthProperty().addListener((obs, oldVal, newVal) -> {
            mainContainer.setPrefWidth(newVal.doubleValue());
        });
        scene.heightProperty().addListener((obs, oldVal, newVal) -> {
            mainContainer.setPrefHeight(newVal.doubleValue());
        });
      
        
        return scene;
    }
    
    private VBox createCenterContent() {
        VBox center = new VBox(20);
        center.setAlignment(Pos.CENTER);
        
        VBox loginCard = createLoginCard();
        loginCard.setAlignment(Pos.CENTER);
        
        center.getChildren().add(loginCard);
        
        return center;
    }
    
    private VBox createLoginCard() {
        VBox card = new VBox(25);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 20px; -fx-padding: 40;");
        card.setMaxWidth(450);
        card.setEffect(new DropShadow(20, Color.rgb(0, 0, 0, 0.2)));
        
        VBox titleBox = new VBox(10);
        titleBox.setAlignment(Pos.CENTER);
        
        Label title = new Label("SMART PARKING");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.setTextFill(Color.web("#2c3e50"));
        
        Label subtitle = new Label("Welcome Back");
        subtitle.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 14));
        subtitle.setTextFill(Color.web("#7f8c8d"));
        
        titleBox.getChildren().addAll(title, subtitle);
        
        VBox formBox = new VBox(15);
        formBox.setAlignment(Pos.CENTER);
        
        TextField emailField = createStyledTextField("Email Address");
        PasswordField passwordField = createStyledPasswordField("Password");
        
        formBox.getChildren().addAll(emailField, passwordField);
        
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button loginButton = createModernButton("LOGIN", "#3498db", 150);
        Button backButton = createModernButton("BACK", "#95a5a6", 150);
        
        buttonBox.getChildren().addAll(loginButton, backButton);
        
        Hyperlink registerLink = new Hyperlink("Don't have an account? Register here");
        registerLink.setFont(Font.font("Segoe UI", 12));
        registerLink.setTextFill(Color.web("#3498db"));
        registerLink.setStyle("-fx-cursor: hand;");
        registerLink.setOnAction(e -> app.showRegistration());
        
        Label notificationLabel = new Label();
        notificationLabel.setStyle("-fx-padding: 12 20 12 20; -fx-background-radius: 25; " +
                                  "-fx-font-size: 13; -fx-font-weight: bold;");
        notificationLabel.setVisible(false);
        
        loginButton.setOnAction(e -> {
            String email = emailField.getText();
            String password = passwordField.getText();
            
            LoginService service = new LoginService();
            String result = service.loginUser(email, password);
            
            switch(result) {
                case "EMAIL_EMPTY":
                    showTemporaryNotification(notificationLabel, "Please enter email address", "#e74c3c");
                    break;
                case "PASSWORD_EMPTY":
                    showTemporaryNotification(notificationLabel, "Please enter password", "#e74c3c");
                    break;
                case "INVALID_EMAIL":
                    showTemporaryNotification(notificationLabel, "Invalid email format", "#e74c3c");
                    break;
                case "admin":
                    showTemporaryNotification(notificationLabel, "Admin login successful! Redirecting...", "#27ae60");
                    app.setCurrentUser(email, "admin");
                    PauseTransition delay = new PauseTransition(Duration.seconds(1));
                    delay.setOnFinished(delayEvent -> app.showAdminDashboard());
                    delay.play();
                    break;
                case "user":
                    showTemporaryNotification(notificationLabel, "Login successful! Redirecting...", "#27ae60");
                    app.setCurrentUser(email, "user");
                    PauseTransition delay2 = new PauseTransition(Duration.seconds(1));
                    delay2.setOnFinished(delayEvent -> app.showUserDashboard());
                    delay2.play();
                    break;
                case "INVALID":
                    showTemporaryNotification(notificationLabel, "Invalid email or password", "#e74c3c");
                    break;
                default:
                    showTemporaryNotification(notificationLabel, "Login failed. Please try again", "#e74c3c");
            }
        });
        
        backButton.setOnAction(e -> app.showMainMenu());
        
        card.getChildren().addAll(titleBox, formBox, buttonBox, registerLink, notificationLabel);
        
        return card;
    }
    
    private HBox createFooterSection() {
        HBox footer = new HBox();
        footer.setStyle("-fx-padding: 15; -fx-background-color: #2c3e50;");
        footer.setAlignment(Pos.CENTER);
        
        Label copyright = new Label("© 2026 Smart Parking System | Secure Access");
        copyright.setTextFill(Color.web("#ecf0f1"));
        copyright.setFont(Font.font("Segoe UI", 12));
        
        footer.getChildren().add(copyright);
        
        return footer;
    }
    
    private TextField createStyledTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle("-fx-pref-width: 300; -fx-padding: 12; -fx-font-size: 14; " +
                      "-fx-background-radius: 25; -fx-border-radius: 25; " +
                      "-fx-border-color: #dfe6e9; -fx-border-width: 2;");
        field.setMaxWidth(300);
        
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                field.setStyle("-fx-pref-width: 300; -fx-padding: 12; -fx-font-size: 14; " +
                              "-fx-background-radius: 25; -fx-border-radius: 25; " +
                              "-fx-border-color: #3498db; -fx-border-width: 2;");
            } else {
                field.setStyle("-fx-pref-width: 300; -fx-padding: 12; -fx-font-size: 14; " +
                              "-fx-background-radius: 25; -fx-border-radius: 25; " +
                              "-fx-border-color: #dfe6e9; -fx-border-width: 2;");
            }
        });
        
        return field;
    }
    
    private PasswordField createStyledPasswordField(String prompt) {
        PasswordField field = new PasswordField();
        field.setPromptText(prompt);
        field.setStyle("-fx-pref-width: 300; -fx-padding: 12; -fx-font-size: 14; " +
                      "-fx-background-radius: 25; -fx-border-radius: 25; " +
                      "-fx-border-color: #dfe6e9; -fx-border-width: 2;");
        field.setMaxWidth(300);
        
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                field.setStyle("-fx-pref-width: 300; -fx-padding: 12; -fx-font-size: 14; " +
                              "-fx-background-radius: 25; -fx-border-radius: 25; " +
                              "-fx-border-color: #3498db; -fx-border-width: 2;");
            } else {
                field.setStyle("-fx-pref-width: 300; -fx-padding: 12; -fx-font-size: 14; " +
                              "-fx-background-radius: 25; -fx-border-radius: 25; " +
                              "-fx-border-color: #dfe6e9; -fx-border-width: 2;");
            }
        });
        
        return field;
    }
    
    private Button createModernButton(String text, String color, int width) {
        Button btn = new Button(text);
        btn.setPrefWidth(width);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 13; " +
                    "-fx-font-weight: bold; -fx-padding: 12 20 12 20; -fx-background-radius: 25; " +
                    "-fx-cursor: hand;");
        
        btn.setOnMouseEntered(e -> 
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 13; " +
                        "-fx-font-weight: bold; -fx-padding: 12 20 12 20; -fx-background-radius: 25; " +
                        "-fx-cursor: hand; -fx-scale-x: 1.02; -fx-scale-y: 1.02;")
        );
        btn.setOnMouseExited(e -> 
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 13; " +
                        "-fx-font-weight: bold; -fx-padding: 12 20 12 20; -fx-background-radius: 25; " +
                        "-fx-cursor: hand; -fx-scale-x: 1; -fx-scale-y: 1;")
        );
        
        return btn;
    }
    
    private void showTemporaryNotification(Label label, String message, String colorHex) {
        label.setText(message);
        label.setStyle("-fx-padding: 12 20 12 20; -fx-background-radius: 25; " +
                      "-fx-background-color: " + colorHex + "; -fx-text-fill: white; " +
                      "-fx-font-size: 12; -fx-font-weight: bold;");
        label.setVisible(true);
        
        if (notificationTimer != null) {
            notificationTimer.stop();
        }
        
        notificationTimer = new PauseTransition(Duration.seconds(3));
        notificationTimer.setOnFinished(e -> {
            label.setVisible(false);
            label.setText("");
        });
        notificationTimer.play();
    }
}
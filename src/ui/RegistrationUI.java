package ui;

import main.App;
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
import model.User;
import service.UserService;

public class RegistrationUI {
    
    private App app;
    private PauseTransition notificationTimer;
    
    public RegistrationUI(App app) {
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
        // Bind scene size to stage size for full screen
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
        
        // Registration Card
        VBox registrationCard = createRegistrationCard();
        registrationCard.setAlignment(Pos.CENTER);
        
        center.getChildren().add(registrationCard);
        
        return center;
    }
    
    private VBox createRegistrationCard() {
        VBox card = new VBox(25);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 20px; -fx-padding: 40;");
        card.setMaxWidth(500);
        card.setEffect(new DropShadow(20, Color.rgb(0, 0, 0, 0.2)));
        
        // Title Section
        VBox titleBox = new VBox(10);
        titleBox.setAlignment(Pos.CENTER);
        
        Label title = new Label("CREATE ACCOUNT");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.setTextFill(Color.web("#2c3e50"));
        
        Label subtitle = new Label("Join the Smart Parking System");
        subtitle.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 14));
        subtitle.setTextFill(Color.web("#7f8c8d"));
        
        titleBox.getChildren().addAll(title, subtitle);
        
        // Form Section
        VBox formBox = new VBox(15);
        formBox.setAlignment(Pos.CENTER);
        
        TextField nameField = createStyledTextField("Full Name");
        TextField emailField = createStyledTextField("Email Address");
        PasswordField passwordField = createStyledPasswordField("Password (minimum 4 characters)");
        PasswordField confirmPasswordField = createStyledPasswordField("Confirm Password");
        
        // Password strength indicator
        Label strengthLabel = new Label();
        strengthLabel.setFont(Font.font("Segoe UI", 11));
        strengthLabel.setVisible(false);
        
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.length() > 0) {
                strengthLabel.setVisible(true);
                if (newVal.length() >= 6) {
                    strengthLabel.setText("✓ Strong password");
                    strengthLabel.setTextFill(Color.web("#27ae60"));
                } else if (newVal.length() >= 4) {
                    strengthLabel.setText("⚠ Medium password");
                    strengthLabel.setTextFill(Color.web("#f39c12"));
                } else {
                    strengthLabel.setText("✗ Weak password (min 4 characters)");
                    strengthLabel.setTextFill(Color.web("#e74c3c"));
                }
            } else {
                strengthLabel.setVisible(false);
            }
        });
        
        formBox.getChildren().addAll(nameField, emailField, passwordField, strengthLabel, confirmPasswordField);
        
        // Buttons Section
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button registerButton = createModernButton("REGISTER", "#2ecc71", 150);
        Button backButton = createModernButton("BACK", "#95a5a6", 150);
        
        buttonBox.getChildren().addAll(registerButton, backButton);
        
        // Login Link
        Hyperlink loginLink = new Hyperlink("Already have an account? Login here");
        loginLink.setFont(Font.font("Segoe UI", 12));
        loginLink.setTextFill(Color.web("#3498db"));
        loginLink.setStyle("-fx-cursor: hand;");
        loginLink.setOnAction(e -> app.showLogin());
        
        // Notification Label
        Label notificationLabel = new Label();
        notificationLabel.setStyle("-fx-padding: 12 20 12 20; -fx-background-radius: 25; " +
                                  "-fx-font-size: 13; -fx-font-weight: bold;");
        notificationLabel.setVisible(false);
        
        registerButton.setOnAction(e -> {
            String name = nameField.getText();
            String email = emailField.getText();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();
            
            // Validation
            if (name.isEmpty()) {
                showTemporaryNotification(notificationLabel, "Please enter your full name", "#e74c3c");
                return;
            }
            
            if (email.isEmpty()) {
                showTemporaryNotification(notificationLabel, "Please enter email address", "#e74c3c");
                return;
            }
            
            if (password.isEmpty()) {
                showTemporaryNotification(notificationLabel, "Please enter password", "#e74c3c");
                return;
            }
            
            if (!password.equals(confirmPassword)) {
                showTemporaryNotification(notificationLabel, "Passwords do not match", "#e74c3c");
                return;
            }
            
            if (password.length() < 4) {
                showTemporaryNotification(notificationLabel, "Password must be at least 4 characters", "#e74c3c");
                return;
            }
            
            // Email format validation
            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                showTemporaryNotification(notificationLabel, "Invalid email format", "#e74c3c");
                return;
            }
            
            User user = new User(name, email, password, "user");
            UserService service = new UserService();
            String result = service.registerUser(user);
            
            switch(result) {
                case "SUCCESS":
                    showTemporaryNotification(notificationLabel, "Registration successful! Redirecting to login...", "#27ae60");
                    nameField.clear();
                    emailField.clear();
                    passwordField.clear();
                    confirmPasswordField.clear();
                    strengthLabel.setVisible(false);
                    
                    // Delay navigation to show success message
                    PauseTransition delay = new PauseTransition(Duration.seconds(2));
                    delay.setOnFinished(delayEvent -> app.showLogin());
                    delay.play();
                    break;
                case "NAME_EMPTY":
                    showTemporaryNotification(notificationLabel, "Please enter your name", "#e74c3c");
                    break;
                case "EMAIL_EMPTY":
                    showTemporaryNotification(notificationLabel, "Please enter email address", "#e74c3c");
                    break;
                case "PASSWORD_EMPTY":
                    showTemporaryNotification(notificationLabel, "Please enter password", "#e74c3c");
                    break;
                case "PASSWORD_SHORT":
                    showTemporaryNotification(notificationLabel, "Password must be at least 4 characters", "#e74c3c");
                    break;
                case "INVALID_EMAIL":
                    showTemporaryNotification(notificationLabel, "Invalid email format (e.g., name@example.com)", "#e74c3c");
                    break;
                case "EMAIL_EXISTS":
                    showTemporaryNotification(notificationLabel, "Email already registered. Please login instead.", "#e74c3c");
                    break;
                default:
                    showTemporaryNotification(notificationLabel, "Registration failed. Please try again", "#e74c3c");
            }
        });
        
        backButton.setOnAction(e -> app.showMainMenu());
        
        card.getChildren().addAll(titleBox, formBox, buttonBox, loginLink, notificationLabel);
        
        return card;
    }
    
    private HBox createFooterSection() {
        HBox footer = new HBox();
        footer.setStyle("-fx-padding: 15; -fx-background-color: #2c3e50;");
        footer.setAlignment(Pos.CENTER);
        
        Label copyright = new Label("© 2026 Smart Parking System | Join Us Today");
        copyright.setTextFill(Color.web("#ecf0f1"));
        copyright.setFont(Font.font("Segoe UI", 12));
        
        footer.getChildren().add(copyright);
        
        return footer;
    }
    
    private TextField createStyledTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle("-fx-pref-width: 350; -fx-padding: 12; -fx-font-size: 14; " +
                      "-fx-background-radius: 25; -fx-border-radius: 25; " +
                      "-fx-border-color: #dfe6e9; -fx-border-width: 2;");
        field.setMaxWidth(350);
        
        // Add focus effect
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                field.setStyle("-fx-pref-width: 350; -fx-padding: 12; -fx-font-size: 14; " +
                              "-fx-background-radius: 25; -fx-border-radius: 25; " +
                              "-fx-border-color: #3498db; -fx-border-width: 2;");
            } else {
                field.setStyle("-fx-pref-width: 350; -fx-padding: 12; -fx-font-size: 14; " +
                              "-fx-background-radius: 25; -fx-border-radius: 25; " +
                              "-fx-border-color: #dfe6e9; -fx-border-width: 2;");
            }
        });
        
        return field;
    }
    
    private PasswordField createStyledPasswordField(String prompt) {
        PasswordField field = new PasswordField();
        field.setPromptText(prompt);
        field.setStyle("-fx-pref-width: 350; -fx-padding: 12; -fx-font-size: 14; " +
                      "-fx-background-radius: 25; -fx-border-radius: 25; " +
                      "-fx-border-color: #dfe6e9; -fx-border-width: 2;");
        field.setMaxWidth(350);
        
        // Add focus effect
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                field.setStyle("-fx-pref-width: 350; -fx-padding: 12; -fx-font-size: 14; " +
                              "-fx-background-radius: 25; -fx-border-radius: 25; " +
                              "-fx-border-color: #3498db; -fx-border-width: 2;");
            } else {
                field.setStyle("-fx-pref-width: 350; -fx-padding: 12; -fx-font-size: 14; " +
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
package main;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.effect.DropShadow;

import javafx.stage.Stage;
import ui.*;
import database.DatabaseInitializer;

public class App extends Application {
    
  
    private static final String APP_TITLE = "SMART PARKING";  
    private static final String WELCOME_TITLE = "WELCOME TO SMART PARKING";
    private static final String WELCOME_MESSAGE = "Your trusted partner for smart parking solutions";
    private static final String FOOTER_TEXT = "© 2026 Smart Parking | All Rights Reserved";

    
    public Stage primaryStage;
    private String currentUserEmail = null;
    private String currentUserRole = null;
    private static boolean databaseInitialized = false;
    private Scene currentScene;

    @Override
    public void start(Stage stage) {
        try {
            if (!databaseInitialized) {
                System.out.println("Starting " + APP_TITLE + "...");
                DatabaseInitializer.initialize();
                databaseInitialized = true;
            }
            
            this.primaryStage = stage;
            
            // Set window title with car emoji
            stage.setTitle("🚗 " + APP_TITLE);
            
            showMainMenu();
            
        } catch (Exception e) {
            System.err.println("Application startup error: " + e.getMessage());
            e.printStackTrace();
            
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Connection Error");
            alert.setHeaderText("Cannot connect to database");
            alert.setContentText("Please make sure MongoDB is running on localhost:27017\n\nError: " + e.getMessage());
            alert.showAndWait();
            System.exit(1);
        }
    }
    
    public void showMainMenu() {
        BorderPane mainContainer = new BorderPane();
        mainContainer.setStyle("-fx-background-color: #667eea;");
        
        VBox centerContent = createMainMenuContent();
        mainContainer.setCenter(centerContent);
        
        HBox footerSection = createFooterSection();
        mainContainer.setBottom(footerSection);
        
        // Make mainContainer responsive
        currentScene = new Scene(mainContainer);
        
        // Add listener to make content fill the scene
        currentScene.widthProperty().addListener((obs, oldVal, newVal) -> {
            mainContainer.setPrefWidth(newVal.doubleValue());
        });
        currentScene.heightProperty().addListener((obs, oldVal, newVal) -> {
            mainContainer.setPrefHeight(newVal.doubleValue());
        });
        
        primaryStage.setTitle("🚗 " + APP_TITLE);
        primaryStage.setScene(currentScene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }
    
    private VBox createMainMenuContent() {
        VBox center = new VBox(30);
        center.setAlignment(Pos.CENTER);
        center.setStyle("-fx-padding: 40;");
        
        VBox welcomeCard = new VBox(25);
        welcomeCard.setAlignment(Pos.CENTER);
        welcomeCard.setStyle("-fx-background-color: white; -fx-background-radius: 25px; -fx-padding: 45;");
        welcomeCard.setMaxWidth(550);
        welcomeCard.setEffect(new DropShadow(25, Color.rgb(0, 0, 0, 0.15)));
        
        Label welcomeTitle = new Label(WELCOME_TITLE);
        welcomeTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        welcomeTitle.setTextFill(Color.web("#2c3e50"));
        
        Label welcomeMessage = new Label(WELCOME_MESSAGE);
        welcomeMessage.setFont(Font.font("Segoe UI", 14));
        welcomeMessage.setTextFill(Color.web("#7f8c8d"));
        welcomeMessage.setWrapText(true);
        welcomeMessage.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        
        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: #ecf0f1;");
        separator.setMaxWidth(300);
        
        HBox featuresBox = new HBox(25);
        featuresBox.setAlignment(Pos.CENTER);
        featuresBox.setStyle("-fx-padding: 15 0 15 0;");
        
        VBox feature1 = createFeatureItem("SECURE", "Safe & Secure Parking");
        VBox feature2 = createFeatureItem("SMART", "Smart Slot Management");
        VBox feature3 = createFeatureItem("24/7", "24/7 Availability");
        
        featuresBox.getChildren().addAll(feature1, feature2, feature3);
        
        VBox buttonBox = new VBox(12);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button loginBtn = createModernButton("LOGIN", "#3498db", 250);
        Button registerBtn = createModernButton("REGISTER", "#2ecc71", 250);
        Button exitBtn = createModernButton("EXIT", "#e74c3c", 250);
        
        loginBtn.setOnAction(e -> showLogin());
        registerBtn.setOnAction(e -> showRegistration());
        exitBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Exit");
            alert.setHeaderText("Confirm Exit");
            alert.setContentText("Are you sure you want to exit the application?");
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    System.exit(0);
                }
            });
        });
        
        buttonBox.getChildren().addAll(loginBtn, registerBtn, exitBtn);
        
        welcomeCard.getChildren().addAll(welcomeTitle, welcomeMessage, separator, featuresBox, buttonBox);
        
        center.getChildren().add(welcomeCard);
        
        return center;
    }
    
    private VBox createFeatureItem(String title, String description) {
        VBox feature = new VBox(8);
        feature.setAlignment(Pos.CENTER);
        feature.setStyle("-fx-padding: 15; -fx-background-color: #f8f9fa; -fx-background-radius: 12px;");
        feature.setPrefWidth(130);
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        titleLabel.setTextFill(Color.web("#3498db"));
        
        Label descLabel = new Label(description);
        descLabel.setFont(Font.font("Segoe UI", 10));
        descLabel.setTextFill(Color.web("#7f8c8d"));
        descLabel.setWrapText(true);
        descLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        
        feature.getChildren().addAll(titleLabel, descLabel);
        
        feature.setOnMouseEntered(e -> {
            feature.setStyle("-fx-padding: 15; -fx-background-color: #e3f2fd; -fx-background-radius: 12px;");
            feature.setScaleX(1.02);
            feature.setScaleY(1.02);
        });
        feature.setOnMouseExited(e -> {
            feature.setStyle("-fx-padding: 15; -fx-background-color: #f8f9fa; -fx-background-radius: 12px;");
            feature.setScaleX(1);
            feature.setScaleY(1);
        });
        
        return feature;
    }
    
    private HBox createFooterSection() {
        HBox footer = new HBox();
        footer.setStyle("-fx-padding: 18; -fx-background-color: #2c3e50;");
        footer.setAlignment(Pos.CENTER);
        
        Label copyright = new Label(FOOTER_TEXT);
        copyright.setTextFill(Color.web("#ecf0f1"));
        copyright.setFont(Font.font("Segoe UI", 12));
        
        footer.getChildren().add(copyright);
        
        return footer;
    }
    
    private Button createModernButton(String text, String color, int width) {
        Button btn = new Button(text);
        btn.setPrefWidth(width);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 14; " +
                    "-fx-font-weight: bold; -fx-padding: 14 20 14 20; -fx-background-radius: 30; " +
                    "-fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 5, 0, 0, 2);");
        
        btn.setOnMouseEntered(e -> 
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 14; " +
                        "-fx-font-weight: bold; -fx-padding: 14 20 14 20; -fx-background-radius: 30; " +
                        "-fx-cursor: hand; -fx-scale-x: 1.02; -fx-scale-y: 1.02;")
        );
        btn.setOnMouseExited(e -> 
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 14; " +
                        "-fx-font-weight: bold; -fx-padding: 14 20 14 20; -fx-background-radius: 30; " +
                        "-fx-cursor: hand; -fx-scale-x: 1; -fx-scale-y: 1;")
        );
        
        return btn;
    }
    
    public void showLogin() {
        LoginUI loginUI = new LoginUI(this);
        currentScene = loginUI.createScene();
        primaryStage.setScene(currentScene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }
    
    public void showRegistration() {
        RegistrationUI registrationUI = new RegistrationUI(this);
        currentScene = registrationUI.createScene();
        primaryStage.setScene(currentScene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }
    
    public void showUserDashboard() {
        UserDashboardUI userDashboardUI = new UserDashboardUI(this);
        currentScene = userDashboardUI.createScene(currentUserEmail);
        primaryStage.setScene(currentScene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }
    
    public void showAdminDashboard() {
        AdminDashboardUI adminDashboardUI = new AdminDashboardUI(this);
        currentScene = adminDashboardUI.createScene();
        primaryStage.setScene(currentScene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }
    
    public void setCurrentUser(String email, String role) {
        this.currentUserEmail = email;
        this.currentUserRole = role;
    }
    
    public String getCurrentUserEmail() {
        return currentUserEmail;
    }
    
    public String getCurrentUserRole() {
        return currentUserRole;
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
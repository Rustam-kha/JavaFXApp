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
import service.BookingService;

public class UserDashboardUI {
    
    private App app;
    private PauseTransition notificationTimer;
    
    public UserDashboardUI(App app) {
        this.app = app;
    }
    
    public Scene createScene(String userEmail) {
        BorderPane mainContainer = new BorderPane();
        mainContainer.setStyle("-fx-background-color: #667eea;");
        
        VBox headerSection = createHeaderSection(userEmail);
        mainContainer.setTop(headerSection);
        
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        
        VBox centerContent = createCenterContent(userEmail);
        scrollPane.setContent(centerContent);
        mainContainer.setCenter(scrollPane);
        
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
    
    private VBox createHeaderSection(String userEmail) {
        UserService userService = new UserService();
        User user = userService.getUserByEmail(userEmail);
        
        HBox header = new HBox();
        header.setStyle("-fx-padding: 20 30 20 30; -fx-background-color: rgba(255,255,255,0.95);");
        header.setAlignment(Pos.CENTER_LEFT);
        
        // Logo/Icon Section
        HBox logoBox = new HBox(10);
        logoBox.setAlignment(Pos.CENTER_LEFT);
        
        Label logoIcon = new Label("🅿");
        logoIcon.setFont(Font.font("Segoe UI", FontWeight.BOLD, 36));
        logoIcon.setTextFill(Color.web("#3498db"));
        
        Label logoText = new Label("Smart Parking");
        logoText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        logoText.setTextFill(Color.web("#2c3e50"));
        
        logoBox.getChildren().addAll(logoIcon, logoText);
        
        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // User Info Box
        HBox userInfoBox = new HBox(15);
        userInfoBox.setAlignment(Pos.CENTER_RIGHT);
        userInfoBox.setStyle("-fx-padding: 5 15 5 15; -fx-background-color: #f8f9fa; -fx-background-radius: 25;");
        
        Label userIcon = new Label("👤");
        userIcon.setFont(Font.font(18));
        
        Label userName = new Label(user != null ? user.getName() : "User");
        userName.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 14));
        userName.setTextFill(Color.web("#2c3e50"));
        
        Button logoutButton = createModernButton("SIGN OUT", "#e74c3c", 100);
        logoutButton.setOnAction(e -> app.showMainMenu());
        
        userInfoBox.getChildren().addAll(userIcon, userName, logoutButton);
        
        header.getChildren().addAll(logoBox, spacer, userInfoBox);
        
        return new VBox(header);
    }
    
    private VBox createCenterContent(String userEmail) {
        VBox center = new VBox(30);
        center.setStyle("-fx-padding: 30;");
        center.setAlignment(Pos.TOP_CENTER);
        
        // Welcome Banner
        HBox welcomeBanner = createWelcomeBanner(userEmail);
        welcomeBanner.setMaxWidth(Double.MAX_VALUE);
        
        // Statistics Cards
        HBox statsCards = createStatisticsCards(userEmail);
        statsCards.setAlignment(Pos.CENTER);
        
        // Main Content Split - Use HBox with percentage widths
        HBox mainContent = new HBox(30);
        mainContent.setAlignment(Pos.TOP_CENTER);
        
        // Left Panel - Profile Management (60% width)
        VBox leftPanel = createProfilePanel(userEmail);
        HBox.setHgrow(leftPanel, Priority.ALWAYS);
        
        // Right Panel - Actions (40% width)
        VBox rightPanel = createActionsPanel(userEmail);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);
        
        mainContent.getChildren().addAll(leftPanel, rightPanel);
        
        center.getChildren().addAll(welcomeBanner, statsCards, mainContent);
        
        return center;
    }
    
    private HBox createWelcomeBanner(String userEmail) {
        UserService userService = new UserService();
        User user = userService.getUserByEmail(userEmail);
        
        HBox banner = new HBox(20);
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.setStyle("-fx-padding: 20; -fx-background-color: linear-gradient(to right, #3498db, #2ecc71); -fx-background-radius: 15px;");
        banner.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.1)));
        
        Label welcomeText = new Label("Welcome back, " + (user != null ? user.getName() : "User") + "!");
        welcomeText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        welcomeText.setTextFill(Color.WHITE);
        
        Label messageText = new Label("Manage your parking slots easily");
        messageText.setFont(Font.font("Segoe UI", 14));
        messageText.setTextFill(Color.web("#ecf0f1"));
        
        VBox textBox = new VBox(5, welcomeText, messageText);
        textBox.setAlignment(Pos.CENTER_LEFT);
        
        banner.getChildren().add(textBox);
        
        return banner;
    }
    
    private HBox createStatisticsCards(String userEmail) {
        HBox cardsContainer = new HBox(20);
        cardsContainer.setAlignment(Pos.CENTER);
        cardsContainer.setStyle("-fx-padding: 0 0 20 0;");
        
        BookingService bookingService = new BookingService();
        var userBookings = bookingService.getUserBookingHistory(userEmail);
        
        long totalBookings = userBookings.size();
        long activeBookings = 0;
        long completedBookings = 0;
        
        for (String booking : userBookings) {
            if (booking.contains("ACTIVE") || booking.contains("Booked")) {
                activeBookings++;
            } else if (booking.contains("COMPLETED") || booking.contains("Completed")) {
                completedBookings++;
            }
        }
        
        VBox totalCard = createStatCard("TOTAL BOOKINGS", String.valueOf(totalBookings), "#3498db");
        VBox activeCard = createStatCard("ACTIVE BOOKINGS", String.valueOf(activeBookings), "#f39c12");
        VBox completedCard = createStatCard("COMPLETED", String.valueOf(completedBookings), "#27ae60");
        
        // Make cards expand proportionally
        HBox.setHgrow(totalCard, Priority.ALWAYS);
        HBox.setHgrow(activeCard, Priority.ALWAYS);
        HBox.setHgrow(completedCard, Priority.ALWAYS);
        
        cardsContainer.getChildren().addAll(totalCard, activeCard, completedCard);
        
        return cardsContainer;
    }
    
    private VBox createStatCard(String title, String value, String color) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15px; -fx-padding: 20;");
        card.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.1)));
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 12));
        titleLabel.setTextFill(Color.web(color));
        
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        valueLabel.setTextFill(Color.web("#2c3e50"));
        
        card.getChildren().addAll(titleLabel, valueLabel);
        
        return card;
    }
    
    private VBox createProfilePanel(String userEmail) {
        UserService userService = new UserService();
        User user = userService.getUserByEmail(userEmail);
        
        VBox panel = new VBox(20);
        panel.setStyle("-fx-padding: 25; -fx-background-color: white; -fx-background-radius: 15px;");
        panel.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.1)));
        
        Label panelTitle = new Label("PROFILE SETTINGS");
        panelTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        panelTitle.setTextFill(Color.web("#2c3e50"));
        
        // Name Field
        Label nameLabel = new Label("Full Name");
        nameLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 12));
        nameLabel.setTextFill(Color.web("#7f8c8d"));
        
        TextField nameField = new TextField(user != null ? user.getName() : "");
        nameField.setPromptText("Enter your full name");
        nameField.setStyle("-fx-padding: 12; -fx-font-size: 14; -fx-background-radius: 25; " +
                          "-fx-border-radius: 25; -fx-border-color: #dfe6e9; -fx-border-width: 2;");
        nameField.setMaxWidth(Double.MAX_VALUE);
        
        // Email Field
        Label emailLabel = new Label("Email Address");
        emailLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 12));
        emailLabel.setTextFill(Color.web("#7f8c8d"));
        
        TextField emailField = new TextField(userEmail);
        emailField.setEditable(false);
        emailField.setStyle("-fx-padding: 12; -fx-font-size: 14; -fx-background-radius: 25; " +
                           "-fx-border-radius: 25; -fx-border-color: #dfe6e9; -fx-border-width: 2; " +
                           "-fx-background-color: #f8f9fa;");
        emailField.setMaxWidth(Double.MAX_VALUE);
        
        // Password Field
        Label passwordLabel = new Label("Change Password");
        passwordLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 12));
        passwordLabel.setTextFill(Color.web("#7f8c8d"));
        
        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("Enter new password (leave empty to keep current)");
        newPasswordField.setStyle("-fx-padding: 12; -fx-font-size: 14; -fx-background-radius: 25; " +
                                 "-fx-border-radius: 25; -fx-border-color: #dfe6e9; -fx-border-width: 2;");
        newPasswordField.setMaxWidth(Double.MAX_VALUE);
        
        // Password strength indicator
        Label strengthLabel = new Label();
        strengthLabel.setFont(Font.font("Segoe UI", 11));
        strengthLabel.setVisible(false);
        
        newPasswordField.textProperty().addListener((obs, oldVal, newVal) -> {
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
        
        // Buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button updateButton = createModernButton("UPDATE PROFILE", "#3498db", 180);
        Button deleteButton = createModernButton("DELETE ACCOUNT", "#e74c3c", 180);
        
        buttonBox.getChildren().addAll(updateButton, deleteButton);
        
        Label notificationLabel = new Label();
        notificationLabel.setStyle("-fx-padding: 10; -fx-background-radius: 25; -fx-font-size: 12;");
        notificationLabel.setVisible(false);
        
        // Update Profile
        updateButton.setOnAction(e -> {
            String newName = nameField.getText();
            String newPassword = newPasswordField.getText();
            
            if (newName.isEmpty()) {
                showTemporaryNotification(notificationLabel, "Name cannot be empty", "#e74c3c");
                return;
            }
            
            String result = userService.updateUser(userEmail, newName, newPassword);
            if (result.equals("SUCCESS")) {
                showTemporaryNotification(notificationLabel, "Profile updated successfully!", "#27ae60");
                newPasswordField.clear();
                strengthLabel.setVisible(false);
            } else if (result.equals("PASSWORD_SHORT")) {
                showTemporaryNotification(notificationLabel, "Password must be at least 4 characters", "#e74c3c");
            } else {
                showTemporaryNotification(notificationLabel, "Update failed. Please try again.", "#e74c3c");
            }
        });
        
        // Delete Account
        deleteButton.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Delete Account");
            alert.setHeaderText("⚠️ Warning");
            alert.setContentText("Are you sure you want to delete your account? This action cannot be undone!");
            
            if (alert.showAndWait().get() == ButtonType.OK) {
                String result = userService.deleteUser(userEmail);
                if (result.equals("SUCCESS")) {
                    showTemporaryNotification(notificationLabel, "Account deleted successfully", "#27ae60");
                    PauseTransition delay = new PauseTransition(Duration.seconds(1));
                    delay.setOnFinished(delayEvent -> app.showMainMenu());
                    delay.play();
                } else {
                    showTemporaryNotification(notificationLabel, "Delete failed. Please try again.", "#e74c3c");
                }
            }
        });
        
        panel.getChildren().addAll(panelTitle, nameLabel, nameField, emailLabel, emailField,
                                   passwordLabel, newPasswordField, strengthLabel, buttonBox, notificationLabel);
        
        return panel;
    }
    
    private VBox createActionsPanel(String userEmail) {
        VBox panel = new VBox(20);
        panel.setStyle("-fx-padding: 25; -fx-background-color: white; -fx-background-radius: 15px;");
        panel.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.1)));
        
        Label panelTitle = new Label("QUICK ACTIONS");
        panelTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        panelTitle.setTextFill(Color.web("#2c3e50"));
        
        Label description = new Label("Manage your parking activities");
        description.setFont(Font.font("Segoe UI", 12));
        description.setTextFill(Color.web("#7f8c8d"));
        
        VBox actionsBox = new VBox(12);
        actionsBox.setAlignment(Pos.CENTER);
        
        Button bookingButton = createModernButton("BOOK PARKING SLOT", "#2ecc71", 280);
        Button historyButton = createModernButton("VIEW BOOKING HISTORY", "#9b59b6", 280);
        
        actionsBox.getChildren().addAll(bookingButton, historyButton);
        
        // Info card
        VBox infoCard = new VBox(10);
        infoCard.setStyle("-fx-padding: 15; -fx-background-color: #f8f9fa; -fx-background-radius: 10;");
        
        Label infoTitle = new Label("PARKING INFORMATION");
        infoTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        infoTitle.setTextFill(Color.web("#e67e22"));
        
        Label info1 = new Label("• Rate: Rs. 50 per hour");
        info1.setFont(Font.font("Segoe UI", 11));
        info1.setTextFill(Color.web("#7f8c8d"));
        
        Label info2 = new Label("• Minimum charge: 1 hour");
        info2.setFont(Font.font("Segoe UI", 11));
        info2.setTextFill(Color.web("#7f8c8d"));
        
        Label info3 = new Label("• Available slots: A1-C3");
        info3.setFont(Font.font("Segoe UI", 11));
        info3.setTextFill(Color.web("#7f8c8d"));
        
        infoCard.getChildren().addAll(infoTitle, info1, info2, info3);
        
        bookingButton.setOnAction(e -> {
            BookingUI bookingUI = new BookingUI(app, userEmail);
            Scene scene = bookingUI.createScene();
            app.primaryStage.setScene(scene);
        });
        
        historyButton.setOnAction(e -> {
            HistoryUI historyUI = new HistoryUI(app);
            Scene scene = historyUI.createScene(userEmail);
            app.primaryStage.setScene(scene);
        });
        
        panel.getChildren().addAll(panelTitle, description, actionsBox, infoCard);
        
        return panel;
    }
    
    private HBox createFooterSection() {
        HBox footer = new HBox();
        footer.setStyle("-fx-padding: 15; -fx-background-color: rgba(0,0,0,0.8);");
        footer.setAlignment(Pos.CENTER);
        
        Label copyright = new Label("© 2026 Smart Parking System | User Dashboard");
        copyright.setTextFill(Color.web("#ecf0f1"));
        copyright.setFont(Font.font("Segoe UI", 12));
        
        footer.getChildren().add(copyright);
        
        return footer;
    }
    
    
    
    private Button createModernButton(String text, String color, int width) {
        Button btn = new Button(text);
        btn.setPrefWidth(width);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 13; " +
                    "-fx-font-weight: bold; -fx-padding: 12 20 12 20; -fx-background-radius: 25; " +
                    "-fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);");
        
        btn.setOnMouseEntered(e -> 
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 13; " +
                        "-fx-font-weight: bold; -fx-padding: 12 20 12 20; -fx-background-radius: 25; " +
                        "-fx-cursor: hand; -fx-scale-x: 1.02; -fx-scale-y: 1.02; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 3);")
        );
        btn.setOnMouseExited(e -> 
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 13; " +
                        "-fx-font-weight: bold; -fx-padding: 12 20 12 20; -fx-background-radius: 25; " +
                        "-fx-cursor: hand; -fx-scale-x: 1; -fx-scale-y: 1; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);")
        );
        
        return btn;
    }
    
    private void showTemporaryNotification(Label label, String message, String colorHex) {
        label.setText(message);
        label.setStyle("-fx-padding: 12 20 12 20; -fx-background-radius: 25; " +
                      "-fx-background-color: " + colorHex + "; -fx-text-fill: white; " +
                      "-fx-font-size: 12; -fx-font-weight: bold; " +
                      "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 2);");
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
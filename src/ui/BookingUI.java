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
import model.Booking;
import service.BookingService;

public class BookingUI {
    
    private App app;
    private String userEmail;
    private PauseTransition notificationTimer;
    
    public BookingUI(App app, String userEmail) {
        this.app = app;
        this.userEmail = userEmail;
    }
    
    public Scene createScene() {
        BorderPane mainContainer = new BorderPane();
        mainContainer.setStyle("-fx-background-color: #667eea;");
        
        VBox headerSection = createHeaderSection();
        mainContainer.setTop(headerSection);
        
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
    
    private VBox createHeaderSection() {
        VBox header = new VBox();
        header.setStyle("-fx-padding: 20 30 20 30; -fx-background-color: rgba(255,255,255,0.95);");
        
        Label title = new Label("BOOK PARKING SLOT");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        title.setTextFill(Color.web("#2c3e50"));
        
        Label subtitle = new Label("Reserve your parking space instantly");
        subtitle.setFont(Font.font("Segoe UI", 14));
        subtitle.setTextFill(Color.web("#7f8c8d"));
        
        header.getChildren().addAll(title, subtitle);
        
        return header;
    }
    
    private VBox createCenterContent() {
        VBox center = new VBox(30);
        center.setAlignment(Pos.CENTER);
        center.setStyle("-fx-padding: 50;");
        
        // Main Card
        VBox card = createBookingCard();
        card.setAlignment(Pos.CENTER);
        
        center.getChildren().add(card);
        
        return center;
    }
    
    private VBox createBookingCard() {
        VBox card = new VBox(25);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 20px; -fx-padding: 40;");
        card.setMaxWidth(500);
        card.setEffect(new DropShadow(20, Color.rgb(0, 0, 0, 0.2)));
        
        // User Info Section
        VBox userInfoBox = new VBox(5);
        userInfoBox.setAlignment(Pos.CENTER);
        userInfoBox.setStyle("-fx-padding: 15; -fx-background-color: #f8f9fa; -fx-background-radius: 15px;");
        
        Label userLabel = new Label("BOOKING FOR");
        userLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 11));
        userLabel.setTextFill(Color.web("#7f8c8d"));
        
        Label emailLabel = new Label(userEmail);
        emailLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        emailLabel.setTextFill(Color.web("#2c3e50"));
        
        userInfoBox.getChildren().addAll(userLabel, emailLabel);
        
        // Slot Input Section
        VBox inputBox = new VBox(10);
        inputBox.setAlignment(Pos.CENTER);
        
        Label slotLabel = new Label("SLOT NUMBER");
        slotLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 12));
        slotLabel.setTextFill(Color.web("#7f8c8d"));
        
        TextField slotField = new TextField();
        slotField.setPromptText("Enter Slot Number (e.g., A1, B2, C3)");
        slotField.setStyle("-fx-pref-width: 350; -fx-padding: 14; -fx-font-size: 14; " +
                          "-fx-background-radius: 25; -fx-border-radius: 25; " +
                          "-fx-border-color: #dfe6e9; -fx-border-width: 2;");
        slotField.setMaxWidth(350);
        
        // Example slots hint
        Label hintLabel = new Label("Available slots: A1, A2, A3, B1, B2, B3, C1, C2, C3");
        hintLabel.setFont(Font.font("Segoe UI", 11));
        hintLabel.setTextFill(Color.web("#95a5a6"));
        
        inputBox.getChildren().addAll(slotLabel, slotField, hintLabel);
        
        // Buttons Section
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button bookButton = createModernButton("CONFIRM BOOKING", "#2ecc71");
        Button backButton = createModernButton("BACK TO DASHBOARD", "#95a5a6");
        
        buttonBox.getChildren().addAll(bookButton, backButton);
        
        // Notification Label
        Label notificationLabel = new Label();
        notificationLabel.setStyle("-fx-padding: 12 20 12 20; -fx-background-radius: 25; " +
                                  "-fx-font-size: 13; -fx-font-weight: bold;");
        notificationLabel.setVisible(false);
        
        BookingService service = new BookingService();
        
        bookButton.setOnAction(e -> {
            String slot = slotField.getText().trim().toUpperCase();
            
            if (slot.isEmpty()) {
                showTemporaryNotification(notificationLabel, "Please enter a slot number", "#e74c3c");
                return;
            }
            
            // Validate slot format
            if (!slot.matches("[A-C][1-3]")) {
                showTemporaryNotification(notificationLabel, "Invalid slot format. Use A1, A2, A3, B1, B2, B3, C1, C2, or C3", "#e74c3c");
                return;
            }
            
            Booking booking = new Booking(
                userEmail,
                slot,
                java.time.LocalDateTime.now().toString(),
                "",
                0,
                "Booked"
            );
            
            boolean success = service.bookSlot(booking);
            
            if (success) {
                showTemporaryNotification(notificationLabel, "Slot " + slot + " booked successfully!", "#27ae60");
                slotField.clear();
            } else {
                showTemporaryNotification(notificationLabel, "Slot already occupied or invalid", "#e74c3c");
            }
        });
        
        backButton.setOnAction(e -> {
            if (app.getCurrentUserRole().equals("admin")) {
                app.showAdminDashboard();
            } else {
                app.showUserDashboard();
            }
        });
        
        card.getChildren().addAll(userInfoBox, inputBox, buttonBox, notificationLabel);
        
        return card;
    }
    
    private HBox createFooterSection() {
        HBox footer = new HBox();
        footer.setStyle("-fx-padding: 15; -fx-background-color: rgba(0,0,0,0.8);");
        footer.setAlignment(Pos.CENTER);
        
        Label copyright = new Label("© 2024 Smart Parking System | Secure Booking System");
        copyright.setTextFill(Color.web("#ecf0f1"));
        copyright.setFont(Font.font("Segoe UI", 12));
        
        footer.getChildren().add(copyright);
        
        return footer;
    }
    
    private Button createModernButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 13; " +
                    "-fx-font-weight: bold; -fx-padding: 12 30 12 30; -fx-background-radius: 25; " +
                    "-fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);");
        
        btn.setOnMouseEntered(e -> 
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 13; " +
                        "-fx-font-weight: bold; -fx-padding: 12 30 12 30; -fx-background-radius: 25; " +
                        "-fx-cursor: hand; -fx-scale-x: 1.02; -fx-scale-y: 1.02; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 3);")
        );
        btn.setOnMouseExited(e -> 
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 13; " +
                        "-fx-font-weight: bold; -fx-padding: 12 30 12 30; -fx-background-radius: 25; " +
                        "-fx-cursor: hand; -fx-scale-x: 1; -fx-scale-y: 1; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);")
        );
        
        return btn;
    }
    
    private void showTemporaryNotification(Label label, String message, String colorHex) {
        label.setText(message);
        label.setStyle("-fx-padding: 12 20 12 20; -fx-background-radius: 25; " +
                      "-fx-background-color: " + colorHex + "; -fx-text-fill: white; " +
                      "-fx-font-size: 13; -fx-font-weight: bold; " +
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
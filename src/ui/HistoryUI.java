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
import service.BookingService;


public class HistoryUI {
    
    private App app;
    private PauseTransition notificationTimer;
    
    public HistoryUI(App app) {
        this.app = app;
    }
    
    public Scene createScene(String userEmail) {
        BorderPane mainContainer = new BorderPane();
        mainContainer.setStyle("-fx-background-color: #667eea;");
        
        VBox headerSection = createHeaderSection();
        mainContainer.setTop(headerSection);
        
        VBox centerContent = createCenterContent(userEmail);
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
        
        Label title = new Label("BOOKING HISTORY");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        title.setTextFill(Color.web("#2c3e50"));
        
        Label subtitle = new Label("View and manage your parking records");
        subtitle.setFont(Font.font("Segoe UI", 14));
        subtitle.setTextFill(Color.web("#7f8c8d"));
        
        header.getChildren().addAll(title, subtitle);
        
        return header;
    }
    
    private VBox createCenterContent(String userEmail) {
        VBox center = new VBox(25);
        center.setStyle("-fx-padding: 30;");
        
        // Statistics Summary Card
        HBox statsCard = createStatsCard();
        statsCard.setAlignment(Pos.CENTER);
        
        // Main Content Split
        HBox mainContent = new HBox(25);
        mainContent.setAlignment(Pos.CENTER);
        
        // Left Panel - History List
        VBox leftPanel = createHistoryPanel();
        
        // Right Panel - Exit Management
        VBox rightPanel = createExitPanel();
        
        mainContent.getChildren().addAll(leftPanel, rightPanel);
        
        center.getChildren().addAll(statsCard, mainContent);
        
        return center;
    }
    
    private HBox createStatsCard() {
        HBox card = new HBox(30);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-padding: 20; -fx-background-color: white; -fx-background-radius: 15px;");
        card.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.1)));
        
        BookingService service = new BookingService();
        java.util.List<String> allBookings = service.getBookingHistory();
        
        long totalBookings = allBookings.size();
        long completedBookings = 0;
        long activeBookings = 0;
        
        for (String booking : allBookings) {
            if (booking.contains("Completed")) {
                completedBookings++;
            } else if (booking.contains("Booked")) {
                activeBookings++;
            }
        }
        
        VBox totalBox = createStatItem("TOTAL BOOKINGS", String.valueOf(totalBookings), "#3498db");
        VBox completedBox = createStatItem("COMPLETED", String.valueOf(completedBookings), "#27ae60");
        VBox activeBox = createStatItem("ACTIVE", String.valueOf(activeBookings), "#f39c12");
        
        card.getChildren().addAll(totalBox, completedBox, activeBox);
        
        return card;
    }
    
    private VBox createStatItem(String label, String value, String color) {
        VBox item = new VBox(5);
        item.setAlignment(Pos.CENTER);
        item.setStyle("-fx-padding: 10 20 10 20;");
        
        Label labelText = new Label(label);
        labelText.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 11));
        labelText.setTextFill(Color.web(color));
        
        Label valueText = new Label(value);
        valueText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        valueText.setTextFill(Color.web("#2c3e50"));
        
        item.getChildren().addAll(labelText, valueText);
        
        return item;
    }
    
    private VBox createHistoryPanel() {
        VBox panel = new VBox(15);
        panel.setStyle("-fx-padding: 20; -fx-background-color: white; -fx-background-radius: 15px;");
        panel.setPrefWidth(600);
        panel.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.1)));
        
        Label panelTitle = new Label("BOOKING RECORDS");
        panelTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        panelTitle.setTextFill(Color.web("#2c3e50"));
        
        ListView<String> historyList = new ListView<>();
        historyList.setStyle("-fx-font-size: 13; -fx-background-radius: 10; -fx-padding: 10;");
        historyList.setPrefHeight(400);
        
        Button refreshButton = createModernButton("REFRESH LIST", "#3498db", 180);
        
        Label notificationLabel = new Label();
        notificationLabel.setStyle("-fx-padding: 10; -fx-background-radius: 25; -fx-font-size: 12;");
        notificationLabel.setVisible(false);
        
        BookingService service = new BookingService();
        
        // Load history
        refreshHistory(historyList, service);
        
        refreshButton.setOnAction(e -> {
            refreshHistory(historyList, service);
            showTemporaryNotification(notificationLabel, "History refreshed successfully", "#27ae60");
        });
        
        panel.getChildren().addAll(panelTitle, historyList, refreshButton, notificationLabel);
        
        return panel;
    }
    
    private VBox createExitPanel() {
        VBox panel = new VBox(20);
        panel.setStyle("-fx-padding: 25; -fx-background-color: white; -fx-background-radius: 15px;");
        panel.setPrefWidth(350);
        panel.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.1)));
        
        Label panelTitle = new Label("EXIT PARKING");
        panelTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        panelTitle.setTextFill(Color.web("#2c3e50"));
        
        Label instructionLabel = new Label("Enter the slot number to complete exit");
        instructionLabel.setFont(Font.font("Segoe UI", 12));
        instructionLabel.setTextFill(Color.web("#7f8c8d"));
        
        TextField exitSlotField = new TextField();
        exitSlotField.setPromptText("Slot Number (e.g., A1, B2)");
        exitSlotField.setStyle("-fx-padding: 12; -fx-font-size: 14; " +
                              "-fx-background-radius: 25; -fx-border-radius: 25; " +
                              "-fx-border-color: #dfe6e9; -fx-border-width: 2;");
        
        // Example slots
        Label exampleLabel = new Label("Examples: A1, A2, B1, B2, C1, C2");
        exampleLabel.setFont(Font.font("Segoe UI", 11));
        exampleLabel.setTextFill(Color.web("#95a5a6"));
        
        Button exitButton = createModernButton("EXIT PARKING", "#e74c3c", 200);
        Button backButton = createModernButton("BACK TO DASHBOARD", "#95a5a6", 200);
        
        Label notificationLabel = new Label();
        notificationLabel.setStyle("-fx-padding: 10; -fx-background-radius: 25; -fx-font-size: 12;");
        notificationLabel.setVisible(false);
        
        BookingService service = new BookingService();
        
        exitButton.setOnAction(e -> {
            String slot = exitSlotField.getText().trim().toUpperCase();
            
            if (slot.isEmpty()) {
                showTemporaryNotification(notificationLabel, "Please enter slot number", "#e74c3c");
                return;
            }
            
            boolean success = service.exitSlot(slot);
            
            if (success) {
                showTemporaryNotification(notificationLabel, "Exit completed for slot " + slot, "#27ae60");
                exitSlotField.clear();
                // Refresh the history list - we need to get reference to it
                // For now, we'll just show success message
            } else {
                showTemporaryNotification(notificationLabel, "Invalid slot or no active booking", "#e74c3c");
            }
        });
        
        backButton.setOnAction(e -> {
            if (app.getCurrentUserRole().equals("admin")) {
                app.showAdminDashboard();
            } else {
                app.showUserDashboard();
            }
        });
        
        // Fee Information
        VBox feeInfo = new VBox(5);
        feeInfo.setStyle("-fx-padding: 15; -fx-background-color: #f8f9fa; -fx-background-radius: 10;");
        
        Label feeTitle = new Label("PARKING FEE CALCULATION");
        feeTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        feeTitle.setTextFill(Color.web("#34495e"));
        
        Label feeRate = new Label("Rate: Rs. 50 per hour");
        feeRate.setFont(Font.font("Segoe UI", 11));
        feeRate.setTextFill(Color.web("#7f8c8d"));
        
        Label minCharge = new Label("Minimum charge: 1 hour");
        minCharge.setFont(Font.font("Segoe UI", 11));
        minCharge.setTextFill(Color.web("#7f8c8d"));
        
        feeInfo.getChildren().addAll(feeTitle, feeRate, minCharge);
        
        panel.getChildren().addAll(panelTitle, instructionLabel, exitSlotField, exampleLabel, 
                                   exitButton, backButton, feeInfo, notificationLabel);
        
        return panel;
    }
    
    private void refreshHistory(ListView<String> listView, BookingService service) {
        listView.getItems().clear();
        java.util.List<String> history = service.getBookingHistory();
        
        if (history.isEmpty()) {
            listView.getItems().add("No bookings found");
        } else {
            for (String booking : history) {
                String displayBooking;
                if (booking.contains("Completed")) {
                    displayBooking = "[COMPLETED] " + booking;
                } else if (booking.contains("Booked")) {
                    displayBooking = "[ACTIVE] " + booking;
                } else {
                    displayBooking = booking;
                }
                listView.getItems().add(displayBooking);
            }
        }
    }
    
    private HBox createFooterSection() {
        HBox footer = new HBox();
        footer.setStyle("-fx-padding: 15; -fx-background-color: rgba(0,0,0,0.8);");
        footer.setAlignment(Pos.CENTER);
        
        Label copyright = new Label("© 2024 Smart Parking System | Complete Booking Management");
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
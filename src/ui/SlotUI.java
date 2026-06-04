package ui;

import java.util.List;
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
import model.Slot;
import service.SlotService;
import main.App;

public class SlotUI {
    
    private App app;
    private PauseTransition notificationTimer;
    
    public SlotUI(App app) {
        this.app = app;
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
        
        Label title = new Label("SLOT MANAGEMENT");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        title.setTextFill(Color.web("#2c3e50"));
        
        Label subtitle = new Label("Manage parking slots efficiently");
        subtitle.setFont(Font.font("Segoe UI", 14));
        subtitle.setTextFill(Color.web("#7f8c8d"));
        
        header.getChildren().addAll(title, subtitle);
        
        return header;
    }
    
    private VBox createCenterContent() {
        VBox center = new VBox(25);
        center.setStyle("-fx-padding: 30;");
        
        // Statistics Panel
        SlotService service = new SlotService();
        HBox statsPanel = createStatisticsPanel(service);
        statsPanel.setAlignment(Pos.CENTER);
        
        // Main Content Split
        HBox mainContent = new HBox(30);
        mainContent.setAlignment(Pos.CENTER);
        
        // Left Panel - Add Slot
        VBox leftPanel = createAddSlotPanel(service);
        
        // Right Panel - Slots List
        VBox rightPanel = createSlotsListPanel(service);
        
        mainContent.getChildren().addAll(leftPanel, rightPanel);
        
        center.getChildren().addAll(statsPanel, mainContent);
        
        return center;
    }
    
    private VBox createAddSlotPanel(SlotService service) {
        VBox panel = new VBox(20);
        panel.setStyle("-fx-padding: 25; -fx-background-color: white; -fx-background-radius: 15px;");
        panel.setPrefWidth(350);
        panel.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.1)));
        
        Label panelTitle = new Label("ADD NEW SLOT");
        panelTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        panelTitle.setTextFill(Color.web("#2c3e50"));
        
        Label instructionLabel = new Label("Enter slot details below");
        instructionLabel.setFont(Font.font("Segoe UI", 12));
        instructionLabel.setTextFill(Color.web("#7f8c8d"));
        
        TextField slotField = new TextField();
        slotField.setPromptText("Slot Number (e.g., A1, B2, D5)");
        slotField.setStyle("-fx-padding: 12; -fx-font-size: 14; " +
                          "-fx-background-radius: 25; -fx-border-radius: 25; " +
                          "-fx-border-color: #dfe6e9; -fx-border-width: 2;");
        
        // Format hint
        Label formatHint = new Label("Format: Letter followed by number (A1, B2, C3)");
        formatHint.setFont(Font.font("Segoe UI", 10));
        formatHint.setTextFill(Color.web("#95a5a6"));
        
        Button addButton = createModernButton("ADD SLOT", "#2ecc71", 250);
        Button backButton = createModernButton("BACK TO DASHBOARD", "#95a5a6", 250);
        
        Label notificationLabel = new Label();
        notificationLabel.setStyle("-fx-padding: 10; -fx-background-radius: 25; -fx-font-size: 12;");
        notificationLabel.setVisible(false);
        
        // Add slot action
        addButton.setOnAction(e -> {
            String slotNumber = slotField.getText().trim().toUpperCase();
            
            if (slotNumber.isEmpty()) {
                showTemporaryNotification(notificationLabel, "Please enter slot number", "#e74c3c");
                return;
            }
            
            // Validate slot number format
            if (!slotNumber.matches("[A-Z][0-9]+")) {
                showTemporaryNotification(notificationLabel, "Invalid format! Use letter followed by number (e.g., A1, B2)", "#e74c3c");
                return;
            }
            
            // Check if slot already exists
            if (service.searchSlot(slotNumber)) {
                showTemporaryNotification(notificationLabel, "Slot " + slotNumber + " already exists!", "#e74c3c");
                return;
            }
            
            Slot slot = new Slot(slotNumber, "Available");
            String result = service.addSlot(slot);
            
            if (result.equals("SUCCESS")) {
                showTemporaryNotification(notificationLabel, "Slot " + slotNumber + " added successfully!", "#27ae60");
                slotField.clear();
                // Refresh would need to update the right panel - handled by returning to dashboard or using callback
            } else {
                showTemporaryNotification(notificationLabel, "Failed to add slot. Please try again.", "#e74c3c");
            }
        });
        
        backButton.setOnAction(e -> {
            if (app.getCurrentUserRole().equals("admin")) {
                app.showAdminDashboard();
            } else {
                app.showUserDashboard();
            }
        });
        
        panel.getChildren().addAll(panelTitle, instructionLabel, slotField, formatHint, 
                                   addButton, backButton, notificationLabel);
        
        return panel;
    }
    
    private VBox createSlotsListPanel(SlotService service) {
        VBox panel = new VBox(15);
        panel.setStyle("-fx-padding: 25; -fx-background-color: white; -fx-background-radius: 15px;");
        panel.setPrefWidth(600);
        panel.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.1)));
        
        Label panelTitle = new Label("CURRENT SLOTS");
        panelTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        panelTitle.setTextFill(Color.web("#2c3e50"));
        
        // Search bar
        TextField searchField = new TextField();
        searchField.setPromptText("Search slot...");
        searchField.setStyle("-fx-padding: 10; -fx-font-size: 13; " +
                            "-fx-background-radius: 25; -fx-border-radius: 25; " +
                            "-fx-border-color: #dfe6e9; -fx-border-width: 2;");
        
        ListView<String> slotListView = new ListView<>();
        slotListView.setStyle("-fx-font-size: 13; -fx-background-radius: 10; -fx-padding: 10;");
        slotListView.setPrefHeight(400);
        
        HBox buttonBar = new HBox(10);
        buttonBar.setAlignment(Pos.CENTER_RIGHT);
        
        Button refreshButton = createModernButton("REFRESH", "#3498db", 120);
        Button deleteButton = createModernButton("DELETE SELECTED", "#e74c3c", 150);
        
        buttonBar.getChildren().addAll(refreshButton, deleteButton);
        
        Label notificationLabel = new Label();
        notificationLabel.setStyle("-fx-padding: 10; -fx-background-radius: 25; -fx-font-size: 12;");
        notificationLabel.setVisible(false);
        
        // Load slots
        refreshSlots(slotListView, service);
        
        // Search functionality
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filterSlots(slotListView, service, newVal);
        });
        
        refreshButton.setOnAction(e -> {
            refreshSlots(slotListView, service);
            searchField.clear();
            showTemporaryNotification(notificationLabel, "Slots list refreshed", "#27ae60");
        });
        
        deleteButton.setOnAction(e -> {
            String selected = slotListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                String slotNumber = extractSlotNumber(selected);
                
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Confirm Deletion");
                alert.setHeaderText("Delete Parking Slot");
                alert.setContentText("Are you sure you want to delete slot " + slotNumber + "?");
                
                if (alert.showAndWait().get() == ButtonType.OK) {
                    String result = service.removeSlot(slotNumber);
                    if (result.equals("SUCCESS")) {
                        showTemporaryNotification(notificationLabel, "Slot " + slotNumber + " deleted successfully", "#27ae60");
                        refreshSlots(slotListView, service);
                    } else if (result.equals("SLOT_OCCUPIED")) {
                        showTemporaryNotification(notificationLabel, "Cannot delete an occupied slot", "#e74c3c");
                    } else {
                        showTemporaryNotification(notificationLabel, "Slot not found", "#e74c3c");
                    }
                }
            } else {
                showTemporaryNotification(notificationLabel, "Please select a slot to delete", "#e74c3c");
            }
        });
        
        panel.getChildren().addAll(panelTitle, searchField, slotListView, buttonBar, notificationLabel);
        
        return panel;
    }
    
    private HBox createStatisticsPanel(SlotService service) {
        HBox statsBox = new HBox(25);
        statsBox.setAlignment(Pos.CENTER);
        statsBox.setStyle("-fx-padding: 20; -fx-background-color: white; -fx-background-radius: 15px;");
        statsBox.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.1)));
        
        int totalSlots = service.getTotalSlotsCount();
        int availableSlots = service.getAvailableSlotsCount();
        int occupiedSlots = totalSlots - availableSlots;
        
        VBox totalBox = createStatItem("TOTAL SLOTS", String.valueOf(totalSlots), "#3498db");
        VBox availableBox = createStatItem("AVAILABLE", String.valueOf(availableSlots), "#27ae60");
        VBox occupiedBox = createStatItem("OCCUPIED", String.valueOf(occupiedSlots), "#e74c3c");
        
        statsBox.getChildren().addAll(totalBox, availableBox, occupiedBox);
        
        return statsBox;
    }
    
    private VBox createStatItem(String label, String value, String color) {
        VBox item = new VBox(5);
        item.setAlignment(Pos.CENTER);
        item.setStyle("-fx-padding: 10 25 10 25;");
        
        Label labelText = new Label(label);
        labelText.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 12));
        labelText.setTextFill(Color.web(color));
        
        Label valueText = new Label(value);
        valueText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        valueText.setTextFill(Color.web("#2c3e50"));
        
        item.getChildren().addAll(labelText, valueText);
        
        return item;
    }
    
    private HBox createFooterSection() {
        HBox footer = new HBox();
        footer.setStyle("-fx-padding: 15; -fx-background-color: rgba(0,0,0,0.8);");
        footer.setAlignment(Pos.CENTER);
        
        Label copyright = new Label("© 2024 Smart Parking System | Slot Management");
        copyright.setTextFill(Color.web("#ecf0f1"));
        copyright.setFont(Font.font("Segoe UI", 12));
        
        footer.getChildren().add(copyright);
        
        return footer;
    }
    
    private void refreshSlots(ListView<String> listView, SlotService service) {
        List<String> slots = service.getAllSlots();
        listView.getItems().clear();
        
        if (slots.isEmpty()) {
            listView.getItems().add("No slots available");
        } else {
            for (String slot : slots) {
                if (slot.contains("Available")) {
                    listView.getItems().add("[AVAILABLE] " + slot);
                } else {
                    listView.getItems().add("[OCCUPIED] " + slot);
                }
            }
        }
    }
    
    private void filterSlots(ListView<String> listView, SlotService service, String searchText) {
        if (searchText == null || searchText.isEmpty()) {
            refreshSlots(listView, service);
            return;
        }
        
        List<String> allSlots = service.getAllSlots();
        listView.getItems().clear();
        
        for (String slot : allSlots) {
            if (slot.toUpperCase().contains(searchText.toUpperCase())) {
                if (slot.contains("Available")) {
                    listView.getItems().add("[AVAILABLE] " + slot);
                } else {
                    listView.getItems().add("[OCCUPIED] " + slot);
                }
            }
        }
        
        if (listView.getItems().isEmpty()) {
            listView.getItems().add("No matching slots found");
        }
    }
    
    private String extractSlotNumber(String displayText) {
        String clean = displayText.replace("[AVAILABLE]", "").replace("[OCCUPIED]", "").trim();
        if (clean.contains(" - ")) {
            return clean.split(" - ")[0].trim();
        }
        return clean;
    }
    
    private Button createModernButton(String text, String color, int width) {
        Button btn = new Button(text);
        btn.setPrefWidth(width);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 13; " +
                    "-fx-font-weight: bold; -fx-padding: 10 20 10 20; -fx-background-radius: 25; " +
                    "-fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);");
        
        btn.setOnMouseEntered(e -> 
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 13; " +
                        "-fx-font-weight: bold; -fx-padding: 10 20 10 20; -fx-background-radius: 25; " +
                        "-fx-cursor: hand; -fx-scale-x: 1.02; -fx-scale-y: 1.02; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 3);")
        );
        btn.setOnMouseExited(e -> 
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 13; " +
                        "-fx-font-weight: bold; -fx-padding: 10 20 10 20; -fx-background-radius: 25; " +
                        "-fx-cursor: hand; -fx-scale-x: 1; -fx-scale-y: 1; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);")
        );
        
        return btn;
    }
    
    private void showTemporaryNotification(Label label, String message, String colorHex) {
        label.setText(message);
        label.setStyle("-fx-padding: 10 15 10 15; -fx-background-radius: 25; " +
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
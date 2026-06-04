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
import model.User;
import model.Slot;
import service.AdminService;
import service.SlotService;
import service.BookingService;
import main.App;

public class AdminDashboardUI {
    
    private App app;
    private PauseTransition notificationTimer;
    
    public AdminDashboardUI(App app) {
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
        
        Label title = new Label("ADMIN DASHBOARD");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        title.setTextFill(Color.web("#2c3e50"));
        
        Label subtitle = new Label("Smart Parking Management System");
        subtitle.setFont(Font.font("Segoe UI", 14));
        subtitle.setTextFill(Color.web("#7f8c8d"));
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button logoutButton = createModernButton("SIGN OUT", "#e74c3c");
        logoutButton.setOnAction(e -> app.showMainMenu());
        
        HBox headerContent = new HBox(20, spacer, logoutButton);
        headerContent.setAlignment(Pos.CENTER_RIGHT);
        
        header.getChildren().addAll(title, subtitle, headerContent);
        
        return header;
    }
    
    private VBox createCenterContent() {
        VBox center = new VBox(25);
        center.setStyle("-fx-padding: 30;");
        center.setAlignment(Pos.TOP_CENTER);
        
        // Statistics Cards
        HBox statsCards = createStatisticsCards();
        statsCards.setAlignment(Pos.CENTER);
        
        // Tab Pane
        TabPane tabPane = createModernTabPane();
        
        center.getChildren().addAll(statsCards, tabPane);
        
        return center;
    }
    
    private HBox createStatisticsCards() {
        HBox cardsContainer = new HBox(20);
        cardsContainer.setAlignment(Pos.CENTER);
        cardsContainer.setStyle("-fx-padding: 0 0 20 0;");
        
        AdminService adminService = new AdminService();
        var stats = adminService.getUserStatistics();
        
        long totalUsers = getLongValue(stats.get("totalUsers"));
        long totalSlots = getLongValue(stats.get("totalSlots"));
        long availableSlots = getLongValue(stats.get("availableSlots"));
        long totalBookings = getLongValue(stats.get("totalBookings"));
        double revenue = adminService.getTotalRevenue();
        
        cardsContainer.getChildren().addAll(
            createStatCard("TOTAL USERS", String.valueOf(totalUsers), "#3498db"),
            createStatCard("PARKING SLOTS", String.valueOf(totalSlots), "#2ecc71"),
            createStatCard("AVAILABLE", String.valueOf(availableSlots), "#27ae60"),
            createStatCard("BOOKINGS", String.valueOf(totalBookings), "#9b59b6"),
            createStatCard("REVENUE", "Rs. " + revenue, "#e67e22")
        );
        
        return cardsContainer;
    }
    
    private VBox createStatCard(String title, String value, String color) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15px; -fx-padding: 20;");
        card.setPrefWidth(200);
        card.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.2)));
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 12));
        titleLabel.setTextFill(Color.web(color));
        
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        valueLabel.setTextFill(Color.web("#2c3e50"));
        
        card.getChildren().addAll(titleLabel, valueLabel);
        
        return card;
    }
    
    private TabPane createModernTabPane() {
        TabPane tabPane = new TabPane();
        tabPane.setStyle("-fx-background-color: transparent; -fx-tab-min-height: 50; -fx-tab-max-height: 50;");
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        
        Tab usersTab = new Tab("USERS MANAGEMENT");
        usersTab.setClosable(false);
        usersTab.setContent(createUsersPanel());
        
        Tab slotsTab = new Tab("SLOTS MANAGEMENT");
        slotsTab.setClosable(false);
        slotsTab.setContent(createSlotsPanel());
        
        Tab bookingsTab = new Tab("BOOKINGS HISTORY");
        bookingsTab.setClosable(false);
        bookingsTab.setContent(createBookingsPanel());
        
        tabPane.getTabs().addAll(usersTab, slotsTab, bookingsTab);
        
        return tabPane;
    }
    
    private VBox createUsersPanel() {
        AdminService adminService = new AdminService();
        VBox panel = new VBox(20);
        panel.setStyle("-fx-padding: 30; -fx-background-color: white; -fx-background-radius: 15px;");
        
        // Search Section
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        
        TextField searchField = new TextField();
        searchField.setPromptText("Search by email...");
        searchField.setStyle("-fx-pref-width: 300; -fx-padding: 10; -fx-font-size: 14; " +
                           "-fx-background-radius: 25; -fx-border-radius: 25; " +
                           "-fx-border-color: #dfe6e9; -fx-border-width: 2;");
        
        Button refreshBtn = createModernButton("REFRESH", "#3498db");
        Button deleteBtn = createModernButton("DELETE USER", "#e74c3c");
        
        searchBox.getChildren().addAll(searchField, refreshBtn, deleteBtn);
        
        // Users List
        ListView<String> userListView = new ListView<>();
        userListView.setStyle("-fx-font-size: 14; -fx-background-radius: 10; -fx-padding: 10;");
        userListView.setPrefHeight(400);
        
        // Notification Label
        Label notificationLabel = new Label();
        notificationLabel.setStyle("-fx-padding: 10; -fx-background-radius: 25; -fx-font-size: 13;");
        notificationLabel.setVisible(false);
        
        refreshUsers(userListView, adminService, null);
        
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            refreshUsers(userListView, adminService, newVal);
        });
        
        refreshBtn.setOnAction(e -> {
            refreshUsers(userListView, adminService, searchField.getText());
            showTemporaryNotification(notificationLabel, "Users list refreshed successfully", "#27ae60");
        });
        
        deleteBtn.setOnAction(e -> {
            String selected = userListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                String email = extractEmailFromDisplay(selected);
                
                if (email != null && !email.isEmpty()) {
                    // Prevent deleting yourself
                    if (email.equals(app.getCurrentUserEmail())) {
                        showTemporaryNotification(notificationLabel, "You cannot delete your own account", "#e74c3c");
                        return;
                    }
                    
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("Confirm Deletion");
                    alert.setHeaderText("Delete User Account");
                    alert.setContentText("Are you sure you want to delete user: " + email + "?");
                    
                    if (alert.showAndWait().get() == ButtonType.OK) {
                        String result = adminService.deleteUser(email);
                        if (result.equals("SUCCESS")) {
                            refreshUsers(userListView, adminService, searchField.getText());
                            showTemporaryNotification(notificationLabel, "User deleted successfully", "#27ae60");
                        } else if (result.equals("LAST_ADMIN")) {
                            showTemporaryNotification(notificationLabel, "Cannot delete the last admin user", "#e74c3c");
                        } else {
                            showTemporaryNotification(notificationLabel, "Delete failed: " + result, "#e74c3c");
                        }
                    }
                } else {
                    showTemporaryNotification(notificationLabel, "Could not extract email from selection", "#e74c3c");
                }
            } else {
                showTemporaryNotification(notificationLabel, "Please select a user to delete", "#e74c3c");
            }
        });
        
        panel.getChildren().addAll(searchBox, userListView, notificationLabel);
        
        return panel;
    }
    
    private VBox createSlotsPanel() {
        SlotService slotService = new SlotService();
        VBox panel = new VBox(20);
        panel.setStyle("-fx-padding: 30; -fx-background-color: white; -fx-background-radius: 15px;");
        
        // Add Slot Section
        HBox addSection = new HBox(10);
        addSection.setAlignment(Pos.CENTER_LEFT);
        
        TextField slotField = new TextField();
        slotField.setPromptText("Slot Number (e.g., A1, B2)");
        slotField.setStyle("-fx-pref-width: 250; -fx-padding: 10; -fx-font-size: 14; " +
                          "-fx-background-radius: 25; -fx-border-radius: 25;");
        
        Button addBtn = createModernButton("ADD SLOT", "#2ecc71");
        Button refreshBtn = createModernButton("REFRESH", "#3498db");
        
        addSection.getChildren().addAll(slotField, addBtn, refreshBtn);
        
        // Slots List
        ListView<String> slotListView = new ListView<>();
        slotListView.setStyle("-fx-font-size: 14; -fx-background-radius: 10; -fx-padding: 10;");
        slotListView.setPrefHeight(400);
        
        Label notificationLabel = new Label();
        notificationLabel.setStyle("-fx-padding: 10; -fx-background-radius: 25; -fx-font-size: 13;");
        notificationLabel.setVisible(false);
        
        refreshSlots(slotListView, slotService);
        
        addBtn.setOnAction(e -> {
            String slotNumber = slotField.getText().trim().toUpperCase();
            if (slotNumber.isEmpty()) {
                showTemporaryNotification(notificationLabel, "Please enter slot number", "#e74c3c");
                return;
            }
            
            if (slotService.searchSlot(slotNumber)) {
                showTemporaryNotification(notificationLabel, "Slot already exists", "#e74c3c");
                return;
            }
            
            Slot slot = new Slot(slotNumber, "Available");
            String result = slotService.addSlot(slot);
            
            if (result.equals("SUCCESS")) {
                showTemporaryNotification(notificationLabel, "Slot added successfully", "#27ae60");
                slotField.clear();
                refreshSlots(slotListView, slotService);
            } else {
                showTemporaryNotification(notificationLabel, "Failed to add slot", "#e74c3c");
            }
        });
        
        refreshBtn.setOnAction(e -> {
            refreshSlots(slotListView, slotService);
            showTemporaryNotification(notificationLabel, "Slots refreshed", "#27ae60");
        });
        
        // Add delete functionality
        Button deleteBtn = createModernButton("DELETE SLOT", "#e74c3c");
        addSection.getChildren().add(deleteBtn);
        
        deleteBtn.setOnAction(e -> {
            String selected = slotListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                String slotNumber = extractSlotNumber(selected);
                
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Delete Slot");
                alert.setContentText("Delete slot " + slotNumber + "?");
                
                if (alert.showAndWait().get() == ButtonType.OK) {
                    String result = slotService.removeSlot(slotNumber);
                    if (result.equals("SUCCESS")) {
                        refreshSlots(slotListView, slotService);
                        showTemporaryNotification(notificationLabel, "Slot deleted", "#27ae60");
                    } else if (result.equals("SLOT_OCCUPIED")) {
                        showTemporaryNotification(notificationLabel, "Cannot delete occupied slot", "#e74c3c");
                    } else {
                        showTemporaryNotification(notificationLabel, "Slot not found", "#e74c3c");
                    }
                }
            } else {
                showTemporaryNotification(notificationLabel, "Select a slot to delete", "#e74c3c");
            }
        });
        
        panel.getChildren().addAll(addSection, slotListView, notificationLabel);
        
        return panel;
    }
    
    private VBox createBookingsPanel() {
        BookingService bookingService = new BookingService();
        VBox panel = new VBox(20);
        panel.setStyle("-fx-padding: 30; -fx-background-color: white; -fx-background-radius: 15px;");
        
        HBox buttonBar = new HBox(10);
        buttonBar.setAlignment(Pos.CENTER_RIGHT);
        
        Button refreshBtn = createModernButton("REFRESH", "#3498db");
        buttonBar.getChildren().add(refreshBtn);
        
        ListView<String> bookingListView = new ListView<>();
        bookingListView.setStyle("-fx-font-size: 14; -fx-background-radius: 10; -fx-padding: 10;");
        bookingListView.setPrefHeight(450);
        
        Label notificationLabel = new Label();
        notificationLabel.setStyle("-fx-padding: 10; -fx-background-radius: 25; -fx-font-size: 13;");
        notificationLabel.setVisible(false);
        
        refreshBookings(bookingListView, bookingService);
        
        refreshBtn.setOnAction(e -> {
            refreshBookings(bookingListView, bookingService);
            showTemporaryNotification(notificationLabel, "Bookings refreshed", "#27ae60");
        });
        
        panel.getChildren().addAll(buttonBar, bookingListView, notificationLabel);
        
        return panel;
    }
    
    private HBox createFooterSection() {
        HBox footer = new HBox();
        footer.setStyle("-fx-padding: 15; -fx-background-color: rgba(0,0,0,0.8);");
        footer.setAlignment(Pos.CENTER);
        
        Label copyright = new Label("© 2026 Smart Parking System | All Rights Reserved");
        copyright.setTextFill(Color.web("#ecf0f1"));
        copyright.setFont(Font.font("Segoe UI", 12));
        
        footer.getChildren().add(copyright);
        
        return footer;
    }
    
    private Button createModernButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 13; " +
                    "-fx-font-weight: bold; -fx-padding: 10 25 10 25; -fx-background-radius: 25; " +
                    "-fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);");
        
        btn.setOnMouseEntered(e -> 
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 13; " +
                        "-fx-font-weight: bold; -fx-padding: 10 25 10 25; -fx-background-radius: 25; " +
                        "-fx-cursor: hand; -fx-scale-x: 1.02; -fx-scale-y: 1.02;")
        );
        btn.setOnMouseExited(e -> 
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 13; " +
                        "-fx-font-weight: bold; -fx-padding: 10 25 10 25; -fx-background-radius: 25; " +
                        "-fx-cursor: hand; -fx-scale-x: 1; -fx-scale-y: 1;")
        );
        
        return btn;
    }
    
    private void showTemporaryNotification(Label label, String message, String colorHex) {
        label.setText(message);
        label.setStyle("-fx-padding: 12 20 12 20; -fx-background-radius: 25; " +
                      "-fx-background-color: " + colorHex + "; -fx-text-fill: white; " +
                      "-fx-font-size: 13; -fx-font-weight: bold; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 2);");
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
    
    private void refreshUsers(ListView<String> listView, AdminService service, String searchText) {
        listView.getItems().clear();
        try {
            for (User user : service.getAllUsers()) {
                String display = String.format("NAME: %s | EMAIL: %s | ROLE: %s", 
                                              user.getName(), user.getEmail(), user.getRole());
                if (searchText == null || searchText.isEmpty() || 
                    user.getEmail().toLowerCase().contains(searchText.toLowerCase())) {
                    listView.getItems().add(display);
                }
            }
        } catch (Exception e) {
            listView.getItems().add("Error loading users");
            e.printStackTrace();
        }
    }
    
    private void refreshSlots(ListView<String> listView, SlotService service) {
        listView.getItems().clear();
        try {
            for (String slot : service.getAllSlots()) {
                if (slot.contains("Available")) {
                    listView.getItems().add("[AVAILABLE] " + slot);
                } else {
                    listView.getItems().add("[OCCUPIED] " + slot);
                }
            }
        } catch (Exception e) {
            listView.getItems().add("Error loading slots");
            e.printStackTrace();
        }
    }
    
    private void refreshBookings(ListView<String> listView, BookingService service) {
        listView.getItems().clear();
        try {
            for (String booking : service.getBookingHistory()) {
                listView.getItems().add(booking);
            }
        } catch (Exception e) {
            listView.getItems().add("Error loading bookings");
            e.printStackTrace();
        }
    }
    
    private String extractEmailFromDisplay(String displayText) {
        try {
            // Look for EMAIL: pattern in the display text
            if (displayText.contains("EMAIL:")) {
                String[] parts = displayText.split("EMAIL:");
                if (parts.length > 1) {
                    String emailPart = parts[1].trim();
                    // Extract email until space or | or end of string
                    String[] emailParts = emailPart.split("\\s+");
                    String email = emailParts[0].trim();
                    // Remove any trailing characters
                    email = email.replace("|", "").trim();
                    if (email.contains("@")) {
                        return email;
                    }
                }
            }
            
            // Alternative: Try to find email pattern directly
            java.util.regex.Pattern emailPattern = java.util.regex.Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
            java.util.regex.Matcher matcher = emailPattern.matcher(displayText);
            if (matcher.find()) {
                return matcher.group();
            }
            
            return null;
        } catch (Exception e) {
            System.err.println("Error extracting email: " + e.getMessage());
            return null;
        }
    }
    
    private String extractSlotNumber(String displayText) {
        String clean = displayText.replace("[AVAILABLE]", "").replace("[OCCUPIED]", "").trim();
        if (clean.contains(" - ")) {
            return clean.split(" - ")[0].trim();
        }
        return clean;
    }
    
    private long getLongValue(Object value) {
        if (value == null) return 0;
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return 0;
    }
}
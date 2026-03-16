/*
 *  Shivank Gudupally
 * 2026-01-22
 * Period 6
 * Section9
 */
package gui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import db.DBManager;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainApplicationUI extends Application {

    private static String userName;
    private static String userType;
    private static String userRole;
    
    private BorderPane mainLayout;
    private TextField searchField;
    private Label statusLabel;
    private Label welcomeLabel;
    private Button connectButton;

    public static void setUserData(String name, String type, String role) {
        userName = name;
        userType = type;
        userRole = role;
        DBManager.setCurrentUser(name);
        System.out.println("User data set: " + name + " - " + type); // Debug log
    }

    @Override
    public void start(Stage primaryStage) {
        System.out.println("MainApplicationUI starting..."); // Debug log
        primaryStage.setTitle("Medical Lab Tracking System - Main Dashboard");

        String css = MainApplicationUI.class.getResource("/style.css").toExternalForm();

        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #7c3aed, #3b82f6, #06b6d4);");

        createHeader();
        createVerticalMenu();
        createDefaultCenterContent();
        createFooter();

        Scene scene = new Scene(mainLayout, 1400, 900);
        scene.getStylesheets().add(css);
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();
        System.out.println("MainApplicationUI started successfully"); // Debug log
    }

    private void createHeader() {
        HBox header = new HBox(20);
        header.setPadding(new Insets(15));
        header.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1);");
        header.setAlignment(Pos.CENTER_LEFT);

        // Logo
        ImageView logo = new ImageView();
        try {
            logo.setImage(new Image(getClass().getResourceAsStream("/lab_icon.png")));
            logo.setFitHeight(50);
            logo.setFitWidth(50);
        } catch (Exception e) {
            Label logoText = new Label("🏥");
            logoText.setFont(Font.font("Arial", FontWeight.BOLD, 30));
            logoText.setTextFill(Color.WHITE);
            header.getChildren().add(logoText);
        }

        // Application Title
        VBox titleBox = new VBox(5);
        Label appTitle = new Label("MEDICAL LAB TRACKING SYSTEM");
        appTitle.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        appTitle.setTextFill(Color.WHITE);
        
        Label subTitle = new Label("Comprehensive Laboratory Management Solution");
        subTitle.setFont(Font.font("Arial", 12));
        subTitle.setTextFill(Color.LIGHTGRAY);
        
        titleBox.getChildren().addAll(appTitle, subTitle);

        // Search Bar
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER);
        
        searchField = new TextField();
        searchField.setPromptText("🔍 Search...");
        searchField.getStyleClass().add("futuristic-textfield");
        searchField.setPrefWidth(300);
        searchField.setPrefHeight(35);
        
        Button searchButton = createHeaderButton("SEARCH", "#3498db");
        searchButton.setPrefWidth(100);
        searchButton.setPrefHeight(35);
        searchButton.setOnAction(e -> performSearch());
        
        searchBox.getChildren().addAll(searchField, searchButton);

        // User Info
        VBox userInfo = new VBox(5);
        userInfo.setAlignment(Pos.CENTER_RIGHT);
        
        welcomeLabel = new Label("Welcome, " + (userName != null ? userName : "Guest"));
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        welcomeLabel.setTextFill(Color.WHITE);
        
        Label roleLabel = new Label("Role: " + (userRole != null ? userRole : userType));
        roleLabel.setFont(Font.font("Arial", 12));
        roleLabel.setTextFill(Color.LIGHTGRAY);
        
        userInfo.getChildren().addAll(welcomeLabel, roleLabel);

        // Layout organization
        HBox leftSection = new HBox(20, logo, titleBox);
        leftSection.setAlignment(Pos.CENTER_LEFT);
        
        HBox centerSection = new HBox(searchBox);
        centerSection.setAlignment(Pos.CENTER);
        
        HBox rightSection = new HBox(userInfo);
        rightSection.setAlignment(Pos.CENTER_RIGHT);
        
        GridPane headerGrid = new GridPane();
        headerGrid.setHgap(20);
        headerGrid.setPadding(new Insets(0, 20, 0, 20));
        
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHgrow(Priority.ALWAYS);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHgrow(Priority.ALWAYS);
        ColumnConstraints col3 = new ColumnConstraints();
        col3.setHgrow(Priority.ALWAYS);
        
        headerGrid.getColumnConstraints().addAll(col1, col2, col3);
        headerGrid.add(leftSection, 0, 0);
        headerGrid.add(centerSection, 1, 0);
        headerGrid.add(rightSection, 2, 0);
        
        header.getChildren().add(headerGrid);
        mainLayout.setTop(header);
    }
    
    private void createVerticalMenu() {
        VBox menuContainer = new VBox(0);
        menuContainer.setPrefWidth(250);
        menuContainer.setStyle("-fx-background-color: rgba(0, 0, 0, 0.2);");
        menuContainer.setPadding(new Insets(20, 0, 20, 0));
        
        Label menuTitle = new Label("MAIN MENU");
        menuTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        menuTitle.setTextFill(Color.LIGHTCYAN);
        menuTitle.setPadding(new Insets(0, 0, 20, 20));
        menuTitle.setStyle("-fx-border-color: rgba(255,255,255,0.1); -fx-border-width: 0 0 1 0; -fx-padding: 0 0 10 20;");
        
        ScrollPane menuScroll = new ScrollPane();
        menuScroll.setFitToWidth(true);
        menuScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        VBox menuItems = new VBox(10);
        menuItems.setPadding(new Insets(10, 0, 10, 0));
        
        // DATABASE SECTION
        TitledPane dbSection = createMenuSection("🗄️ DATABASE", "#FFA500");
        VBox dbItems = new VBox(0);
        
        connectButton = createMenuItemButton(DBManager.isConnected() ? "🔌 Disconnect" : "🔌 Connect");
        connectButton.setOnAction(e -> toggleConnection());
        
        dbItems.getChildren().add(connectButton);
        dbSection.setContent(dbItems);
        
        // REGISTRATION SECTION
        TitledPane regSection = createMenuSection("📝 REGISTRATION", "#00FF7F");
        VBox regItems = new VBox(0);
        
        Button doctorRegBtn = createMenuItemButton("👨‍⚕️ Doctor Registration");
        doctorRegBtn.setOnAction(e -> DoctorForm.show());
        
        Button patientRegBtn = createMenuItemButton("👤 Patient Registration");
        patientRegBtn.setOnAction(e -> PatientForm.show());
        
        regItems.getChildren().addAll(doctorRegBtn, patientRegBtn);
        regSection.setContent(regItems);
        
        // REPORTS SECTION
        TitledPane reportsSection = createMenuSection("📊 REPORTS", "#FFD700");
        VBox reportItems = new VBox(0);
        
        Button patientReportsBtn = createMenuItemButton("👥 Patient Records");
        patientReportsBtn.setOnAction(e -> PatientGridView.show());
        
        Button doctorDetailsBtn = createMenuItemButton("👨‍⚕️ Doctor Details");
        doctorDetailsBtn.setOnAction(e -> DoctorGridView.show());
        
        reportItems.getChildren().addAll(patientReportsBtn, doctorDetailsBtn);
        reportsSection.setContent(reportItems);
        
        // MASTER DETAILS SECTION
        TitledPane masterSection = createMenuSection("⚙️ MASTER DETAILS", "#40E0D0");
        VBox masterItems = new VBox(0);
        
        Button testTypesBtn = createMenuItemButton("🧪 Test Types");
        testTypesBtn.setOnAction(e -> showTestTypes());
        
        Button specializationsBtn = createMenuItemButton("🎓 Specializations");
        specializationsBtn.setOnAction(e -> showSpecializations());
        
        masterItems.getChildren().addAll(testTypesBtn, specializationsBtn);
        masterSection.setContent(masterItems);
        
        // SYSTEM SECTION
        TitledPane systemSection = createMenuSection("⚙️ SYSTEM", "#FF6347");
        VBox systemItems = new VBox(0);
        
        Button settingsBtn = createMenuItemButton("⚙️ Settings");
        settingsBtn.setOnAction(e -> showSettings());
        
        Button helpBtn = createMenuItemButton("❓ Help");
        helpBtn.setOnAction(e -> showHelp());
        
        Button logoutBtn = createMenuItemButton("🚪 Logout");
        logoutBtn.setOnAction(e -> logout());
        
        systemItems.getChildren().addAll(settingsBtn, helpBtn, logoutBtn);
        systemSection.setContent(systemItems);
        
        menuItems.getChildren().addAll(dbSection, regSection, reportsSection, masterSection, systemSection);
        menuScroll.setContent(menuItems);
        
        menuContainer.getChildren().addAll(menuTitle, menuScroll);
        VBox.setVgrow(menuScroll, Priority.ALWAYS);
        mainLayout.setLeft(menuContainer);
    }
    
    private TitledPane createMenuSection(String title, String color) {
        TitledPane section = new TitledPane(title, null);
        section.setExpanded(true);
        section.setAnimated(true);
        section.setStyle(String.format(
            "-fx-text-fill: %s; -fx-font-weight: bold; -fx-font-size: 14px; "
            + "-fx-background-color: transparent; -fx-border-color: transparent; "
            + "-fx-arrow-color: %s;",
            color, color
        ));
        return section;
    }
    
    private void createDefaultCenterContent() {
        VBox dashboardContent = new VBox(30);
        dashboardContent.setPadding(new Insets(40));
        dashboardContent.setAlignment(Pos.TOP_CENTER);
        
        Label dashboardTitle = new Label("DASHBOARD OVERVIEW");
        dashboardTitle.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        dashboardTitle.setTextFill(Color.WHITE);
        
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy - hh:mm a"));
        Label welcomeMsg = new Label("Welcome to Medical Lab Tracking System\n" + time);
        welcomeMsg.setFont(Font.font("Arial", 16));
        welcomeMsg.setTextFill(Color.LIGHTGRAY);
        
        // Statistics grid
        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(30);
        statsGrid.setVgap(20);
        statsGrid.setAlignment(Pos.CENTER);
        statsGrid.setPadding(new Insets(30));
        statsGrid.setStyle("-fx-background-color: rgba(255, 255, 255, 0.05); -fx-background-radius: 15;");
        
        VBox patientsCard = createStatCard("👥 Total Patients", "0", "#3498db");
        VBox doctorsCard = createStatCard("👨‍⚕️ Total Doctors", "0", "#2ecc71");
        VBox testsCard = createStatCard("🧪 Total Tests", "0", "#9b59b6");
        VBox pendingCard = createStatCard("⏳ Pending Tests", "0", "#f39c12");
        VBox todayCard = createStatCard("📅 Today's Tests", "0", "#e74c3c");
        VBox completedCard = createStatCard("✅ Completed", "0", "#1abc9c");
        
        statsGrid.add(patientsCard, 0, 0);
        statsGrid.add(doctorsCard, 1, 0);
        statsGrid.add(testsCard, 2, 0);
        statsGrid.add(pendingCard, 0, 1);
        statsGrid.add(todayCard, 1, 1);
        statsGrid.add(completedCard, 2, 1);
        
        Label recentActivity = new Label("📈 RECENT ACTIVITY");
        recentActivity.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        recentActivity.setTextFill(Color.WHITE);
        
        VBox activityList = new VBox(10);
        activityList.setPadding(new Insets(20));
        activityList.setStyle("-fx-background-color: rgba(255, 255, 255, 0.05); -fx-background-radius: 10;");
        
        try {
            if (DBManager.isConnected()) {
                ResultSet rs = DBManager.getRecentActivity();
                int count = 0;
                while (rs.next() && count < 5) {
                    String activity = rs.getString("activity");
                    String timestamp = rs.getString("timestamp");
                    Label item = createActivityItem("• " + activity + (timestamp != null ? " (" + timestamp + ")" : ""));
                    activityList.getChildren().add(item);
                    count++;
                }
            }
            if (activityList.getChildren().isEmpty()) {
                activityList.getChildren().add(createActivityItem("• System ready"));
                activityList.getChildren().add(createActivityItem("• Welcome " + (userName != null ? userName : "User")));
            }
        } catch (SQLException e) {
            activityList.getChildren().add(createActivityItem("• System ready"));
        }
        
        dashboardContent.getChildren().addAll(dashboardTitle, welcomeMsg, statsGrid, recentActivity, activityList);
        
        ScrollPane scrollPane = new ScrollPane(dashboardContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        mainLayout.setCenter(scrollPane);
        
        loadStatistics(patientsCard, doctorsCard, testsCard, pendingCard, todayCard, completedCard);
    }
    
    private void createFooter() {
        HBox footer = new HBox();
        footer.setPadding(new Insets(15));
        footer.setStyle("-fx-background-color: rgba(0, 0, 0, 0.3);");
        footer.setAlignment(Pos.CENTER);
        
        HBox footerContent = new HBox(30);
        footerContent.setAlignment(Pos.CENTER);
        
        Label copyright = new Label("© 2024 Medical Lab Tracking System");
        copyright.setFont(Font.font("Arial", 12));
        copyright.setTextFill(Color.LIGHTGRAY);
        
        Label version = new Label("Version: 2.0");
        version.setFont(Font.font("Arial", 12));
        version.setTextFill(Color.LIGHTGRAY);
        
        statusLabel = new Label("Status: " + (DBManager.isConnected() ? "🟢 Connected" : "🔴 Disconnected"));
        statusLabel.setFont(Font.font("Arial", 12));
        statusLabel.setTextFill(Color.LIGHTGRAY);
        
        footerContent.getChildren().addAll(copyright, new Separator(), version, new Separator(), statusLabel);
        footer.getChildren().add(footerContent);
        
        mainLayout.setBottom(footer);
    }
    
    private void toggleConnection() {
        if (DBManager.isConnected()) {
            DBManager.disconnect();
            connectButton.setText("🔌 Connect");
            showInfoAlert("Disconnected from database.");
        } else {
            if (DBManager.connect()) {
                connectButton.setText("🔌 Disconnect");
                showSuccessAlert("Connected to database successfully!");
                loadStatistics(null, null, null, null, null, null);
            } else {
                showErrorAlert("Failed to connect to database.");
            }
        }
        refreshFooterStatus();
    }
    
    private Button createMenuItemButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(230);
        button.setPrefHeight(40);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 10 20;");
        
        button.setOnMouseEntered(e -> {
            button.setStyle("-fx-background-color: rgba(255, 255, 255, 0.15); "
                    + "-fx-text-fill: white; -fx-font-size: 13px; "
                    + "-fx-border-color: rgba(255, 255, 255, 0.2); -fx-border-radius: 0; "
                    + "-fx-border-width: 0 0 0 3; -fx-border-color: #3498db; "
                    + "-fx-padding: 10 20;");
        });
        
        button.setOnMouseExited(e -> {
            button.setStyle("-fx-background-color: transparent; "
                    + "-fx-text-fill: white; -fx-font-size: 13px; "
                    + "-fx-border-color: transparent; -fx-border-radius: 0; "
                    + "-fx-padding: 10 20;");
        });
        
        return button;
    }
    
    private Button createHeaderButton(String text, String color) {
        Button button = new Button(text);
        button.setStyle(String.format(
                "-fx-background-color: linear-gradient(to right, %s, derive(%s, -20%%)); "
                + "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px; "
                + "-fx-padding: 8 15; -fx-background-radius: 5;",
                color, color
        ));
        return button;
    }
    
    private VBox createStatCard(String title, String value, String color) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER);
        card.setPrefSize(180, 120);
        card.setStyle(String.format(
                "-fx-background-color: rgba(255, 255, 255, 0.1); "
                + "-fx-background-radius: 10; "
                + "-fx-border-color: %s; -fx-border-radius: 10; -fx-border-width: 2;",
                color
        ));
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        titleLabel.setTextFill(Color.WHITE);
        
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        valueLabel.setTextFill(Color.WHITE);
        
        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }
    
    private Label createActivityItem(String text) {
        Label item = new Label(text);
        item.setFont(Font.font("Arial", 13));
        item.setTextFill(Color.LIGHTGRAY);
        item.setPadding(new Insets(5, 0, 5, 0));
        return item;
    }
    
    private void loadStatistics(VBox patientsCard, VBox doctorsCard, VBox testsCard, 
                              VBox pendingCard, VBox todayCard, VBox completedCard) {
        new Thread(() -> {
            try {
                if (DBManager.isConnected()) {
                    int totalPatients = DBManager.getTotalPatients();
                    int totalDoctors = DBManager.getTotalDoctors();
                    int totalTests = DBManager.getTotalTests();
                    int pendingTests = DBManager.getPendingTests();
                    int todaysTests = DBManager.getTodaysTests();
                    int completedToday = DBManager.getCompletedToday();
                    
                    Platform.runLater(() -> {
                        if (patientsCard != null) {
                            ((Label)patientsCard.getChildren().get(1)).setText(String.valueOf(totalPatients));
                        }
                        if (doctorsCard != null) {
                            ((Label)doctorsCard.getChildren().get(1)).setText(String.valueOf(totalDoctors));
                        }
                        if (testsCard != null) {
                            ((Label)testsCard.getChildren().get(1)).setText(String.valueOf(totalTests));
                        }
                        if (pendingCard != null) {
                            ((Label)pendingCard.getChildren().get(1)).setText(String.valueOf(pendingTests));
                        }
                        if (todayCard != null) {
                            ((Label)todayCard.getChildren().get(1)).setText(String.valueOf(todaysTests));
                        }
                        if (completedCard != null) {
                            ((Label)completedCard.getChildren().get(1)).setText(String.valueOf(completedToday));
                        }
                    });
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }).start();
    }
    
    private void refreshFooterStatus() {
        if (statusLabel != null) {
            statusLabel.setText("Status: " + (DBManager.isConnected() ? "🟢 Connected" : "🔴 Disconnected"));
        }
    }
    
    private void performSearch() {
        String searchTerm = searchField.getText().trim();
        if (!searchTerm.isEmpty()) {
            showInfoAlert("Searching for: " + searchTerm);
        }
    }
    
    private void showTestTypes() {
        showInfoAlert("Test Types - Coming Soon");
    }
    
    private void showSpecializations() {
        showInfoAlert("Specializations - Coming Soon");
    }
    
    private void showSettings() {
        showInfoAlert("Settings - Coming Soon");
    }
    
    private void showHelp() {
        showInfoAlert("Help - Coming Soon");
    }
    
    private void logout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Logout");
        confirm.setHeaderText("Confirm Logout");
        confirm.setContentText("Are you sure you want to logout?");
        
        if (confirm.showAndWait().get() == ButtonType.OK) {
            DBManager.disconnect();
            Platform.exit();
        }
    }
    
    private void showSuccessAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText("✅ Success");
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void showErrorAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("❌ Error");
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void showInfoAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void openMainApplication(String username, String userType, String userRole) {
        System.out.println("openMainApplication called with: " + username + ", " + userType); // Debug log
        MainApplicationUI.setUserData(username, userType, userRole);
        
        Platform.runLater(() -> {
            try {
                Stage mainStage = new Stage();
                MainApplicationUI mainApp = new MainApplicationUI();
                mainApp.start(mainStage);
                System.out.println("Main application stage created and started"); // Debug log
            } catch (Exception e) {
                e.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Failed to Launch Main Application");
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
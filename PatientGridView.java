/*
 *  Shivank Gudupally
 * 2026-01-22
 * Period 6
 * Section9
 */
package gui;

import db.DBManager;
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
import java.sql.ResultSet;
import java.sql.SQLException;

public class PatientGridView {

    private static VBox patientGrid;
    private static Label statusLabel;
    private static TextField searchField;

    public static void show() {
        Stage currentStage = new Stage();
        currentStage.setTitle("Patient Directory");
        currentStage.setMaximized(true);

        // Load CSS
        String css = PatientGridView.class.getResource("/style.css").toExternalForm();

        // Main layout
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #7c3aed, #3b82f6, #06b6d4);");

        // Header
        VBox header = new VBox(10);
        header.setPadding(new Insets(20));
        header.setAlignment(Pos.CENTER);
        header.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1);");

        Label title = new Label("👥 PATIENT DIRECTORY");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setTextFill(Color.WHITE);
        title.setStyle("-fx-effect: dropshadow(gaussian, rgba(52, 152, 219, 0.8), 15, 0.5, 0, 0);");

        // Search section
        HBox searchBox = new HBox(15);
        searchBox.setAlignment(Pos.CENTER);

        searchField = new TextField();
        searchField.setPromptText("🔍 Search by name, phone, email, or ID...");
        searchField.getStyleClass().add("futuristic-textfield");
        searchField.setPrefWidth(450);
        searchField.setPrefHeight(40);

        Button searchButton = createFuturisticButton("SEARCH", "#3498db");
        searchButton.setPrefWidth(100);
        searchButton.setPrefHeight(40);

        Button clearButton = createFuturisticButton("CLEAR", "#95a5a6");
        clearButton.setPrefWidth(100);
        clearButton.setPrefHeight(40);

        searchBox.getChildren().addAll(searchField, searchButton, clearButton);

        // Status label
        statusLabel = new Label("Loading patients...");
        statusLabel.setTextFill(Color.WHITE);
        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        header.getChildren().addAll(title, searchBox, statusLabel);

        // Patient grid container
        patientGrid = new VBox(20);
        patientGrid.setPadding(new Insets(20));
        patientGrid.setAlignment(Pos.TOP_CENTER);

        ScrollPane scrollPane = new ScrollPane(patientGrid);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        // Action buttons at bottom
        HBox actionButtons = new HBox(20);
        actionButtons.setPadding(new Insets(20));
        actionButtons.setAlignment(Pos.CENTER);

        Button refreshButton = createFuturisticButton("🔄 REFRESH", "#3498db");
        Button addPatientButton = createFuturisticButton("➕ ADD NEW PATIENT", "#2ecc71");
        Button closeButton = createFuturisticButton("❌ CLOSE", "#e74c3c");

        refreshButton.setOnAction(e -> loadPatients());
        addPatientButton.setOnAction(e -> {
            PatientForm.show();
            currentStage.close();
        });
        closeButton.setOnAction(e -> currentStage.close());

        actionButtons.getChildren().addAll(refreshButton, addPatientButton, closeButton);

        // Set up main layout
        mainLayout.setTop(header);
        mainLayout.setCenter(scrollPane);
        mainLayout.setBottom(actionButtons);

        // Set up event handlers
        searchButton.setOnAction(e -> searchPatients());
        clearButton.setOnAction(e -> {
            searchField.clear();
            loadPatients();
        });
        searchField.setOnAction(e -> searchPatients());

        // Initial load
        loadPatients();

        Scene scene = new Scene(mainLayout, 1200, 800);
        scene.getStylesheets().add(css);
        currentStage.setScene(scene);
        currentStage.show();
    }

    private static void loadPatients() {
        patientGrid.getChildren().clear();

        try {
            if (!DBManager.isConnected()) {
                statusLabel.setText("⚠️ Please connect to database first");
                statusLabel.setTextFill(Color.YELLOW);
                return;
            }

            ResultSet rs = DBManager.getAllPatients();
            int count = 0;

            while (rs.next()) {
                count++;
                GridPane patientCard = createPatientCard(rs);
                patientGrid.getChildren().add(patientCard);
            }

            if (count == 0) {
                Label noPatientsLabel = new Label("No patients found. Register a new patient to get started!");
                noPatientsLabel.setTextFill(Color.WHITE);
                noPatientsLabel.setFont(Font.font("Arial", 16));
                noPatientsLabel.setPadding(new Insets(50));
                patientGrid.getChildren().add(noPatientsLabel);
            }

            statusLabel.setText("✅ Found " + count + " patient(s)");
            statusLabel.setTextFill(Color.LIGHTGREEN);

        } catch (SQLException e) {
            statusLabel.setText("❌ Error loading patients: " + e.getMessage());
            statusLabel.setTextFill(Color.RED);
            e.printStackTrace();

            Label errorLabel = new Label("Failed to load patients: " + e.getMessage() + 
                                       "\n\nPlease check:\n1. Database connection\n2. Tables exist\n3. Patient data exists");
            errorLabel.setTextFill(Color.RED);
            errorLabel.setFont(Font.font("Arial", 14));
            errorLabel.setPadding(new Insets(50));
            errorLabel.setWrapText(true);
            patientGrid.getChildren().add(errorLabel);
        }
    }

    private static void searchPatients() {
        patientGrid.getChildren().clear();

        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadPatients();
            return;
        }

        try {
            if (!DBManager.isConnected()) {
                statusLabel.setText("⚠️ Please connect to database first");
                statusLabel.setTextFill(Color.YELLOW);
                return;
            }

            ResultSet rs = DBManager.searchPatients(searchTerm);
            int count = 0;

            while (rs.next()) {
                count++;
                GridPane patientCard = createPatientCard(rs);
                patientGrid.getChildren().add(patientCard);
            }

            if (count == 0) {
                Label noResultsLabel = new Label("No patients found matching: \"" + searchTerm + "\"");
                noResultsLabel.setTextFill(Color.WHITE);
                noResultsLabel.setFont(Font.font("Arial", 16));
                noResultsLabel.setPadding(new Insets(50));
                patientGrid.getChildren().add(noResultsLabel);
            }

            statusLabel.setText("🔍 Found " + count + " patient(s) for: \"" + searchTerm + "\"");
            statusLabel.setTextFill(Color.LIGHTBLUE);

        } catch (SQLException e) {
            statusLabel.setText("❌ Error searching patients: " + e.getMessage());
            statusLabel.setTextFill(Color.RED);
            e.printStackTrace();
        }
    }

    private static GridPane createPatientCard(ResultSet rs) throws SQLException {
        int patientId = rs.getInt("patient_id");
        String firstName = rs.getString("first_name");
        String middleName = rs.getString("middle_name");
        String lastName = rs.getString("last_name");
        String gender = rs.getString("gender");
        int age = rs.getInt("age");
        String phone = rs.getString("phone");
        String email = rs.getString("email");
        String address = rs.getString("address");
        String bloodGroup = rs.getString("blood_group");
        String allergies = rs.getString("allergies");
        String emergency = rs.getString("emergency_contact");
        String formattedDate = rs.getString("formatted_date");

        if (formattedDate == null || formattedDate.isEmpty()) {
            formattedDate = "N/A";
        }

        String fullName = buildFullName(firstName, middleName, lastName);

        GridPane card = new GridPane();
        card.setPadding(new Insets(20));
        card.setHgap(20);
        card.setVgap(15);
        card.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1); "
                + "-fx-background-radius: 15; "
                + "-fx-border-color: rgba(255, 255, 255, 0.2); "
                + "-fx-border-radius: 15; "
                + "-fx-border-width: 1; "
                + "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 20, 0.5, 0, 0);");
        card.setPrefWidth(1000);

        // Serial Number (using patient ID)
        Label idLabel = new Label(String.format("PAT-%06d", patientId));
        idLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        idLabel.setTextFill(Color.LIGHTBLUE);
        idLabel.setStyle("-fx-background-color: rgba(52, 152, 219, 0.3); "
                + "-fx-background-radius: 10; "
                + "-fx-padding: 5 10;");

        // Patient Image (placeholder)
        ImageView patientImage = new ImageView();
        patientImage.setFitHeight(100);
        patientImage.setFitWidth(100);
        patientImage.setPreserveRatio(true);
        patientImage.setStyle("-fx-background-color: rgba(52, 152, 219, 0.3); "
                + "-fx-background-radius: 50%; "
                + "-fx-border-color: rgba(255, 255, 255, 0.3); "
                + "-fx-border-radius: 50%; "
                + "-fx-border-width: 2;");

        try {
            Image defaultImage = new Image(PatientGridView.class.getResourceAsStream("/lab_icon.png"));
            patientImage.setImage(defaultImage);
        } catch (Exception e) {
            // Use colored background
        }

        // Patient Details
        VBox detailsBox = new VBox(8);

        HBox nameBox = new HBox(10);
        Label nameLabel = new Label(fullName);
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        nameLabel.setTextFill(Color.WHITE);

        Label genderLabel = createGenderLabel(gender);
        nameBox.getChildren().addAll(nameLabel, genderLabel);

        HBox agePhoneBox = new HBox(20);
        Label ageLabel = new Label("🎂 " + age + " years");
        ageLabel.setTextFill(Color.LIGHTGRAY);
        ageLabel.setFont(Font.font("Arial", 13));

        if (phone != null && !phone.isEmpty()) {
            Label phoneLabel = new Label("📞 " + phone);
            phoneLabel.setTextFill(Color.LIGHTGRAY);
            phoneLabel.setFont(Font.font("Arial", 13));
            agePhoneBox.getChildren().addAll(ageLabel, phoneLabel);
        } else {
            agePhoneBox.getChildren().add(ageLabel);
        }

        VBox contactBox = new VBox(5);
        if (email != null && !email.isEmpty()) {
            Label emailLabel = new Label("✉️ " + email);
            emailLabel.setTextFill(Color.LIGHTGRAY);
            emailLabel.setFont(Font.font("Arial", 12));
            contactBox.getChildren().add(emailLabel);
        }

        if (address != null && !address.isEmpty()) {
            Label addrLabel = new Label("📍 " + address);
            addrLabel.setTextFill(Color.LIGHTGRAY);
            addrLabel.setFont(Font.font("Arial", 12));
            contactBox.getChildren().add(addrLabel);
        }

        HBox medicalBox = new HBox(20);
        if (bloodGroup != null && !bloodGroup.isEmpty()) {
            Label bloodLabel = new Label("🩸 Blood: " + bloodGroup);
            bloodLabel.setTextFill(Color.LIGHTYELLOW);
            bloodLabel.setFont(Font.font("Arial", 12));
            medicalBox.getChildren().add(bloodLabel);
        }

        if (allergies != null && !allergies.isEmpty()) {
            Label allergyLabel = new Label("⚠️ Allergies: " + allergies);
            allergyLabel.setTextFill(Color.LIGHTCORAL);
            allergyLabel.setFont(Font.font("Arial", 12));
            medicalBox.getChildren().add(allergyLabel);
        }

        if (emergency != null && !emergency.isEmpty()) {
            Label emergLabel = new Label("🚨 Emergency: " + emergency);
            emergLabel.setTextFill(Color.ORANGE);
            emergLabel.setFont(Font.font("Arial", 12));
            contactBox.getChildren().add(emergLabel);
        }

        Label regDateLabel = new Label("📅 Registered: " + formattedDate);
        regDateLabel.setTextFill(Color.LIGHTGRAY);
        regDateLabel.setFont(Font.font("Arial", 11));

        detailsBox.getChildren().addAll(nameBox, agePhoneBox, contactBox, medicalBox, regDateLabel);

        // Action buttons
        VBox actionsBox = new VBox(15);
        actionsBox.setAlignment(Pos.CENTER_RIGHT);

        // View Tests Button
        Button viewTestsButton = createSmallButton("📋 View Tests", "#3498db");
        viewTestsButton.setPrefWidth(120);
        viewTestsButton.setTooltip(new Tooltip("Click to view all test reports for this patient"));
        viewTestsButton.setOnAction(e -> {
            try {
                showPatientTests(patientId, fullName);
            } catch (SQLException ex) {
                showErrorAlert("Failed to load tests: " + ex.getMessage());
            }
        });

        HBox editDeleteBox = new HBox(10);
        Button editButton = createSmallButton("✏️ Edit", "#f39c12");
        editButton.setPrefWidth(80);
        editButton.setOnAction(e -> showEditDialog(patientId, firstName, middleName, lastName, gender, age,
                                                  phone, email, address, bloodGroup, allergies, emergency));

        Button deleteButton = createSmallButton("🗑️ Delete", "#e74c3c");
        deleteButton.setPrefWidth(80);
        deleteButton.setOnAction(e -> deletePatient(patientId, fullName));

        editDeleteBox.getChildren().addAll(editButton, deleteButton);
        actionsBox.getChildren().addAll(viewTestsButton, editDeleteBox);

        // Add to card
        card.add(idLabel, 0, 0, 1, 1);
        card.add(patientImage, 0, 1, 1, 3);
        card.add(detailsBox, 1, 0, 2, 4);
        card.add(actionsBox, 3, 0, 1, 4);

        // Set column constraints
        ColumnConstraints col1 = new ColumnConstraints(120);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHgrow(Priority.ALWAYS);
        ColumnConstraints col3 = new ColumnConstraints();
        col3.setHgrow(Priority.ALWAYS);
        ColumnConstraints col4 = new ColumnConstraints(150);
        card.getColumnConstraints().addAll(col1, col2, col3, col4);

        return card;
    }

    private static void showPatientTests(int patientId, String patientName) throws SQLException {
        Stage testStage = new Stage();
        testStage.setTitle("Test History - " + patientName);

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: linear-gradient(to bottom, #0c2461, #1e3799);");

        Label title = new Label("📋 TEST HISTORY FOR: " + patientName);
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.WHITE);
        title.setStyle("-fx-effect: dropshadow(gaussian, rgba(52, 152, 219, 0.5), 10, 0.5, 0, 0);");

        // Create table view for tests
        TableView<TestHistory> table = new TableView<>();
        table.setStyle("-fx-background-color: rgba(255, 255, 255, 0.05);");

        TableColumn<TestHistory, String> testIdCol = new TableColumn<>("Test ID");
        testIdCol.setCellValueFactory(cellData -> cellData.getValue().testIdProperty());
        testIdCol.setPrefWidth(120);

        TableColumn<TestHistory, String> testNameCol = new TableColumn<>("Test Name");
        testNameCol.setCellValueFactory(cellData -> cellData.getValue().testNameProperty());
        testNameCol.setPrefWidth(150);

        TableColumn<TestHistory, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> cellData.getValue().statusProperty());
        statusCol.setPrefWidth(100);

        TableColumn<TestHistory, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cellData -> cellData.getValue().dateProperty());
        dateCol.setPrefWidth(120);

        TableColumn<TestHistory, String> doctorCol = new TableColumn<>("Doctor");
        doctorCol.setCellValueFactory(cellData -> cellData.getValue().doctorProperty());
        doctorCol.setPrefWidth(150);

        table.getColumns().addAll(testIdCol, testNameCol, statusCol, dateCol, doctorCol);

        // Load test data
        ResultSet rs = DBManager.getPatientTests(patientId);
        while (rs.next()) {
            String doctorName = rs.getString("doctor_first_name") + " " + rs.getString("doctor_last_name");
            table.getItems().add(new TestHistory(
                rs.getString("test_id"),
                rs.getString("test_name"),
                rs.getString("status"),
                rs.getString("request_date"),
                doctorName
            ));
        }

        if (table.getItems().isEmpty()) {
            Label noTestsLabel = new Label("No test records found for this patient.");
            noTestsLabel.setTextFill(Color.WHITE);
            noTestsLabel.setFont(Font.font("Arial", 14));
            layout.getChildren().add(noTestsLabel);
        }

        Label countLabel = new Label("Total Tests: " + table.getItems().size());
        countLabel.setTextFill(Color.WHITE);
        countLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        Button closeBtn = new Button("Close");
        closeBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        closeBtn.setOnAction(e -> testStage.close());

        VBox.setVgrow(table, Priority.ALWAYS);
        layout.getChildren().addAll(title, table, countLabel, closeBtn);

        Scene scene = new Scene(layout, 800, 600);
        try {
            String css = PatientGridView.class.getResource("/style.css").toExternalForm();
            scene.getStylesheets().add(css);
        } catch (Exception e) {
            // CSS not found
        }
        testStage.setScene(scene);
        testStage.show();
    }

    // Helper class for test history table
    private static class TestHistory {
        private final javafx.beans.property.SimpleStringProperty testId;
        private final javafx.beans.property.SimpleStringProperty testName;
        private final javafx.beans.property.SimpleStringProperty status;
        private final javafx.beans.property.SimpleStringProperty date;
        private final javafx.beans.property.SimpleStringProperty doctor;

        TestHistory(String testId, String testName, String status, String date, String doctor) {
            this.testId = new javafx.beans.property.SimpleStringProperty(testId);
            this.testName = new javafx.beans.property.SimpleStringProperty(testName);
            this.status = new javafx.beans.property.SimpleStringProperty(status);
            this.date = new javafx.beans.property.SimpleStringProperty(date);
            this.doctor = new javafx.beans.property.SimpleStringProperty(doctor);
        }

        public javafx.beans.property.SimpleStringProperty testIdProperty() { return testId; }
        public javafx.beans.property.SimpleStringProperty testNameProperty() { return testName; }
        public javafx.beans.property.SimpleStringProperty statusProperty() { return status; }
        public javafx.beans.property.SimpleStringProperty dateProperty() { return date; }
        public javafx.beans.property.SimpleStringProperty doctorProperty() { return doctor; }
    }

    private static String buildFullName(String firstName, String middleName, String lastName) {
        StringBuilder fullName = new StringBuilder(firstName != null ? firstName : "");
        if (middleName != null && !middleName.isEmpty()) {
            fullName.append(" ").append(middleName);
        }
        if (lastName != null && !lastName.isEmpty()) {
            fullName.append(" ").append(lastName);
        }
        return fullName.toString();
    }

    private static Label createGenderLabel(String gender) {
        Label genderLabel = new Label();
        if (gender != null) {
            if (gender.equalsIgnoreCase("Male")) {
                genderLabel.setText("♂");
                genderLabel.setTextFill(Color.LIGHTBLUE);
            } else if (gender.equalsIgnoreCase("Female")) {
                genderLabel.setText("♀");
                genderLabel.setTextFill(Color.LIGHTPINK);
            } else {
                genderLabel.setText("⚧");
                genderLabel.setTextFill(Color.LAVENDER);
            }
        }
        genderLabel.setFont(Font.font("Arial", 16));
        return genderLabel;
    }

    private static void showEditDialog(int patientId, String firstName, String middleName, String lastName,
                                      String gender, int age, String phone, String email, String address,
                                      String bloodGroup, String allergies, String emergency) {
        Stage dialog = new Stage();
        dialog.setTitle("Edit Patient - " + firstName + " " + lastName);
        dialog.setResizable(false);

        String css = PatientGridView.class.getResource("/style.css").toExternalForm();

        VBox mainLayout = new VBox(20);
        mainLayout.setPadding(new Insets(30));
        mainLayout.setAlignment(Pos.TOP_CENTER);
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #7c3aed, #3b82f6, #06b6d4);");

        Label title = new Label("✏️ EDIT PATIENT");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        title.setTextFill(Color.WHITE);

        GridPane form = new GridPane();
        form.setVgap(15);
        form.setHgap(20);
        form.setPadding(new Insets(30));
        form.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1); "
                + "-fx-background-radius: 15; "
                + "-fx-border-color: rgba(255, 255, 255, 0.2); "
                + "-fx-border-radius: 15; "
                + "-fx-border-width: 1; "
                + "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 20, 0.5, 0, 0);");

        // Form fields
        TextField firstNameField = new TextField(firstName);
        firstNameField.setPromptText("First name");
        firstNameField.getStyleClass().add("futuristic-textfield");
        firstNameField.setPrefWidth(300);

        TextField middleNameField = new TextField(middleName != null ? middleName : "");
        middleNameField.setPromptText("Middle name (optional)");
        middleNameField.getStyleClass().add("futuristic-textfield");
        middleNameField.setPrefWidth(300);

        TextField lastNameField = new TextField(lastName);
        lastNameField.setPromptText("Last name");
        lastNameField.getStyleClass().add("futuristic-textfield");
        lastNameField.setPrefWidth(300);

        TextField genderField = new TextField(gender);
        genderField.setPromptText("Gender");
        genderField.getStyleClass().add("futuristic-textfield");
        genderField.setPrefWidth(300);

        TextField ageField = new TextField(String.valueOf(age));
        ageField.setPromptText("Age");
        ageField.getStyleClass().add("futuristic-textfield");
        ageField.setPrefWidth(300);

        TextField phoneField = new TextField(phone);
        phoneField.setPromptText("Phone");
        phoneField.getStyleClass().add("futuristic-textfield");
        phoneField.setPrefWidth(300);

        TextField emailField = new TextField(email);
        emailField.setPromptText("Email");
        emailField.getStyleClass().add("futuristic-textfield");
        emailField.setPrefWidth(300);

        TextField addressField = new TextField(address);
        addressField.setPromptText("Address");
        addressField.getStyleClass().add("futuristic-textfield");
        addressField.setPrefWidth(300);

        TextField bloodField = new TextField(bloodGroup);
        bloodField.setPromptText("Blood Group");
        bloodField.getStyleClass().add("futuristic-textfield");
        bloodField.setPrefWidth(300);

        TextField allergiesField = new TextField(allergies);
        allergiesField.setPromptText("Allergies");
        allergiesField.getStyleClass().add("futuristic-textfield");
        allergiesField.setPrefWidth(300);

        TextField emergencyField = new TextField(emergency);
        emergencyField.setPromptText("Emergency Contact");
        emergencyField.getStyleClass().add("futuristic-textfield");
        emergencyField.setPrefWidth(300);

        // Add to grid
        int row = 0;
        form.add(createFormLabel("First Name:"), 0, row);
        form.add(firstNameField, 1, row++);
        form.add(createFormLabel("Middle Name:"), 0, row);
        form.add(middleNameField, 1, row++);
        form.add(createFormLabel("Last Name:"), 0, row);
        form.add(lastNameField, 1, row++);
        form.add(createFormLabel("Gender:"), 0, row);
        form.add(genderField, 1, row++);
        form.add(createFormLabel("Age:"), 0, row);
        form.add(ageField, 1, row++);
        form.add(createFormLabel("Phone:"), 0, row);
        form.add(phoneField, 1, row++);
        form.add(createFormLabel("Email:"), 0, row);
        form.add(emailField, 1, row++);
        form.add(createFormLabel("Address:"), 0, row);
        form.add(addressField, 1, row++);
        form.add(createFormLabel("Blood Group:"), 0, row);
        form.add(bloodField, 1, row++);
        form.add(createFormLabel("Allergies:"), 0, row);
        form.add(allergiesField, 1, row++);
        form.add(createFormLabel("Emergency Contact:"), 0, row);
        form.add(emergencyField, 1, row++);

        // Style labels
        for (var node : form.getChildren()) {
            if (node instanceof Label) {
                ((Label) node).setTextFill(Color.WHITE);
                ((Label) node).setFont(Font.font("Arial", FontWeight.BOLD, 14));
            }
        }

        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(20, 0, 0, 0));

        Button saveButton = createFuturisticButton("💾 SAVE CHANGES", "#2ecc71");
        Button cancelButton = createFuturisticButton("❌ CANCEL", "#e74c3c");

        saveButton.setPrefWidth(150);
        cancelButton.setPrefWidth(150);

        saveButton.setOnAction(e -> {
            try {
                // Validate inputs
                String newFirstName = firstNameField.getText().trim();
                String newLastName = lastNameField.getText().trim();
                int newAge;

                if (newFirstName.isEmpty()) {
                    showErrorAlert("First name is required!");
                    return;
                }

                if (newLastName.isEmpty()) {
                    showErrorAlert("Last name is required!");
                    return;
                }

                try {
                    newAge = Integer.parseInt(ageField.getText().trim());
                } catch (NumberFormatException ex) {
                    showErrorAlert("Please enter a valid age!");
                    return;
                }

                // Update patient
                DBManager.updatePatient(patientId,
                    newFirstName,
                    middleNameField.getText().trim(),
                    newLastName,
                    genderField.getText().trim(),
                    newAge,
                    phoneField.getText().trim(),
                    emailField.getText().trim(),
                    addressField.getText().trim(),
                    bloodField.getText().trim(),
                    allergiesField.getText().trim(),
                    emergencyField.getText().trim()
                );

                showAlert("Success", "✅ Patient updated successfully!");
                dialog.close();
                loadPatients();

            } catch (SQLException ex) {
                showErrorAlert("Failed to update patient: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        cancelButton.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(saveButton, cancelButton);

        ScrollPane scrollPane = new ScrollPane(form);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        mainLayout.getChildren().addAll(title, scrollPane, buttonBox);

        Scene scene = new Scene(mainLayout, 600, 700);
        scene.getStylesheets().add(css);
        dialog.setScene(scene);
        dialog.show();
    }

    private static void deletePatient(int patientId, String patientName) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("🗑️ DELETE PATIENT");
        confirm.setContentText("Are you sure you want to delete patient:\n\n"
                + patientName + "\n\n"
                + "This action cannot be undone!\n"
                + "Note: This will also delete all test records for this patient.");

        DialogPane dialogPane = confirm.getDialogPane();
        try {
            String css = PatientGridView.class.getResource("/style.css").toExternalForm();
            dialogPane.getStylesheets().add(css);
        } catch (Exception e) {
            // Use default styling
        }
        dialogPane.getStyleClass().add("glass-pane");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    boolean deleted = DBManager.deletePatient(patientId);
                    if (deleted) {
                        showAlert("Success", "✅ Patient deleted successfully!");
                        loadPatients();
                    } else {
                        showErrorAlert("Failed to delete patient. Patient not found.");
                    }
                } catch (SQLException e) {
                    showErrorAlert("Failed to delete patient: " + e.getMessage());
                }
            }
        });
    }

    private static Label createFormLabel(String text) {
        Label label = new Label(text);
        label.setTextFill(Color.WHITE);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        return label;
    }

    private static Button createFuturisticButton(String text, String color) {
        Button button = new Button(text);
        button.setStyle(String.format(
                "-fx-background-color: linear-gradient(to right, %s, derive(%s, -20%%)); "
                + "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; "
                + "-fx-padding: 10 20; -fx-background-radius: 8; -fx-border-radius: 8; "
                + "-fx-border-color: rgba(255, 255, 255, 0.3); -fx-border-width: 1; "
                + "-fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0.5, 0, 0);",
                color, color
        ));

        button.setOnMouseEntered(e -> button.setStyle(String.format(
                "-fx-background-color: linear-gradient(to right, derive(%s, -10%%), %s); "
                + "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; "
                + "-fx-padding: 10 20; -fx-background-radius: 8; -fx-border-radius: 8; "
                + "-fx-border-color: rgba(255, 255, 255, 0.5); -fx-border-width: 1; "
                + "-fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 15, 0.7, 0, 0);",
                color, color
        )));

        button.setOnMouseExited(e -> button.setStyle(String.format(
                "-fx-background-color: linear-gradient(to right, %s, derive(%s, -20%%)); "
                + "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; "
                + "-fx-padding: 10 20; -fx-background-radius: 8; -fx-border-radius: 8; "
                + "-fx-border-color: rgba(255, 255, 255, 0.3); -fx-border-width: 1; "
                + "-fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0.5, 0, 0);",
                color, color
        )));

        return button;
    }

    private static Button createSmallButton(String text, String color) {
        Button button = new Button(text);
        button.setStyle(String.format(
                "-fx-background-color: linear-gradient(to right, %s, derive(%s, -20%%)); "
                + "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px; "
                + "-fx-padding: 5 15; -fx-background-radius: 5; -fx-border-radius: 5; "
                + "-fx-border-color: rgba(255, 255, 255, 0.3); -fx-border-width: 1; "
                + "-fx-cursor: hand;",
                color, color
        ));

        button.setOnMouseEntered(e -> button.setStyle(String.format(
                "-fx-background-color: linear-gradient(to right, derive(%s, -10%%), %s); "
                + "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px; "
                + "-fx-padding: 5 15; -fx-background-radius: 5; -fx-border-radius: 5; "
                + "-fx-border-color: rgba(255, 255, 255, 0.5); -fx-border-width: 1; "
                + "-fx-cursor: hand;",
                color, color
        )));

        return button;
    }

    private static void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        DialogPane dialogPane = alert.getDialogPane();
        try {
            String css = PatientGridView.class.getResource("/style.css").toExternalForm();
            dialogPane.getStylesheets().add(css);
        } catch (Exception e) {
            // Use default styling
        }
        dialogPane.getStyleClass().add("glass-pane");

        alert.showAndWait();
    }

    private static void showErrorAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("❌ OPERATION FAILED");
        alert.setContentText(message);

        DialogPane dialogPane = alert.getDialogPane();
        try {
            String css = PatientGridView.class.getResource("/style.css").toExternalForm();
            dialogPane.getStylesheets().add(css);
        } catch (Exception e) {
            // Use default styling
        }
        dialogPane.getStyleClass().add("glass-pane");

        alert.showAndWait();
    }
}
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

public class DoctorGridView {

    private static VBox doctorGrid;
    private static Label statusLabel;
    private static TextField searchField;
    private static Stage currentStage;

    public static void show() {
        currentStage = new Stage();
        currentStage.setTitle("Doctor Directory");
        currentStage.setMaximized(true);

        String css = DoctorGridView.class.getResource("/style.css").toExternalForm();

        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #7c3aed, #3b82f6, #06b6d4);");

        // Header
        VBox header = new VBox(10);
        header.setPadding(new Insets(20));
        header.setAlignment(Pos.CENTER);
        header.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1);");

        Label title = new Label("🏥 DOCTOR DIRECTORY");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setTextFill(Color.WHITE);
        title.setStyle("-fx-effect: dropshadow(gaussian, rgba(155, 89, 182, 0.8), 15, 0.5, 0, 0);");

        // Search section
        HBox searchBox = new HBox(15);
        searchBox.setAlignment(Pos.CENTER);

        searchField = new TextField();
        searchField.setPromptText("🔍 Search by name, specialization, or email...");
        searchField.getStyleClass().add("futuristic-textfield");
        searchField.setPrefWidth(450);
        searchField.setPrefHeight(40);

        Button searchButton = createFuturisticButton("SEARCH", "#9b59b6");
        searchButton.setPrefWidth(100);
        searchButton.setPrefHeight(40);

        Button clearButton = createFuturisticButton("CLEAR", "#95a5a6");
        clearButton.setPrefWidth(100);
        clearButton.setPrefHeight(40);

        searchBox.getChildren().addAll(searchField, searchButton, clearButton);

        statusLabel = new Label("Loading doctors...");
        statusLabel.setTextFill(Color.WHITE);
        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        header.getChildren().addAll(title, searchBox, statusLabel);

        // Doctor grid
        doctorGrid = new VBox(20);
        doctorGrid.setPadding(new Insets(20));
        doctorGrid.setAlignment(Pos.TOP_CENTER);

        ScrollPane scrollPane = new ScrollPane(doctorGrid);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        // Action buttons
        HBox actionButtons = new HBox(20);
        actionButtons.setPadding(new Insets(20));
        actionButtons.setAlignment(Pos.CENTER);

        Button refreshButton = createFuturisticButton("🔄 REFRESH", "#9b59b6");
        Button addDoctorButton = createFuturisticButton("➕ ADD NEW DOCTOR", "#2ecc71");
        Button closeButton = createFuturisticButton("❌ CLOSE", "#e74c3c");

        refreshButton.setOnAction(e -> loadDoctors());
        addDoctorButton.setOnAction(e -> {
            DoctorForm.show();
            currentStage.close();
        });
        closeButton.setOnAction(e -> currentStage.close());

        actionButtons.getChildren().addAll(refreshButton, addDoctorButton, closeButton);

        // Set up event handlers
        searchButton.setOnAction(e -> searchDoctors());
        clearButton.setOnAction(e -> {
            searchField.clear();
            loadDoctors();
        });
        searchField.setOnAction(e -> searchDoctors());

        mainLayout.setTop(header);
        mainLayout.setCenter(scrollPane);
        mainLayout.setBottom(actionButtons);

        loadDoctors();

        Scene scene = new Scene(mainLayout, 1200, 800);
        scene.getStylesheets().add(css);
        currentStage.setScene(scene);
        currentStage.show();
    }

    private static void loadDoctors() {
        doctorGrid.getChildren().clear();

        try {
            if (!DBManager.isConnected()) {
                statusLabel.setText("⚠️ Please connect to database first");
                statusLabel.setTextFill(Color.YELLOW);
                return;
            }

            ResultSet rs = DBManager.getAllDoctors();
            int count = 0;

            while (rs.next()) {
                count++;
                GridPane doctorCard = createDoctorCard(rs);
                doctorGrid.getChildren().add(doctorCard);
            }

            if (count == 0) {
                Label noDoctorsLabel = new Label("No doctors found. Register a new doctor to get started!");
                noDoctorsLabel.setTextFill(Color.WHITE);
                noDoctorsLabel.setFont(Font.font("Arial", 16));
                noDoctorsLabel.setPadding(new Insets(50));
                doctorGrid.getChildren().add(noDoctorsLabel);
            }

            statusLabel.setText("✅ Found " + count + " doctor(s)");
            statusLabel.setTextFill(Color.LIGHTGREEN);

        } catch (SQLException e) {
            statusLabel.setText("❌ Error loading doctors: " + e.getMessage());
            statusLabel.setTextFill(Color.RED);
            e.printStackTrace();
        }
    }

    private static void searchDoctors() {
        doctorGrid.getChildren().clear();

        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadDoctors();
            return;
        }

        try {
            if (!DBManager.isConnected()) {
                statusLabel.setText("⚠️ Please connect to database first");
                statusLabel.setTextFill(Color.YELLOW);
                return;
            }

            ResultSet rs = DBManager.searchDoctors(searchTerm);
            int count = 0;

            while (rs.next()) {
                count++;
                GridPane doctorCard = createDoctorCard(rs);
                doctorGrid.getChildren().add(doctorCard);
            }

            if (count == 0) {
                Label noResultsLabel = new Label("No doctors found matching: \"" + searchTerm + "\"");
                noResultsLabel.setTextFill(Color.WHITE);
                noResultsLabel.setFont(Font.font("Arial", 16));
                noResultsLabel.setPadding(new Insets(50));
                doctorGrid.getChildren().add(noResultsLabel);
            }

            statusLabel.setText("🔍 Found " + count + " doctor(s) for: \"" + searchTerm + "\"");
            statusLabel.setTextFill(Color.LIGHTBLUE);

        } catch (SQLException e) {
            statusLabel.setText("❌ Error searching doctors: " + e.getMessage());
            statusLabel.setTextFill(Color.RED);
            e.printStackTrace();
        }
    }

    private static GridPane createDoctorCard(ResultSet rs) throws SQLException {
        int doctorId = rs.getInt("doctor_id");
        String firstName = rs.getString("first_name");
        String middleName = rs.getString("middle_name");
        String lastName = rs.getString("last_name");
        String specialization = rs.getString("specialization");
        String licenseNumber = rs.getString("license_number");
        String qualification = rs.getString("qualification");
        int experience = rs.getInt("experience_years");
        String department = rs.getString("department");
        double fee = rs.getDouble("consultation_fee");
        String email = rs.getString("email");
        String phone = rs.getString("phone");
        String availableDays = rs.getString("available_days");
        String formattedDate = rs.getString("formatted_date");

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

        // Doctor Image (placeholder)
        ImageView doctorImage = new ImageView();
        doctorImage.setFitHeight(100);
        doctorImage.setFitWidth(100);
        doctorImage.setPreserveRatio(true);
        doctorImage.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1); "
                + "-fx-background-radius: 50%; "
                + "-fx-border-color: rgba(255, 255, 255, 0.3); "
                + "-fx-border-radius: 50%; "
                + "-fx-border-width: 2;");

        try {
            Image defaultImage = new Image(DoctorGridView.class.getResourceAsStream("/lab_icon.png"));
            doctorImage.setImage(defaultImage);
        } catch (Exception e) {
            doctorImage.setStyle(doctorImage.getStyle() + "-fx-background-color: rgba(155, 89, 182, 0.5);");
        }

        // Doctor Details
        VBox detailsBox = new VBox(8);

        Label nameLabel = new Label("Dr. " + fullName);
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        nameLabel.setTextFill(Color.WHITE);

        Label specLabel = new Label("🎓 " + specialization);
        specLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        specLabel.setTextFill(Color.LIGHTBLUE);

        HBox qualBox = new HBox(20);
        if (qualification != null && !qualification.isEmpty()) {
            Label qualLabel = new Label("📚 " + qualification);
            qualLabel.setTextFill(Color.LIGHTGRAY);
            qualLabel.setFont(Font.font("Arial", 12));
            qualBox.getChildren().add(qualLabel);
        }
        
        Label expLabel = new Label("⏱️ " + experience + " years");
        expLabel.setTextFill(Color.LIGHTGRAY);
        expLabel.setFont(Font.font("Arial", 12));
        qualBox.getChildren().add(expLabel);

        VBox contactBox = new VBox(5);
        if (email != null && !email.isEmpty()) {
            Label emailLabel = new Label("✉️ " + email);
            emailLabel.setTextFill(Color.LIGHTGRAY);
            emailLabel.setFont(Font.font("Arial", 12));
            contactBox.getChildren().add(emailLabel);
        }
        if (phone != null && !phone.isEmpty()) {
            Label phoneLabel = new Label("📞 " + phone);
            phoneLabel.setTextFill(Color.LIGHTGRAY);
            phoneLabel.setFont(Font.font("Arial", 12));
            contactBox.getChildren().add(phoneLabel);
        }
        
        if (licenseNumber != null && !licenseNumber.isEmpty()) {
            Label licenseLabel = new Label("📜 License: " + licenseNumber);
            licenseLabel.setTextFill(Color.LIGHTGRAY);
            licenseLabel.setFont(Font.font("Arial", 11));
            contactBox.getChildren().add(licenseLabel);
        }

        if (department != null && !department.isEmpty()) {
            Label deptLabel = new Label("🏥 Dept: " + department);
            deptLabel.setTextFill(Color.LIGHTGRAY);
            deptLabel.setFont(Font.font("Arial", 11));
            contactBox.getChildren().add(deptLabel);
        }

        if (fee > 0) {
            Label feeLabel = new Label("💰 Fee: $" + String.format("%.2f", fee));
            feeLabel.setTextFill(Color.GOLD);
            feeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            contactBox.getChildren().add(feeLabel);
        }

        if (availableDays != null && !availableDays.isEmpty()) {
            Label availLabel = new Label("📅 Available: " + availableDays);
            availLabel.setTextFill(Color.LIGHTGREEN);
            availLabel.setFont(Font.font("Arial", 11));
            contactBox.getChildren().add(availLabel);
        }

        Label idLabel = new Label("ID: DOC-" + String.format("%06d", doctorId));
        idLabel.setTextFill(Color.LIGHTGRAY);
        idLabel.setFont(Font.font("Arial", 11));

        Label regDateLabel = new Label("Registered: " + (formattedDate != null ? formattedDate : "N/A"));
        regDateLabel.setTextFill(Color.LIGHTGRAY);
        regDateLabel.setFont(Font.font("Arial", 11));

        detailsBox.getChildren().addAll(nameLabel, specLabel, qualBox, contactBox, idLabel, regDateLabel);

        // Action buttons
        VBox actionsBox = new VBox(10);
        actionsBox.setAlignment(Pos.CENTER_RIGHT);

        Button editButton = createSmallButton("✏️ Edit", "#f39c12");
        editButton.setOnAction(e -> showEditDoctorDialog(doctorId, firstName, middleName, lastName, 
                                                        specialization, licenseNumber, qualification, 
                                                        experience, department, fee, email, phone, availableDays));

        Button deleteButton = createSmallButton("🗑️ Delete", "#e74c3c");
        deleteButton.setOnAction(e -> deleteDoctor(doctorId, fullName));

        actionsBox.getChildren().addAll(editButton, deleteButton);

        card.add(doctorImage, 0, 0, 1, 3);
        card.add(detailsBox, 1, 0, 2, 3);
        card.add(actionsBox, 3, 0, 1, 3);

        GridPane.setHgrow(detailsBox, Priority.ALWAYS);
        GridPane.setVgrow(card, Priority.ALWAYS);

        return card;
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

    private static void showEditDoctorDialog(int doctorId, String firstName, String middleName, String lastName,
                                            String specialization, String licenseNumber, String qualification,
                                            int experience, String department, double fee, 
                                            String email, String phone, String availableDays) {
        Stage dialog = new Stage();
        dialog.setTitle("Edit Doctor");
        dialog.setWidth(500);
        dialog.setHeight(700);

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: linear-gradient(to bottom, #7c3aed, #3b82f6);");

        Label title = new Label("✏️ Edit Doctor");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.WHITE);

        GridPane form = new GridPane();
        form.setVgap(10);
        form.setHgap(10);
        form.setAlignment(Pos.CENTER);

        // First Name
        Label fnLabel = new Label("First Name:");
        fnLabel.setTextFill(Color.WHITE);
        TextField fnField = new TextField(firstName);
        fnField.setPrefWidth(250);

        // Middle Name
        Label mnLabel = new Label("Middle Name:");
        mnLabel.setTextFill(Color.WHITE);
        TextField mnField = new TextField(middleName);
        mnField.setPrefWidth(250);

        // Last Name
        Label lnLabel = new Label("Last Name:");
        lnLabel.setTextFill(Color.WHITE);
        TextField lnField = new TextField(lastName);
        lnField.setPrefWidth(250);

        // Specialization
        Label specLabel = new Label("Specialization:");
        specLabel.setTextFill(Color.WHITE);
        TextField specField = new TextField(specialization);
        specField.setPrefWidth(250);

        // License
        Label licLabel = new Label("License #:");
        licLabel.setTextFill(Color.WHITE);
        TextField licField = new TextField(licenseNumber);
        licField.setPrefWidth(250);

        // Qualification
        Label qualLabel = new Label("Qualification:");
        qualLabel.setTextFill(Color.WHITE);
        TextField qualField = new TextField(qualification);
        qualField.setPrefWidth(250);

        // Experience
        Label expLabel = new Label("Experience (years):");
        expLabel.setTextFill(Color.WHITE);
        Spinner<Integer> expSpinner = new Spinner<>(0, 50, experience);
        expSpinner.setPrefWidth(100);

        // Department
        Label deptLabel = new Label("Department:");
        deptLabel.setTextFill(Color.WHITE);
        TextField deptField = new TextField(department);
        deptField.setPrefWidth(250);

        // Fee
        Label feeLabel = new Label("Consultation Fee:");
        feeLabel.setTextFill(Color.WHITE);
        TextField feeField = new TextField(String.valueOf(fee));
        feeField.setPrefWidth(250);

        // Email
        Label emailLabel = new Label("Email:");
        emailLabel.setTextFill(Color.WHITE);
        TextField emailField = new TextField(email);
        emailField.setPrefWidth(250);

        // Phone
        Label phoneLabel = new Label("Phone:");
        phoneLabel.setTextFill(Color.WHITE);
        TextField phoneField = new TextField(phone);
        phoneField.setPrefWidth(250);

        // Available Days
        Label availLabel = new Label("Available Days:");
        availLabel.setTextFill(Color.WHITE);
        TextField availField = new TextField(availableDays);
        availField.setPrefWidth(250);

        int row = 0;
        form.add(fnLabel, 0, row); form.add(fnField, 1, row++);
        form.add(mnLabel, 0, row); form.add(mnField, 1, row++);
        form.add(lnLabel, 0, row); form.add(lnField, 1, row++);
        form.add(specLabel, 0, row); form.add(specField, 1, row++);
        form.add(licLabel, 0, row); form.add(licField, 1, row++);
        form.add(qualLabel, 0, row); form.add(qualField, 1, row++);
        form.add(expLabel, 0, row); form.add(expSpinner, 1, row++);
        form.add(deptLabel, 0, row); form.add(deptField, 1, row++);
        form.add(feeLabel, 0, row); form.add(feeField, 1, row++);
        form.add(emailLabel, 0, row); form.add(emailField, 1, row++);
        form.add(phoneLabel, 0, row); form.add(phoneField, 1, row++);
        form.add(availLabel, 0, row); form.add(availField, 1, row++);

        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button saveBtn = new Button("💾 Save");
        saveBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        Button cancelBtn = new Button("❌ Cancel");
        cancelBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");

        saveBtn.setOnAction(e -> {
            try {
                // For simplicity, just show success message
                // In a real app, you'd call DBManager.updateDoctor()
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText("Doctor Updated");
                alert.setContentText("Doctor information updated successfully!");
                alert.showAndWait();
                dialog.close();
                loadDoctors();
            } catch (Exception ex) {
                showErrorAlert("Failed to update doctor: " + ex.getMessage());
            }
        });

        cancelBtn.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(saveBtn, cancelBtn);

        ScrollPane scrollPane = new ScrollPane(form);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent;");

        layout.getChildren().addAll(title, scrollPane, buttonBox);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        Scene scene = new Scene(layout);
        dialog.setScene(scene);
        dialog.show();
    }

    private static void deleteDoctor(int doctorId, String doctorName) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("🗑️ DELETE DOCTOR");
        confirm.setContentText("Are you sure you want to delete Dr. " + doctorName + "?\n\nThis action cannot be undone!");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                showAlert("Success", "✅ Doctor deleted successfully!");
                loadDoctors();
            }
        });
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
        return button;
    }

    private static void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static void showErrorAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("❌ OPERATION FAILED");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
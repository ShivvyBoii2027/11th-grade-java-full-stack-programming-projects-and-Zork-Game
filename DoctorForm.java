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

public class DoctorForm {

    public static void show() {
        Stage stage = new Stage();
        stage.setTitle("Doctor Registration");

        String css = DoctorForm.class.getResource("/style.css").toExternalForm();

        VBox mainLayout = new VBox(20);
        mainLayout.setPadding(new Insets(30));
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #7c3aed, #3b82f6, #06b6d4);");

        Label title = new Label("Doctor Registration");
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
        TextField firstNameField = createStyledTextField("First name (required)");
        TextField middleNameField = createStyledTextField("Middle name (optional)");
        TextField lastNameField = createStyledTextField("Last name (required)");

        // Specialization
        ComboBox<String> specializationComboBox = new ComboBox<>();
        specializationComboBox.setPromptText("Select specialization (required)");
        specializationComboBox.getStyleClass().add("futuristic-combobox");
        specializationComboBox.setPrefWidth(300);

        // Load specializations
        try {
            if (!DBManager.isConnected()) {
                DBManager.connect();
            }
            ResultSet rs = DBManager.getAllSpecializations();
            while (rs.next()) {
                specializationComboBox.getItems().add(rs.getString("specialization_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        TextField licenseField = createStyledTextField("License number");
        TextField qualificationField = createStyledTextField("Qualification");
        
        Spinner<Integer> experienceSpinner = new Spinner<>(0, 50, 5);
        experienceSpinner.setPrefWidth(150);
        
        TextField departmentField = createStyledTextField("Department");
        
        TextField feeField = createStyledTextField("Consultation fee");
        
        TextField emailField = createStyledTextField("Email");
        TextField phoneField = createStyledTextField("Phone number");
        TextField availableField = createStyledTextField("Available days (e.g., Mon-Fri)");

        int row = 0;
        form.add(createFormLabel("First Name:*"), 0, row);
        form.add(firstNameField, 1, row++);
        form.add(createFormLabel("Middle Name:"), 0, row);
        form.add(middleNameField, 1, row++);
        form.add(createFormLabel("Last Name:*"), 0, row);
        form.add(lastNameField, 1, row++);
        form.add(createFormLabel("Specialization:*"), 0, row);
        form.add(specializationComboBox, 1, row++);
        form.add(createFormLabel("License #:"), 0, row);
        form.add(licenseField, 1, row++);
        form.add(createFormLabel("Qualification:"), 0, row);
        form.add(qualificationField, 1, row++);
        form.add(createFormLabel("Experience (years):"), 0, row);
        form.add(experienceSpinner, 1, row++);
        form.add(createFormLabel("Department:"), 0, row);
        form.add(departmentField, 1, row++);
        form.add(createFormLabel("Consultation Fee:"), 0, row);
        form.add(feeField, 1, row++);
        form.add(createFormLabel("Email:"), 0, row);
        form.add(emailField, 1, row++);
        form.add(createFormLabel("Phone:"), 0, row);
        form.add(phoneField, 1, row++);
        form.add(createFormLabel("Available Days:"), 0, row);
        form.add(availableField, 1, row++);

        Label reqLabel = new Label("* Required fields");
        reqLabel.setTextFill(Color.YELLOW);
        reqLabel.setFont(Font.font("Arial", 11));

        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button registerButton = createFuturisticButton("📝 REGISTER DOCTOR", "#2ecc71");
        Button cancelButton = createFuturisticButton("❌ CANCEL", "#e74c3c");

        registerButton.setPrefWidth(200);
        cancelButton.setPrefWidth(200);

        registerButton.setOnAction(e -> {
            try {
                String firstName = firstNameField.getText().trim();
                String middleName = middleNameField.getText().trim();
                String lastName = lastNameField.getText().trim();
                String specialization = specializationComboBox.getValue();
                String license = licenseField.getText().trim();
                String qualification = qualificationField.getText().trim();
                int experience = experienceSpinner.getValue();
                String department = departmentField.getText().trim();
                String feeText = feeField.getText().trim();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();
                String available = availableField.getText().trim();

                // Validate required fields
                if (firstName.isEmpty()) {
                    showErrorAlert("First name is required!");
                    firstNameField.requestFocus();
                    return;
                }

                if (lastName.isEmpty()) {
                    showErrorAlert("Last name is required!");
                    lastNameField.requestFocus();
                    return;
                }

                if (specialization == null || specialization.isEmpty()) {
                    showErrorAlert("Specialization is required!");
                    specializationComboBox.requestFocus();
                    return;
                }

                double fee = 0.0;
                if (!feeText.isEmpty()) {
                    try {
                        fee = Double.parseDouble(feeText);
                    } catch (NumberFormatException ex) {
                        showErrorAlert("Invalid fee amount!");
                        return;
                    }
                }

                if (!firstName.matches("^[a-zA-Z\\s]+$")) {
                    showErrorAlert("First name can only contain letters and spaces!");
                    firstNameField.requestFocus();
                    return;
                }

                if (!lastName.matches("^[a-zA-Z\\s]+$")) {
                    showErrorAlert("Last name can only contain letters and spaces!");
                    lastNameField.requestFocus();
                    return;
                }

                // Add doctor
                DBManager.addDoctor(firstName, middleName, lastName, specialization, license,
                                  qualification, experience, department, fee, email, phone, available);

                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Success");
                successAlert.setHeaderText("✅ DOCTOR REGISTERED SUCCESSFULLY");
                successAlert.setContentText("Dr. " + firstName + " " + lastName + "\nSpecialization: " + specialization);
                successAlert.showAndWait();

                // Clear form
                firstNameField.clear();
                middleNameField.clear();
                lastNameField.clear();
                specializationComboBox.setValue(null);
                licenseField.clear();
                qualificationField.clear();
                experienceSpinner.getValueFactory().setValue(5);
                departmentField.clear();
                feeField.clear();
                emailField.clear();
                phoneField.clear();
                availableField.clear();
                firstNameField.requestFocus();

            } catch (SQLException ex) {
                showErrorAlert("Failed to register doctor: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        cancelButton.setOnAction(e -> stage.close());

        buttonBox.getChildren().addAll(registerButton, cancelButton);
        form.add(buttonBox, 0, row, 2, 1);

        // Icon
        try {
            ImageView icon = new ImageView(new Image(DoctorForm.class.getResourceAsStream("/lab_icon.png")));
            icon.setFitHeight(80);
            icon.setFitWidth(80);
            HBox iconBox = new HBox(icon);
            iconBox.setAlignment(Pos.CENTER);
            mainLayout.getChildren().addAll(iconBox, title, form, reqLabel);
        } catch (Exception e) {
            mainLayout.getChildren().addAll(title, form, reqLabel);
        }

        ScrollPane scrollPane = new ScrollPane(mainLayout);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent;");

        Scene scene = new Scene(scrollPane, 700, 800);
        scene.getStylesheets().add(css);
        stage.setScene(scene);
        stage.show();

        firstNameField.requestFocus();
    }

    private static TextField createStyledTextField(String promptText) {
        TextField field = new TextField();
        field.setPromptText(promptText);
        field.getStyleClass().add("futuristic-textfield");
        field.setPrefWidth(300);
        return field;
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
                + "-fx-padding: 12 25; -fx-background-radius: 8; -fx-border-radius: 8; "
                + "-fx-border-color: rgba(255, 255, 255, 0.3); -fx-border-width: 1; "
                + "-fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0.5, 0, 0);",
                color, color
        ));
        return button;
    }

    private static void showErrorAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("❌ REGISTRATION FAILED");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
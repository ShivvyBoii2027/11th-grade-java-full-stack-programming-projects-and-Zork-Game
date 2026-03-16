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
import java.sql.SQLException;

public class PatientForm {

    public static void show() {
        Stage stage = new Stage();
        stage.setTitle("Patient Registration");
        stage.setResizable(false);

        String css = PatientForm.class.getResource("/style.css").toExternalForm();

        VBox mainLayout = new VBox(20);
        mainLayout.setPadding(new Insets(30));
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #7c3aed, #3b82f6, #06b6d4);");

        Label title = new Label("Patient Registration");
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

        ComboBox<String> genderComboBox = new ComboBox<>();
        genderComboBox.getItems().addAll("Male", "Female", "Other", "Prefer not to say");
        genderComboBox.setPromptText("Select gender (required)");
        genderComboBox.getStyleClass().add("futuristic-combobox");
        genderComboBox.setPrefWidth(300);

        Spinner<Integer> ageSpinner = new Spinner<>(0, 120, 30);
        ageSpinner.setPrefWidth(150);
        ageSpinner.setEditable(true);

        TextField emailField = createStyledTextField("Email (required)");
        TextField phoneField = createStyledTextField("Phone number");
        TextField addressField = createStyledTextField("Address");
        TextField bloodGroupField = createStyledTextField("Blood group");
        TextArea allergiesArea = new TextArea();
        allergiesArea.setPromptText("Allergies (if any)");
        allergiesArea.setPrefRowCount(2);
        allergiesArea.setPrefWidth(300);
        allergiesArea.getStyleClass().add("futuristic-textfield");
        
        TextField emergencyField = createStyledTextField("Emergency contact");

        int row = 0;
        form.add(createFormLabel("First Name:*"), 0, row);
        form.add(firstNameField, 1, row++);
        form.add(createFormLabel("Middle Name:"), 0, row);
        form.add(middleNameField, 1, row++);
        form.add(createFormLabel("Last Name:*"), 0, row);
        form.add(lastNameField, 1, row++);
        form.add(createFormLabel("Gender:*"), 0, row);
        form.add(genderComboBox, 1, row++);
        form.add(createFormLabel("Age:"), 0, row);
        form.add(ageSpinner, 1, row++);
        form.add(createFormLabel("Email:*"), 0, row);
        form.add(emailField, 1, row++);
        form.add(createFormLabel("Phone:"), 0, row);
        form.add(phoneField, 1, row++);
        form.add(createFormLabel("Address:"), 0, row);
        form.add(addressField, 1, row++);
        form.add(createFormLabel("Blood Group:"), 0, row);
        form.add(bloodGroupField, 1, row++);
        form.add(createFormLabel("Allergies:"), 0, row);
        form.add(allergiesArea, 1, row++);
        form.add(createFormLabel("Emergency Contact:"), 0, row);
        form.add(emergencyField, 1, row++);

        Label reqLabel = new Label("* Required fields");
        reqLabel.setTextFill(Color.YELLOW);
        reqLabel.setFont(Font.font("Arial", 11));

        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button registerButton = createFuturisticButton("📝 REGISTER PATIENT", "#2ecc71");
        Button cancelButton = createFuturisticButton("❌ CANCEL", "#e74c3c");

        registerButton.setPrefWidth(200);
        cancelButton.setPrefWidth(200);

        registerButton.setOnAction(e -> {
            try {
                String firstName = firstNameField.getText().trim();
                String middleName = middleNameField.getText().trim();
                String lastName = lastNameField.getText().trim();
                String gender = genderComboBox.getValue();
                Integer age = ageSpinner.getValue();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();
                String address = addressField.getText().trim();
                String bloodGroup = bloodGroupField.getText().trim();
                String allergies = allergiesArea.getText().trim();
                String emergency = emergencyField.getText().trim();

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

                if (gender == null || gender.isEmpty()) {
                    showErrorAlert("Gender is required!");
                    genderComboBox.requestFocus();
                    return;
                }

                if (email.isEmpty()) {
                    showErrorAlert("Email is required!");
                    emailField.requestFocus();
                    return;
                }

                if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                    showErrorAlert("Please enter a valid email address!");
                    emailField.requestFocus();
                    return;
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

                if (DBManager.patientExists(firstName, lastName)) {
                    showErrorAlert("Patient '" + firstName + " " + lastName + "' already exists!");
                    return;
                }

                // Add patient
                DBManager.addPatient(firstName, middleName, lastName, gender, age, phone, email,
                                   address, bloodGroup, allergies, emergency);

                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Success");
                successAlert.setHeaderText("✅ PATIENT REGISTERED SUCCESSFULLY");
                successAlert.setContentText("Patient: " + firstName + " " + lastName + "\nEmail: " + email);
                successAlert.showAndWait();

                // Clear form
                firstNameField.clear();
                middleNameField.clear();
                lastNameField.clear();
                genderComboBox.setValue(null);
                ageSpinner.getValueFactory().setValue(30);
                emailField.clear();
                phoneField.clear();
                addressField.clear();
                bloodGroupField.clear();
                allergiesArea.clear();
                emergencyField.clear();
                firstNameField.requestFocus();

            } catch (SQLException ex) {
                showErrorAlert("Failed to register patient: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        cancelButton.setOnAction(e -> stage.close());

        buttonBox.getChildren().addAll(registerButton, cancelButton);
        form.add(buttonBox, 0, row, 2, 1);

        // Icon
        try {
            ImageView icon = new ImageView(new Image(PatientForm.class.getResourceAsStream("/lab_icon.png")));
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
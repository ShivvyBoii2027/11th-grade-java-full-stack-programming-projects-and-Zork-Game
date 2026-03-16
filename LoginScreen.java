/*
 *  Shivank Gudupally
 * 2026-01-22
 * Period 6
 * Section9
 */
package gui;

import java.sql.ResultSet;
import java.sql.SQLException;

import db.DBManager;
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
import javafx.stage.Modality;

public class LoginScreen extends Application {

    private static Stage primaryStageRef;
    

    @Override
    public void start(Stage primaryStage) {
        show(primaryStage);
    }

    public static void show(Stage primaryStage) {
        primaryStageRef = primaryStage;
        primaryStage.setTitle("Medical Lab System - Login");

        String css = LoginScreen.class.getResource("/style.css").toExternalForm();

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #7c3aed, #3b82f6, #06b6d4);");

        VBox loginContainer = new VBox(30);
        loginContainer.setPadding(new Insets(40));
        loginContainer.setAlignment(Pos.CENTER);
        loginContainer.setMaxWidth(600);
        loginContainer.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1); "
                + "-fx-background-radius: 20; "
                + "-fx-border-color: rgba(255, 255, 255, 0.2); "
                + "-fx-border-radius: 20; "
                + "-fx-border-width: 1; "
                + "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 30, 0.5, 0, 0);");

        // Logo/Header
        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER);

        try {
            ImageView logo = new ImageView(new Image(LoginScreen.class.getResourceAsStream("/lab_icon.png")));
            logo.setFitHeight(80);
            logo.setFitWidth(80);
            headerBox.getChildren().add(logo);
        } catch (Exception e) {
            // Logo not found
        }

        VBox titleBox = new VBox(5);
        Label mainTitle = new Label("MEDICAL LAB SYSTEM");
        mainTitle.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        mainTitle.setTextFill(Color.WHITE);

        Label subTitle = new Label("Secure Login Portal");
        subTitle.setFont(Font.font("Arial", 16));
        subTitle.setTextFill(Color.LIGHTGRAY);

        titleBox.getChildren().addAll(mainTitle, subTitle);
        titleBox.setAlignment(Pos.CENTER);
        headerBox.getChildren().add(titleBox);

        // User type selection
        Label userTypeLabel = new Label("SELECT USER TYPE");
        userTypeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        userTypeLabel.setTextFill(Color.WHITE);

        ToggleGroup userTypeGroup = new ToggleGroup();
        HBox userTypeBox = new HBox(35);
        userTypeBox.setAlignment(Pos.CENTER);

        RadioButton doctorRadio = createRadioButton("👨‍⚕️ DOCTOR", userTypeGroup);
        RadioButton patientRadio = createRadioButton("👤 PATIENT", userTypeGroup);
        RadioButton adminRadio = createRadioButton("👑 ADMIN", userTypeGroup);
        RadioButton techRadio = createRadioButton("🔬 TECHNICIAN", userTypeGroup);
        RadioButton receptionRadio = createRadioButton("📋 RECEPTIONIST", userTypeGroup);

        userTypeBox.getChildren().addAll(doctorRadio, patientRadio, adminRadio, techRadio, receptionRadio);

        // Login form
        GridPane form = new GridPane();
        form.setVgap(20);
        form.setHgap(15);
        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(30, 0, 0, 0));

        Label usernameLabel = new Label("USERNAME:");
        usernameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        usernameLabel.setTextFill(Color.WHITE);

        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username");
        usernameField.getStyleClass().add("futuristic-textfield");
        usernameField.setPrefWidth(300);
        usernameField.setPrefHeight(40);

        Label passwordLabel = new Label("PASSWORD:");
        passwordLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        passwordLabel.setTextFill(Color.WHITE);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.getStyleClass().add("futuristic-textfield");
        passwordField.setPrefWidth(300);
        passwordField.setPrefHeight(40);

        form.add(usernameLabel, 0, 0);
        form.add(usernameField, 1, 0);
        form.add(passwordLabel, 0, 1);
        form.add(passwordField, 1, 1);

        // Login button
        Button loginButton = createFuturisticButton("🔐 LOGIN", "#2ecc71");
        loginButton.setPrefWidth(200);
        loginButton.setPrefHeight(45);
        loginButton.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        // Forgot password/username links
        HBox forgotBox = new HBox(20);
        forgotBox.setAlignment(Pos.CENTER);
        
        Hyperlink forgotPasswordLink = new Hyperlink("Forgot Password?");
        forgotPasswordLink.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold; -fx-underline: true;");
        forgotPasswordLink.setOnAction(e -> showForgotPasswordDialog());
        
        Hyperlink forgotUsernameLink = new Hyperlink("Forgot Username?");
        forgotUsernameLink.setStyle("-fx-text-fill: #9b59b6; -fx-font-weight: bold; -fx-underline: true;");
        forgotUsernameLink.setOnAction(e -> showForgotUsernameDialog());
        
        forgotBox.getChildren().addAll(forgotPasswordLink, forgotUsernameLink);

        // Sign up links
        VBox signupBox = new VBox(10);
        signupBox.setAlignment(Pos.CENTER);
        
        Hyperlink signUpPatientLink = new Hyperlink("New Patient? Create an account");
        signUpPatientLink.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold; -fx-underline: true;");
        signUpPatientLink.setOnAction(e -> showPatientSignUpDialog());
        
        signupBox.getChildren().add(signUpPatientLink);

        loginContainer.getChildren().addAll(headerBox, userTypeLabel, userTypeBox, form, loginButton, forgotBox, signupBox);

        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText();

            // Validate user type selection
            RadioButton selectedRadio = (RadioButton) userTypeGroup.getSelectedToggle();
            if (selectedRadio == null) {
                showErrorAlert("Please select a user type");
                return;
            }

            String selectedUserType = "";
            if (selectedRadio == doctorRadio) selectedUserType = "DOCTOR";
            else if (selectedRadio == patientRadio) selectedUserType = "PATIENT";
            else if (selectedRadio == adminRadio) selectedUserType = "ADMIN";
            else if (selectedRadio == techRadio) selectedUserType = "TECHNICIAN";
            else if (selectedRadio == receptionRadio) selectedUserType = "RECEPTIONIST";

            if (username.isEmpty()) {
                showErrorAlert("Username is required");
                usernameField.requestFocus();
                return;
            }

            if (password.isEmpty()) {
                showErrorAlert("Password is required");
                passwordField.requestFocus();
                return;
            }

            try {
                // Connect to database if not connected
                if (!DBManager.isConnected()) {
                    if (!DBManager.connect()) {
                        showErrorAlert("Database connection failed. Please check your database connection.");
                        return;
                    }
                }

                // Attempt login
                ResultSet rs = DBManager.loginUser(username, password);

                if (rs != null && rs.next()) {
                    String userType = rs.getString("user_type");
                    String userEmail = rs.getString("email");
                    
                    // Verify user type matches selection (optional)
                    if (!userType.equals(selectedUserType)) {
                        showErrorAlert("Invalid user type. Please select the correct user type.");
                        return;
                    }
                    
                    showAlert("Login Successful", "Welcome " + username + "!\n\nUser Type: " + userType);
                    
                    // Close login window
                    primaryStage.close();
                    
                    // Small delay to ensure login window closes before opening main app
                    Platform.runLater(() -> {
                        try {
                            Thread.sleep(100); // Tiny delay
                            MainApplicationUI.openMainApplication(username, userType, userType);
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    });
                    
                } else {
                    showErrorAlert("Invalid username or password");
                }

            } catch (SQLException ex) {
                showErrorAlert("Login failed: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        root.getChildren().add(loginContainer);

        Scene scene = new Scene(root, 1000, 800);
        scene.getStylesheets().add(css);
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    private static void showForgotPasswordDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.initOwner(primaryStageRef);
        dialog.setTitle("Reset Password");

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: linear-gradient(to bottom, #7c3aed, #3b82f6);");
        layout.setAlignment(Pos.CENTER);

        Label title = new Label("🔑 Reset Password");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.WHITE);

        Label instruction = new Label("Enter your email address to receive a reset token:");
        instruction.setTextFill(Color.LIGHTGRAY);
        instruction.setWrapText(true);

        TextField emailField = new TextField();
        emailField.setPromptText("your.email@example.com");
        emailField.setPrefWidth(300);
        emailField.setPrefHeight(35);

        Button requestBtn = createFuturisticButton("Request Reset Token", "#3498db");
        requestBtn.setPrefWidth(200);

        Label tokenLabel = new Label("Enter the token you received:");
        tokenLabel.setTextFill(Color.LIGHTGRAY);
        tokenLabel.setVisible(false);

        TextField tokenField = new TextField();
        tokenField.setPromptText("Enter 8-digit token");
        tokenField.setPrefWidth(300);
        tokenField.setVisible(false);

        PasswordField newPassField = new PasswordField();
        newPassField.setPromptText("New password");
        newPassField.setPrefWidth(300);
        newPassField.setVisible(false);

        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Confirm new password");
        confirmField.setPrefWidth(300);
        confirmField.setVisible(false);

        Button resetBtn = createFuturisticButton("Reset Password", "#2ecc71");
        resetBtn.setPrefWidth(200);
        resetBtn.setVisible(false);

        Label statusLabel = new Label();
        statusLabel.setTextFill(Color.YELLOW);

        requestBtn.setOnAction(e -> {
            String email = emailField.getText().trim();
            if (email.isEmpty()) {
                showErrorAlert("Please enter your email");
                return;
            }

            try {
                if (!DBManager.isConnected()) {
                    DBManager.connect();
                }

                // Check if email exists
                String username = DBManager.getUsernameByEmail(email);
                if (username == null) {
                    showErrorAlert("Email not found in our system");
                    return;
                }

                // Create reset token
                String token = DBManager.createPasswordResetToken(email);
                
                statusLabel.setText("✅ Reset token generated: " + token + "\nUse this token to reset your password.");
                statusLabel.setTextFill(Color.LIGHTGREEN);
                
                // Show token input fields
                tokenLabel.setVisible(true);
                tokenField.setVisible(true);
                newPassField.setVisible(true);
                confirmField.setVisible(true);
                resetBtn.setVisible(true);
                requestBtn.setDisable(true);

            } catch (SQLException ex) {
                showErrorAlert("Error: " + ex.getMessage());
            }
        });

        resetBtn.setOnAction(e -> {
            String email = emailField.getText().trim();
            String token = tokenField.getText().trim().toUpperCase();
            String newPass = newPassField.getText();
            String confirm = confirmField.getText();

            if (token.isEmpty()) {
                showErrorAlert("Please enter the reset token");
                return;
            }
            if (newPass.isEmpty()) {
                showErrorAlert("Please enter a new password");
                return;
            }
            if (!newPass.equals(confirm)) {
                showErrorAlert("Passwords do not match");
                return;
            }
            if (!isPasswordStrong(newPass)) {
                showErrorAlert(passwordRequirementsMessage());
                return;
            }

            try {
                DBManager.resetPassword(email, token, newPass);
                showAlert("Success", "Password reset successfully! You can now log in with your new password.");
                dialog.close();
            } catch (SQLException ex) {
                showErrorAlert("Failed to reset password: " + ex.getMessage());
            }
        });

        Button cancelBtn = createFuturisticButton("Cancel", "#e74c3c");
        cancelBtn.setOnAction(e -> dialog.close());

        layout.getChildren().addAll(title, instruction, emailField, requestBtn, statusLabel, tokenLabel, tokenField, newPassField, confirmField, resetBtn, cancelBtn);

        Scene scene = new Scene(layout, 400, 550);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private static void showForgotUsernameDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.initOwner(primaryStageRef);
        dialog.setTitle("Recover Username");

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: linear-gradient(to bottom, #7c3aed, #3b82f6);");
        layout.setAlignment(Pos.CENTER);

        Label title = new Label("🔍 Recover Username");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.WHITE);

        Label instruction = new Label("Enter your email address to retrieve your username:");
        instruction.setTextFill(Color.LIGHTGRAY);
        instruction.setWrapText(true);

        TextField emailField = new TextField();
        emailField.setPromptText("your.email@example.com");
        emailField.setPrefWidth(300);
        emailField.setPrefHeight(35);

        Button recoverBtn = createFuturisticButton("Recover Username", "#3498db");
        recoverBtn.setPrefWidth(200);

        Label resultLabel = new Label();
        resultLabel.setWrapText(true);
        resultLabel.setAlignment(Pos.CENTER);

        recoverBtn.setOnAction(e -> {
            String email = emailField.getText().trim();
            if (email.isEmpty()) {
                showErrorAlert("Please enter your email");
                return;
            }

            try {
                if (!DBManager.isConnected()) {
                    DBManager.connect();
                }

                String username = DBManager.getUsernameByEmail(email);
                if (username != null) {
                    resultLabel.setText("✅ Your username is: " + username);
                    resultLabel.setTextFill(Color.LIGHTGREEN);
                } else {
                    resultLabel.setText("❌ No account found with that email address");
                    resultLabel.setTextFill(Color.LIGHTCORAL);
                }
            } catch (SQLException ex) {
                resultLabel.setText("Error: " + ex.getMessage());
                resultLabel.setTextFill(Color.RED);
            }
        });

        Button closeBtn = createFuturisticButton("Close", "#e74c3c");
        closeBtn.setOnAction(e -> dialog.close());

        layout.getChildren().addAll(title, instruction, emailField, recoverBtn, resultLabel, closeBtn);

        Scene scene = new Scene(layout, 400, 350);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private static void showPatientSignUpDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.initOwner(primaryStageRef);
        dialog.setTitle("Patient Sign Up");

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: linear-gradient(to bottom, #7c3aed, #3b82f6);");

        Label title = new Label("📝 Patient Registration");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.WHITE);

        GridPane form = new GridPane();
        form.setVgap(10);
        form.setHgap(10);
        form.setAlignment(Pos.CENTER);

        // Form fields
        Label fnLabel = new Label("First Name:*");
        fnLabel.setTextFill(Color.WHITE);
        TextField fnField = new TextField();
        fnField.setPromptText("First name");

        Label mnLabel = new Label("Middle Name:");
        mnLabel.setTextFill(Color.WHITE);
        TextField mnField = new TextField();
        mnField.setPromptText("Middle name");

        Label lnLabel = new Label("Last Name:*");
        lnLabel.setTextFill(Color.WHITE);
        TextField lnField = new TextField();
        lnField.setPromptText("Last name");

        Label genderLabel = new Label("Gender:*");
        genderLabel.setTextFill(Color.WHITE);
        ComboBox<String> genderCombo = new ComboBox<>();
        genderCombo.getItems().addAll("Male", "Female", "Other", "Prefer not to say");
        genderCombo.setPromptText("Select gender");

        Label ageLabel = new Label("Age:");
        ageLabel.setTextFill(Color.WHITE);
        TextField ageField = new TextField();
        ageField.setPromptText("Age");

        Label usernameLabel = new Label("Username:*");
        usernameLabel.setTextFill(Color.WHITE);
        TextField usernameField = new TextField();
        usernameField.setPromptText("Choose username");

        Label passwordLabel = new Label("Password:*");
        passwordLabel.setTextFill(Color.WHITE);
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Label confirmLabel = new Label("Confirm Password:*");
        confirmLabel.setTextFill(Color.WHITE);
        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Confirm password");

        Label emailLabel = new Label("Email:*");
        emailLabel.setTextFill(Color.WHITE);
        TextField emailField = new TextField();
        emailField.setPromptText("your.email@example.com");

        Label phoneLabel = new Label("Phone:");
        phoneLabel.setTextFill(Color.WHITE);
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone number");

        int row = 0;
        form.add(fnLabel, 0, row); form.add(fnField, 1, row++);
        form.add(mnLabel, 0, row); form.add(mnField, 1, row++);
        form.add(lnLabel, 0, row); form.add(lnField, 1, row++);
        form.add(genderLabel, 0, row); form.add(genderCombo, 1, row++);
        form.add(ageLabel, 0, row); form.add(ageField, 1, row++);
        form.add(emailLabel, 0, row); form.add(emailField, 1, row++);
        form.add(phoneLabel, 0, row); form.add(phoneField, 1, row++);
        form.add(usernameLabel, 0, row); form.add(usernameField, 1, row++);
        form.add(passwordLabel, 0, row); form.add(passwordField, 1, row++);
        form.add(confirmLabel, 0, row); form.add(confirmField, 1, row++);

        Label reqLabel = new Label("* Required fields");
        reqLabel.setTextFill(Color.YELLOW);
        reqLabel.setFont(Font.font("Arial", 11));

        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button registerBtn = createFuturisticButton("📝 REGISTER", "#2ecc71");
        Button cancelBtn = createFuturisticButton("❌ CANCEL", "#e74c3c");

        registerBtn.setOnAction(e -> {
            String firstName = fnField.getText().trim();
            String lastName = lnField.getText().trim();
            String gender = genderCombo.getValue();
            String username = usernameField.getText().trim();
            String password = passwordField.getText();
            String confirm = confirmField.getText();
            String email = emailField.getText().trim();
            
            if (firstName.isEmpty() || lastName.isEmpty() || gender == null || 
                username.isEmpty() || password.isEmpty() || email.isEmpty()) {
                showErrorAlert("All required fields must be filled!");
                return;
            }
            
            if (!password.equals(confirm)) {
                showErrorAlert("Passwords do not match!");
                return;
            }
            
            if (!isPasswordStrong(password)) {
                showErrorAlert(passwordRequirementsMessage());
                return;
            }
            
            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                showErrorAlert("Please enter a valid email address");
                return;
            }

            try {
                if (!DBManager.isConnected()) {
                    DBManager.connect();
                }

                if (DBManager.usernameExists(username)) {
                    showErrorAlert("Username already taken");
                    return;
                }
                
                if (DBManager.emailExists(email)) {
                    showErrorAlert("Email already registered");
                    return;
                }

                int age = 0;
                if (!ageField.getText().trim().isEmpty()) {
                    try {
                        age = Integer.parseInt(ageField.getText().trim());
                    } catch (NumberFormatException ex) {
                        // Use 0 for unknown
                    }
                }

                DBManager.addPatient(firstName, mnField.getText().trim(), lastName, gender, age, phoneField.getText().trim(), email, "", "", "", "");
                
                DBManager.addUser(username, password, email, phoneField.getText().trim(), "PATIENT");

                showAlert("Success", "Patient account created successfully! You can now log in.");
                dialog.close();

            } catch (SQLException ex) {
                showErrorAlert("Registration failed: " + ex.getMessage());
            }
        });

        cancelBtn.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(registerBtn, cancelBtn);

        ScrollPane scrollPane = new ScrollPane(form);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent;");

        layout.getChildren().addAll(title, scrollPane, reqLabel, buttonBox);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        Scene scene = new Scene(layout, 500, 600);
        dialog.setScene(scene);
        dialog.show();
    }

    private static RadioButton createRadioButton(String text, ToggleGroup group) {
        RadioButton radio = new RadioButton(text);
        radio.setToggleGroup(group);
        radio.setTextFill(Color.WHITE);
        radio.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        return radio;
    }

    private static Button createFuturisticButton(String text, String color) {
        Button button = new Button(text);
        button.setStyle(String.format(
                "-fx-background-color: linear-gradient(to right, %s, derive(%s, -20%%)); "
                + "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; "
                + "-fx-padding: 12 30; -fx-background-radius: 10; -fx-border-radius: 10; "
                + "-fx-border-color: rgba(255, 255, 255, 0.3); -fx-border-width: 1; "
                + "-fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0.5, 0, 0);",
                color, color
        ));
        return button;
    }

    private static boolean isPasswordStrong(String password) {
        return password != null && password.length() >= 8 &&
               password.matches(".*[A-Z].*") &&
               password.matches(".*[a-z].*") &&
               password.matches(".*\\d.*") &&
               password.matches(".*[^A-Za-z0-9].*");
    }

    private static String passwordRequirementsMessage() {
        return "Password must be at least 8 characters and include uppercase, lowercase, number, and special character.";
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
        alert.setHeaderText("❌ FAILED");
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
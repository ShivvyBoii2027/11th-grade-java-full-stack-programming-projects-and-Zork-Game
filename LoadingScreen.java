/*
 *  Shivank Gudupally
 *  2026-01-22
 *  Period 6
 *  Section9
 */
package gui;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

public class LoadingScreen extends Application {

    private Stage loadingStage;

    @Override
    public void start(Stage primaryStage) {

        loadingStage = primaryStage;
        loadingStage.initStyle(StageStyle.UNDECORATED);

        // ✅ SET APPLICATION WINDOW / TASKBAR ICON
        try {
            loadingStage.getIcons().add(
                    new Image(getClass().getResourceAsStream("/lab_icon.png"))
            );
        } catch (Exception e) {
            // Icon not found, continue without it
        }

        VBox root = new VBox(30);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0c2461, #1e3799);");

        // Logo/Icon
        ImageView logo = new ImageView();
        try {
            Image icon = new Image(getClass().getResourceAsStream("/lab_icon.png"));
            logo.setImage(icon);
            logo.setFitHeight(100);
            logo.setFitWidth(100);
        } catch (Exception e) {
            Label iconLabel = new Label("🏥");
            iconLabel.setFont(Font.font("Arial", FontWeight.BOLD, 60));
            iconLabel.setTextFill(Color.WHITE);
            root.getChildren().add(iconLabel);
        }
        root.getChildren().add(logo);

        // Welcome Label
        Label welcomeLabel = new Label("WELCOME TO\nMEDICAL LAB SYSTEM");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        welcomeLabel.setTextFill(Color.WHITE);
        welcomeLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(52, 152, 219, 0.8), 10, 0.5, 0, 0);");
        welcomeLabel.setAlignment(Pos.CENTER);
        welcomeLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        // Loading text
        Label loadingLabel = new Label("Loading Application...");
        loadingLabel.setFont(Font.font("Arial", 16));
        loadingLabel.setTextFill(Color.WHITE);

        // Progress bar
        ProgressBar progressBar = new ProgressBar();
        progressBar.setPrefWidth(300);
        progressBar.setStyle("-fx-accent: #3498db;");

        root.getChildren().addAll(welcomeLabel, loadingLabel, progressBar);

        // Animate progress bar
        progressBar.setProgress(-1.0); // Indeterminate

        Scene scene = new Scene(root, 500, 400);
        loadingStage.setScene(scene);
        loadingStage.show();

        // Create fade out animation
        FadeTransition fadeOut = new FadeTransition(Duration.millis(1000), root);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        // Pause before fading out (3 seconds instead of 5)
        PauseTransition pause = new PauseTransition(Duration.seconds(3));

        // Sequential animation
        SequentialTransition seqTransition = new SequentialTransition(pause, fadeOut);
        seqTransition.setOnFinished(e -> {
            loadingStage.close();
            // Launch the LoginScreen CORRECTLY
            try {
                Stage loginStage = new Stage();
                LoginScreen loginScreen = new LoginScreen();
                loginScreen.start(loginStage); // This will work if LoginScreen extends Application
            } catch (Exception ex) {
                // If LoginScreen doesn't extend Application, try the static method
                try {
                    Stage loginStage = new Stage();
                    LoginScreen.show(loginStage);
                } catch (Exception ex2) {
                    ex2.printStackTrace();
                }
            }
        });
        seqTransition.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
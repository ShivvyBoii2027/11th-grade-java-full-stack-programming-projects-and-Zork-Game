import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class LabUI extends Application {

    private TextField txtPatient, txtTestType, txtDoctor, txtStatus;

    @Override
    public void start(Stage stage) {

        Label title = new Label("Real-Time Lab Test Tracking System");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        txtPatient = new TextField();
        txtTestType = new TextField();
        txtDoctor = new TextField();
        txtStatus = new TextField();

        GridPane form = new GridPane();
        form.setVgap(10);
        form.setHgap(10);

        form.add(new Label("Patient Name:"), 0, 0);
        form.add(txtPatient, 1, 0);

        form.add(new Label("Test Type:"), 0, 1);
        form.add(txtTestType, 1, 1);

        form.add(new Label("Doctor:"), 0, 2);
        form.add(txtDoctor, 1, 2);

        form.add(new Label("Current Status:"), 0, 3);
        form.add(txtStatus, 1, 3);

        Button btnAdd = new Button("Add Test");
        Button btnUpdate = new Button("Update Status");
        Button btnDelete = new Button("Delete Test");

        HBox buttons = new HBox(10, btnAdd, btnUpdate, btnDelete);

        VBox root = new VBox(15, title, form, buttons);
        root.setStyle("-fx-padding: 20");

        stage.setScene(new Scene(root, 500, 400));
        stage.setTitle("Medical Lab System");
        stage.show();
    }
}

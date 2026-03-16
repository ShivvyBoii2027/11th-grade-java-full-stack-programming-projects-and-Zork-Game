package com.financetracker;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SimpleGUI extends Application {

    @Override
    public void start(Stage stage) {
        // Create components
        Label label = new Label("Click buttons!");
        TextArea textArea = new TextArea();
        textArea.setPrefSize(300, 150);

        // Create buttons
        Button btn1 = new Button("Hello");
        btn1.setOnAction(e -> {
            label.setText("Hello!");
            textArea.appendText("Hello button clicked\n");
        });

        Button btn2 = new Button("Goodbye");
        btn2.setOnAction(e -> {
            label.setText("Goodbye!");
            textArea.appendText("Goodbye button clicked\n");
        });

        // Text field and button for input
        TextField inputField = new TextField();
        inputField.setPromptText("Type here");
        Button addBtn = new Button("Add Text");
        addBtn.setOnAction(e -> {
            String text = inputField.getText();
            if (!text.isEmpty()) {
                textArea.appendText(text + "\n");
                inputField.clear();
            }
        });

        // Create menu bar with multiple menus
        MenuBar menuBar = new MenuBar();

        // File Menu
        Menu fileMenu = new Menu("File");
        MenuItem newItem = new MenuItem("New");
        newItem.setOnAction(e -> {
            textArea.clear();
            label.setText("Cleared!");
        });
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> System.exit(0));
        fileMenu.getItems().addAll(newItem, new SeparatorMenuItem(), exitItem);

        // Edit Menu (New menu added)
        Menu editMenu = new Menu("Edit");
        MenuItem clearItem = new MenuItem("Clear All");
        clearItem.setOnAction(e -> {
            textArea.clear();
            inputField.clear();
            label.setText("Everything cleared!");
        });
        MenuItem uppercaseItem = new MenuItem("UPPERCASE");
        uppercaseItem.setOnAction(e -> {
            textArea.setText(textArea.getText().toUpperCase());
            label.setText("Converted to UPPERCASE");
        });
        editMenu.getItems().addAll(clearItem, uppercaseItem);

        // View Menu (Another new menu)
        Menu viewMenu = new Menu("View");
        CheckMenuItem wordWrapItem = new CheckMenuItem("Word Wrap");
        wordWrapItem.setOnAction(e -> {
            textArea.setWrapText(wordWrapItem.isSelected());
        });
        viewMenu.getItems().add(wordWrapItem);

        // Help Menu
        Menu helpMenu = new Menu("Help");
        MenuItem aboutItem = new MenuItem("About");
        aboutItem.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("About");
            alert.setHeaderText("Simple GUI Application");
            alert.setContentText("This is a simple JavaFX GUI example\nwith multiple menu items!");
            alert.showAndWait();
        });
        helpMenu.getItems().add(aboutItem);

        // Add all menus to menu bar
        menuBar.getMenus().addAll(fileMenu, editMenu, viewMenu, helpMenu);

        // Add everything to layout
        VBox root = new VBox(10);
        root.getChildren().addAll(menuBar, label, btn1, btn2, textArea, inputField, addBtn);

        // Create scene and show
        Scene scene = new Scene(root, 400, 350);
        stage.setTitle("Simple GUI with Menus");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

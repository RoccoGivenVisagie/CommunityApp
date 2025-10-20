package gluesql;

import User.User;
import com.communtyapp.CommuntyApp;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.io.*;
import java.net.Socket;

public class LOGIN extends Application {

    private TextField usernameField;
    private PasswordField passwordField;

    private final Color PRIMARY_COLOR = Color.web("#3C82C3");
    private final Color BUTTON_HOVER = Color.web("#54AE60");
    private final Color BUTTON_NORMAL = Color.web("#449571");
    private final Color BACKGROUND_COLOR = Color.web("#6ED5C7");
    private final Color TEXT_COLOR = Color.web("#484C64");

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Login Page");

        VBox mainLayout = new VBox(15);
        mainLayout.setPadding(new Insets(25));
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setStyle("-fx-background-color: #" + BACKGROUND_COLOR.toString().substring(2));

        Label titleLabel = new Label("Login");
        titleLabel.setFont(Font.font("Arial", 24));
        titleLabel.setTextFill(TEXT_COLOR);

        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(15);
        formGrid.setAlignment(Pos.CENTER);

        Label userLabel = new Label("Username:");
        userLabel.setTextFill(TEXT_COLOR);
        usernameField = new TextField();
        usernameField.setPromptText("Enter username");

        Label passLabel = new Label("Password:");
        passLabel.setTextFill(TEXT_COLOR);
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");

        formGrid.add(userLabel, 0, 0);
        formGrid.add(usernameField, 1, 0);
        formGrid.add(passLabel, 0, 1);
        formGrid.add(passwordField, 1, 1);

        Button loginButton = new Button("Login");
        loginButton.setFont(Font.font("Arial", 16));
        loginButton.setTextFill(Color.WHITE);
        loginButton.setStyle("-fx-background-color: #" + BUTTON_NORMAL.toString().substring(2) + "; -fx-background-radius: 8; -fx-padding: 10 25;");

        loginButton.setOnMouseEntered(e -> loginButton.setStyle("-fx-background-color: #" + BUTTON_HOVER.toString().substring(2) + "; -fx-background-radius: 8; -fx-padding: 10 25;"));
        loginButton.setOnMouseExited(e -> loginButton.setStyle("-fx-background-color: #" + BUTTON_NORMAL.toString().substring(2) + "; -fx-background-radius: 8; -fx-padding: 10 25;"));

        loginButton.setOnAction(e -> login(primaryStage));

        mainLayout.getChildren().addAll(titleLabel, formGrid, loginButton);

        Scene scene = new Scene(mainLayout, 360, 480);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void login(Stage stage) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Please enter both username and password.");
            return;
        }

        try (Socket socket = new Socket("localhost", 8888); ObjectOutputStream output = new ObjectOutputStream(socket.getOutputStream()); ObjectInputStream input = new ObjectInputStream(socket.getInputStream())) {

            User user = new User(username, password);
            output.writeObject(user);

            boolean isValid = input.readBoolean();

            if (isValid) {
                showAlert(Alert.AlertType.INFORMATION, "Login successful!");
                openNextPage(stage);
            } else {
                showAlert(Alert.AlertType.ERROR, "Invalid username or password.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Server not available.");
        }
    }

    private void openNextPage(Stage stage) {
        try {
            new CommuntyApp().start(stage);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Unable to open home screen.");
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setTitle("Login Message");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

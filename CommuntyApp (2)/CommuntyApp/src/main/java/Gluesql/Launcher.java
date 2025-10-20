package Gluesql;

import Connection.DBConnection;
import com.communtyapp.CommuntyApp;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Launcher extends Application {

    private TextField usernameField = new TextField();
    private PasswordField passwordField = new PasswordField();
    private Button loginButton = new Button("Login");
    private Label statusLabel = new Label("Testing connection...");

    @Override
    public void start(Stage primaryStage) {
        // Setup UI
        usernameField.setPromptText("Enter username");
        passwordField.setPromptText("Enter password");
        usernameField.setPrefWidth(200);
        passwordField.setPrefWidth(200);

        VBox root = new VBox(10);
        root.setStyle("-fx-padding: 20; -fx-alignment: center;");
        root.getChildren().addAll(
                new Label("Student Login"),
                new Label("Username:"), usernameField,
                new Label("Password:"), passwordField,
                loginButton, statusLabel
        );

        loginButton.setOnAction(e -> handleLogin(primaryStage));

        Scene scene = new Scene(root, 300, 300);
        primaryStage.setTitle("Student Login");
        primaryStage.setScene(scene);
        primaryStage.show();

        testDatabaseConnection();
    }

    private void testDatabaseConnection() {
        statusLabel.setText("Testing database connection...");
        statusLabel.setStyle("-fx-text-fill: blue;");

        new Thread(() -> {
            try {
                boolean connected = DBConnection.testConnection();

                Platform.runLater(() -> {
                    if (connected) {
                        statusLabel.setText("✅ Database: Connected and Ready");
                        statusLabel.setStyle("-fx-text-fill: green;");
                        loginButton.setDisable(false);
                    } else {
                        statusLabel.setText("❌ Database: Not Connected - Check Console for Details");
                        statusLabel.setStyle("-fx-text-fill: red;");
                        loginButton.setDisable(true);
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    statusLabel.setText("❌ Connection Error: " + e.getMessage());
                    statusLabel.setStyle("-fx-text-fill: red;");
                    loginButton.setDisable(true);
                });
                e.printStackTrace();
            }
        }).start();
    }

    private void handleLogin(Stage primaryStage) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Please enter both username and password");
            return;
        }

        if (!DBConnection.testConnection()) {
            showAlert(Alert.AlertType.ERROR,
                    "Database connection lost!\n\n"
                    + "Please ensure:\n"
                    + "• Derby Server is running in NetBeans\n"
                    + "• Database connection exists in Services tab\n"
                    + "• Check the console for detailed error messages");
            testDatabaseConnection();
            return;
        }

        try {

            MarketplaceService.initializeSampleData();

            if (MarketplaceService.authenticateStudent(username, password)) {
                showAlert(Alert.AlertType.INFORMATION, "Login successful! Welcome " + username);

                openHomeScreen(primaryStage);

            } else {
                showAlert(Alert.AlertType.ERROR, "Invalid username or password");
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Login error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void openHomeScreen(Stage loginStage) {
        try {

            loginStage.close();

            Stage homeStage = new Stage();
            CommuntyApp mainApp = new CommuntyApp();
            mainApp.start(homeStage);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Failed to open home screen: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

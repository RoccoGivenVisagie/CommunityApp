package LiveChat;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.InputStream;
import com.communtyapp.CommuntyApp;
import Gluesql.MarketplaceApp;

public class LiveChat {

    private VBox chatBox;
    private TextField messageField;
    private ComboBox<String> senderSelector;

    private static final String PRIMARY_BLUE = "#1a237e";
    private static final String ACCENT_GREEN = "#43a047";
    private static final String LIGHT_BG = "#f5f5f5";
    private static final String OTHER_USER_BLUE = "#3949ab";

    public void start(Stage stage, Runnable onBack) {
        BorderPane root = new BorderPane();

        BorderPane header = new BorderPane();
        header.setPadding(new Insets(10));
        header.setStyle("-fx-background-color:" + PRIMARY_BLUE + ";");

        Button backBtn = new Button("←");
        backBtn.setStyle("-fx-font-size:18px; -fx-background-color:white; -fx-text-fill:" + PRIMARY_BLUE + "; -fx-font-weight:bold;");
        backBtn.setOnAction(e -> {
            if (onBack != null) {
                onBack.run();
            }
        });
        header.setLeft(backBtn);

        Label title = new Label("LIVE CHAT");
        title.setFont(new Font(16));
        title.setTextFill(Color.WHITE);

        BorderPane.setAlignment(title, Pos.CENTER);
        header.setCenter(title);

        chatBox = new VBox(10);
        chatBox.setPadding(new Insets(10));
        chatBox.setStyle("-fx-background-color:" + LIGHT_BG + ";");
        ScrollPane chatScroll = new ScrollPane(chatBox);
        chatScroll.setFitToWidth(true);
        chatScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        HBox inputArea = new HBox(10);
        inputArea.setPadding(new Insets(8));

        senderSelector = new ComboBox<>();
        senderSelector.getItems().addAll("Student 1", "Student 2");
        senderSelector.getSelectionModel().selectFirst();

        messageField = new TextField();
        messageField.setPromptText("Type a message...");
        HBox.setHgrow(messageField, Priority.ALWAYS);

        Button sendBtn = new Button("Send");
        sendBtn.setStyle("-fx-background-color:" + ACCENT_GREEN + "; -fx-text-fill:white; -fx-font-weight:bold;"); // Exact style from second example
        sendBtn.setOnAction(e -> sendMessage());

        messageField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                sendMessage();
            }
        });

        inputArea.getChildren().addAll(senderSelector, messageField, sendBtn);

        root.setTop(header);
        root.setCenter(chatScroll);

        VBox bottomArea = new VBox();
        bottomArea.getChildren().addAll(inputArea, buildBottomNav(stage));
        root.setBottom(bottomArea);

        root.setStyle("-fx-background-color:" + LIGHT_BG + ";");

        Scene scene = new Scene(root, 400, 600);
        stage.setScene(scene);
    }

    private void sendMessage() {
        String sender = senderSelector.getValue();
        String msg = messageField.getText().trim();

        if (!msg.isEmpty()) {
            HBox msgBubble = new HBox();
            Label lbl = new Label();
            lbl.setWrapText(true);
            lbl.setPadding(new Insets(8, 12, 8, 12));
            lbl.setMaxWidth(250);

            if ("Student 1".equals(sender)) {
                msgBubble.setAlignment(Pos.CENTER_LEFT);
                lbl.setText(sender + ": " + msg);
                lbl.setStyle("-fx-background-color:" + ACCENT_GREEN + "; -fx-text-fill:white; -fx-background-radius:12;"); // Exact colors from second example
            } else {
                msgBubble.setAlignment(Pos.CENTER_RIGHT);
                lbl.setText(sender + ": " + msg);
                lbl.setStyle("-fx-background-color:" + OTHER_USER_BLUE + "; -fx-text-fill:white; -fx-background-radius:12;"); // Exact colors from second example
            }

            msgBubble.getChildren().add(lbl);
            chatBox.getChildren().add(msgBubble);

            messageField.clear();

            chatBox.heightProperty().addListener((obs, oldVal, newVal)
                    -> ((ScrollPane) chatBox.getParent()).setVvalue(1.0));
        }
    }

    private HBox buildBottomNav(Stage stage) {
        HBox nav = new HBox(16);
        nav.setAlignment(Pos.CENTER);
        nav.setPrefHeight(64); // NAV_H = 64
        nav.setStyle("-fx-background-color: " + PRIMARY_BLUE + "; -fx-background-radius:14; -fx-padding:10;");

        Button homeBtn = createIconButton("/icons/home.png", "Home");

        Button liveChatBtn = createIconButton("/icons/comment.png", "Chat");

        Button marketBtn = createIconButton("/icons/marketplace.png", "Marketplace");

        Button notifyBtn = createIconButton("/icons/notification.png", "Notifications");

        for (Button b : new Button[]{homeBtn, liveChatBtn, marketBtn, notifyBtn}) {
            addNavButtonEffects(b);
        }

        homeBtn.setOnAction(e -> {
            try {
                new CommuntyApp().start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        liveChatBtn.setOnAction(e -> {
            LiveChat liveChat = new LiveChat();
            liveChat.start(stage, () -> {
                try {
                    new CommuntyApp().start(stage);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
        });

        marketBtn.setOnAction(e -> {
            try {
                MarketplaceApp marketplaceApp = new MarketplaceApp();
                marketplaceApp.start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert("Marketplace Error", "Could not open marketplace: " + ex.getMessage());
            }
        });

        notifyBtn.setOnAction(e -> {
            try {

                showAlert("Notifications", "Notifications feature would open here");
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert("Notifications Error", "Could not open notifications: " + ex.getMessage());
            }
        });

        nav.getChildren().addAll(homeBtn, liveChatBtn, marketBtn, notifyBtn);
        return nav;
    }

    private Button createIconButton(String resourcePath, String fallbackText) {
        Button btn = new Button();
        btn.setStyle("-fx-background-color: transparent;");
        btn.setCursor(Cursor.HAND);
        btn.setFocusTraversable(false);
        btn.setPrefWidth(64);

        try (InputStream iconStream = getClass().getResourceAsStream(resourcePath)) {
            if (iconStream != null) {
                ImageView icon = new ImageView(new Image(iconStream));
                icon.setFitWidth(28);
                icon.setFitHeight(28);
                btn.setGraphic(icon);
            } else {
                System.err.println("⚠ " + resourcePath + " not found, showing text instead");
                btn.setText(fallbackText);
                btn.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
            }
        } catch (Exception ex) {
            System.err.println("⚠ Error loading " + resourcePath + ": " + ex.getMessage());
            btn.setText(fallbackText);
            btn.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        }
        return btn;
    }

    private static void addNavButtonEffects(Button btn) {
        btn.setStyle(btn.getStyle() + "-fx-text-fill: white; -fx-font-weight:bold;");
        btn.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_ENTERED, e -> {
            javafx.animation.ScaleTransition st = new javafx.animation.ScaleTransition(javafx.util.Duration.millis(160), btn);
            st.setToX(1.20);
            st.setToY(1.20);
            st.play();
        });
        btn.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_EXITED, e -> {
            javafx.animation.ScaleTransition st = new javafx.animation.ScaleTransition(javafx.util.Duration.millis(160), btn);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

package Gluesql;

import javafx.application.Application;
import javafx.beans.property.*;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.util.*;

import com.communtyapp.CommuntyApp;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.InputStream;
import LiveChat.LiveChat;

public class NotificationsApp extends Application {

    private ObservableList<Notifications> listData;
    private ListView<Notifications> notificationsListView;
    private List<Notifications> notifications;
    private TextArea detailsArea;
    private Button refreshButton;

    private static final String PRIMARY_BLUE = "#003366";
    private static final String SOFT_BG = "#f4f6f8";
    private static final String PANEL_BG = "#e6eaf0";
    private static final String TEXT_COLOR = "#0a0a0a";
    private static final String MUTED_TEXT = "#6b6b6b";
    private static final String UNREAD_BG = "#dfe3ee";

    @Override
    public void start(Stage primaryStage) {
        notifications = new ArrayList<>();

        initializeComponents();
        loadNotifications();
        setupLayout(primaryStage);
        setupEventListeners();

        primaryStage.show();
    }

    private void initializeComponents() {
        listData = FXCollections.observableArrayList();

        notificationsListView = new ListView<>(listData);
        notificationsListView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        notificationsListView.setCellFactory(listView -> new NotificationListCell());
        notificationsListView.setPrefSize(380, 250);
        notificationsListView.setStyle(
                "-fx-background-color: " + PANEL_BG + "; "
                + "-fx-control-inner-background: " + PANEL_BG + ";"
        );

        detailsArea = new TextArea();
        detailsArea.setEditable(false);
        detailsArea.setWrapText(true);
        detailsArea.setPrefRowCount(8);
        detailsArea.setPrefColumnCount(30);
        detailsArea.setPadding(new Insets(10));
        detailsArea.setStyle(
                "-fx-background-color: " + PANEL_BG + "; "
                + "-fx-text-fill: " + TEXT_COLOR + "; "
                + "-fx-control-inner-background: " + PANEL_BG + ";"
        );

        refreshButton = new Button("Refresh");
        refreshButton.setStyle(
                "-fx-background-color: " + PRIMARY_BLUE + "; "
                + "-fx-text-fill: white; -fx-font-weight: bold;"
        );
    }

    private void setupLayout(Stage primaryStage) {
        primaryStage.setTitle("Student App - Notifications");
        primaryStage.setWidth(400);
        primaryStage.setHeight(600);

        HBox headerPanel = new HBox();
        headerPanel.setPadding(new Insets(10));
        headerPanel.setSpacing(10);
        headerPanel.setAlignment(Pos.CENTER_LEFT);
        headerPanel.setStyle("-fx-background-color: " + PRIMARY_BLUE + ";");

        Button backButton = new Button("← Home");
        backButton.setStyle(
                "-fx-background-color: " + PRIMARY_BLUE + "; "
                + "-fx-text-fill: white; -fx-font-weight: bold;"
        );
        backButton.setOnAction(e -> {
            try {
                new CommuntyApp().start(primaryStage); // Go back to home
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        Label titleLabel = new Label("Notifications");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox buttonPanel = new HBox();
        buttonPanel.setAlignment(Pos.CENTER_RIGHT);
        buttonPanel.getChildren().add(refreshButton);

        headerPanel.getChildren().addAll(backButton, titleLabel, spacer, buttonPanel);

        VBox mainPanel = new VBox(10);
        mainPanel.setPadding(new Insets(10));
        mainPanel.setStyle("-fx-background-color: " + SOFT_BG + ";");

        TitledPane listTitledPane = new TitledPane("Notifications", notificationsListView);
        listTitledPane.setCollapsible(false);
        listTitledPane.setStyle("-fx-background-color: " + PANEL_BG + "; -fx-text-fill: " + TEXT_COLOR + ";");

        TitledPane detailsTitledPane = new TitledPane("Details", detailsArea);
        detailsTitledPane.setCollapsible(false);
        detailsTitledPane.setPrefHeight(220);
        detailsTitledPane.setStyle("-fx-background-color: " + PANEL_BG + "; -fx-text-fill: " + TEXT_COLOR + ";");

        mainPanel.getChildren().addAll(listTitledPane, detailsTitledPane);

        BorderPane root = new BorderPane();
        root.setTop(headerPanel);
        root.setCenter(mainPanel);
        root.setBottom(buildBottomNav(primaryStage)); // Using exact navigation from second code
        root.setStyle("-fx-background-color: " + SOFT_BG + ";");

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
    }

    private void setupEventListeners() {
        refreshButton.setOnAction(e -> {
            loadNotifications();
            showAlert(Alert.AlertType.INFORMATION, "Refresh Complete", "Notifications refreshed!");
        });

        notificationsListView.getSelectionModel().selectedItemProperty().addListener(
                (ObservableValue<? extends Notifications> observable, Notifications oldValue, Notifications newValue) -> {
                    if (newValue != null) {
                        newValue.setRead(true);
                        showNotificationDetails(newValue);
                        refreshNotificationsList();
                    }
                });
    }

    private void loadNotifications() {
        notifications.clear();

        notifications.add(new Notifications("1", "Assignment Due Soon",
                "Math Assignment 3 is due tomorrow at 11:59 PM. Make sure to show all your work and include proper citations.",
                "assignment", new Date(System.currentTimeMillis() - 3600000)));

        notifications.add(new Notifications("2", "New Grade Posted",
                "Your grade for Physics Quiz 2 has been posted: A-. Great job on understanding wave mechanics!",
                "grade", new Date(System.currentTimeMillis() - 7200000)));

        notifications.add(new Notifications("3", "Class Announcement",
                "Tomorrow's Chemistry lab has been moved to Room 204 due to equipment maintenance.",
                "announcement", new Date(System.currentTimeMillis() - 10800000)));

        notifications.add(new Notifications("4", "Study Reminder",
                "Don't forget to review Chapter 5: Thermodynamics for tomorrow's Physics test.",
                "reminder", new Date(System.currentTimeMillis() - 86400000)));

        notifications.add(new Notifications("5", "Library Notice",
                "Your reserved book 'Advanced Calculus' is now available for pickup at the main desk.",
                "announcement", new Date(System.currentTimeMillis() - 172800000)));

        refreshNotificationsList();
    }

    private void refreshNotificationsList() {
        listData.clear();
        listData.addAll(notifications);
    }

    private void showNotificationDetails(Notifications notification) {
        String details = String.format(
                "Title: %s\n\nMessage: %s\n\nType: %s\nTime: %s\nStatus: %s",
                notification.getTitle(),
                notification.getMessage(),
                notification.getType().toUpperCase(),
                notification.getTimeAgo(),
                notification.isRead() ? "Read" : "Unread"
        );
        detailsArea.setText(details);
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class Notifications {

        private final StringProperty id;
        private final StringProperty title;
        private final StringProperty message;
        private final StringProperty type;
        private final ObjectProperty<Date> timestamp;
        private final BooleanProperty read;

        public Notifications(String id, String title, String message, String type, Date timestamp) {
            this.id = new SimpleStringProperty(id);
            this.title = new SimpleStringProperty(title);
            this.message = new SimpleStringProperty(message);
            this.type = new SimpleStringProperty(type);
            this.timestamp = new SimpleObjectProperty<>(timestamp);
            this.read = new SimpleBooleanProperty(false);
        }

        public String getId() {
            return id.get();
        }

        public String getTitle() {
            return title.get();
        }

        public String getMessage() {
            return message.get();
        }

        public String getType() {
            return type.get();
        }

        public Date getTimestamp() {
            return timestamp.get();
        }

        public boolean isRead() {
            return read.get();
        }

        public void setRead(boolean read) {
            this.read.set(read);
        }

        public String getTimeAgo() {
            long diff = new Date().getTime() - getTimestamp().getTime();
            long minutes = diff / (60 * 1000);
            long hours = minutes / 60;
            long days = hours / 24;

            if (days > 0) {
                return days + " days ago";
            }
            if (hours > 0) {
                return hours + " hours ago";
            }
            if (minutes > 0) {
                return minutes + " minutes ago";
            }
            return "Just now";
        }

        public String getDisplayText() {
            String status = isRead() ? "" : "● ";
            return status + getTitle() + " - " + getTimeAgo();
        }
    }

    private static class NotificationListCell extends ListCell<Notifications> {

        @Override
        protected void updateItem(Notifications notification, boolean empty) {
            super.updateItem(notification, empty);

            if (empty || notification == null) {
                setText(null);
                setStyle("");
            } else {
                setText(notification.getDisplayText());
                setTextFill(Color.web(TEXT_COLOR));

                if (!notification.isRead()) {

                    setStyle("-fx-font-weight: bold; -fx-background-color: " + UNREAD_BG + "; -fx-text-fill: " + TEXT_COLOR + ";");
                } else {

                    setStyle("-fx-font-weight: normal; -fx-background-color: " + PANEL_BG + "; -fx-text-fill: " + MUTED_TEXT + ";");
                }
            }
        }
    }

    private HBox buildBottomNav(Stage stage) {
        HBox nav = new HBox(16);
        nav.setAlignment(Pos.CENTER);
        nav.setPrefHeight(64);
        nav.setStyle("-fx-background-color: #1a237e; -fx-background-radius:14; -fx-padding:10;");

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
                    new NotificationsApp().start(stage);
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
                showAlert(Alert.AlertType.ERROR, "Marketplace Error", "Could not open marketplace: " + ex.getMessage());
            }
        });

        notifyBtn.setOnAction(e -> {
            javafx.animation.ScaleTransition st = new javafx.animation.ScaleTransition(javafx.util.Duration.millis(150), notifyBtn);
            st.setToX(1.25);
            st.setToY(1.25);
            st.setAutoReverse(true);
            st.setCycleCount(2);
            st.play();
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
}

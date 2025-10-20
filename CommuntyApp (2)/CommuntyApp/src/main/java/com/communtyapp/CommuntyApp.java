package com.communtyapp;

import Gluesql.DatabaseManager;
import Gluesql.MarketplaceService;
import Gluesql.MarketplaceApp;
import Gluesql.NotificationsApp;
import Gluesql.Launcher;
import LiveChat.LiveChat;

import javafx.animation.*;
import javafx.application.Application;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.InputStream;
import java.text.NumberFormat;
import java.util.Locale;

public class CommuntyApp extends Application {

    private static final IntegerProperty UNREAD_COUNT = new SimpleIntegerProperty(0);

    private static final String PRIMARY_BLUE = "#1a237e";
    private static final String ACCENT_GREEN = "#9b6dd6";
    private static final String SOFT_GREY = "#f4f4f4";
    private static final String MUTED_TEXT = "#6b6b6b";
    private static final String LIGHT_BLUE_BG = "#f6f6f6";
    private static final String CARD_BACKGROUND = "#e8eaf6";

    private static final double WIDTH = 360;
    private static final double HEIGHT = 640;
    private static final double NAV_H = 64;
    private static final double PROFILE = 72;

    private Scene mainScene;
    private static Label globalBadgeLabel;

    @Override
    public void start(Stage stage) {
        initializeDatabase();

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(16, 24, 16, 24));
        root.setStyle("-fx-background-color: " + LIGHT_BLUE_BG + ";");

        Circle c = new Circle(PROFILE / 2, Color.web(SOFT_GREY));
        Label profileTxt = new Label("profile");
        profileTxt.setStyle("-fx-font-weight:bold; -fx-text-fill:" + PRIMARY_BLUE + ";");
        StackPane profilePane = new StackPane(c, profileTxt);
        profilePane.setAlignment(Pos.CENTER_LEFT);
        BorderPane.setMargin(profilePane, new Insets(0, 0, 16, 0));
        profilePane.setPadding(new Insets(8));
        addHoverLift(profilePane);

        profilePane.setOnMouseClicked(e -> new ProfilePage(stage, LIGHT_BLUE_BG).show());
        profilePane.setCursor(Cursor.HAND);

        root.setTop(profilePane);

        VBox content = new VBox(24);

        HBox notifHeader = new HBox(8);
        Label notifLbl = header("Notification Summary");
        Label badge = badge();
        globalBadgeLabel = badge;
        notifHeader.getChildren().addAll(notifLbl, badge);
        notifHeader.setAlignment(Pos.CENTER_LEFT);

        StackPane summaryBlock = block(280, 88);
        Label chevronDown = new Label("\u25BE");
        chevronDown.setStyle("-fx-font-size:18px; -fx-text-fill: " + MUTED_TEXT + ";");
        StackPane.setAlignment(chevronDown, Pos.CENTER_RIGHT);
        StackPane.setMargin(chevronDown, new Insets(0, 12, 0, 0));
        summaryBlock.getChildren().add(chevronDown);

        VBox courseExpandable = expandableSection("Course Notifications", buildCourseList());
        Label promoLbl = header("Today's Promotions");
        promoLbl.setStyle(promoLbl.getStyle() + "-fx-font-size:20px;");

        VBox marketplaceSection = createMarketplaceSection();

        content.getChildren().addAll(notifHeader, summaryBlock, courseExpandable, promoLbl, marketplaceSection);
        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setStyle("-fx-background-color:transparent; -fx-padding:0; -fx-border-color:transparent;");
        root.setCenter(sp);

        HBox nav = buildBottomNav(stage);
        root.setBottom(nav);
        BorderPane.setMargin(nav, new Insets(0, -24, 0, -24));

        UNREAD_COUNT.set(7);

        mainScene = new Scene(root, WIDTH, HEIGHT);
        applyGlobalStyles(mainScene);
        stage.setScene(mainScene);
        stage.setTitle("Student Community – Home");
        stage.show();

        playSceneEntrance(root);
    }

    public HBox buildBottomNav(Stage stage) {
        HBox nav = new HBox(16);
        nav.setAlignment(Pos.CENTER);
        nav.setPrefHeight(NAV_H);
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
                new MarketplaceApp().start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert("Marketplace Error", "Could not open marketplace: " + ex.getMessage());
            }
        });

        notifyBtn.setOnAction(e -> {
            try {
                new NotificationsApp().start(stage);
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

    private static void applyGlobalStyles(Scene scene) {
        scene.getRoot().setStyle("-fx-font-family: 'Segoe UI', Roboto, Arial; -fx-font-size:13px;");
    }

    private static void playSceneEntrance(Region root) {
        FadeTransition ft = new FadeTransition(Duration.millis(450), root);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.setInterpolator(Interpolator.EASE_OUT);
        ft.play();
    }

    private static void addHoverLift(Region node) {
        node.setOnMouseEntered(e -> {
            node.setScaleX(1.06);
            node.setScaleY(1.06);
            node.setEffect(new DropShadow(10, Color.web("#00000022")));
        });
        node.setOnMouseExited(e -> {
            node.setScaleX(1.0);
            node.setScaleY(1.0);
            node.setEffect(null);
        });
    }

    private static void addNavButtonEffects(Button btn) {
        btn.setStyle(btn.getStyle() + "-fx-text-fill: white; -fx-font-weight:bold;");
        btn.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(160), btn);
            st.setToX(1.20);
            st.setToY(1.20);
            st.play();
        });
        btn.addEventHandler(MouseEvent.MOUSE_EXITED, e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(160), btn);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
    }

    private static void pulseBadgeAnimation() {
        if (globalBadgeLabel == null) {
            return;
        }
        ScaleTransition st1 = new ScaleTransition(Duration.millis(220), globalBadgeLabel);
        st1.setToX(1.25);
        st1.setToY(1.25);
        ScaleTransition st2 = new ScaleTransition(Duration.millis(180), globalBadgeLabel);
        st2.setToX(1.0);
        st2.setToY(1.0);
        SequentialTransition seq = new SequentialTransition(st1, st2);
        seq.play();
    }

    private VBox createMarketplaceSection() {
        VBox marketplaceBox = new VBox(8);
        marketplaceBox.setPadding(new Insets(8));
        marketplaceBox.setStyle("-fx-background-radius:12; -fx-background-color: " + CARD_BACKGROUND + ";");

        Label title = new Label("Marketplace Items");
        title.setStyle("-fx-font-size:16px; -fx-font-weight:bold; -fx-text-fill: " + PRIMARY_BLUE + ";");

        ListView<String> itemsList = new ListView<>();
        itemsList.setPrefHeight(120);
        itemsList.setStyle("-fx-background-color: transparent; -fx-padding:6;");

        updateMarketplaceItems(itemsList);

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-font-size:12px; -fx-background-color: " + PRIMARY_BLUE + "; -fx-text-fill: white; -fx-font-weight:bold;");
        refreshBtn.setOnAction(e -> updateMarketplaceItems(itemsList));

        marketplaceBox.getChildren().addAll(title, itemsList, refreshBtn);
        return marketplaceBox;
    }

    private void updateMarketplaceItems(ListView<String> listView) {
        listView.getItems().clear();
        NumberFormat currency = NumberFormat.getCurrencyInstance(new Locale("en", "ZA"));
        MarketplaceService.getAvailableItems().forEach(item -> {
            String line = item.getName() + " - " + currency.format(item.getPrice()) + " (" + item.getSellerName() + ")";
            listView.getItems().add(line);
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void initializeDatabase() {
        try {
            DatabaseManager.initializeDatabase();
            MarketplaceService.initializeSampleData();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Label header(String txt) {
        Label l = new Label(txt);
        l.setStyle("-fx-font-size:20px;-fx-font-weight:bold; -fx-text-fill: " + PRIMARY_BLUE + ";");
        return l;
    }

    private static Label badge() {
        Label b = new Label();
        b.textProperty().bind(UNREAD_COUNT.asString());
        b.setMinSize(28, 28);
        b.setAlignment(Pos.CENTER);
        b.setStyle("-fx-background-color: " + PRIMARY_BLUE + "; -fx-text-fill: white; -fx-font-weight:bold; -fx-background-radius:14;");
        return b;
    }

    private static StackPane block(double w, double h) {
        StackPane p = new StackPane();
        p.setPrefSize(w, h);
        p.setStyle("-fx-background-color: " + CARD_BACKGROUND + "; -fx-background-radius:12;");
        return p;
    }

    private static ListView<String> buildCourseList() {
        ListView<String> lv = new ListView<>();
        lv.getItems().addAll("Due dates/ Important info 1", "Assignment uploaded", "Lecture cancelled");
        return lv;
    }

    private static VBox expandableSection(String title, Region content) {
        Label header = new Label(title);
        header.setStyle("-fx-font-size:18px;-fx-font-weight:bold; -fx-text-fill: " + PRIMARY_BLUE + ";");
        VBox box = new VBox(8, header, content);
        return box;
    }

    public static void main(String[] args) {
        Launcher.main(args);
    }
}

class ProfilePage {

    private final Stage stage;
    private final String bgColor;
    private final BorderPane root;

    public ProfilePage(Stage stage, String bgColor) {
        this.stage = stage;
        this.bgColor = bgColor;
        this.root = new BorderPane();
    }

    public void show() {
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color:" + bgColor + ";");

        Button backBtn = new Button("< Back");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #1a237e; -fx-font-weight:bold;");
        backBtn.setOnAction(e -> {
            try {
                new CommuntyApp().start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        root.setTop(backBtn);
        BorderPane.setMargin(backBtn, new Insets(10, 0, 20, 0));

        Circle profileCircle = new Circle(70, Color.web("#e0e0e0"));
        Label profileLabel = new Label("Profile");
        profileLabel.setStyle("-fx-font-size:16px; -fx-font-weight:bold; -fx-text-fill: #1a237e;");
        StackPane profilePane = new StackPane(profileCircle, profileLabel);
        profilePane.setAlignment(Pos.CENTER);
        VBox.setMargin(profilePane, new Insets(10, 0, 20, 0));

        Label name = new Label("Name: John Doe");
        Label email = new Label("Email: johndoe@student.university.ac.za");
        Label studentId = new Label("Student ID: 12345678");

        for (Label lbl : new Label[]{name, email, studentId}) {
            lbl.setStyle("-fx-font-size:14px; -fx-text-fill:#1a237e; -fx-padding: 5 0;");
        }

        VBox content = new VBox(15, profilePane, name, email, studentId);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(10));

        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color:transparent;");
        root.setCenter(sp);

        Scene scene = new Scene(root, 360, 640);
        stage.setScene(scene);
        stage.setTitle("Profile / Settings");

        FadeTransition ft = new FadeTransition(Duration.millis(400), root);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }
}

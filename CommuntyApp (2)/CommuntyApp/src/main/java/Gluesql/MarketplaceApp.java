package Gluesql;

import com.communtyapp.CommuntyApp;
import LiveChat.LiveChat;
import javafx.animation.ScaleTransition;
import javafx.application.Application;
import javafx.beans.property.*;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MarketplaceApp extends Application {

    private static final String PRIMARY_BLUE = "#003366";
    private static final String ACCENT_BLUE = "#0055a5";
    private static final String ACCENT_GREEN = "#00cc66";
    private static final String SOFT_BG = "#f4f6f8";
    private static final String PANEL_BG = "#e6eaf0";
    private static final String TEXT_COLOR = "#0a0a0a";
    private static final String TEXT_COLOR_LIGHT = "#ffffff";

    private ObservableList<Marketplace> marketplaceListData;
    private ObservableList<Marketplace> cartListData;
    private ListView<Marketplace> marketplaceListView;
    private ListView<Marketplace> cartListView;
    private List<Marketplace> allItems;
    private List<Marketplace> cartItems;
    private TextArea itemDetailsArea;
    private Label cartTotalLabel;
    private Button addToCartButton;
    private Button checkoutButton;
    private ComboBox<String> categoryFilter;

    @Override
    public void start(Stage primaryStage) {
        allItems = new ArrayList<>();
        cartItems = new ArrayList<>();

        initializeComponents();
        loadMarketplaceItems();
        setupLayout(primaryStage);
        setupEventListeners();
        updateCartTotal();

        primaryStage.show();
    }

    private void initializeComponents() {
        marketplaceListData = FXCollections.observableArrayList();
        cartListData = FXCollections.observableArrayList();

        marketplaceListView = new ListView<>(marketplaceListData);
        cartListView = new ListView<>(cartListData);

        marketplaceListView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        cartListView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        marketplaceListView.setPrefSize(350, 300);
        cartListView.setPrefSize(350, 300);

        marketplaceListView.setStyle(
                "-fx-background-color: " + PANEL_BG + "; "
                + "-fx-control-inner-background: " + PANEL_BG + "; "
                + "-fx-text-fill: " + TEXT_COLOR + ";"
        );
        cartListView.setStyle(
                "-fx-background-color: " + PANEL_BG + "; "
                + "-fx-control-inner-background: " + PANEL_BG + "; "
                + "-fx-text-fill: " + TEXT_COLOR + ";"
        );

        itemDetailsArea = new TextArea();
        itemDetailsArea.setEditable(false);
        itemDetailsArea.setWrapText(true);
        itemDetailsArea.setPrefRowCount(6);
        itemDetailsArea.setPrefColumnCount(30);
        itemDetailsArea.setStyle(
                "-fx-background-color: " + PANEL_BG + "; "
                + "-fx-text-fill: " + TEXT_COLOR + "; "
                + "-fx-control-inner-background: " + PANEL_BG + "; "
                + "-fx-font-family: 'Arial'; -fx-font-size: 13;"
        );

        cartTotalLabel = new Label("Cart Total: R0.00");
        cartTotalLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        cartTotalLabel.setTextFill(Color.web(ACCENT_BLUE));

        addToCartButton = new Button("Add to Cart");
        checkoutButton = new Button("Checkout");

        String[] categories = {"All Categories", "textbooks", "electronics", "supplies", "clothing"};
        categoryFilter = new ComboBox<>(FXCollections.observableArrayList(categories));
        categoryFilter.setValue("All Categories");
        categoryFilter.setStyle("-fx-background-color: " + PRIMARY_BLUE + "; -fx-text-fill: " + TEXT_COLOR_LIGHT + ";");

        styleButton(addToCartButton, ACCENT_BLUE);
        styleButton(checkoutButton, ACCENT_GREEN);
    }

    private void styleButton(Button button, String color) {
        button.setStyle(String.format(
                "-fx-background-color: %s; -fx-text-fill: %s; -fx-font-weight: bold; -fx-padding: 8 15 8 15; -fx-background-radius: 6;",
                color, TEXT_COLOR_LIGHT));

        button.setOnMouseEntered(e -> button.setStyle(
                "-fx-background-color: linear-gradient(" + ACCENT_GREEN + ", " + color + "); -fx-text-fill: " + TEXT_COLOR_LIGHT + "; -fx-font-weight: bold; -fx-background-radius: 6;"
        ));
        button.setOnMouseExited(e -> button.setStyle(
                "-fx-background-color: " + color + "; -fx-text-fill: " + TEXT_COLOR_LIGHT + "; -fx-font-weight: bold; -fx-background-radius: 6;"
        ));
    }

    private void setupLayout(Stage primaryStage) {
        primaryStage.setTitle("Student Marketplace");
        primaryStage.setWidth(800);
        primaryStage.setHeight(700);

        HBox headerPanel = new HBox(10);
        headerPanel.setPadding(new Insets(15));
        headerPanel.setAlignment(Pos.CENTER_LEFT);
        headerPanel.setStyle("-fx-background-color: " + PRIMARY_BLUE + ";");

        Button backButton = new Button("← Back to Home");
        backButton.setStyle("-fx-background-color: transparent; -fx-text-fill: " + TEXT_COLOR_LIGHT + "; -fx-font-weight: bold; -fx-border-color: " + TEXT_COLOR_LIGHT + "; -fx-border-width: 1; -fx-border-radius: 5;");
        backButton.setOnAction(e -> {
            try {

                primaryStage.close();
                Stage homeStage = new Stage();
                new CommuntyApp().start(homeStage);
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Navigation Error", "Could not return to home screen: " + ex.getMessage());
            }
        });

        Label titleLabel = new Label("Student Marketplace");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        titleLabel.setTextFill(Color.web(TEXT_COLOR_LIGHT));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox filterPanel = new HBox(5);
        filterPanel.setAlignment(Pos.CENTER_RIGHT);
        Label filterLabel = new Label("Filter: ");
        filterLabel.setTextFill(Color.web(TEXT_COLOR_LIGHT));
        filterLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        filterPanel.getChildren().addAll(filterLabel, categoryFilter);

        headerPanel.getChildren().addAll(backButton, titleLabel, spacer, filterPanel);

        VBox leftPanel = new VBox(10);
        leftPanel.setPadding(new Insets(15));
        leftPanel.setStyle("-fx-background-color: " + SOFT_BG + ";");

        TitledPane marketplaceTitledPane = new TitledPane("Available Items", marketplaceListView);
        marketplaceTitledPane.setCollapsible(false);
        marketplaceTitledPane.setStyle("-fx-text-fill: " + TEXT_COLOR + "; -fx-font-weight: bold;");

        TitledPane detailsTitledPane = new TitledPane("Item Details", itemDetailsArea);
        detailsTitledPane.setCollapsible(false);
        detailsTitledPane.setPrefHeight(180);
        detailsTitledPane.setStyle("-fx-text-fill: " + TEXT_COLOR + "; -fx-font-weight: bold;");

        HBox leftButtonPanel = new HBox();
        leftButtonPanel.setAlignment(Pos.CENTER);
        leftButtonPanel.getChildren().add(addToCartButton);

        leftPanel.getChildren().addAll(marketplaceTitledPane, detailsTitledPane, leftButtonPanel);

        VBox rightPanel = new VBox(10);
        rightPanel.setPadding(new Insets(15));
        rightPanel.setStyle("-fx-background-color: " + SOFT_BG + ";");

        TitledPane cartTitledPane = new TitledPane("Shopping Cart", cartListView);
        cartTitledPane.setCollapsible(false);
        cartTitledPane.setStyle("-fx-text-fill: " + TEXT_COLOR + "; -fx-font-weight: bold;");

        VBox cartInfoPanel = new VBox(10);
        cartInfoPanel.setPadding(new Insets(10));
        cartInfoPanel.getChildren().add(cartTotalLabel);

        TitledPane checkoutTitledPane = new TitledPane("Cart Actions", checkoutButton);
        checkoutTitledPane.setCollapsible(false);
        checkoutTitledPane.setStyle("-fx-text-fill: " + TEXT_COLOR + "; -fx-font-weight: bold;");

        cartInfoPanel.getChildren().add(checkoutTitledPane);
        rightPanel.getChildren().addAll(cartTitledPane, cartInfoPanel);

        HBox mainPanel = new HBox(10);
        mainPanel.setStyle("-fx-background-color: " + SOFT_BG + ";");
        mainPanel.getChildren().addAll(leftPanel, rightPanel);

        HBox nav = buildBottomNav(primaryStage);

        HBox statusPanel = new HBox();
        statusPanel.setPadding(new Insets(10, 15, 15, 15));
        statusPanel.setAlignment(Pos.CENTER_LEFT);
        statusPanel.setStyle("-fx-background-color: " + PANEL_BG + ";");
        Label statusLabel = new Label("Select an item • Add to cart • Checkout securely");
        statusLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        statusLabel.setStyle("-fx-font-style: italic;");
        statusLabel.setTextFill(Color.web(TEXT_COLOR));
        statusPanel.getChildren().add(statusLabel);

        BorderPane root = new BorderPane();
        root.setTop(headerPanel);
        root.setCenter(mainPanel);
        root.setBottom(nav);
        root.setStyle("-fx-background-color: " + SOFT_BG + ";");

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);

        root.setPadding(new Insets(5));
    }

    private HBox buildBottomNav(Stage stage) {
        HBox nav = new HBox(16);
        nav.setAlignment(Pos.CENTER);
        nav.setPadding(new Insets(12));
        nav.setStyle("-fx-background-color: #1a237e; -fx-background-radius:14; -fx-padding:10;");

        Button homeBtn = createIconButton("/icons/home.png", "Home");
        Button chatBtn = createIconButton("/icons/comment.png", "Chat");
        Button marketBtn = createIconButton("/icons/marketplace.png", "Marketplace");
        Button notifyBtn = createIconButton("/icons/notification.png", "Notifications");

        nav.getChildren().addAll(homeBtn, chatBtn, marketBtn, notifyBtn);

        for (Button b : new Button[]{homeBtn, chatBtn, marketBtn, notifyBtn}) {
            addNavButtonEffects(b);
        }

        homeBtn.setOnAction(e -> {
            try {
                stage.close();
                Stage homeStage = new Stage();
                new CommuntyApp().start(homeStage);
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Navigation Error", "Could not open home screen");
            }
        });

        chatBtn.setOnAction(e -> {
            try {
                LiveChat liveChat = new LiveChat();
                liveChat.start(stage, () -> {
                    try {
                        new MarketplaceApp().start(stage);
                    } catch (Exception ignored) {
                    }
                });
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Chat Error", "Could not open live chat");
            }
        });

        marketBtn.setOnAction(e -> {

            ScaleTransition st = new ScaleTransition(Duration.millis(150), marketBtn);
            st.setToX(1.25);
            st.setToY(1.25);
            st.setAutoReverse(true);
            st.setCycleCount(2);
            st.play();
        });

        notifyBtn.setOnAction(e -> {
            try {
                NotificationsApp notificationsApp = new NotificationsApp();
                notificationsApp.start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Notifications Error", "Could not open notifications: " + ex.getMessage());
            }
        });

        return nav;
    }

    private Button createIconButton(String path, String text) {
        Button btn = new Button();
        btn.setCursor(Cursor.HAND);
        btn.setStyle("-fx-background-color: transparent;");
        btn.setPrefWidth(64);
        try (InputStream iconStream = getClass().getResourceAsStream(path)) {
            if (iconStream != null) {
                ImageView icon = new ImageView(new Image(iconStream));
                icon.setFitWidth(28);
                icon.setFitHeight(28);
                btn.setGraphic(icon);
            } else {
                btn.setText(text);
                btn.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
            }
        } catch (Exception ex) {
            btn.setText(text);
            btn.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        }
        return btn;
    }

    private void addNavButtonEffects(Button btn) {
        btn.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(160), btn);
            st.setToX(1.2);
            st.setToY(1.2);
            st.play();
        });
        btn.addEventHandler(MouseEvent.MOUSE_EXITED, e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(160), btn);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
    }

    private void setupEventListeners() {
        marketplaceListView.getSelectionModel().selectedItemProperty().addListener(
                (ObservableValue<? extends Marketplace> observable, Marketplace oldValue, Marketplace newValue) -> {
                    if (newValue != null) {
                        showItemDetails(newValue);
                    }
                });

        addToCartButton.setOnAction(e -> {
            Marketplace selected = marketplaceListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                addToCart(selected);
            } else {
                showAlert(Alert.AlertType.WARNING, "Selection Required", "Please select an item first!");
            }
        });

        checkoutButton.setOnAction(e -> {
            if (cartItems.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Empty Cart", "Your cart is empty!");
                return;
            }

            double total = calculateCartTotal();
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Checkout Confirmation");
            confirmAlert.setHeaderText("Confirm Your Purchase");
            confirmAlert.setContentText(String.format("Are you sure you want to complete your purchase for R%.2f?", total));

            confirmAlert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);

            Optional<ButtonType> result = confirmAlert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.YES) {

                cartItems.clear();
                cartListData.clear();
                updateCartTotal();
                showAlert(Alert.AlertType.INFORMATION, "Checkout Complete",
                        String.format("Payment successful!\nTotal paid: R%.2f\nThank you for your purchase!\nYour items will be delivered soon.", total));
            }
        });

        categoryFilter.setOnAction(e -> filterItemsByCategory());
    }

    private void filterItemsByCategory() {
        String selectedCategory = categoryFilter.getValue();
        if ("All Categories".equals(selectedCategory)) {
            refreshMarketplaceList();
        } else {
            marketplaceListData.clear();
            for (Marketplace item : allItems) {
                if (item.getCategory().equals(selectedCategory)) {
                    marketplaceListData.add(item);
                }
            }
        }
    }

    private void loadMarketplaceItems() {
        allItems = List.of(
                new Marketplace("1", "Calculus Textbook", "Stewart Calculus 8th Edition. Perfect condition with no markings.", 85.00, "textbooks", "John Smith", "like_new"),
                new Marketplace("2", "Scientific Calculator", "TI-84 Plus CE Graphing Calculator. Includes case and charging cable.", 120.00, "electronics", "Sarah Johnson", "good"),
                new Marketplace("3", "Lab Coat", "White lab coat size M - Chemistry labs. Lightly used.", 25.00, "clothing", "Mike Davis", "good"),
                new Marketplace("4", "Notebook Set", "Pack of 5 spiral notebooks - 200 pages each. Perfect for taking notes.", 15.00, "supplies", "Emma Wilson", "new"),
                new Marketplace("5", "Physics Textbook", "University Physics 15th Edition. Comprehensive physics textbook.", 95.00, "textbooks", "Alex Brown", "like_new"),
                new Marketplace("6", "Study Lamp", "LED desk lamp with adjustable brightness and color temperature.", 35.00, "electronics", "Lisa Chen", "new"),
                new Marketplace("7", "Backpack", "Durable backpack with laptop compartment and multiple pockets.", 45.00, "supplies", "Tom Anderson", "good"),
                new Marketplace("8", "Chemistry Set", "Complete chemistry lab set for first-year students.", 75.00, "supplies", "Dr. Wilson", "like_new"),
                new Marketplace("9", "Graphing Set", "Mathematical instruments including compass, protractor, and ruler set.", 18.00, "supplies", "Math Dept", "new")
        );
        refreshMarketplaceList();
    }

    private void refreshMarketplaceList() {
        marketplaceListData.clear();
        marketplaceListData.addAll(allItems);
    }

    private void showItemDetails(Marketplace item) {
        String details = String.format(
                "Title: %s\n\nDescription: %s\n\nPrice: %s\nCategory: %s\nSeller: %s\nCondition: %s\nAvailable: %s",
                item.getTitle(), item.getDescription(), item.getFormattedPrice(),
                item.getCategory().toUpperCase(), item.getSeller(), item.getCondition().toUpperCase(),
                item.isAvailable() ? "Yes" : "No"
        );
        itemDetailsArea.setText(details);
    }

    private void addToCart(Marketplace item) {
        boolean alreadyInCart = cartItems.stream().anyMatch(cartItem -> cartItem.getId().equals(item.getId()));

        if (!alreadyInCart && item.isAvailable()) {
            cartItems.add(item);
            cartListData.add(item);
            updateCartTotal();
            showAlert(Alert.AlertType.INFORMATION, "Item Added",
                    item.getTitle() + " has been added to your cart!\nPrice: " + item.getFormattedPrice());
        } else if (alreadyInCart) {
            showAlert(Alert.AlertType.WARNING, "Duplicate Item", "This item is already in your cart!");
        } else {
            showAlert(Alert.AlertType.WARNING, "Unavailable Item", "Sorry, this item is currently not available!");
        }
    }

    private double calculateCartTotal() {
        return cartItems.stream().mapToDouble(Marketplace::getPrice).sum();
    }

    private void updateCartTotal() {
        double total = calculateCartTotal();
        cartTotalLabel.setText(String.format("Cart Total: R%.2f (%d items)", total, cartItems.size()));
        checkoutButton.setDisable(cartItems.isEmpty());

        if (cartItems.isEmpty()) {
            checkoutButton.setText("Checkout");
        } else {
            checkoutButton.setText("Checkout - R" + String.format("%.2f", total));
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class Marketplace {

        private final StringProperty id, title, description, category, seller, condition;
        private final DoubleProperty price;
        private final BooleanProperty available;

        public Marketplace(String id, String title, String description, double price,
                String category, String seller, String condition) {
            this.id = new SimpleStringProperty(id);
            this.title = new SimpleStringProperty(title);
            this.description = new SimpleStringProperty(description);
            this.price = new SimpleDoubleProperty(price);
            this.category = new SimpleStringProperty(category);
            this.seller = new SimpleStringProperty(seller);
            this.condition = new SimpleStringProperty(condition);
            this.available = new SimpleBooleanProperty(true);
        }

        public String getId() {
            return id.get();
        }

        public String getTitle() {
            return title.get();
        }

        public String getDescription() {
            return description.get();
        }

        public double getPrice() {
            return price.get();
        }

        public String getCategory() {
            return category.get();
        }

        public String getSeller() {
            return seller.get();
        }

        public String getCondition() {
            return condition.get();
        }

        public boolean isAvailable() {
            return available.get();
        }

        public void setAvailable(boolean available) {
            this.available.set(available);
        }

        public String getFormattedPrice() {
            return String.format("R%.2f", getPrice());
        }

        public String getDisplayText() {
            return String.format("%s - %s (%s)", getTitle(), getFormattedPrice(), getCondition());
        }

        @Override
        public String toString() {
            return getDisplayText();
        }
    }

}

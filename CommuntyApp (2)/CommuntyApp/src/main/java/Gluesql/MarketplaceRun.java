package com.mycompany.projectassignment;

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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MarketplaceRun extends Application {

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

        marketplaceListView.setStyle("-fx-background-color: #2a1a3d;");
        cartListView.setStyle("-fx-background-color: #2a1a3d;");

        itemDetailsArea = new TextArea();
        itemDetailsArea.setEditable(false);
        itemDetailsArea.setWrapText(true);
        itemDetailsArea.setPrefRowCount(6);
        itemDetailsArea.setPrefColumnCount(30);
        itemDetailsArea.setStyle("-fx-background-color: #3d2a52; -fx-text-fill: #e0d4f0;");

        cartTotalLabel = new Label("Cart Total: R0.00");
        cartTotalLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        cartTotalLabel.setTextFill(Color.web("#d4a5ff"));

        addToCartButton = new Button("Add to Cart");
        checkoutButton = new Button("Checkout");

        String[] categories = {"All Categories", "textbooks", "electronics", "supplies", "clothing"};
        categoryFilter = new ComboBox<>(FXCollections.observableArrayList(categories));
        categoryFilter.setValue("All Categories");
        categoryFilter.setStyle("-fx-background-color: #6b4d9e; -fx-text-fill: white;");

        styleButton(checkoutButton, "#7b3ff2");
        styleButton(addToCartButton, "#9b6dd6");
    }

    private void styleButton(Button button, String color) {
        button.setStyle(String.format(
                "-fx-background-color: %s; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15 8 15; -fx-background-radius: 3;", color));
    }

    private void setupLayout(Stage primaryStage) {
        primaryStage.setTitle("Student App - Marketplace");
        primaryStage.setWidth(800);
        primaryStage.setHeight(700);

        HBox headerPanel = new HBox(10);
        headerPanel.setPadding(new Insets(10));
        headerPanel.setAlignment(Pos.CENTER_LEFT);
        headerPanel.setStyle("-fx-background-color: #5d2e8c;");

        Label titleLabel = new Label("Student Marketplace");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox filterPanel = new HBox(5);
        filterPanel.setAlignment(Pos.CENTER_RIGHT);
        Label filterLabel = new Label("Filter: ");
        filterLabel.setTextFill(Color.WHITE);
        filterPanel.getChildren().addAll(filterLabel, categoryFilter);

        headerPanel.getChildren().addAll(titleLabel, spacer, filterPanel);

        VBox leftPanel = new VBox(10);
        leftPanel.setPadding(new Insets(10));
        leftPanel.setStyle("-fx-background-color: #1a0f2e;");

        TitledPane marketplaceTitledPane = new TitledPane("Available Items", marketplaceListView);
        marketplaceTitledPane.setCollapsible(false);

        TitledPane detailsTitledPane = new TitledPane("Item Details", itemDetailsArea);
        detailsTitledPane.setCollapsible(false);
        detailsTitledPane.setPrefHeight(180);

        HBox leftButtonPanel = new HBox();
        leftButtonPanel.setAlignment(Pos.CENTER);
        leftButtonPanel.getChildren().add(addToCartButton);

        leftPanel.getChildren().addAll(marketplaceTitledPane, detailsTitledPane, leftButtonPanel);

        VBox rightPanel = new VBox(10);
        rightPanel.setPadding(new Insets(10));
        rightPanel.setStyle("-fx-background-color: #1a0f2e;");

        TitledPane cartTitledPane = new TitledPane("Shopping Cart", cartListView);
        cartTitledPane.setCollapsible(false);

        VBox cartInfoPanel = new VBox(10);
        cartInfoPanel.setPadding(new Insets(10));
        cartInfoPanel.getChildren().add(cartTotalLabel);

        TitledPane checkoutTitledPane = new TitledPane("Cart Actions", checkoutButton);
        checkoutTitledPane.setCollapsible(false);

        cartInfoPanel.getChildren().add(checkoutTitledPane);
        rightPanel.getChildren().addAll(cartTitledPane, cartInfoPanel);

        HBox mainPanel = new HBox(10);
        mainPanel.setStyle("-fx-background-color: #1a0f2e;");
        mainPanel.getChildren().addAll(leftPanel, rightPanel);

        HBox statusPanel = new HBox();
        statusPanel.setPadding(new Insets(5, 10, 10, 10));
        statusPanel.setAlignment(Pos.CENTER_LEFT);
        statusPanel.setStyle("-fx-background-color: #2a1a3d;");
        Label statusLabel = new Label("Select an item • Add to cart • Checkout securely");
        statusLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        statusLabel.setStyle("-fx-font-style: italic;");
        statusLabel.setTextFill(Color.web("#b399cc"));
        statusPanel.getChildren().add(statusLabel);

        BorderPane root = new BorderPane();
        root.setTop(headerPanel);
        root.setCenter(mainPanel);
        root.setBottom(statusPanel);
        root.setStyle("-fx-background-color: #1a0f2e;");

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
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
            confirmAlert.setHeaderText(null);
            confirmAlert.setContentText(String.format("Complete purchase for R%.2f?", total));

            Optional<ButtonType> result = confirmAlert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                showAlert(Alert.AlertType.INFORMATION, "Checkout Complete",
                        String.format("Checkout successful!\nTotal paid: R%.2f\nThank you for your purchase!", total));
            }
        });
    }

    private void loadMarketplaceItems() {
        allItems = List.of(
                new Marketplace("1", "Calculus Textbook", "Stewart Calculus 8th Edition.", 85.00, "textbooks", "John Smith", "like_new"),
                new Marketplace("2", "Scientific Calculator", "TI-84 Plus CE Graphing Calculator.", 120.00, "electronics", "Sarah Johnson", "good"),
                new Marketplace("3", "Lab Coat", "White lab coat size M - Chemistry labs.", 25.00, "clothing", "Mike Davis", "good"),
                new Marketplace("4", "Notebook Set", "Pack of 5 spiral notebooks - 200 pages each.", 15.00, "supplies", "Emma Wilson", "new"),
                new Marketplace("5", "Physics Textbook", "University Physics 15th Edition.", 95.00, "textbooks", "Alex Brown", "like_new"),
                new Marketplace("6", "Study Lamp", "LED desk lamp adjustable brightness.", 35.00, "electronics", "Lisa Chen", "new"),
                new Marketplace("7", "Backpack", "Durable backpack with laptop compartment.", 45.00, "supplies", "Tom Anderson", "good")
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
            showAlert(Alert.AlertType.INFORMATION, "Item Added", item.getTitle() + " added to cart!");
        } else if (alreadyInCart) {
            showAlert(Alert.AlertType.WARNING, "Duplicate Item", "Item already in cart!");
        } else {
            showAlert(Alert.AlertType.WARNING, "Unavailable Item", "Item is not available!");
        }
    }

    private double calculateCartTotal() {
        return cartItems.stream().mapToDouble(Marketplace::getPrice).sum();
    }

    private void updateCartTotal() {
        double total = calculateCartTotal();
        cartTotalLabel.setText(String.format("Cart Total: R%.2f (%d items)", total, cartItems.size()));
        checkoutButton.setDisable(cartItems.isEmpty());
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Inner class Marketplace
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

package Shopping;

import javafx.application.Platform;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import java.io.InputStream;

public class ProductScreen extends BorderPane {
    private final ShoppingSystem system;
    private final User currentUser;
    private final Runnable onLogout;
    private final Stage stage;
    private FlowPane productGrid;
    private TextField searchField;
    private Label notificationLabel;

    private String currentMainCategory = "ALL";
    private String currentSubCategory = "ALL";
    private HBox categoryBox;

    public ProductScreen(ShoppingSystem system, User currentUser, Runnable onLogout, Stage stage) {
        this.system = system;
        this.currentUser = currentUser;
        this.onLogout = onLogout;
        this.stage = stage;
        build();
        Platform.runLater(this::refreshProducts);
    }

    private void build() {
        setStyle("-fx-background-color: #FAF8F5;");
        setPadding(new Insets(0, 0, 20, 0));

        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20, 40, 20, 40));
        header.setStyle("-fx-background-color: #C86B67;");

        Label title = new Label("PREMIUM COLLECTION");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        title.setStyle("-fx-text-fill: #FFFFFF;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button aboutBtn = new Button("ABOUT US");
        aboutBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-cursor: hand; -fx-font-size: 13;");
        aboutBtn.setOnAction(e -> showAboutPopup());

        Button contactBtn = new Button("CONTACT US");
        contactBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-cursor: hand; -fx-font-size: 13;");
        contactBtn.setOnAction(e -> showContactPopup());

        Button cartBtn = new Button("🛒 CART");
        cartBtn.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #C86B67; -fx-padding: 8 20; -fx-cursor: hand; -fx-font-weight: bold; -fx-background-radius: 20;");
        cartBtn.setOnAction(e -> stage.getScene().setRoot(new CartScreen(system, currentUser, () -> stage.getScene().setRoot(this), stage)));

        Button logoutBtn = new Button("LOGOUT");
        logoutBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #FFFFFF; -fx-border-color: #FFFFFF; -fx-border-radius: 20; -fx-padding: 7 20; -fx-cursor: hand; -fx-font-weight: bold;");
        logoutBtn.setOnAction(e -> showCustomLogoutAlert());

        header.getChildren().addAll(title, spacer, aboutBtn, contactBtn, cartBtn, logoutBtn);

        VBox contentBox = new VBox(20);
        contentBox.setPadding(new Insets(25, 40, 10, 40));
        contentBox.setAlignment(Pos.TOP_CENTER);

        notificationLabel = new Label("");
        notificationLabel.setStyle("-fx-background-color: #1C1A16; -fx-text-fill: white; -fx-padding: 12 24; -fx-font-weight: bold; -fx-background-radius: 8;");
        notificationLabel.setVisible(false);

        searchField = new TextField();
        searchField.setPromptText("SEARCH OUR PRODUCTS...");
        searchField.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E0D9; -fx-border-radius: 25; -fx-background-radius: 25; -fx-padding: 12 20; -fx-font-size: 13;");
        searchField.textProperty().addListener((obs, o, n) -> refreshProducts());

        categoryBox = new HBox(15);
        categoryBox.setAlignment(Pos.CENTER);
        renderMainCategories();

        productGrid = new FlowPane(35, 45);
        productGrid.setAlignment(Pos.TOP_CENTER);
        productGrid.setStyle("-fx-background-color: transparent;");

        ScrollPane scroll = new ScrollPane(productGrid);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #FAF8F5; -fx-background-color: #FAF8F5; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        contentBox.getChildren().addAll(notificationLabel, searchField, categoryBox, scroll);

        VBox mainLayout = new VBox(header, contentBox);
        VBox.setVgrow(contentBox, Priority.ALWAYS);
        setCenter(mainLayout);
    }

    private void renderMainCategories() {
        categoryBox.getChildren().clear();
        String[] mainCats = {"ALL", "MEN", "WOMEN"};

        for (String cat : mainCats) {
            Button catBtn = new Button(cat);
            if (currentMainCategory.equals(cat)) {
                catBtn.setStyle("-fx-background-color: #C86B67; -fx-text-fill: white; -fx-padding: 8 22; -fx-cursor: hand; -fx-font-weight: bold; -fx-background-radius: 20;");
            } else {
                catBtn.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #1C1A16; -fx-border-color: #D3D1C7; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 8 22; -fx-cursor: hand; -fx-font-weight: bold;");
            }
            catBtn.setOnAction(e -> {
                currentMainCategory = cat;
                currentSubCategory = "ALL";
                if (cat.equals("ALL")) {
                    renderMainCategories();
                    refreshProducts();
                } else {
                    renderSubCategories();
                }
            });
            categoryBox.getChildren().add(catBtn);
        }
    }

    private void renderSubCategories() {
        categoryBox.getChildren().clear();

        Button backBtn = new Button("⬅ BACK");
        backBtn.setStyle("-fx-background-color: #444444; -fx-text-fill: white; -fx-padding: 8 18; -fx-cursor: hand; -fx-font-weight: bold; -fx-background-radius: 20;");
        backBtn.setOnAction(e -> {
            currentMainCategory = "ALL";
            currentSubCategory = "ALL";
            renderMainCategories();
            refreshProducts();
        });
        categoryBox.getChildren().add(backBtn);

        String[] subCats = {"CLOTHES", "ACCESSORIES", "SHOES"};
        for (String sub : subCats) {
            Button subBtn = new Button(currentMainCategory + " " + sub);
            if (currentSubCategory.equals(sub)) {
                subBtn.setStyle("-fx-background-color: #C86B67; -fx-text-fill: white; -fx-padding: 8 18; -fx-cursor: hand; -fx-font-weight: bold; -fx-background-radius: 20;");
            } else {
                subBtn.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #1C1A16; -fx-border-color: #D3D1C7; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 8 18; -fx-cursor: hand;");
            }
            subBtn.setOnAction(e -> {
                currentSubCategory = sub;
                renderSubCategories();
                refreshProducts();
            });
            categoryBox.getChildren().add(subBtn);
        }
    }

    private void showAboutPopup() {
        Stage infoStage = new Stage(StageStyle.UNDECORATED);
        infoStage.initModality(Modality.APPLICATION_MODAL);
        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #C86B67; -fx-border-width: 1; -fx-background-radius: 12; -fx-border-radius: 12;");

        Label head = new Label("ABOUT AZOR");
        head.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        head.setStyle("-fx-text-fill: #C86B67;");

        Label body = new Label("AZOR is a premium wardrobe experience crafted to match your distinct style profile.");
        body.setFont(Font.font("Arial", 13));
        body.setStyle("-fx-text-fill: #1C1A16; -fx-text-alignment: center;");
        body.setWrapText(true);

        Button close = new Button("CLOSE");
        close.setStyle("-fx-background-color: #1C1A16; -fx-text-fill: white; -fx-padding: 8 25; -fx-background-radius: 6; -fx-font-weight: bold; -fx-cursor: hand;");
        close.setOnAction(e -> infoStage.close());

        layout.getChildren().addAll(head, body, close);
        infoStage.setScene(new Scene(layout, 400, 200));
        infoStage.showAndWait();
    }

    private void showContactPopup() {
        Stage contactStage = new Stage(StageStyle.UNDECORATED);
        contactStage.initModality(Modality.APPLICATION_MODAL);
        VBox layout = new VBox(12);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #C86B67; -fx-border-width: 1; -fx-background-radius: 12; -fx-border-radius: 12;");

        Label head = new Label("CONTACT STORE DESK");
        head.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        head.setStyle("-fx-text-fill: #C86B67;");

        Label line1 = new Label("📞 Phone Support: +92 (300) 1234567");
        String infoStyle = "-fx-font-family: 'Arial'; -fx-font-size: 13px; -fx-text-fill: #1C1A16;";
        line1.setStyle(infoStyle);

        Button close = new Button("CLOSE DESK");
        close.setStyle("-fx-background-color: #1C1A16; -fx-text-fill: white; -fx-padding: 8 25; -fx-background-radius: 6; -fx-font-weight: bold; -fx-cursor: hand;");
        close.setOnAction(e -> contactStage.close());

        layout.getChildren().addAll(head, line1, close);
        contactStage.setScene(new Scene(layout, 380, 220));
        contactStage.showAndWait();
    }

    private void showCustomLogoutAlert() {
        Stage alertStage = new Stage(StageStyle.UNDECORATED);
        alertStage.initModality(Modality.APPLICATION_MODAL);
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER); layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #C86B67; -fx-border-width: 1; -fx-background-radius: 12; -fx-border-radius: 12;");
        Label title = new Label("CONFIRMATION");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        Label msg = new Label("Are you sure you want to logout?");
        HBox buttons = new HBox(15); buttons.setAlignment(Pos.CENTER);
        Button yesBtn = new Button("YES, LOGOUT");
        yesBtn.setStyle("-fx-background-color: #C86B67; -fx-text-fill: white; -fx-padding: 10 25; -fx-font-weight: bold; -fx-background-radius: 6;");
        yesBtn.setOnAction(ev -> { alertStage.close(); onLogout.run(); });
        Button noBtn = new Button("CANCEL");
        noBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #1C1A16; -fx-border-color: #1C1A16; -fx-padding: 10 25; -fx-font-weight: bold; -fx-background-radius: 6;");
        noBtn.setOnAction(ev -> alertStage.close());
        buttons.getChildren().addAll(yesBtn, noBtn);
        layout.getChildren().addAll(title, msg, buttons);
        alertStage.setScene(new Scene(layout));
        alertStage.showAndWait();
    }

    private VBox createProductCard(Product p) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPrefWidth(240);
        card.setStyle("-fx-background-color: #FFFFFF; -fx-padding: 12; -fx-background-radius: 14; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.03), 8, 0, 0, 3);");

        StackPane imgBox = new StackPane();
        imgBox.setPrefSize(216, 270);
        imgBox.setStyle("-fx-background-color: #F8F8F6; -fx-background-radius: 8;");

        String pName = p.name.toLowerCase().trim().replace("_", " ").replace("-", " ");
        String imgFile = "casual-shirt.jpg";

        if (pName.contains("casual shirt")) imgFile = "Casual Shirt.jpg";
        else if (pName.contains("button down shirt")) imgFile = "shirt 2.jpeg";
        else if (pName.contains("black shirt")) imgFile = "Black Shirt.jpeg";
        else if (pName.contains("lined shirt")) imgFile = "Lined Shirt.jpeg";
        else if (pName.contains("skin shirt")) imgFile = "Skin Shirt.jpeg";
        else if (pName.contains("cotton trouser")) imgFile = "COTTON TROUSER.jpeg";
        else if (pName.contains("skin trouser")) imgFile = "Skin Trouser.jpeg";
        else if (pName.contains("zinc trouser")) imgFile = "Zinc Trouser.jpeg";
        else if (pName.contains("formal pants") || pName.contains("formal")) imgFile = "formal.jpeg";
        else if (pName.contains("jeans")) imgFile = "jeans.jpeg";
        else if (pName.contains("pent")) imgFile = "pent.jpeg";
        else if (pName.contains("brown cardigan")) imgFile = "Brown Cardigan.jpeg";
        else if (pName.contains("frock") || pName.contains("frok")) imgFile = "longfrok.jpeg";
        else if (pName.contains("premium watch")) imgFile = "Premium watch.jpg";
        else if (pName.contains("wrist watch") || pName.contains("watch")) imgFile = "Premium watch.jpg";
        else if (pName.contains("leather wallet") || pName.contains("wallet")) imgFile = "wallet.jpeg";
        else if (pName.contains("signature perfume") || pName.contains("perfume")) imgFile = "Perfume.jpeg";
        else if (pName.contains("diamond ring")) imgFile = "Diamond Ring.jpeg";
        else if (pName.contains("gold ring")) imgFile = "Gold Ring.jpeg";
        else if (pName.contains("goldwhite earrings")) imgFile = "GoldWhite Earrings.jpeg";
        else if (pName.contains("gold earrings")) imgFile = "Gold Earrings.jpeg";
        else if (pName.contains("flower earrings")) imgFile = "Flower Earrings.jpeg";
        else if (pName.contains("bangles")) imgFile = "Bangles.jpeg";
        else if (pName.contains("hairbands")) imgFile = "Hairbands.jpeg";
        else if (pName.contains("glasses")) imgFile = "glasses.jpeg";
        else if (pName.contains("hand bag") || pName.contains("bag")) imgFile = "Hand_bag.jpeg";
        else if (pName.contains("belt")) imgFile = "belt.jpeg";
        else if (pName.contains("tie")) imgFile = "tie.jpeg";
        else if (pName.contains("brown boats")) imgFile = "Brown Boats.jpeg";
        else if (pName.contains("brown shoes")) imgFile = "Brown Shoes.jpeg";
        else if (pName.contains("chocolate shoes")) imgFile = "Chocolate Shoes.jpeg";
        else if (pName.contains("mahroon shoes")) imgFile = "Mahroon Shoes.jpeg";
        else if (pName.contains("skin boats")) imgFile = "Skin Boats.jpeg";
        else if (pName.contains("pumps")) imgFile = "Pumps.jpeg";
        else if (pName.contains("sneakers")) imgFile = "Sneakers.jpeg";

        ImageView imgView = new ImageView();
        try {
            InputStream is = getClass().getResourceAsStream("/images/" + imgFile);
            if (is != null) {
                imgView.setImage(new Image(is));
            }
        } catch (Exception e) {
            System.out.println("Resource link missing: " + imgFile);
        }

        imgView.setFitWidth(216);
        imgView.setFitHeight(270);
        imgView.setPreserveRatio(true);
        imgBox.getChildren().add(imgView);

        Label nameLabel = new Label(p.name.replace("_", " ").toUpperCase());
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        nameLabel.setStyle("-fx-text-fill: #1C1A16;");

        Label priceLabel = new Label("Rs. " + (int)p.price + " PKR");
        priceLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #C86B67; -fx-font-size: 14;");

        HBox ratingBox = new HBox(2);
        ratingBox.setAlignment(Pos.CENTER);
        for(int i=0; i<5; i++) {
            Label star = new Label("★");
            star.setStyle("-fx-text-fill: #FFD700; -fx-font-size: 15;");
            ratingBox.getChildren().add(star);
        }

        Button reviewBtn = new Button("Write a review");
        reviewBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #777777; -fx-underline: true; -fx-font-size: 11; -fx-cursor: hand;");
        reviewBtn.setOnAction(e -> showReviewPopup(p));

        Button addBtn = new Button("ADD TO CART");
        addBtn.setStyle("-fx-background-color: #1C1A16; -fx-text-fill: white; -fx-padding: 10; -fx-min-width: 200; -fx-cursor: hand; -fx-font-weight: bold; -fx-background-radius: 6;");
        addBtn.setOnAction(e -> {
            system.addToCart(p.id, 1);
            showToast("ITEM ADDED TO CART!");
        });

        card.getChildren().addAll(imgBox, nameLabel, priceLabel, ratingBox, reviewBtn, addBtn);
        return card;
    }

    private void showReviewPopup(Product p) {
        Stage popup = new Stage(StageStyle.UNDECORATED);
        popup.initModality(Modality.APPLICATION_MODAL);
        VBox layout = new VBox(15); layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #C86B67; -fx-border-width: 1; -fx-background-radius: 10;");

        Label head = new Label("REVIEW: " + p.name.toUpperCase());
        head.setStyle("-fx-font-weight: bold; -fx-text-fill: #1C1A16;");

        ComboBox<Integer> rating = new ComboBox<>();
        rating.getItems().addAll(1, 2, 3, 4, 5);
        rating.setPromptText("Rate Stars");

        String txtStyle = "-fx-background-color: #FFFFFF; -fx-border-color: #D3D1C7; -fx-padding: 5;";
        rating.setStyle(txtStyle);

        TextArea comment = new TextArea();
        comment.setPromptText("Write your feedback here...");
        comment.setPrefHeight(80);
        comment.setStyle(txtStyle);

        Button submit = new Button("SUBMIT");
        submit.setStyle("-fx-background-color: #C86B67; -fx-text-fill: white; -fx-padding: 8 20; -fx-font-weight: bold; -fx-background-radius: 4;");
        submit.setOnAction(e -> { popup.close(); showToast("THANK YOU FOR YOUR REVIEW!"); });

        layout.getChildren().addAll(head, rating, comment, submit);
        popup.setScene(new Scene(layout, 280, 250));
        popup.show();
    }

    private void showToast(String msg) {
        notificationLabel.setText(msg);
        notificationLabel.setVisible(true);
        PauseTransition delay = new PauseTransition(Duration.seconds(2));
        delay.setOnFinished(e -> notificationLabel.setVisible(false));
        delay.play();
    }

    public void refreshProducts() {
        productGrid.getChildren().clear();
        String searchText = searchField.getText().toLowerCase().trim();

        for (Product p : system.getAllProducts()) {
            String pName = p.name.toLowerCase().trim().replace("_", " ").replace("-", " ");

            // FIX: Normalize the category lookup string behavior to catch both spacing patterns cleanly
            String pCat = p.category != null ? p.category.toUpperCase().trim().replace(" ", "_") : "";

            boolean matchesSearch = searchText.isEmpty() || pName.contains(searchText);

            // 1. FILTER BY MAIN GENDER LAYER
            boolean matchesMain = currentMainCategory.equals("ALL") ||
                    (currentMainCategory.equals("MEN") && pCat.startsWith("MEN_")) ||
                    (currentMainCategory.equals("WOMEN") && pCat.startsWith("WOMEN_"));

            // 2. FILTER BY NESTED DEEP RESOURCE SUB-CATEGORY
            boolean matchesSub = currentSubCategory.equals("ALL") ||
                    (currentSubCategory.equals("CLOTHES") && pCat.endsWith("_CLOTHES")) ||
                    (currentSubCategory.equals("ACCESSORIES") && pCat.endsWith("_ACCESSORIES")) ||
                    (currentSubCategory.equals("SHOES") && pCat.endsWith("_SHOES"));

            if (matchesSearch && matchesMain && matchesSub) {
                productGrid.getChildren().add(createProductCard(p));
            }
        }
    }
}
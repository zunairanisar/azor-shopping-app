package Shopping;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class CartScreen extends BorderPane {
    private final ShoppingSystem system;
    private final User currentUser;
    private final Runnable onBack;
    private final Stage stage;
    private VBox cartItemsBox;
    private Label totalLabel;

    public CartScreen(ShoppingSystem system, User currentUser, Runnable onBack, Stage stage) {
        this.system = system;
        this.currentUser = currentUser;
        this.onBack = onBack;
        this.stage = stage;
        build();
    }

    private void build() {
        try {
            Image bgImg = new Image(getClass().getResourceAsStream("/images/checkout.jpeg"));
            BackgroundPosition myPos = new BackgroundPosition(Side.LEFT, 0.5, true, Side.BOTTOM, 0, true);
            BackgroundSize mySize = new BackgroundSize(100, 100, true, true, false, true);
            BackgroundImage myBI = new BackgroundImage(bgImg, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, myPos, mySize);
            this.setBackground(new Background(myBI));
        } catch (Exception e) {
            this.setStyle("-fx-background-color: #f5e1c8;");
        }

        setPadding(new Insets(30));

        Button backBtn = new Button("← BACK TO COLLECTION");
        backBtn.setStyle("-fx-background-color: rgba(255,255,255,0.9); -fx-text-fill: black; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-radius: 5;");
        backBtn.setOnAction(e -> onBack.run());

        cartItemsBox = new VBox(15);
        cartItemsBox.setPadding(new Insets(10));
        cartItemsBox.setStyle("-fx-background-color: transparent;");

        ScrollPane scroll = new ScrollPane(cartItemsBox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        totalLabel = new Label("TOTAL: Rs. 0");
        totalLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
        totalLabel.setStyle("-fx-background-color: white; -fx-text-fill: black; -fx-padding: 5 15; -fx-background-radius: 5;");

        Button checkoutBtn = new Button("PROCEED TO CHECKOUT");
        checkoutBtn.setStyle("-fx-background-color: #1a1a1a; -fx-text-fill: white; -fx-padding: 12 30; -fx-cursor: hand; -fx-font-weight: bold; -fx-background-radius: 5;");
        checkoutBtn.setOnAction(e -> {
            if (system.isCartEmpty()) {
                showStyledAlert("EMPTY CART", "Your cart is empty! Please add items first.");
                return;
            }
            showCheckoutWizard();
        });

        HBox bottomBar = new HBox(30, totalLabel, checkoutBtn);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.setPadding(new Insets(20, 0, 0, 0));

        setTop(backBtn);
        setCenter(scroll);
        setBottom(bottomBar);
        refreshCart();
    }

    private void refreshCart() {
        cartItemsBox.getChildren().clear();
        CartNode temp = system.getCartHead();
        double total = 0;

        if (temp == null) {
            Label emptyLbl = new Label("YOUR CART IS EMPTY");
            emptyLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 24; -fx-text-fill: black;");
            cartItemsBox.getChildren().add(emptyLbl);
        }

        while (temp != null) {
            final Product p = temp.productItem;
            int qty = temp.quantity;
            double lineTotal = p.price * qty;
            total += lineTotal;

            HBox row = new HBox(20);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(15));
            row.setStyle("-fx-background-color: rgba(255, 255, 255, 0.85); -fx-background-radius: 8; -fx-border-color: #ddd;");

            Label nameLabel = new Label(p.name.toUpperCase());
            nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            nameLabel.setStyle("-fx-text-fill: black;");
            nameLabel.setPrefWidth(200);

            Button minusBtn = new Button("-");
            Label qtyLabel = new Label(String.valueOf(qty));
            qtyLabel.setStyle("-fx-text-fill: black; -fx-font-weight: bold;");
            qtyLabel.setPadding(new Insets(0, 10, 0, 10));
            Button plusBtn = new Button("+");

            minusBtn.setOnAction(e -> { system.removeFromCart(p.id); refreshCart(); });
            plusBtn.setOnAction(e -> { system.addToCart(p.id, 1); refreshCart(); });

            Button removeBtn = new Button("REMOVE");
            removeBtn.setStyle("-fx-background-color: #ff4444; -fx-text-fill: white; -fx-font-size: 10px; -fx-cursor: hand; -fx-font-weight: bold;");
            removeBtn.setOnAction(e -> {
                while(system.getQuantity(p.id) > 0) { system.removeFromCart(p.id); }
                refreshCart();
            });

            Label priceLabel = new Label("RS. " + lineTotal);
            priceLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            priceLabel.setStyle("-fx-text-fill: black;");
            priceLabel.setPrefWidth(120);
            priceLabel.setAlignment(Pos.CENTER_RIGHT);

            HBox controls = new HBox(5, minusBtn, qtyLabel, plusBtn, removeBtn);
            controls.setAlignment(Pos.CENTER_LEFT);
            HBox.setHgrow(controls, Priority.ALWAYS);

            row.getChildren().addAll(nameLabel, controls, priceLabel);
            cartItemsBox.getChildren().add(row);
            temp = temp.next;
        }
        totalLabel.setText("SUBTOTAL: RS. " + total);
    }

    private void showCheckoutWizard() {
        Stage wizard = new Stage(StageStyle.UNDECORATED);
        wizard.initModality(Modality.APPLICATION_MODAL);
        wizard.initOwner(stage);

        VBox mainLayout = new VBox(15);
        mainLayout.setPadding(new Insets(25));
        mainLayout.setStyle("-fx-background-color: #FAF8F4; -fx-border-color: #000; -fx-border-width: 2; -fx-background-radius: 10; -fx-border-radius: 10;");

        VBox shipBox = new VBox(10);
        Label h1 = new Label("SHIPPING DETAILS");
        h1.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #085041;");

        String fStyle = "-fx-padding: 8; -fx-border-color: #ccc; -fx-background-radius: 5;";
        TextField fName = new TextField(); fName.setPromptText("First Name"); fName.setStyle(fStyle);
        TextField lName = new TextField(); lName.setPromptText("Last Name"); lName.setStyle(fStyle);
        TextField addr = new TextField(); addr.setPromptText("Full Shipping Address"); addr.setStyle(fStyle);
        TextField post = new TextField(); post.setPromptText("Postal Code"); post.setStyle(fStyle);
        TextField mail = new TextField(); mail.setPromptText("Email Address"); mail.setStyle(fStyle);
        TextField mob = new TextField(); mob.setPromptText("Mobile Number"); mob.setStyle(fStyle);

        TextArea orderDesc = new TextArea();
        orderDesc.setPromptText("Order Description / Special Instructions");
        orderDesc.setPrefHeight(70);
        orderDesc.setStyle(fStyle);

        shipBox.getChildren().addAll(h1, new Separator(), fName, lName, addr, post, mail, mob, orderDesc);

        VBox payBox = new VBox(10);
        payBox.setVisible(false); payBox.setManaged(false);
        Label h2 = new Label("PAYMENT METHOD");
        h2.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #085041;");

        ToggleGroup group = new ToggleGroup();
        RadioButton cod = new RadioButton("CASH ON DELIVERY");
        RadioButton card = new RadioButton("CREDIT CARD");
        RadioButton ep = new RadioButton("EASYPAISA / JAZZCASH");
        cod.setToggleGroup(group); card.setToggleGroup(group); ep.setToggleGroup(group);
        cod.setSelected(true);

        VBox pDetails = new VBox(10);
        TextField pIn1 = new TextField(); pIn1.setPromptText("Account/Card Number"); pIn1.setStyle(fStyle);
        TextField pIn2 = new TextField(); pIn2.setPromptText("CVV / Expiry"); pIn2.setStyle(fStyle);
        pDetails.getChildren().addAll(pIn1, pIn2);
        pDetails.setVisible(false); pDetails.setManaged(false);

        group.selectedToggleProperty().addListener((obs, old, newVal) -> {
            boolean notCod = newVal != cod;
            pDetails.setVisible(notCod); pDetails.setManaged(notCod);
            pIn2.setVisible(newVal == card); pIn2.setManaged(newVal == card);
            wizard.sizeToScene();
        });

        payBox.getChildren().addAll(h2, new Separator(), cod, card, ep, pDetails);

        HBox btns = new HBox(10); btns.setAlignment(Pos.CENTER);
        Button next = new Button("NEXT: PAYMENT →");
        Button confirm = new Button("PLACE ORDER");
        Button cancel = new Button("CANCEL");

        next.setStyle("-fx-background-color: #085041; -fx-text-fill: white; -fx-padding: 10 20; -fx-font-weight: bold;");
        confirm.setStyle("-fx-background-color: #085041; -fx-text-fill: white; -fx-padding: 10 20; -fx-font-weight: bold;");
        cancel.setStyle("-fx-background-color: black; -fx-text-fill: white; -fx-padding: 10 20;");

        confirm.setVisible(false); confirm.setManaged(false);

        next.setOnAction(e -> {
            if(fName.getText().trim().isEmpty() || addr.getText().trim().isEmpty() || mob.getText().trim().isEmpty()){
                showStyledAlert("REQUIRED", "Please enter Name, Address and Mobile.");
                return;
            }
            shipBox.setVisible(false); shipBox.setManaged(false);
            payBox.setVisible(true); payBox.setManaged(true);
            next.setVisible(false); next.setManaged(false);
            confirm.setVisible(true); confirm.setManaged(true);
            wizard.sizeToScene();
        });

        confirm.setOnAction(e -> {
            RadioButton sel = (RadioButton) group.getSelectedToggle();
            if(sel != cod && pIn1.getText().trim().isEmpty()){
                showStyledAlert("DETAILS REQUIRED", "Please provide payment details.");
                return;
            }
            system.checkout(currentUser.getUsername(), sel.getText());
            wizard.close();
            showStyledAlert("SUCCESS", "ORDER PLACED!\nThank you " + fName.getText());
            onBack.run();
        });

        cancel.setOnAction(e -> wizard.close());
        btns.getChildren().addAll(next, confirm, cancel);
        mainLayout.getChildren().addAll(shipBox, payBox, btns);

        wizard.setScene(new Scene(mainLayout, 400, 580));
        wizard.show();
    }

    private void showStyledAlert(String title, String message) {
        Stage alertStage = new Stage(StageStyle.UNDECORATED);
        alertStage.initModality(Modality.APPLICATION_MODAL);
        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER); layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: white; -fx-border-color: black; -fx-border-width: 2; -fx-background-radius: 10; -fx-border-radius: 10;");
        Label t = new Label(title); t.setStyle("-fx-font-weight: bold; -fx-text-fill: #A52A2A;");
        Label m = new Label(message);
        Button b = new Button("OK"); b.setStyle("-fx-background-color: black; -fx-text-fill: white; -fx-padding: 5 20;");
        b.setOnAction(e -> alertStage.close());
        layout.getChildren().addAll(t, m, b);
        alertStage.setScene(new Scene(layout));
        alertStage.showAndWait();
    }
}
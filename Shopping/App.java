package Shopping;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import java.util.ArrayList;

public class App extends Application {
    private ShoppingSystem system = new ShoppingSystem();
    private ArrayList<User> userList = new ArrayList<>();
    private TableView<Product> inventoryTable = new TableView<>();

    @Override
    public void start(Stage stage) {
        if (!system.loadUsers(userList)) {
            userList.add(new User("admin", "123", "admin"));
        }
        system.loadInventory();

        if (system.getInventoryList().isEmpty()) {
            system.insertProduct(101, "MEN", "Men Leather Shoe", 4500);
            system.insertProduct(102, "MEN", "Men Casual Jogger", 3800);
            system.insertProduct(103, "MEN", "Men Soft Slipper", 1200);
            system.insertProduct(201, "WOMEN", "Women Party Heels", 5500);
            system.insertProduct(202, "WOMEN", "Women Summer Sandal", 2500);
            system.insertProduct(203, "WOMEN", "Women Comfort Slipper", 1500);
            system.insertProduct(301, "MEN", "Cotton Shirt", 2200);
            system.insertProduct(302, "WOMEN", "Premium Hand_bag", 3500);
        }
        showWelcomeScreen(stage);
    }

    private void showWelcomeScreen(Stage stage) {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: black;");

        try {
            String path = getClass().getResource("/images/main.mp4").toExternalForm();
            Media media = new Media(path);
            MediaPlayer mediaPlayer = new MediaPlayer(media);
            MediaView mediaView = new MediaView(mediaPlayer);
            mediaView.setFitWidth(1100);
            mediaView.setFitHeight(600);
            mediaView.setPreserveRatio(false);
            mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            mediaPlayer.setMute(true);
            mediaPlayer.play();
            root.getChildren().add(mediaView);
        } catch (Exception e) {
            ImageView bgImage = new ImageView(new javafx.scene.image.Image(getClass().getResourceAsStream("/images/main.jpeg")));
            bgImage.setFitWidth(1100);
            bgImage.setFitHeight(600);
            bgImage.setPreserveRatio(false);
            root.getChildren().add(bgImage);
        }

        VBox textLayout = new VBox(-10);
        textLayout.setAlignment(Pos.CENTER);

        Label welcomeLbl = new Label("Welcome to");
        welcomeLbl.setStyle("-fx-font-family: 'Times New Roman'; -fx-font-style: italic; -fx-font-size: 38; -fx-text-fill: white;");

        Label azorLbl = new Label("AZOR");
        azorLbl.setStyle("-fx-font-family: 'Serif'; -fx-font-weight: bold; -fx-font-size: 110; -fx-text-fill: white; -fx-letter-spacing: 15;");

        Label taglineLbl = new Label("your style , your cart");
        taglineLbl.setStyle("-fx-font-family: 'Times New Roman'; -fx-font-style: italic; -fx-font-size: 26; -fx-text-fill: white;");

        Button getStartedBtn = new Button("Continue →");
        getStartedBtn.setStyle("-fx-background-color: white; -fx-text-fill: black; -fx-padding: 15 50; -fx-background-radius: 50; -fx-font-weight: bold; -fx-font-size: 14; -fx-cursor: hand;");

        VBox.setMargin(getStartedBtn, new Insets(60, 0, 0, 0));
        getStartedBtn.setOnAction(e -> {
            root.getChildren().forEach(node -> {
                if (node instanceof MediaView) ((MediaView) node).getMediaPlayer().stop();
            });
            showAuthScreen(stage);
        });

        textLayout.getChildren().addAll(welcomeLbl, azorLbl, taglineLbl, getStartedBtn);
        root.getChildren().add(textLayout);

        Scene scene = new Scene(root, 850, 600);
        stage.setScene(scene);
        stage.setTitle("AZOR");
        stage.show();
    }

    private void showAuthScreen(Stage stage) {
        StackPane root = new StackPane();
        // Default size set karein taake layout kharab na ho
        root.setPrefSize(1100, 600);

        try {
            // Path ko sahi tarah se resolve karein
            java.net.URL resource = getClass().getResource("/images/auth.mp4");

            if (resource != null) {
                String path = resource.toExternalForm();
                Media media = new Media(path);
                MediaPlayer mediaPlayer = new MediaPlayer(media);
                MediaView mediaView = new MediaView(mediaPlayer);

                // Video settings
                mediaView.setFitWidth(1100);
                mediaView.setFitHeight(600);
                mediaView.setPreserveRatio(false);
                mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
                mediaPlayer.setMute(true);

                // Important: Video ko thora late play karein taake scene set ho jaye
                mediaPlayer.setOnReady(() -> {
                    mediaPlayer.play();
                });

                root.getChildren().add(mediaView);

                // Login logic ke liye reference
                setupAuthOverlay(stage, root, mediaPlayer);

            } else {
                throw new Exception("Video file not found");
            }
        } catch (Exception e) {
            // Fallback: Agar video load na ho to image lazmi dikhaye
            ImageView bgImage = new ImageView(new javafx.scene.image.Image(getClass().getResourceAsStream("/images/auth.jpeg")));
            bgImage.setFitWidth(1100);
            bgImage.setFitHeight(600);
            root.getChildren().add(bgImage);
            setupAuthOverlay(stage, root, null);
        }

        // Scene transition
        if (stage.getScene() == null) {
            stage.setScene(new Scene(root, 1100, 600));
        } else {
            stage.getScene().setRoot(root);
        }
    }

    // Yeh alag method overlay handle karega
    private void setupAuthOverlay(Stage stage, StackPane root, MediaPlayer player) {
        AuthScreen authScreen = new AuthScreen(userList, (user, isAdmin) -> {
            if (player != null) player.stop();

            if (isAdmin || user.getRole().equalsIgnoreCase("admin")) {
                showAdminDashboard(stage, user);
            } else {
                root.getChildren().removeIf(node -> node instanceof AuthScreen);
                // Welcome Message Logic...
                showProductScreen(stage, user); // Shortened for brevity
            }
        }, () -> system.saveUsers(userList));

        authScreen.setStyle("-fx-background-color: rgba(255, 255, 255, 0.4); -fx-background-radius: 20;");
        authScreen.setMaxSize(400, 450);
        root.getChildren().add(authScreen);
    }
    private void showAdminDashboard(Stage stage, User user) {
        VBox mainLayout = new VBox(20);
        mainLayout.setAlignment(Pos.TOP_CENTER);
        mainLayout.setStyle("-fx-background-color: #FDF5E6;");

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(10, 20, 10, 20));
        header.setStyle("-fx-background-color: #B05B5B;");

        Label title = new Label("ADMIN DASHBOARD");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("LOGOUT");
        logoutBtn.setStyle("-fx-background-color: black; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 5 20; -fx-cursor: hand;");
        logoutBtn.setOnAction(e -> showAuthScreen(stage));

        header.getChildren().addAll(title, spacer, logoutBtn);

        HBox statsBox = new HBox(20);
        statsBox.setAlignment(Pos.CENTER);
        statsBox.setPadding(new Insets(10, 0, 10, 0));
        statsBox.getChildren().addAll(
                createStatCard("PRODUCTS", String.valueOf(system.getTotalProductCount()), "#B05B5B"),
                createStatCard("CATEGORIES", "4", "#B05B5B"),
                createStatCard("AVG PRICE", String.valueOf((int) system.getAveragePrice()), "#2D2D2D"),
                createStatCard("MAX PRICE", String.valueOf(system.getMaxPrice()), "#4A4A4A")
        );

        setupInventoryTable();
        refreshTableData();
        VBox tableContainer = new VBox(10);
        tableContainer.setPadding(new Insets(0, 40, 0, 40));
        Label tableLabel = new Label("INVENTORY STATUS:");
        tableLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: #333;");
        inventoryTable.setStyle("-fx-background-color: white; -fx-border-color: #E0E0E0;");
        VBox.setVgrow(inventoryTable, Priority.ALWAYS);
        tableContainer.getChildren().addAll(tableLabel, inventoryTable);

        HBox actionRow = new HBox(15);
        actionRow.setAlignment(Pos.CENTER_LEFT);
        actionRow.setPadding(new Insets(10, 40, 20, 40));

        Button addBtn = createActionBtn("+ Add", "#B05B5B");
        Button updateBtn = createActionBtn("✎ Update", "#1A1A1A");
        Button delBtn = createActionBtn("- Remove", "#444444");
        Button salesHistoryBtn = createActionBtn("📊 History", "#085041");

        addBtn.setOnAction(e -> showProAddDialog());
        delBtn.setOnAction(e -> showProDeleteDialog());
        updateBtn.setOnAction(e -> showProUpdateDialog());
        salesHistoryBtn.setOnAction(e -> showSalesHistoryPopup());

        actionRow.getChildren().addAll(addBtn, updateBtn, delBtn, salesHistoryBtn);

        mainLayout.getChildren().addAll(header, statsBox, tableContainer, actionRow);
        stage.getScene().setRoot(mainLayout);
        stage.setTitle("AZOR - Admin Dashboard");
    }

    private void showStyledAlert(String title, String message) {
        Stage alertStage = new Stage(StageStyle.UNDECORATED);
        alertStage.initModality(Modality.APPLICATION_MODAL);
        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #FAF8F4; -fx-border-color: #000000; -fx-border-width: 2; -fx-background-radius: 10; -fx-border-radius: 10;");
        Label t = new Label(title);
        t.setStyle("-fx-font-weight: bold; -fx-font-size: 18; -fx-text-fill: #B05B5B;");
        Label m = new Label(message);
        m.setStyle("-fx-font-size: 14;");
        Button btn = new Button("OK");
        btn.setStyle("-fx-background-color: #000000; -fx-text-fill: white; -fx-padding: 8 25;");
        btn.setOnAction(e -> alertStage.close());
        layout.getChildren().addAll(t, m, btn);
        alertStage.setScene(new Scene(layout));
        alertStage.showAndWait();
    }

    private String showStyledInputDialog(String title, String prompt) {
        Stage inputStage = new Stage(StageStyle.UNDECORATED);
        inputStage.initModality(Modality.APPLICATION_MODAL);
        final String[] result = {null};
        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #FAF8F4; -fx-border-color: #000000; -fx-border-width: 2; -fx-background-radius: 10; -fx-border-radius: 10;");
        Label t = new Label(title);
        t.setStyle("-fx-font-weight: bold; -fx-font-size: 16;");
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle("-fx-padding: 10; -fx-border-color: #D3D1C7;");
        HBox btns = new HBox(10);
        btns.setAlignment(Pos.CENTER);
        Button ok = new Button("CONFIRM");
        ok.setStyle("-fx-background-color: #085041; -fx-text-fill: white; -fx-padding: 8 20;");
        Button cancel = new Button("CANCEL");
        cancel.setStyle("-fx-background-color: #000000; -fx-text-fill: white; -fx-padding: 8 20;");
        ok.setOnAction(e -> { result[0] = field.getText(); inputStage.close(); });
        cancel.setOnAction(e -> { result[0] = null; inputStage.close(); });
        btns.getChildren().addAll(ok, cancel);
        layout.getChildren().addAll(t, field, btns);
        inputStage.setScene(new Scene(layout, 350, 180));
        inputStage.showAndWait();
        return result[0];
    }

    private void showProAddDialog() {
        Stage addStage = new Stage(StageStyle.UNDECORATED);
        addStage.initModality(Modality.APPLICATION_MODAL);
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: #FAF8F4; -fx-border-color: #B05B5B; -fx-border-width: 2; -fx-background-radius: 10; -fx-border-radius: 10;");
        Label head = new Label("NEW PRODUCT ENTRY");
        head.setStyle("-fx-font-weight: bold; -fx-font-size: 18; -fx-text-fill: #B05B5B;");
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        String fs = "-fx-padding: 8; -fx-border-color: #D3D1C7;";
        TextField idF = new TextField(); idF.setPromptText("ID"); idF.setStyle(fs);
        TextField catF = new TextField(); catF.setPromptText("Category"); catF.setStyle(fs);
        TextField nameF = new TextField(); nameF.setPromptText("Name"); nameF.setStyle(fs);
        TextField priceF = new TextField(); priceF.setPromptText("Price"); priceF.setStyle(fs);
        grid.add(new Label("ID:"), 0, 0); grid.add(idF, 1, 0);
        grid.add(new Label("Category:"), 0, 1); grid.add(catF, 1, 1);
        grid.add(new Label("Name:"), 0, 2); grid.add(nameF, 1, 2);
        grid.add(new Label("Price:"), 0, 3); grid.add(priceF, 1, 3);
        HBox btns = new HBox(10);
        btns.setAlignment(Pos.CENTER);
        Button save = new Button("SAVE");
        save.setStyle("-fx-background-color: #B05B5B; -fx-text-fill: white; -fx-padding: 8 30;");
        Button cancel = new Button("CANCEL");
        cancel.setStyle("-fx-background-color: black; -fx-text-fill: white; -fx-padding: 8 30;");
        save.setOnAction(e -> {
            try {
                system.insertProduct(Integer.parseInt(idF.getText()), catF.getText(), nameF.getText(), Integer.parseInt(priceF.getText()));
                refreshTableData();
                addStage.close();
            } catch (Exception ex) { showStyledAlert("Error", "Invalid Data!"); }
        });
        cancel.setOnAction(e -> addStage.close());
        btns.getChildren().addAll(save, cancel);
        layout.getChildren().addAll(head, grid, btns);
        addStage.setScene(new Scene(layout));
        addStage.showAndWait();
    }

    private void showProDeleteDialog() {
        String id = showStyledInputDialog("REMOVE PRODUCT", "Enter ID to Delete:");
        if (id != null && !id.isEmpty()) {
            try {
                system.removeProduct(Integer.parseInt(id));
                refreshTableData();
            } catch (Exception ex) { showStyledAlert("Error", "Invalid ID!"); }
        }
    }

    private void showProUpdateDialog() {
        String idText = showStyledInputDialog("UPDATE PRODUCT", "Enter ID to Modify:");
        if (idText != null && !idText.isEmpty()) {
            try {
                int id = Integer.parseInt(idText);
                Product p = system.searchById(system.getRoot(), id);
                if (p == null) {
                    showStyledAlert("NOT FOUND", "Product not found!");
                    return;
                }
                Stage updateStage = new Stage(StageStyle.UNDECORATED);
                updateStage.initModality(Modality.APPLICATION_MODAL);
                VBox layout = new VBox(15);
                layout.setPadding(new Insets(25));
                layout.setStyle("-fx-background-color: #FAF8F4; -fx-border-color: #000000; -fx-border-width: 2; -fx-background-radius: 10; -fx-border-radius: 10;");
                Label head = new Label("MODIFY PRODUCT DETAILS");
                head.setStyle("-fx-font-weight: bold; -fx-font-size: 18;");
                GridPane grid = new GridPane();
                grid.setHgap(10);
                grid.setVgap(10);
                String fs = "-fx-padding: 8; -fx-border-color: #D3D1C7;";
                TextField catF = new TextField(p.getCategory()); catF.setStyle(fs);
                TextField nameF = new TextField(p.getName()); nameF.setStyle(fs);
                TextField priceF = new TextField(String.valueOf(p.getPrice())); priceF.setStyle(fs);
                grid.add(new Label("New Category:"), 0, 0); grid.add(catF, 1, 0);
                grid.add(new Label("New Name:"), 0, 1); grid.add(nameF, 1, 1);
                grid.add(new Label("New Price:"), 0, 2); grid.add(priceF, 1, 2);
                HBox btns = new HBox(10);
                btns.setAlignment(Pos.CENTER);
                Button save = new Button("APPLY");
                save.setStyle("-fx-background-color: #085041; -fx-text-fill: white; -fx-padding: 8 25;");
                Button cancel = new Button("CANCEL");
                cancel.setStyle("-fx-background-color: black; -fx-text-fill: white; -fx-padding: 8 25;");
                save.setOnAction(e -> {
                    try {
                        system.updateProduct(id, catF.getText(), nameF.getText(), Integer.parseInt(priceF.getText()));
                        refreshTableData();
                        updateStage.close();
                    } catch (Exception ex) { showStyledAlert("Error", "Invalid Format!"); }
                });
                cancel.setOnAction(e -> updateStage.close());
                btns.getChildren().addAll(save, cancel);
                layout.getChildren().addAll(head, new Separator(), grid, btns);
                updateStage.setScene(new Scene(layout));
                updateStage.showAndWait();
            } catch (Exception ex) { showStyledAlert("Error", "Numeric ID required!"); }
        }
    }

    private void showSalesHistoryPopup() {
        Stage historyStage = new Stage();
        historyStage.initModality(Modality.APPLICATION_MODAL);
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(25));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: #FAF8F4; -fx-border-color: #085041; -fx-border-width: 2;");
        Label head = new Label("TRANSACTION ARCHIVES");
        head.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        ListView<String> listView = new ListView<>();
        listView.getItems().addAll(system.getSalesHistory());
        listView.setStyle("-fx-font-family: 'Consolas'; -fx-background-radius: 10;");
        Button closeBtn = new Button("CLOSE");
        closeBtn.setStyle("-fx-background-color: black; -fx-text-fill: white; -fx-padding: 8 30;");
        closeBtn.setOnAction(e -> historyStage.close());
        layout.getChildren().addAll(head, listView, closeBtn);
        historyStage.setScene(new Scene(layout, 700, 450));
        historyStage.show();
    }

    private void setupInventoryTable() {
        inventoryTable.getColumns().clear();
        TableColumn<Product, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Product, String> nameCol = new TableColumn<>("Product Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Product, Integer> priceCol = new TableColumn<>("Price (Rs.)");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        inventoryTable.getColumns().addAll(idCol, nameCol, priceCol);
        inventoryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void refreshTableData() {
        inventoryTable.setItems(FXCollections.observableArrayList(system.getInventoryList()));
    }

    private Button createActionBtn(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-padding: 10 25; -fx-background-radius: 10; -fx-font-weight: bold; -fx-cursor: hand;");
        return btn;
    }

    private VBox createStatCard(String title, String val, String color) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPrefSize(180, 100);
        card.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 12; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 5, 0, 0, 0);");
        Label t = new Label(title);
        t.setStyle("-fx-text-fill: white; -fx-font-size: 12; -fx-font-weight: bold;");
        Label v = new Label(val);
        v.setStyle("-fx-text-fill: white; -fx-font-size: 24; -fx-font-weight: bold;");
        card.getChildren().addAll(t, v);
        return card;
    }


    private void showProductScreen(Stage stage, User user) {
        stage.getScene().setRoot(new ProductScreen(system, user, () -> showAuthScreen(stage), stage));
    }

    public static void main(String[] args) { launch(args); }
}
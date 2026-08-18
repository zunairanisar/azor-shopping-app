package Shopping;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.List;
import java.util.function.BiConsumer;

public class AuthScreen extends VBox {
    private final List<User> userList;
    private final Runnable onUserChanged;
    private final BiConsumer<User, Boolean> onLogin;

    private TextField loginUserField, regUserField;
    private PasswordField loginPassField, regPassField;
    private VBox loginForm, registerForm;
    private Button tabLogin, tabRegister;
    private Label messageLabel;

    public AuthScreen(List<User> userList, BiConsumer<User, Boolean> onLogin, Runnable onUserChanged) {
        this.userList = userList;
        this.onLogin = onLogin;
        this.onUserChanged = onUserChanged;
        build();
    }

    private void build() {
        setStyle("-fx-background-color: rgba(255, 255, 255, 0.2); " +
                "-fx-background-radius: 20; " +
                "-fx-border-color: rgba(255, 255, 255, 0.3); " +
                "-fx-border-radius: 20; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 10, 0, 0, 0);");

        setPadding(new Insets(30));
        setSpacing(20);
        setAlignment(Pos.CENTER);
        setMaxSize(400, 500);

        Label title = new Label("AZOR LOGIN");
        title.setFont(Font.font("Serif", FontWeight.BOLD, 40));
        title.setStyle("-fx-text-fill: black;");

        HBox tabs = new HBox(10);
        tabs.setAlignment(Pos.CENTER);
        tabLogin = makeTabBtn("Sign In", true);
        tabRegister = makeTabBtn("Register", false);
        tabs.getChildren().addAll(tabLogin, tabRegister);

        messageLabel = new Label("");
        messageLabel.setStyle("-fx-text-fill: #b22222; -fx-font-weight: bold;");

        loginForm = buildLoginForm();
        registerForm = buildRegisterForm();
        registerForm.setVisible(false);
        registerForm.setManaged(false);

        getChildren().addAll(title, tabs, messageLabel, loginForm, registerForm);

        tabLogin.setOnAction(e -> switchTab(true));
        tabRegister.setOnAction(e -> switchTab(false));
    }

    private VBox buildLoginForm() {
        VBox form = new VBox(10);
        form.setAlignment(Pos.CENTER_LEFT);

        loginUserField = new TextField();
        loginUserField.setPromptText("Username");
        loginUserField.setStyle("-fx-padding: 10; -fx-background-radius: 5;");

        loginPassField = new PasswordField();
        loginPassField.setPromptText("Password");
        loginPassField.setStyle("-fx-padding: 10; -fx-background-radius: 5;");

        Button btn = new Button("Sign In");
        btn.setStyle("-fx-background-color: black; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10; -fx-cursor: hand;");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> doLogin());

        form.getChildren().addAll(new Label("Username"), loginUserField, new Label("Password"), loginPassField, btn);
        return form;
    }

    private VBox buildRegisterForm() {
        VBox form = new VBox(10);
        form.setAlignment(Pos.CENTER_LEFT);

        regUserField = new TextField();
        regUserField.setPromptText("Choose Username");
        regUserField.setStyle("-fx-padding: 10; -fx-background-radius: 5;");

        regPassField = new PasswordField();
        regPassField.setPromptText("Choose Password");
        regPassField.setStyle("-fx-padding: 10; -fx-background-radius: 5;");

        Button btn = new Button("Register Now");
        btn.setStyle("-fx-background-color: #333; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10; -fx-cursor: hand;");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> doRegister());

        form.getChildren().addAll(new Label("New Username"), regUserField, new Label("New Password"), regPassField, btn);
        return form;
    }

    private void doLogin() {
        String u = loginUserField.getText().trim();
        String p = loginPassField.getText().trim();

        if (u.equals("admin") && p.equals("123")) {
            onLogin.accept(new User("admin", "123", "admin"), true);
            return;
        }

        for (User user : userList) {
            if (user.getUsername().equals(u) && user.getPassword().equals(p)) {
                onLogin.accept(user, user.getRole().equalsIgnoreCase("admin"));
                return;
            }
        }
        messageLabel.setStyle("-fx-text-fill: #b22222;");
        messageLabel.setText("Invalid credentials!");
    }

    private void doRegister() {
        String u = regUserField.getText().trim();
        String p = regPassField.getText().trim();
        if (u.isEmpty() || p.isEmpty()) {
            messageLabel.setStyle("-fx-text-fill: #b22222;");
            messageLabel.setText("Fields cannot be empty!");
            return;
        }
        userList.add(new User(u, p, "user"));
        if (onUserChanged != null) onUserChanged.run();
        switchTab(true);
        messageLabel.setText("Account created! Login now.");
        messageLabel.setStyle("-fx-text-fill: green;");
    }

    private void switchTab(boolean login) {
        loginForm.setVisible(login);
        loginForm.setManaged(login);
        registerForm.setVisible(!login);
        registerForm.setManaged(!login);
        tabLogin.setStyle(login ? "-fx-background-color: rgba(0,0,0,0.1); -fx-font-weight: bold;" : "-fx-background-color: transparent;");
        tabRegister.setStyle(!login ? "-fx-background-color: rgba(0,0,0,0.1); -fx-font-weight: bold;" : "-fx-background-color: transparent;");
    }

    private Button makeTabBtn(String text, boolean active) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setStyle(active ? "-fx-background-color: rgba(0,0,0,0.1); -fx-font-weight: bold;" : "-fx-background-color: transparent;");
        return b;
    }
}
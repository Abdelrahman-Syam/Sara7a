package app;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import service.AuthService;
import service.ContactService;
import service.FavoriteService;
import service.MessageService;
import storage.DatabaseManager;

import java.util.OptionalInt;

public class Sara7aApplication extends Application {
    private static final String PURPLE = "#7047D7";
    private static final String DEEP_PURPLE = "#4B2D9B";

    private final DatabaseManager databaseManager = new DatabaseManager();
    private final AuthService authService = new AuthService(databaseManager);
    private final MessageService messageService = new MessageService(databaseManager);
    private final ContactService contactService = new ContactService(databaseManager, messageService);
    private final FavoriteService favoriteService = new FavoriteService(databaseManager);
    private boolean registering;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        databaseManager.loadDataAtStartup();
        stage.setTitle("Sara7a");
        stage.setMinWidth(720);
        stage.setMinHeight(520);
        stage.getIcons().add(createWindowIcon());
        showForm(stage);
        stage.show();
    }

    @Override
    public void stop() {
        databaseManager.saveDataAtShutdown();
    }

    private void showForm(Stage stage) {
        boolean registrationView = registering;
        VBox form = createForm(stage, registrationView);
        Region brandPanel = createBrandPanel(registrationView);

        HBox content = new HBox(brandPanel, form);
        content.setMaxWidth(850);
        content.setStyle("-fx-background-color: white; -fx-background-radius: 22; " +
                "-fx-effect: dropshadow(gaussian, rgba(53, 36, 92, 0.18), 28, 0, 0, 10);");

        StackPane page = new StackPane(content);
        page.setPadding(new Insets(34));
        page.setStyle("-fx-background-color: linear-gradient(to bottom right, #f5f1ff, #faf8ff);");

        Scene scene = new Scene(page, 900, 620);
        stage.setScene(scene);
    }

    private Region createBrandPanel(boolean registrationView) {
        VBox panel = new VBox(22);
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPadding(new Insets(42));
        panel.setPrefWidth(390);
        panel.setMinWidth(320);
        panel.setStyle("-fx-background-color: linear-gradient(to bottom right, #6D45D2, #8A5BE8); " +
                "-fx-background-radius: 22 0 0 22;");

        HBox logo = createLogo();
        Label eyebrow = new Label(registrationView ? "YOUR SPACE TO CONNECT" : "WELCOME BACK");
        eyebrow.setTextFill(Color.web("#E4D9FF"));
        eyebrow.setFont(Font.font("System", 11));

        Label slogan = new Label(registrationView
                ? "Good conversations\nstart with hello."
                : "Your people,\nalways within reach.");
        slogan.setTextFill(Color.WHITE);
        slogan.setFont(Font.font("System", 29));
        slogan.setStyle("-fx-font-weight: bold;");

        Label detail = new Label(registrationView
                ? "Create your account and bring your conversations together."
                : "Sign in and pick up right where your conversations left off.");
        detail.setWrapText(true);
        detail.setMaxWidth(280);
        detail.setTextFill(Color.web("#F0EBFF"));
        detail.setFont(Font.font("System", 14));

        VBox copy = new VBox(15, eyebrow, slogan, detail);
        copy.setPadding(new Insets(40, 0, 40, 0));

        Label footer = new Label("A little more connected, every day.");
        footer.setTextFill(Color.web("#E4D9FF"));
        footer.setFont(Font.font("System", 12));

        panel.getChildren().addAll(logo, copy, footer);
        return panel;
    }

    private HBox createLogo() {
        StackPane icon = new StackPane();
        icon.setPrefSize(42, 42);
        icon.setMinSize(42, 42);
        icon.setMaxSize(42, 42);
        icon.getChildren().add(createBrandMark(42, Color.web("#F0EBFF"),
                Color.web("#5540B8"), true));

        Label name = new Label("sara7a");
        name.setTextFill(Color.WHITE);
        name.setFont(Font.font("System", 21));
        name.setStyle("-fx-font-weight: bold;");

        HBox logo = new HBox(12, icon, name);
        logo.setAlignment(Pos.CENTER_LEFT);
        return logo;
    }

    private Image createWindowIcon() {
        Region mark = createBrandMark(64, Color.web("#F0EBFF"),
                Color.web("#5540B8"), false);
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        return mark.snapshot(parameters, new WritableImage(64, 64));
    }

    private Region createBrandMark(double size, Color bubbleColor, Color heartColor,
                                   boolean panelTile) {
        Pane mark = new Pane();
        mark.setPrefSize(size, size);
        mark.setMinSize(size, size);
        mark.setMaxSize(size, size);

        if (panelTile) {
            Rectangle tile = new Rectangle(size, size);
            tile.setArcWidth(size * 0.36);
            tile.setArcHeight(size * 0.36);
            tile.setFill(Color.web("#FFFFFF", 0.18));
            mark.getChildren().add(tile);
        } else {
            Rectangle background = new Rectangle(size, size);
            background.setArcWidth(size * 0.29);
            background.setArcHeight(size * 0.29);
            background.setFill(Color.web("#6D45D2"));
            mark.getChildren().add(background);
        }

        double scale = size / 64.0;
        Path bubble = new Path(
                new MoveTo(12 * scale, 9 * scale),
                new LineTo(52 * scale, 9 * scale),
                new QuadCurveTo(58 * scale, 9 * scale, 58 * scale, 15 * scale),
                new LineTo(58 * scale, 43 * scale),
                new QuadCurveTo(58 * scale, 49 * scale, 52 * scale, 49 * scale),
                new LineTo(47 * scale, 49 * scale),
                new LineTo(47 * scale, 57 * scale),
                new QuadCurveTo(47 * scale, 60 * scale, 44 * scale, 58 * scale),
                new LineTo(34 * scale, 49 * scale),
                new LineTo(12 * scale, 49 * scale),
                new QuadCurveTo(6 * scale, 49 * scale, 6 * scale, 43 * scale),
                new LineTo(6 * scale, 15 * scale),
                new QuadCurveTo(6 * scale, 9 * scale, 12 * scale, 9 * scale),
                new ClosePath());
        bubble.setFill(bubbleColor);

        Path heart = new Path(
                new MoveTo(32 * scale, 39 * scale),
                new QuadCurveTo(13 * scale, 27 * scale, 21 * scale, 20 * scale),
                new QuadCurveTo(26 * scale, 16 * scale, 32 * scale, 23 * scale),
                new QuadCurveTo(38 * scale, 16 * scale, 43 * scale, 20 * scale),
                new QuadCurveTo(51 * scale, 27 * scale, 32 * scale, 39 * scale),
                new ClosePath());
        heart.setFill(heartColor);

        mark.getChildren().addAll(bubble, heart);
        return mark;
    }

    private VBox createForm(Stage stage, boolean registrationView) {
        Label title = new Label(registrationView ? "Create your account" : "Sign in");
        title.setTextFill(Color.web("#26213A"));
        title.setFont(Font.font("System", 25));
        title.setStyle("-fx-font-weight: bold;");

        Label subtitle = new Label(registrationView
                ? "Join Sara7a and start a conversation."
                : "Welcome back. Enter your details to continue.");
        subtitle.setTextFill(Color.web("#777187"));
        subtitle.setFont(Font.font("System", 13));

        TextField username = new TextField();
        username.setPromptText("Username");
        styleInput(username);

        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        styleInput(password);

        Label message = new Label(" ");
        message.setWrapText(true);
        message.setTextFill(Color.web(DEEP_PURPLE));

        Button submit = new Button(registrationView ? "Create account" : "Sign in");
        submit.setDefaultButton(true);
        submit.setMaxWidth(Double.MAX_VALUE);
        submit.setPrefHeight(44);
        submit.setTextFill(Color.WHITE);
        submit.setStyle("-fx-background-color: " + PURPLE + "; -fx-background-radius: 9; " +
                "-fx-font-weight: bold; -fx-font-size: 13px;");
        submit.setOnAction(event -> handleSubmit(stage, username, password, message, registrationView));

        Button switchMode = new Button(registrationView
                ? "Sign in"
                : "Create an account");
        switchMode.setTextFill(Color.web(PURPLE));
        switchMode.setStyle("-fx-background-color: transparent; -fx-font-weight: bold;");
        switchMode.setOnAction(event -> {
            registering = !registering;
            showForm(stage);
        });

        Label switchPrompt = new Label(registrationView
                ? "Already have an account?"
                : "New to Sara7a?");
        switchPrompt.setTextFill(Color.web("#777187"));
        HBox switchRow = new HBox(4, switchPrompt, switchMode);
        switchRow.setAlignment(Pos.CENTER);

        Rectangle divider = new Rectangle(1, 1, Color.web("#EEEAF5"));
        divider.widthProperty().bind(stage.widthProperty().multiply(0.34));

        Label footer = new Label("Your conversations stay yours.");
        footer.setTextFill(Color.web("#9892A7"));
        footer.setFont(Font.font("System", 11));

        VBox form = new VBox(11,
                title,
                subtitle,
                fieldLabel("Username"), username,
                fieldLabel("Password"), password,
                message, submit,
                switchRow, divider, footer);
        form.setAlignment(Pos.CENTER_LEFT);
        form.setPadding(new Insets(38));
        form.setPrefWidth(460);
        form.setMinWidth(360);
        form.setStyle("-fx-background-color: white; -fx-background-radius: 0 22 22 0;");
        return form;
    }

    private void handleSubmit(Stage stage, TextField username, PasswordField password,
                              Label message, boolean registrationView) {
        try {
            if (registrationView) {
                int id = authService.register(username.getText(), password.getText());
                showMainApp(stage, id, username.getText().trim());
            } else {
                OptionalInt id = authService.login(username.getText(), password.getText());
                if (id.isPresent()) {
                    showMainApp(stage, id.getAsInt(), username.getText().trim());
                } else {
                    message.setText("Your username or password is incorrect.");
                }
            }
        } catch (IllegalArgumentException e) {
            message.setText(e.getMessage());
        } catch (IllegalStateException e) {
            message.setText("There was an error while accessing the database.");
        }
    }

    private void showMainApp(Stage stage, int userId, String username) {
        new MainAppView(stage, userId, username, messageService, contactService,
                favoriteService, () -> {
                    registering = false;
                    showForm(stage);
                });
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        label.setTextFill(Color.web("#373149"));
        label.setFont(Font.font("System", 12));
        label.setStyle("-fx-font-weight: bold;");
        return label;
    }

    private void styleInput(TextField field) {
        field.setPrefHeight(42);
        field.setStyle("-fx-background-color: white; -fx-border-color: #E5E0EF; " +
                "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 0 11; " +
                "-fx-font-size: 13px;");
    }
}

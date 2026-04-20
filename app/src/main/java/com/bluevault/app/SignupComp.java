package com.bluevault.app;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class SignupComp {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private final BlueVaultSession session;
    private final Runnable onSuccess;

    public SignupComp(BlueVaultSession session, Runnable onSuccess) {
        this.session = session;
        this.onSuccess = onSuccess;
    }

    public Region create() {
        Label eyebrow = new Label("BlueVault Banking");
        eyebrow.getStyleClass().add("eyebrow");

        Label title = new Label("Open your account");
        title.getStyleClass().add("hero-title");
        title.setWrapText(true);

        Label subtitle = new Label("Create your credentials to continue to BlueVault.");
        subtitle.getStyleClass().add("hero-subtitle");
        subtitle.setWrapText(true);

        TextField nameField = new TextField();
        nameField.setPromptText("Full name");

        TextField emailField = new TextField();
        emailField.setPromptText("Email address");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm password");

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setWrapText(true);

        Button createButton = new Button("Create Account");
        createButton.getStyleClass().add("accent-button");
        createButton.setMaxWidth(Double.MAX_VALUE);
        createButton.setDefaultButton(true);
        createButton.setOnAction(event -> {
            List<String> errors = validate(
                nameField.getText(),
                emailField.getText(),
                passwordField.getText(),
                confirmPasswordField.getText()
            );

            if (!errors.isEmpty()) {
                errorLabel.setText(String.join("\n", errors));
                return;
            }

            errorLabel.setText("");
            session.createAccount(
                nameField.getText().trim(),
                emailField.getText().trim(),
                passwordField.getText()
            );
            onSuccess.run();
        });

        VBox card = new VBox(
            14,
            eyebrow,
            title,
            subtitle,
            nameField,
            emailField,
            passwordField,
            confirmPasswordField,
            errorLabel,
            createButton
        );
        card.getStyleClass().add("glass-card");
        card.setMaxWidth(440);
        card.setPadding(new Insets(30));

        Label sideTitle = new Label("Banking, centered.");
        sideTitle.getStyleClass().add("showcase-title");
        sideTitle.setWrapText(true);

        Label sideBody = new Label(
            "Track deposits, withdrawals, account activity, and reporting from one workspace."
        );
        sideBody.getStyleClass().add("showcase-body");
        sideBody.setWrapText(true);

        VBox sidePanel = new VBox(12, sideTitle, sideBody);
        sidePanel.getStyleClass().add("info-panel");
        sidePanel.setMaxWidth(360);
        sidePanel.setPadding(new Insets(10, 10, 10, 10));

        VBox layout = new VBox(26, sidePanel, card);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));
        layout.setMaxWidth(520);

        StackPane root = new StackPane(layout);
        root.getStyleClass().add("screen-root");
        StackPane.setAlignment(layout, Pos.CENTER);
        return root;
    }

    private List<String> validate(String name, String email, String password, String confirmPassword) {
        List<String> errors = new ArrayList<>();
        String cleanName = name == null ? "" : name.trim();
        String cleanEmail = email == null ? "" : email.trim();

        if (cleanName.isEmpty()) {
            errors.add("Name is required.");
        }

        if (cleanEmail.isEmpty()) {
            errors.add("Email is required.");
        } else if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            errors.add("Email must look like a real email address.");
        }

        if (password == null || password.isBlank()) {
            errors.add("Password is required.");
        } else if (password.length() < MIN_PASSWORD_LENGTH) {
            errors.add("Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }

        if (confirmPassword == null || confirmPassword.isBlank()) {
            errors.add("Confirm your password.");
        } else if (!confirmPassword.equals(password)) {
            errors.add("Password confirmation does not match.");
        }

        return errors;
    }
}

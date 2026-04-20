package com.bluevault.app;

import com.bluevault.deposit.CreateDeposit;
import com.bluevault.report.SaveReport;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.javafx.FontIcon;

public class DashboardComp {

    private static final Color SUCCESS_COLOR = Color.web("#0f9d75");
    private static final Color ERROR_COLOR = Color.web("#d55a4b");

    private final BlueVaultSession session;
    private final CreateDeposit amountParser;
    private final SaveReport reportSaver;
    private final Runnable onLogout;

    public DashboardComp(
        BlueVaultSession session,
        CreateDeposit amountParser,
        SaveReport reportSaver,
        Runnable onLogout
    ) {
        this.session = session;
        this.amountParser = amountParser;
        this.reportSaver = reportSaver;
        this.onLogout = onLogout;
    }

    public Region create() {
        Label actionMessage = new Label("Ready");
        actionMessage.getStyleClass().add("status-label");
        actionMessage.setWrapText(true);
        actionMessage.setTextFill(Color.web("#25527d"));

        TextField depositField = new TextField();
        depositField.setPromptText("Deposit amount");

        Button depositButton = new Button("Deposit");
        depositButton.getStyleClass().add("accent-button");
        depositButton.setMaxWidth(Double.MAX_VALUE);
        depositButton.setOnAction(event -> handleDeposit(depositField, actionMessage));

        TextField withdrawField = new TextField();
        withdrawField.setPromptText("Withdraw amount");

        Button withdrawButton = new Button("Withdraw");
        withdrawButton.getStyleClass().add("ghost-button");
        withdrawButton.setMaxWidth(Double.MAX_VALUE);
        withdrawButton.setOnAction(event -> handleWithdraw(withdrawField, actionMessage));

        StackPane contentStage = new StackPane();
        contentStage.getStyleClass().add("content-stage");
        HBox.setHgrow(contentStage, Priority.ALWAYS);

        Region overviewPage = createOverviewPage();
        Region depositPage = createMoneyPage(
            "Deposit Funds",
            "Add money to the current in-memory account and update the balance instantly.",
            depositField,
            depositButton
        );
        Region withdrawPage = createMoneyPage(
            "Withdraw Funds",
            "Withdraw only when the current balance can cover the requested amount.",
            withdrawField,
            withdrawButton
        );
        Region historyPage = createHistoryPage();
        Region reportPage = createReportPage(actionMessage);

        ToggleGroup navigationGroup = new ToggleGroup();

        ToggleButton overviewButton = createSidebarButton("bi-grid-1x2-fill", "Overview", navigationGroup);
        overviewButton.setOnAction(event -> setStageContent(contentStage, overviewPage));

        ToggleButton depositNavButton = createSidebarButton("bi-plus-circle-fill", "Deposit", navigationGroup);
        depositNavButton.setOnAction(event -> setStageContent(contentStage, depositPage));

        ToggleButton withdrawNavButton = createSidebarButton("bi-dash-circle-fill", "Withdraw", navigationGroup);
        withdrawNavButton.setOnAction(event -> setStageContent(contentStage, withdrawPage));

        ToggleButton historyButton = createSidebarButton("bi-clock-history", "History", navigationGroup);
        historyButton.setOnAction(event -> setStageContent(contentStage, historyPage));

        ToggleButton reportButton = createSidebarButton("bi-file-earmark-text-fill", "Report", navigationGroup);
        reportButton.setOnAction(event -> setStageContent(contentStage, reportPage));

        overviewButton.setSelected(true);
        setStageContent(contentStage, overviewPage);

        VBox sidebar = new VBox(
            14,
            createBrandBadge(),
            overviewButton,
            depositNavButton,
            withdrawNavButton,
            historyButton,
            reportButton
        );
        sidebar.getStyleClass().addAll("glass-card", "sidebar-rail");
        sidebar.setPadding(new Insets(18, 14, 18, 14));
        sidebar.setAlignment(Pos.TOP_CENTER);
        sidebar.setPrefWidth(96);

        VBox rightRail = createRightRail(actionMessage);
        rightRail.setPrefWidth(280);

        HBox shell = new HBox(18, sidebar, contentStage, rightRail);
        shell.getStyleClass().add("dashboard-shell");
        shell.setAlignment(Pos.TOP_LEFT);
        shell.setPadding(new Insets(24));

        StackPane root = new StackPane(shell);
        root.getStyleClass().add("screen-root");
        return root;
    }

    private VBox createRightRail(Label actionMessage) {
        Label profileLabel = new Label("Profile");
        profileLabel.getStyleClass().add("rail-title");

        Label nameLabel = new Label();
        nameLabel.textProperty().bind(session.accountNameProperty());
        nameLabel.getStyleClass().add("rail-name");

        Label emailLabel = new Label();
        emailLabel.textProperty().bind(session.emailProperty());
        emailLabel.getStyleClass().add("dashboard-subtitle");
        emailLabel.setWrapText(true);

        VBox profileCard = new VBox(8, profileLabel, nameLabel, emailLabel);
        profileCard.getStyleClass().addAll("glass-card", "rail-card");
        profileCard.setPadding(new Insets(22));

        Label balanceLabel = new Label("Balance");
        balanceLabel.getStyleClass().add("rail-title");

        Label balanceValue = new Label();
        balanceValue.textProperty().bind(Bindings.createStringBinding(
            () -> String.format(Locale.US, "P%.2f", session.balanceProperty().get()),
            session.balanceProperty()
        ));
        balanceValue.getStyleClass().add("balance-value");

        Label transactionCountLabel = new Label();
        transactionCountLabel.textProperty().bind(Bindings.size(session.getTransactionHistory()).asString("%d entries logged"));
        transactionCountLabel.getStyleClass().add("card-note");

        VBox balanceCard = new VBox(10, balanceLabel, balanceValue, transactionCountLabel);
        balanceCard.getStyleClass().addAll("glass-card", "rail-card");
        balanceCard.setPadding(new Insets(22));

        Button exportButton = new Button("Save Report");
        exportButton.getStyleClass().add("accent-button");
        exportButton.setGraphic(createActionIcon("bi-download"));
        exportButton.setMaxWidth(Double.MAX_VALUE);
        exportButton.setOnAction(event -> saveReport(actionMessage));

        Button logoutButton = new Button("Reset Session");
        logoutButton.getStyleClass().add("ghost-button");
        logoutButton.setGraphic(createActionIcon("bi-box-arrow-right"));
        logoutButton.setMaxWidth(Double.MAX_VALUE);
        logoutButton.setOnAction(event -> {
            session.reset();
            onLogout.run();
        });

        Label utilityLabel = new Label("Utilities");
        utilityLabel.getStyleClass().add("rail-title");

        Label utilityNote = new Label("Control reporting and session access.");
        utilityNote.getStyleClass().add("card-note");
        utilityNote.setWrapText(true);

        VBox utilityCard = new VBox(12, utilityLabel, utilityNote, exportButton, logoutButton);
        utilityCard.getStyleClass().addAll("glass-card", "rail-card");
        utilityCard.setPadding(new Insets(22));

        Label statusLabel = new Label("Status");
        statusLabel.getStyleClass().add("rail-title");

        VBox statusCard = new VBox(10, statusLabel, actionMessage);
        statusCard.getStyleClass().addAll("glass-card", "rail-card");
        statusCard.setPadding(new Insets(22));

        VBox rail = new VBox(16, profileCard, balanceCard, utilityCard, statusCard);
        rail.getStyleClass().add("right-rail");
        return rail;
    }

    private Region createOverviewPage() {
        Label eyebrow = new Label("Overview");
        eyebrow.getStyleClass().add("eyebrow");

        Label title = new Label("Main banking board");
        title.getStyleClass().add("dashboard-title");

        Label body = new Label("Navigate balance, transfers, activity, and reporting from the same control surface.");
        body.getStyleClass().add("hero-subtitle");
        body.setWrapText(true);

        VBox introCard = new VBox(8, eyebrow, title, body);
        introCard.getStyleClass().addAll("glass-card", "stage-card");
        introCard.setPadding(new Insets(24));

        HBox metrics = new HBox(
            14,
            createMetricCard("Balance", Bindings.createStringBinding(
                () -> String.format(Locale.US, "P%.2f", session.balanceProperty().get()),
                session.balanceProperty()
            )),
            createMetricCard("Transactions", Bindings.size(session.getTransactionHistory()).asString()),
            createMetricCard("Status", Bindings.createStringBinding(() -> "Active"))
        );

        Label feedTitle = new Label("Account Feed");
        feedTitle.getStyleClass().add("section-label");

        Label feedBody = new Label("Recent activity updates live.");
        feedBody.getStyleClass().add("card-note");
        feedBody.setWrapText(true);

        ListView<String> transactionList = createTransactionListView(340);

        VBox feedCard = new VBox(12, feedTitle, feedBody, transactionList);
        feedCard.getStyleClass().addAll("glass-card", "stage-card");
        feedCard.setPadding(new Insets(24));
        VBox.setVgrow(transactionList, Priority.ALWAYS);

        VBox page = new VBox(18, introCard, metrics, feedCard);
        page.getStyleClass().add("dashboard-main");
        return page;
    }

    private Region createMoneyPage(String titleText, String bodyText, TextField amountField, Button actionButton) {
        Label eyebrow = new Label("Transaction");
        eyebrow.getStyleClass().add("eyebrow");

        Label title = new Label(titleText);
        title.getStyleClass().add("dashboard-title");

        Label body = new Label(bodyText);
        body.getStyleClass().add("hero-subtitle");
        body.setWrapText(true);

        VBox formCard = new VBox(12, eyebrow, title, body, new Separator(), amountField, actionButton);
        formCard.getStyleClass().addAll("glass-card", "stage-card");
        formCard.setPadding(new Insets(24));
        formCard.setPrefWidth(420);
        formCard.setMaxWidth(420);

        Label previewTitle = new Label("Latest Activity");
        previewTitle.getStyleClass().add("section-label");

        Label previewBody = new Label("Live activity feed.");
        previewBody.getStyleClass().add("card-note");
        previewBody.setWrapText(true);

        ListView<String> transactionList = createTransactionListView(360);

        VBox previewCard = new VBox(12, previewTitle, previewBody, transactionList);
        previewCard.getStyleClass().addAll("glass-card", "stage-card");
        previewCard.setPadding(new Insets(24));
        VBox.setVgrow(transactionList, Priority.ALWAYS);
        HBox.setHgrow(previewCard, Priority.ALWAYS);

        HBox page = new HBox(18, formCard, previewCard);
        page.getStyleClass().add("dashboard-main");
        return page;
    }

    private Region createHistoryPage() {
        Label eyebrow = new Label("History");
        eyebrow.getStyleClass().add("eyebrow");

        Label title = new Label("Full transaction history");
        title.getStyleClass().add("dashboard-title");

        Label body = new Label("Complete account activity in one view.");
        body.getStyleClass().add("hero-subtitle");
        body.setWrapText(true);

        ListView<String> transactionList = createTransactionListView(460);

        VBox historyCard = new VBox(12, eyebrow, title, body, new Separator(), transactionList);
        historyCard.getStyleClass().addAll("glass-card", "stage-card");
        historyCard.setPadding(new Insets(24));
        VBox.setVgrow(transactionList, Priority.ALWAYS);

        VBox page = new VBox(historyCard);
        page.getStyleClass().add("dashboard-main");
        VBox.setVgrow(historyCard, Priority.ALWAYS);
        return page;
    }

    private Region createReportPage(Label actionMessage) {
        Label eyebrow = new Label("Report");
        eyebrow.getStyleClass().add("eyebrow");

        Label title = new Label("Export account snapshot");
        title.getStyleClass().add("dashboard-title");

        Label body = new Label("Export the current account snapshot and transaction ledger.");
        body.getStyleClass().add("hero-subtitle");
        body.setWrapText(true);

        Button exportButton = new Button("Generate .txt Report");
        exportButton.getStyleClass().add("accent-button");
        exportButton.setGraphic(createActionIcon("bi-file-earmark-arrow-down-fill"));
        exportButton.setOnAction(event -> saveReport(actionMessage));

        VBox exportCard = new VBox(12, eyebrow, title, body, new Separator(), exportButton);
        exportCard.getStyleClass().addAll("glass-card", "stage-card");
        exportCard.setPadding(new Insets(24));
        exportCard.setPrefWidth(420);
        exportCard.setMaxWidth(420);

        Label previewTitle = new Label("History Preview");
        previewTitle.getStyleClass().add("section-label");

        Label previewBody = new Label("Preview the entries included in the export.");
        previewBody.getStyleClass().add("card-note");
        previewBody.setWrapText(true);

        ListView<String> transactionList = createTransactionListView(360);

        VBox previewCard = new VBox(12, previewTitle, previewBody, transactionList);
        previewCard.getStyleClass().addAll("glass-card", "stage-card");
        previewCard.setPadding(new Insets(24));
        VBox.setVgrow(transactionList, Priority.ALWAYS);
        HBox.setHgrow(previewCard, Priority.ALWAYS);

        HBox page = new HBox(18, exportCard, previewCard);
        page.getStyleClass().add("dashboard-main");
        return page;
    }

    private VBox createMetricCard(String labelText, javafx.beans.value.ObservableStringValue valueBinding) {
        Label label = new Label(labelText);
        label.getStyleClass().add("metric-label");

        Label value = new Label();
        value.textProperty().bind(valueBinding);
        value.getStyleClass().add("metric-value");
        value.setWrapText(true);

        VBox card = new VBox(10, label, value);
        card.getStyleClass().addAll("glass-card", "metric-card");
        card.setPadding(new Insets(18));
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private ListView<String> createTransactionListView(double prefHeight) {
        ListView<String> transactionList = new ListView<>(session.getTransactionHistory());
        transactionList.setPlaceholder(new Label("No transactions yet."));
        transactionList.setPrefHeight(prefHeight);
        transactionList.getStyleClass().add("transaction-list");
        return transactionList;
    }

    private Label createBrandBadge() {
        Label brand = new Label();
        brand.getStyleClass().add("brand-badge");
        brand.setAlignment(Pos.CENTER);
        brand.setMaxWidth(Double.MAX_VALUE);
        brand.setGraphic(createBrandIcon());
        return brand;
    }

    private ToggleButton createSidebarButton(String iconLiteral, String tooltipText, ToggleGroup group) {
        ToggleButton button = new ToggleButton();
        button.setToggleGroup(group);
        button.getStyleClass().add("sidebar-toggle");
        button.setTooltip(new Tooltip(tooltipText));
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(46);
        button.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        button.setGraphic(createSidebarIcon(iconLiteral));
        return button;
    }

    private void setStageContent(StackPane contentStage, Region content) {
        contentStage.getChildren().setAll(content);
    }

    private FontIcon createBrandIcon() {
        FontIcon icon = new FontIcon("bi-building");
        icon.getStyleClass().add("brand-icon");
        return icon;
    }

    private FontIcon createSidebarIcon(String iconLiteral) {
        FontIcon icon = new FontIcon(iconLiteral);
        icon.getStyleClass().add("sidebar-icon");
        return icon;
    }

    private FontIcon createActionIcon(String iconLiteral) {
        FontIcon icon = new FontIcon(iconLiteral);
        icon.getStyleClass().add("action-icon");
        return icon;
    }

    private void handleDeposit(TextField depositField, Label actionMessage) {
        try {
            double amount = amountParser.parseAmount(depositField.getText());
            double newBalance = session.deposit(amount);
            depositField.clear();
            setMessage(actionMessage, String.format(Locale.US, "Deposit successful. New balance: P%.2f", newBalance), true);
        } catch (IllegalArgumentException exception) {
            setMessage(actionMessage, exception.getMessage(), false);
        }
    }

    private void handleWithdraw(TextField withdrawField, Label actionMessage) {
        try {
            double amount = amountParser.parseAmount(withdrawField.getText());
            String message = session.withdraw(amount);
            withdrawField.clear();
            setMessage(actionMessage, message, !message.startsWith("Error"));
        } catch (IllegalArgumentException exception) {
            setMessage(actionMessage, exception.getMessage(), false);
        }
    }

    private void saveReport(Label actionMessage) {
        try {
            Path reportPath = session.saveReport(reportSaver);
            setMessage(actionMessage, "Report saved to " + reportPath.getFileName(), true);
        } catch (IOException exception) {
            setMessage(actionMessage, "Failed to save report: " + exception.getMessage(), false);
        }
    }

    private void setMessage(Label actionMessage, String text, boolean success) {
        actionMessage.setText(text);
        actionMessage.setTextFill(success ? SUCCESS_COLOR : ERROR_COLOR);
    }
}

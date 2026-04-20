package com.bluevault.app;

import atlantafx.base.theme.PrimerLight;
import com.bluevault.deposit.CreateDeposit;
import com.bluevault.report.SaveReport;
import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class BlueVaultApp extends Application {

    private final BlueVaultSession session = new BlueVaultSession();
    private final CreateDeposit amountParser = new CreateDeposit();
    private final SaveReport reportSaver = new SaveReport();

    private Scene scene;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());

        scene = new Scene(new StackPane(), 1140, 760);
        scene.getStylesheets().add(getClass().getResource("/com/bluevault/style/bluevault.css").toExternalForm());

        stage.setTitle("BlueVault");
        stage.setMinWidth(980);
        stage.setMinHeight(720);
        stage.setScene(scene);

        showSignup();

        stage.show();
    }

    private void showSignup() {
        SignupComp signupComp = new SignupComp(session, this::showDashboard);
        setRoot(signupComp.create());
    }

    private void showDashboard() {
        DashboardComp dashboardComp = new DashboardComp(session, amountParser, reportSaver, this::showSignup);
        setRoot(dashboardComp.create());
    }

    private void setRoot(Parent root) {
        scene.setRoot(root);

        FadeTransition fadeTransition = new FadeTransition(Duration.millis(240), root);
        fadeTransition.setFromValue(0.0);
        fadeTransition.setToValue(1.0);
        fadeTransition.play();
    }
}

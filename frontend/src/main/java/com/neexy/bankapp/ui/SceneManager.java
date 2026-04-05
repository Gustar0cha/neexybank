package com.neexy.bankapp.ui;

import com.neexy.bankapp.service.BankApiService;
import com.neexy.bankapp.service.HeroImageService;
import com.neexy.bankapp.state.SessionManager;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneManager {

    private final Stage stage;
    private final BankApiService bankApiService;
    private final HeroImageService heroImageService;
    private final SessionManager sessionManager;

    public SceneManager(Stage stage) {
        this.stage = stage;
        this.bankApiService = new BankApiService();
        this.heroImageService = new HeroImageService();
        this.sessionManager = new SessionManager();
    }

    public void showLogin() {
        setScene(new LoginView(this, bankApiService, heroImageService, sessionManager).createScene());
    }

    public void showRegister() {
        setScene(new RegisterView(this, bankApiService, heroImageService, sessionManager).createScene());
    }

    public void showDashboard() {
        setScene(new DashboardView(this, bankApiService, sessionManager).createScene());
    }

    public void logout() {
        sessionManager.logout();
        showLogin();
    }

    private void setScene(Scene scene) {
        stage.setScene(scene);
        stage.show();
    }
}

package com.neexy.bankapp;

import com.neexy.bankapp.ui.AppAssets;
import com.neexy.bankapp.ui.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class NeexyBankApp extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Neexy Bank App");
        stage.getIcons().add(AppAssets.loadAppIcon());
        stage.setMinWidth(960);
        stage.setMinHeight(640);

        SceneManager sceneManager = new SceneManager(stage);
        sceneManager.showLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

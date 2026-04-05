package com.neexy.bankapp.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.util.Duration;

public final class AppModal {

    private AppModal() {
    }

    public static void showInfo(String title, String message) {
        show(title, message, "modal-info");
    }

    public static void showError(String title, String message) {
        show(title, message, "modal-error");
    }

    private static void show(String title, String message, String styleClass) {
        Window ownerWindow = Window.getWindows()
                .stream()
                .filter(Window::isFocused)
                .findFirst()
                .orElse(null);

        Parent ownerRoot = ownerWindow instanceof Stage stage && stage.getScene() != null
                ? stage.getScene().getRoot()
                : null;

        GaussianBlur blur = null;
        if (ownerRoot != null) {
            blur = new GaussianBlur(0);
            ownerRoot.setEffect(blur);
            ownerRoot.setDisable(true);
            Timeline blurIn = new Timeline(new KeyFrame(Duration.millis(140), new KeyValue(blur.radiusProperty(), 18)));
            blurIn.play();
        }

        Stage modalStage = new Stage(StageStyle.TRANSPARENT);
        modalStage.initModality(Modality.APPLICATION_MODAL);
        if (ownerWindow != null) {
            modalStage.initOwner(ownerWindow);
        }

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("modal-title");

        Label messageLabel = new Label(message);
        messageLabel.getStyleClass().add("modal-message");
        messageLabel.setWrapText(true);

        Button closeButton = new Button("Fechar");
        closeButton.getStyleClass().add("primary-button");
        closeButton.setOnAction(event -> modalStage.close());

        VBox modalCard = new VBox(18, titleLabel, messageLabel, closeButton);
        modalCard.setAlignment(Pos.CENTER_LEFT);
        modalCard.setPadding(new Insets(26));
        modalCard.setPrefWidth(360);
        modalCard.setMaxWidth(360);
        modalCard.setMaxHeight(Region.USE_PREF_SIZE);
        modalCard.getStyleClass().addAll("card", "app-modal", styleClass);

        StackPane overlay = new StackPane(modalCard);
        overlay.setPadding(new Insets(32));
        overlay.setAlignment(Pos.CENTER);
        overlay.getStyleClass().add("modal-overlay");

        double width = ownerWindow != null ? ownerWindow.getWidth() : 460;
        double height = ownerWindow != null ? ownerWindow.getHeight() : 270;

        Scene scene = new Scene(overlay, width, height);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(AppModal.class.getResource("/com/neexy/bankapp/app.css").toExternalForm());

        GaussianBlur ownerBlur = blur;
        modalStage.setScene(scene);
        if (ownerWindow != null) {
            modalStage.setX(ownerWindow.getX());
            modalStage.setY(ownerWindow.getY());
            modalStage.setWidth(width);
            modalStage.setHeight(height);
        }
        modalStage.setOnHidden(event -> {
            if (ownerRoot != null) {
                Timeline blurOut = new Timeline(new KeyFrame(Duration.millis(120), new KeyValue(ownerBlur.radiusProperty(), 0)));
                blurOut.setOnFinished(finishEvent -> {
                    ownerRoot.setEffect(null);
                    ownerRoot.setDisable(false);
                });
                blurOut.play();
            }
        });
        modalStage.showAndWait();
    }
}

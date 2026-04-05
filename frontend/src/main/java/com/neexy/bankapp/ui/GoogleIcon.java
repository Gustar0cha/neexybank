package com.neexy.bankapp.ui;

import javafx.scene.Node;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.javafx.FontIcon;

public final class GoogleIcon {

    private GoogleIcon() {
    }

    public static Node create(Ikon ikon, String... styleClasses) {
        FontIcon icon = FontIcon.of(ikon);
        icon.getStyleClass().add("google-icon");
        icon.getStyleClass().addAll(styleClasses);
        return icon;
    }
}

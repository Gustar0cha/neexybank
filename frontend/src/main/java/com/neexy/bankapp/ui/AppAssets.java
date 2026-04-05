package com.neexy.bankapp.ui;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public final class AppAssets {

    private static final String UNION_LOGO = "/com/neexy/bankapp/assets/union-logo.png";

    private AppAssets() {
    }

    public static Image loadAppIcon() {
        return new Image(AppAssets.class.getResourceAsStream(UNION_LOGO));
    }

    public static ImageView createLogoView(double fitWidth) {
        ImageView imageView = new ImageView(loadAppIcon());
        imageView.setPreserveRatio(true);
        imageView.setFitWidth(fitWidth);
        imageView.setSmooth(true);
        return imageView;
    }
}

package com.neexy.bankapp.ui;

import com.neexy.bankapp.http.ApiException;
import com.neexy.bankapp.model.ApiResponse;
import com.neexy.bankapp.model.AuthResponse;
import com.neexy.bankapp.model.RegisterRequest;
import com.neexy.bankapp.service.BankApiService;
import com.neexy.bankapp.service.HeroImageService;
import com.neexy.bankapp.state.SessionManager;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.kordamp.ikonli.material2.Material2OutlinedAL;
import org.kordamp.ikonli.material2.Material2OutlinedMZ;

public class RegisterView {

    private final SceneManager sceneManager;
    private final BankApiService bankApiService;
    private final HeroImageService heroImageService;
    private final SessionManager sessionManager;

    public RegisterView(SceneManager sceneManager, BankApiService bankApiService, HeroImageService heroImageService, SessionManager sessionManager) {
        this.sceneManager = sceneManager;
        this.bankApiService = bankApiService;
        this.heroImageService = heroImageService;
        this.sessionManager = sessionManager;
    }

    public Scene createScene() {
        StackPane heroPane = createHeroPane(
                "Abra sua conta e experimente um mini banco digital",
                "Seu cadastro gera usuario, conta e acesso direto ao painel para testar toda a jornada do produto."
        );

        ImageView logoMark = AppAssets.createLogoView(72);
        logoMark.getStyleClass().add("auth-logo-image");

        Label brandLabel = new Label("Neexy Bank");
        brandLabel.getStyleClass().add("auth-brand");

        Label titleLabel = new Label("Criar conta");
        titleLabel.getStyleClass().add("title");

        Label subtitleLabel = new Label("Preencha os dados para abrir sua conta");
        subtitleLabel.getStyleClass().add("subtitle");

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Seu nome completo");

        TextField emailField = new TextField();
        emailField.setPromptText("seu@email.com");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Crie uma senha segura");

        VBox fullNameGroup = createFieldGroup("Nome completo", fullNameField, Material2OutlinedMZ.PERSON);
        VBox emailGroup = createFieldGroup("E-mail", emailField, Material2OutlinedAL.EMAIL);
        VBox passwordGroup = createFieldGroup("Senha", passwordField, Material2OutlinedAL.LOCK);

        Label feedbackLabel = new Label();
        feedbackLabel.getStyleClass().add("feedback");

        Button createButton = new Button("Cadastrar");
        createButton.getStyleClass().add("primary-button");
        createButton.setMaxWidth(Double.MAX_VALUE);

        Button backButton = new Button("Voltar para login");
        backButton.getStyleClass().add("link-button");

        createButton.setOnAction(event -> {
            createButton.setDisable(true);
            feedbackLabel.setText("Criando conta...");

            UiExecutor.runAsync(
                    () -> bankApiService.register(new RegisterRequest(
                            fullNameField.getText(),
                            emailField.getText(),
                            passwordField.getText()
                    )),
                    response -> {
                        handleRegisterSuccess(response);
                        createButton.setDisable(false);
                    },
                    error -> {
                        createButton.setDisable(false);
                        feedbackLabel.setText(resolveError(error, "Nao foi possivel criar a conta."));
                    }
            );
        });

        backButton.setOnAction(event -> sceneManager.showLogin());

        VBox formCard = new VBox(
                16,
                logoMark,
                brandLabel,
                titleLabel,
                subtitleLabel,
                fullNameGroup,
                emailGroup,
                passwordGroup,
                createButton,
                backButton,
                feedbackLabel
        );
        formCard.setAlignment(Pos.CENTER);
        formCard.setPadding(new Insets(34));
        formCard.setMaxWidth(430);
        formCard.getStyleClass().addAll("card", "auth-card");

        StackPane formPane = new StackPane(formCard);
        formPane.setPadding(new Insets(40));
        formPane.getStyleClass().add("auth-pane-right");

        HBox root = new HBox(heroPane, formPane);
        root.getStyleClass().add("auth-root");

        HBox.setHgrow(heroPane, Priority.ALWAYS);
        HBox.setHgrow(formPane, Priority.ALWAYS);
        heroPane.prefWidthProperty().bind(root.widthProperty().multiply(0.58));
        formPane.prefWidthProperty().bind(root.widthProperty().multiply(0.42));

        Scene scene = new Scene(root, 1360, 820);
        scene.getStylesheets().add(getClass().getResource("/com/neexy/bankapp/app.css").toExternalForm());
        animateEntrance(formCard, heroPane);
        return scene;
    }

    private StackPane createHeroPane(String title, String subtitle) {
        ImageView backgroundImage = new ImageView();
        backgroundImage.setPreserveRatio(false);

        Label badge = new Label("Abertura de conta em segundos");
        badge.getStyleClass().add("hero-badge");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("hero-title");

        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("hero-subtitle");

        Label attributionLabel = new Label("Carregando imagem...");
        attributionLabel.getStyleClass().add("hero-attribution");

        VBox heroContent = new VBox(18, badge, titleLabel, subtitleLabel, createHeroFeatures(), attributionLabel);
        heroContent.setAlignment(Pos.BOTTOM_LEFT);
        heroContent.setPadding(new Insets(64));
        heroContent.getStyleClass().add("auth-hero-content");

        StackPane imageOverlay = new StackPane();
        imageOverlay.getStyleClass().add("auth-hero-overlay");

        StackPane heroPane = new StackPane(backgroundImage, imageOverlay, heroContent);
        heroPane.setAlignment(Pos.BOTTOM_LEFT);
        heroPane.getStyleClass().add("auth-hero-pane");
        backgroundImage.fitWidthProperty().bind(heroPane.widthProperty());
        backgroundImage.fitHeightProperty().bind(heroPane.heightProperty());
        loadHeroImage(backgroundImage, subtitleLabel, attributionLabel);
        return heroPane;
    }

    private void loadHeroImage(ImageView imageView, Label subtitleLabel, Label attributionLabel) {
        UiExecutor.runAsync(
                heroImageService::getRegisterImage,
                heroImage -> {
                    imageView.setImage(new Image(heroImage.imageUrl(), true));
                    subtitleLabel.setText(heroImage.supportingText());
                    attributionLabel.setText(heroImage.attribution());
                },
                error -> attributionLabel.setText("Imagem ilustrativa da jornada de cadastro.")
        );
    }

    private VBox createHeroFeatures() {
        VBox features = new VBox(
                10,
                createHeroFeature("Conta e agencia geradas automaticamente"),
                createHeroFeature("Dashboard com indicadores e extrato"),
                createHeroFeature("Base pronta para evoluir no portfolio")
        );
        return features;
    }

    private Label createHeroFeature(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("feature-item");
        return label;
    }

    private VBox createFieldGroup(String label, TextField field, org.kordamp.ikonli.Ikon iconLiteral) {
        Label fieldLabel = new Label(label);
        fieldLabel.getStyleClass().add("field-label");

        HBox fieldBox = new HBox(10, GoogleIcon.create(iconLiteral, "field-icon"), field);
        fieldBox.setAlignment(Pos.CENTER_LEFT);
        fieldBox.getStyleClass().add("field-wrapper");
        HBox.setHgrow(field, Priority.ALWAYS);

        VBox group = new VBox(8, fieldLabel, fieldBox);
        return group;
    }

    private void handleRegisterSuccess(ApiResponse<AuthResponse> response) {
        sessionManager.login(response.data());
        sceneManager.showDashboard();
    }

    private String resolveError(Throwable error, String fallback) {
        return error instanceof ApiException ? error.getMessage() : fallback;
    }

    private void animateEntrance(VBox formCard, StackPane heroPane) {
        FadeTransition heroFade = new FadeTransition(Duration.millis(450), heroPane);
        heroFade.setFromValue(0.86);
        heroFade.setToValue(1);
        heroFade.play();

        formCard.setOpacity(0);
        formCard.setTranslateY(22);

        FadeTransition formFade = new FadeTransition(Duration.millis(380), formCard);
        formFade.setFromValue(0);
        formFade.setToValue(1);

        TranslateTransition formSlide = new TranslateTransition(Duration.millis(380), formCard);
        formSlide.setFromY(22);
        formSlide.setToY(0);

        formFade.play();
        formSlide.play();
    }
}

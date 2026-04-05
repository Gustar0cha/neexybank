package com.neexy.bankapp.ui;

import com.neexy.bankapp.http.ApiException;
import com.neexy.bankapp.model.AccountResponse;
import com.neexy.bankapp.model.ApiResponse;
import com.neexy.bankapp.model.DepositRequest;
import com.neexy.bankapp.model.PageResponse;
import com.neexy.bankapp.model.TransactionResponse;
import com.neexy.bankapp.model.TransferRequest;
import com.neexy.bankapp.model.WithdrawRequest;
import com.neexy.bankapp.service.BankApiService;
import com.neexy.bankapp.state.SessionManager;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;
import javafx.util.Duration;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.material2.Material2OutlinedAL;
import org.kordamp.ikonli.material2.Material2OutlinedMZ;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DashboardView {

    private static final double SIDEBAR_OPEN_WIDTH = 252;
    private static final double SIDEBAR_CLOSED_WIDTH = 88;
    private static final int PAGE_SIZE = 8;

    private final SceneManager sceneManager;
    private final BankApiService bankApiService;
    private final SessionManager sessionManager;
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final ObservableList<TransactionResponse> allTransactions = FXCollections.observableArrayList();
    private final FilteredList<TransactionResponse> filteredTransactions = new FilteredList<>(allTransactions, item -> true);
    private final ObservableList<TransactionResponse> pageTransactions = FXCollections.observableArrayList();

    private boolean sidebarExpanded = true;
    private int currentPage = 0;

    public DashboardView(SceneManager sceneManager, BankApiService bankApiService, SessionManager sessionManager) {
        this.sceneManager = sceneManager;
        this.bankApiService = bankApiService;
        this.sessionManager = sessionManager;
    }

    public Scene createScene() {
        Label userNameLabel = new Label("Carregando...");
        userNameLabel.getStyleClass().add("sidebar-user");
        Label userEmailLabel = new Label("");
        userEmailLabel.getStyleClass().add("sidebar-user-email");

        VBox identityCard = new VBox(6, userNameLabel, userEmailLabel);
        identityCard.setPadding(new Insets(16));
        identityCard.getStyleClass().add("sidebar-identity");

        var logoLabel = AppAssets.createLogoView(44);
        logoLabel.getStyleClass().add("sidebar-logo-image");

        Label brandLabel = new Label("Neexy Bank");
        brandLabel.getStyleClass().add("brand-title");

        Label brandSubtitleLabel = new Label("Painel financeiro");
        brandSubtitleLabel.getStyleClass().add("sidebar-subtitle");

        Button dashboardButton = createNavButton(Material2OutlinedAL.DASHBOARD, "Dashboard", false);
        Button movementsButton = createNavButton(Material2OutlinedMZ.TABLE_ROWS, "Movimentacoes", false);
        Button operationsButton = createNavButton(Material2OutlinedMZ.SWAP_HORIZ, "Operacoes", false);
        Button refreshButton = createNavButton(Material2OutlinedMZ.REFRESH, "Atualizar", false);
        Button logoutButton = createNavButton(Material2OutlinedAL.LOG_OUT, "Sair", true);

        Region sidebarSpacer = new Region();
        VBox.setVgrow(sidebarSpacer, Priority.ALWAYS);

        VBox sidebar = new VBox(
                14,
                logoLabel,
                brandLabel,
                brandSubtitleLabel,
                identityCard,
                dashboardButton,
                movementsButton,
                operationsButton,
                refreshButton,
                sidebarSpacer,
                logoutButton
        );
        sidebar.setPadding(new Insets(22));
        sidebar.setPrefWidth(SIDEBAR_OPEN_WIDTH);
        sidebar.setMinWidth(SIDEBAR_CLOSED_WIDTH);
        sidebar.setMaxWidth(SIDEBAR_OPEN_WIDTH);
        sidebar.getStyleClass().add("sidebar");

        Label feedbackLabel = new Label("Bem-vindo.");
        feedbackLabel.getStyleClass().add("feedback");

        Label balanceValueLabel = createKpiValue("R$ 0,00");
        Label incomeValueLabel = createKpiValue("R$ 0,00");
        Label expenseValueLabel = createKpiValue("R$ 0,00");
        Label movementCountValueLabel = createKpiValue("0");

        HBox kpiRow = new HBox(
                16,
                createKpiCard("Saldo atual", balanceValueLabel, "Posicao consolidada"),
                createKpiCard("Receitas", incomeValueLabel, "Entradas do periodo"),
                createKpiCard("Despesas", expenseValueLabel, "Saidas do periodo"),
                createKpiCard("Movimentacoes", movementCountValueLabel, "Volume registrado")
        );
        kpiRow.getChildren().forEach(node -> HBox.setHgrow(node, Priority.ALWAYS));

        Label accountNumberValueLabel = new Label("-");
        accountNumberValueLabel.getStyleClass().add("info-value");
        Label agencyValueLabel = new Label("-");
        agencyValueLabel.getStyleClass().add("info-value");
        Label statusValueLabel = new Label("-");
        statusValueLabel.getStyleClass().add("status-badge");
        Label accountOwnerValueLabel = new Label("-");
        accountOwnerValueLabel.getStyleClass().add("info-value");
        Label accountEmailValueLabel = new Label("-");
        accountEmailValueLabel.getStyleClass().add("info-value");

        VBox accountCard = new VBox(
                12,
                createSectionTitle("Conta"),
                createInfoLine("Titular", accountOwnerValueLabel),
                createInfoLine("Email", accountEmailValueLabel),
                createInfoLine("Numero", accountNumberValueLabel),
                createInfoLine("Agencia", agencyValueLabel),
                createInfoLine("Status", statusValueLabel)
        );
        accountCard.setPadding(new Insets(22));
        accountCard.getStyleClass().addAll("card", "account-card");

        WebView chart = createChart();
        VBox chartCard = new VBox(14, createSectionTitle("Indicadores"), chart);
        chartCard.setPadding(new Insets(22));
        chartCard.getStyleClass().addAll("card", "chart-card");

        HBox overviewBottomRow = new HBox(16, chartCard, accountCard);
        HBox.setHgrow(chartCard, Priority.ALWAYS);
        HBox.setHgrow(accountCard, Priority.ALWAYS);

        VBox overviewView = new VBox(
                18,
                createSectionTitle("Visao geral"),
                createSubtitle("Resumo rapido da conta e das movimentacoes recentes."),
                kpiRow,
                overviewBottomRow
        );

        TextField searchField = new TextField();
        searchField.setPromptText("Pesquisar por descricao, tipo, conta de origem ou destino");

        ComboBox<String> filterCombo = new ComboBox<>();
        filterCombo.getItems().addAll("Todos", "DEPOSITO", "SAQUE", "TRANSFERENCIA_ENTRADA", "TRANSFERENCIA_SAIDA");
        filterCombo.setValue("Todos");
        filterCombo.getStyleClass().add("filter-combo");

        HBox movementFilters = new HBox(12, searchField, filterCombo);
        movementFilters.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        TableView<TransactionResponse> statementTable = createTable();
        statementTable.setItems(pageTransactions);

        Button previousPageButton = new Button("Anterior");
        previousPageButton.getStyleClass().add("secondary-button");
        Button nextPageButton = new Button("Proxima");
        nextPageButton.getStyleClass().add("secondary-button");
        Label pageLabel = createSubtitle("Pagina 1 de 1");

        Region paginationSpacer = new Region();
        HBox.setHgrow(paginationSpacer, Priority.ALWAYS);
        HBox paginationBar = new HBox(10, pageLabel, paginationSpacer, previousPageButton, nextPageButton);
        paginationBar.setAlignment(Pos.CENTER_LEFT);

        VBox movementsView = new VBox(
                18,
                createSectionTitle("Movimentacoes"),
                createSubtitle("Filtre o extrato e acompanhe o historico da conta."),
                movementFilters,
                statementTable,
                paginationBar
        );

        TextField depositAmountField = new TextField();
        depositAmountField.setPromptText("Valor do deposito");
        TextField depositDescriptionField = new TextField();
        depositDescriptionField.setPromptText("Descricao");
        Button depositButton = createPrimaryButton("Depositar");

        TextField withdrawAmountField = new TextField();
        withdrawAmountField.setPromptText("Valor do saque");
        TextField withdrawDescriptionField = new TextField();
        withdrawDescriptionField.setPromptText("Descricao");
        Button withdrawButton = createPrimaryButton("Sacar");

        TextField transferAccountField = new TextField();
        transferAccountField.setPromptText("Conta destino");
        TextField transferAmountField = new TextField();
        transferAmountField.setPromptText("Valor da transferencia");
        TextField transferDescriptionField = new TextField();
        transferDescriptionField.setPromptText("Descricao");
        Button transferButton = createPrimaryButton("Transferir");

        GridPane operationsGrid = new GridPane();
        operationsGrid.setHgap(16);
        operationsGrid.setVgap(16);
        operationsGrid.add(createActionCard("Deposito", depositAmountField, depositDescriptionField, depositButton), 0, 0);
        operationsGrid.add(createActionCard("Saque", withdrawAmountField, withdrawDescriptionField, withdrawButton), 1, 0);
        operationsGrid.add(createTransferCard(transferAccountField, transferAmountField, transferDescriptionField, transferButton), 0, 1, 2, 1);

        VBox operationsView = new VBox(
                18,
                createSectionTitle("Operacoes"),
                createSubtitle("Execute depositos, saques e transferencias com rapidez."),
                operationsGrid
        );

        StackPane contentPane = new StackPane(overviewView, movementsView, operationsView);
        showOnly(overviewView, movementsView, operationsView);

        VBox content = new VBox(18, feedbackLabel, contentPane);
        content.setPadding(new Insets(28));
        content.getStyleClass().add("dashboard-root");

        BorderPane root = new BorderPane();
        root.setLeft(sidebar);
        root.setCenter(content);

        activateNavigation(dashboardButton, movementsButton, operationsButton);
        dashboardButton.setOnAction(event -> {
            activateNavigation(dashboardButton, movementsButton, operationsButton);
            showOnly(overviewView, movementsView, operationsView);
        });
        movementsButton.setOnAction(event -> {
            activateNavigation(movementsButton, dashboardButton, operationsButton);
            showOnly(movementsView, overviewView, operationsView);
        });
        operationsButton.setOnAction(event -> {
            activateNavigation(operationsButton, dashboardButton, movementsButton);
            showOnly(operationsView, overviewView, movementsView);
        });

        refreshButton.setOnAction(event -> loadAll(
                userNameLabel, userEmailLabel, balanceValueLabel, incomeValueLabel, expenseValueLabel, movementCountValueLabel,
                accountNumberValueLabel, agencyValueLabel, statusValueLabel, accountOwnerValueLabel, accountEmailValueLabel,
                chart, pageLabel, previousPageButton, nextPageButton, feedbackLabel
        ));
        logoutButton.setOnAction(event -> sceneManager.logout());

        previousPageButton.setOnAction(event -> {
            if (currentPage > 0) {
                currentPage--;
                refreshPage(pageLabel, previousPageButton, nextPageButton);
            }
        });
        nextPageButton.setOnAction(event -> {
            if ((currentPage + 1) * PAGE_SIZE < filteredTransactions.size()) {
                currentPage++;
                refreshPage(pageLabel, previousPageButton, nextPageButton);
            }
        });

        searchField.textProperty().addListener((obs, oldValue, newValue) ->
                applyFilters(searchField.getText(), filterCombo.getValue(), pageLabel, previousPageButton, nextPageButton));
        filterCombo.valueProperty().addListener((obs, oldValue, newValue) ->
                applyFilters(searchField.getText(), newValue, pageLabel, previousPageButton, nextPageButton));

        depositButton.setOnAction(event -> performDeposit(
                depositAmountField, depositDescriptionField,
                userNameLabel, userEmailLabel, balanceValueLabel, incomeValueLabel, expenseValueLabel, movementCountValueLabel,
                accountNumberValueLabel, agencyValueLabel, statusValueLabel, accountOwnerValueLabel, accountEmailValueLabel,
                chart, pageLabel, previousPageButton, nextPageButton, feedbackLabel
        ));
        withdrawButton.setOnAction(event -> performWithdraw(
                withdrawAmountField, withdrawDescriptionField,
                userNameLabel, userEmailLabel, balanceValueLabel, incomeValueLabel, expenseValueLabel, movementCountValueLabel,
                accountNumberValueLabel, agencyValueLabel, statusValueLabel, accountOwnerValueLabel, accountEmailValueLabel,
                chart, pageLabel, previousPageButton, nextPageButton, feedbackLabel
        ));
        transferButton.setOnAction(event -> performTransfer(
                transferAccountField, transferAmountField, transferDescriptionField,
                userNameLabel, userEmailLabel, balanceValueLabel, incomeValueLabel, expenseValueLabel, movementCountValueLabel,
                accountNumberValueLabel, agencyValueLabel, statusValueLabel, accountOwnerValueLabel, accountEmailValueLabel,
                chart, pageLabel, previousPageButton, nextPageButton, feedbackLabel
        ));

        sidebar.setOnMouseEntered(event ->
                animateSidebar(sidebar, true, brandLabel, brandSubtitleLabel, identityCard, dashboardButton, movementsButton, operationsButton, refreshButton, logoutButton));
        sidebar.setOnMouseExited(event ->
                animateSidebar(sidebar, false, brandLabel, brandSubtitleLabel, identityCard, dashboardButton, movementsButton, operationsButton, refreshButton, logoutButton));

        Scene scene = new Scene(root, 1420, 900);
        scene.getStylesheets().add(getClass().getResource("/com/neexy/bankapp/app.css").toExternalForm());

        loadAll(
                userNameLabel, userEmailLabel, balanceValueLabel, incomeValueLabel, expenseValueLabel, movementCountValueLabel,
                accountNumberValueLabel, agencyValueLabel, statusValueLabel, accountOwnerValueLabel, accountEmailValueLabel,
                chart, pageLabel, previousPageButton, nextPageButton, feedbackLabel
        );

        return scene;
    }

    private Button createNavButton(Ikon iconLiteral, String label, boolean danger) {
        Label textLabel = new Label(label);
        textLabel.getStyleClass().add("sidebar-button-label");

        HBox content = new HBox(12, GoogleIcon.create(iconLiteral, "sidebar-button-icon"), textLabel);
        content.setAlignment(Pos.CENTER_LEFT);

        Button button = new Button();
        button.setGraphic(content);
        button.getProperties().put("labelNode", textLabel);
        button.setUserData(label);
        button.getStyleClass().add(danger ? "sidebar-button-danger" : "sidebar-button");
        button.setAlignment(Pos.CENTER_LEFT);
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private Label createSectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-title");
        return label;
    }

    private Label createSubtitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("subtitle");
        return label;
    }

    private Button createPrimaryButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("primary-button");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private VBox createActionCard(String title, TextField amountField, TextField descriptionField, Button actionButton) {
        VBox card = new VBox(10, createSectionTitle(title), amountField, descriptionField, actionButton);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("card");
        return card;
    }

    private VBox createTransferCard(TextField accountField, TextField amountField, TextField descriptionField, Button actionButton) {
        VBox card = new VBox(10, createSectionTitle("Transferencia"), accountField, amountField, descriptionField, actionButton);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("card");
        return card;
    }

    private VBox createKpiCard(String title, Label valueLabel, String subtitle) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("kpi-title");

        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("kpi-subtitle");

        VBox card = new VBox(8, titleLabel, valueLabel, subtitleLabel);
        card.setPadding(new Insets(20));
        card.getStyleClass().addAll("card", "kpi-card");
        return card;
    }

    private Label createKpiValue(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("kpi-value");
        return label;
    }

    private HBox createInfoLine(String label, Label valueLabel) {
        Label keyLabel = new Label(label + ":");
        keyLabel.getStyleClass().add("info-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox line = new HBox(12, keyLabel, spacer, valueLabel);
        line.setAlignment(Pos.CENTER_LEFT);
        return line;
    }

    private WebView createChart() {
        WebView webView = new WebView();
        webView.setContextMenuEnabled(false);
        webView.setPrefHeight(250);
        webView.setMinHeight(250);
        webView.setMaxHeight(250);
        webView.getStyleClass().add("chart-webview");
        return webView;
    }

    private TableView<TransactionResponse> createTable() {
        TableView<TransactionResponse> table = new TableView<>();

        TableColumn<TransactionResponse, String> typeColumn = new TableColumn<>("Tipo");
        typeColumn.setCellValueFactory(cell -> new SimpleStringProperty(formatType(cell.getValue().type())));
        typeColumn.setCellFactory(column -> createTypeCell());

        TableColumn<TransactionResponse, String> amountColumn = new TableColumn<>("Valor");
        amountColumn.setCellValueFactory(cell -> new SimpleStringProperty(currencyFormat.format(cell.getValue().amount())));
        amountColumn.setCellFactory(column -> createAmountCell());

        TableColumn<TransactionResponse, String> descriptionColumn = new TableColumn<>("Descricao");
        descriptionColumn.setCellValueFactory(cell -> new SimpleStringProperty(blank(cell.getValue().description())));

        TableColumn<TransactionResponse, String> sourceColumn = new TableColumn<>("Origem");
        sourceColumn.setCellValueFactory(cell -> new SimpleStringProperty(blank(cell.getValue().sourceAccountNumber())));

        TableColumn<TransactionResponse, String> destinationColumn = new TableColumn<>("Destino");
        destinationColumn.setCellValueFactory(cell -> new SimpleStringProperty(blank(cell.getValue().destinationAccountNumber())));

        TableColumn<TransactionResponse, String> dateColumn = new TableColumn<>("Data");
        dateColumn.setCellValueFactory(cell -> new SimpleStringProperty(formatDate(cell.getValue().createdAt())));

        table.getColumns().addAll(typeColumn, amountColumn, descriptionColumn, sourceColumn, destinationColumn, dateColumn);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("Nenhuma movimentacao encontrada."));
        table.setPrefHeight(540);
        table.getStyleClass().add("statement-table");
        return table;
    }

    private TableCell<TransactionResponse, String> createTypeCell() {
        return new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                getStyleClass().removeAll("type-income", "type-expense", "type-neutral");

                if (empty || item == null || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    return;
                }

                TransactionResponse transaction = getTableView().getItems().get(getIndex());
                if (isIncome(transaction.type())) {
                    getStyleClass().add("type-income");
                } else if (isExpense(transaction.type())) {
                    getStyleClass().add("type-expense");
                } else {
                    getStyleClass().add("type-neutral");
                }
            }
        };
    }

    private TableCell<TransactionResponse, String> createAmountCell() {
        return new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                getStyleClass().removeAll("amount-income", "amount-expense");

                if (empty || item == null || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    return;
                }

                TransactionResponse transaction = getTableView().getItems().get(getIndex());
                getStyleClass().add(isIncome(transaction.type()) ? "amount-income" : "amount-expense");
            }
        };
    }

    private void activateNavigation(Button activeButton, Button... otherButtons) {
        for (Button button : otherButtons) {
            button.getStyleClass().remove("sidebar-button-active");
        }

        if (!activeButton.getStyleClass().contains("sidebar-button-active")) {
            activeButton.getStyleClass().add("sidebar-button-active");
        }
    }

    private void showOnly(VBox visibleView, VBox... hiddenViews) {
        visibleView.setVisible(true);
        visibleView.setManaged(true);

        for (VBox hiddenView : hiddenViews) {
            hiddenView.setVisible(false);
            hiddenView.setManaged(false);
        }
    }

    private void animateSidebar(VBox sidebar, boolean expand, Label brandLabel, Label brandSubtitleLabel,
                                VBox identityCard, Button... buttons) {
        if (sidebarExpanded == expand) {
            return;
        }

        sidebarExpanded = expand;
        double targetWidth = expand ? SIDEBAR_OPEN_WIDTH : SIDEBAR_CLOSED_WIDTH;

        Timeline timeline = new Timeline(
                new KeyFrame(
                        Duration.millis(180),
                        new KeyValue(sidebar.prefWidthProperty(), targetWidth),
                        new KeyValue(sidebar.maxWidthProperty(), targetWidth)
                )
        );
        timeline.play();

        brandLabel.setVisible(expand);
        brandLabel.setManaged(expand);
        brandSubtitleLabel.setVisible(expand);
        brandSubtitleLabel.setManaged(expand);
        identityCard.setVisible(expand);
        identityCard.setManaged(expand);

        for (Button button : buttons) {
            Object labelNode = button.getProperties().get("labelNode");
            if (labelNode instanceof Label label) {
                label.setVisible(expand);
                label.setManaged(expand);
            }
            button.setAlignment(expand ? Pos.CENTER_LEFT : Pos.CENTER);
        }
    }

    private void loadAll(Label userNameLabel, Label userEmailLabel, Label balanceValueLabel, Label incomeValueLabel,
                         Label expenseValueLabel, Label movementCountValueLabel, Label accountNumberValueLabel,
                         Label agencyValueLabel, Label statusValueLabel, Label accountOwnerValueLabel,
                         Label accountEmailValueLabel, WebView chart, Label pageLabel,
                         Button previousPageButton, Button nextPageButton, Label feedbackLabel) {
        feedbackLabel.setText("Atualizando dados...");

        UiExecutor.runAsync(
                () -> bankApiService.getMyAccount(sessionManager.getAccessToken()),
                response -> {
                    AccountResponse account = response.data();

                    userNameLabel.setText(account.user().fullName());
                    userEmailLabel.setText(account.user().email());
                    accountOwnerValueLabel.setText(account.user().fullName());
                    accountEmailValueLabel.setText(account.user().email());
                    balanceValueLabel.setText(currencyFormat.format(account.balance()));
                    accountNumberValueLabel.setText(account.accountNumber());
                    agencyValueLabel.setText(account.agency());
                    statusValueLabel.setText(account.status());

                    loadStatement(incomeValueLabel, expenseValueLabel, movementCountValueLabel, chart,
                            pageLabel, previousPageButton, nextPageButton, feedbackLabel);
                },
                error -> showError(feedbackLabel, error, "Nao foi possivel carregar os dados da conta.")
        );
    }

    private void loadStatement(Label incomeValueLabel, Label expenseValueLabel, Label movementCountValueLabel,
                               WebView chart, Label pageLabel, Button previousPageButton,
                               Button nextPageButton, Label feedbackLabel) {
        UiExecutor.runAsync(
                () -> bankApiService.getStatement(sessionManager.getAccessToken(), 0, 200),
                response -> {
                    PageResponse<TransactionResponse> pageResponse = response.data();
                    allTransactions.setAll(pageResponse.content());

                    incomeValueLabel.setText(currencyFormat.format(sumByType(true)));
                    expenseValueLabel.setText(currencyFormat.format(sumByType(false)));
                    movementCountValueLabel.setText(String.valueOf(allTransactions.size()));

                    updateChart(chart);
                    currentPage = 0;
                    refreshPage(pageLabel, previousPageButton, nextPageButton);
                    feedbackLabel.setText("Dados atualizados com sucesso.");
                },
                error -> showError(feedbackLabel, error, "Nao foi possivel carregar o extrato.")
        );
    }

    private BigDecimal sumByType(boolean income) {
        return allTransactions.stream()
                .filter(transaction -> income ? isIncome(transaction.type()) : isExpense(transaction.type()))
                .map(TransactionResponse::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private int countByType(boolean income) {
        return (int) allTransactions.stream()
                .filter(transaction -> income ? isIncome(transaction.type()) : isExpense(transaction.type()))
                .count();
    }

    private void updateChart(WebView chart) {
        int incomeCount = countByType(true);
        int expenseCount = countByType(false);
        int totalCount = allTransactions.size();
        chart.getEngine().loadContent(buildChartHtml(incomeCount, expenseCount, totalCount));
    }

    private String buildChartHtml(int incomeCount, int expenseCount, int totalCount) {
        int width = 760;
        int height = 238;
        int baseline = 176;
        int left = 80;
        int right = 690;
        int minTop = 42;
        int maxValue = Math.max(1, Math.max(totalCount, Math.max(incomeCount, expenseCount)));

        int incomeX = 150;
        int expenseX = 385;
        int totalX = 620;

        int incomeY = calculateChartY(incomeCount, maxValue, baseline, minTop);
        int expenseY = calculateChartY(expenseCount, maxValue, baseline, minTop);
        int totalY = calculateChartY(totalCount, maxValue, baseline, minTop);

        int mid1X = (incomeX + expenseX) / 2;
        int mid2X = (expenseX + totalX) / 2;

        return """
                <!DOCTYPE html>
                <html lang='pt-BR'>
                <head>
                  <meta charset='UTF-8'>
                  <style>
                    body {
                      margin: 0;
                      background: transparent;
                      font-family: 'Segoe UI', sans-serif;
                    }
                    .wrapper {
                      width: 100%%;
                      height: 100%%;
                      background: linear-gradient(180deg, #fff8f1 0%%, #fff3e6 100%%);
                      border: 1px solid #f2d2a8;
                      border-radius: 18px;
                      box-sizing: border-box;
                    }
                    .caption {
                      color: #7a4d16;
                      font-size: 12px;
                      font-weight: 600;
                    }
                    .value {
                      fill: #3d2600;
                      font-size: 13px;
                      font-weight: 700;
                    }
                    .axis-text {
                      fill: #8b5e2b;
                      font-size: 12px;
                      font-weight: 600;
                    }
                  </style>
                </head>
                <body>
                  <div class='wrapper'>
                    <svg width='%d' height='%d' viewBox='0 0 %d %d' xmlns='http://www.w3.org/2000/svg'>
                      <line x1='%d' y1='%d' x2='%d' y2='%d' stroke='#e5c79b' stroke-width='2'/>
                      <line x1='%d' y1='70' x2='%d' y2='70' stroke='#f1ddc2' stroke-width='1' stroke-dasharray='6 6'/>
                      <line x1='%d' y1='140' x2='%d' y2='140' stroke='#f1ddc2' stroke-width='1' stroke-dasharray='6 6'/>
                      <polyline fill='none' stroke='#ff7a00' stroke-width='5' stroke-linecap='round' stroke-linejoin='round'
                        points='%d,%d %d,%d %d,%d'/>
                      <circle cx='%d' cy='%d' r='8' fill='#ff7a00'/>
                      <circle cx='%d' cy='%d' r='8' fill='#ff7a00'/>
                      <circle cx='%d' cy='%d' r='8' fill='#ff7a00'/>
                      <text x='%d' y='%d' text-anchor='middle' class='value'>%d</text>
                      <text x='%d' y='%d' text-anchor='middle' class='value'>%d</text>
                      <text x='%d' y='%d' text-anchor='middle' class='value'>%d</text>
                      <text x='%d' y='212' text-anchor='middle' class='axis-text'>Receitas</text>
                      <text x='%d' y='212' text-anchor='middle' class='axis-text'>Despesas</text>
                      <text x='%d' y='212' text-anchor='middle' class='axis-text'>Total</text>
                      <text x='28' y='74' class='axis-text'>%d</text>
                      <text x='28' y='144' class='axis-text'>%d</text>
                      <text x='36' y='214' class='axis-text'>0</text>
                    </svg>
                  </div>
                </body>
                </html>
                """.formatted(
                width, height, width, height,
                left, baseline, right, baseline,
                left, right, left, right,
                incomeX, incomeY, expenseX, expenseY, totalX, totalY,
                incomeX, incomeY, expenseX, expenseY, totalX, totalY,
                incomeX, incomeY - 16, incomeCount,
                expenseX, expenseY - 16, expenseCount,
                totalX, totalY - 16, totalCount,
                incomeX, expenseX, totalX,
                maxValue,
                Math.max(1, maxValue / 2)
        );
    }

    private int calculateChartY(int value, int maxValue, int baseline, int minTop) {
        double ratio = maxValue == 0 ? 0 : (double) value / maxValue;
        return baseline - (int) Math.round((baseline - minTop) * ratio);
    }

    private void applyFilters(String searchText, String selectedType, Label pageLabel,
                              Button previousPageButton, Button nextPageButton) {
        String normalizedSearch = searchText == null ? "" : searchText.trim().toLowerCase();

        filteredTransactions.setPredicate(transaction -> {
            boolean matchesType = selectedType == null
                    || "Todos".equals(selectedType)
                    || transaction.type().equalsIgnoreCase(selectedType);

            boolean matchesSearch = normalizedSearch.isBlank()
                    || contains(transaction.type(), normalizedSearch)
                    || contains(transaction.description(), normalizedSearch)
                    || contains(transaction.sourceAccountNumber(), normalizedSearch)
                    || contains(transaction.destinationAccountNumber(), normalizedSearch);

            return matchesType && matchesSearch;
        });

        currentPage = 0;
        refreshPage(pageLabel, previousPageButton, nextPageButton);
    }

    private void refreshPage(Label pageLabel, Button previousPageButton, Button nextPageButton) {
        int totalPages = Math.max(1, (int) Math.ceil((double) filteredTransactions.size() / PAGE_SIZE));
        currentPage = Math.min(currentPage, totalPages - 1);

        if (filteredTransactions.isEmpty()) {
            pageTransactions.clear();
        } else {
            int fromIndex = currentPage * PAGE_SIZE;
            int toIndex = Math.min(fromIndex + PAGE_SIZE, filteredTransactions.size());
            pageTransactions.setAll(filteredTransactions.subList(fromIndex, toIndex));
        }

        pageLabel.setText("Pagina " + (currentPage + 1) + " de " + totalPages);
        previousPageButton.setDisable(currentPage == 0);
        nextPageButton.setDisable(filteredTransactions.isEmpty() || currentPage >= totalPages - 1);
    }

    private void performDeposit(TextField amountField, TextField descriptionField, Label userNameLabel,
                                Label userEmailLabel, Label balanceValueLabel, Label incomeValueLabel,
                                Label expenseValueLabel, Label movementCountValueLabel, Label accountNumberValueLabel,
                                Label agencyValueLabel, Label statusValueLabel, Label accountOwnerValueLabel,
                                Label accountEmailValueLabel, WebView chart, Label pageLabel,
                                Button previousPageButton, Button nextPageButton, Label feedbackLabel) {
        runMoneyAction(
                () -> bankApiService.deposit(
                        sessionManager.getAccessToken(),
                        new DepositRequest(parseAmount(amountField.getText()), descriptionField.getText())
                ),
                "Deposito realizado",
                "O deposito foi concluido com sucesso.",
                feedbackLabel,
                new TextField[]{amountField, descriptionField},
                userNameLabel, userEmailLabel, balanceValueLabel, incomeValueLabel, expenseValueLabel, movementCountValueLabel,
                accountNumberValueLabel, agencyValueLabel, statusValueLabel, accountOwnerValueLabel, accountEmailValueLabel,
                chart, pageLabel, previousPageButton, nextPageButton
        );
    }

    private void performWithdraw(TextField amountField, TextField descriptionField, Label userNameLabel,
                                 Label userEmailLabel, Label balanceValueLabel, Label incomeValueLabel,
                                 Label expenseValueLabel, Label movementCountValueLabel, Label accountNumberValueLabel,
                                 Label agencyValueLabel, Label statusValueLabel, Label accountOwnerValueLabel,
                                 Label accountEmailValueLabel, WebView chart, Label pageLabel,
                                 Button previousPageButton, Button nextPageButton, Label feedbackLabel) {
        runMoneyAction(
                () -> bankApiService.withdraw(
                        sessionManager.getAccessToken(),
                        new WithdrawRequest(parseAmount(amountField.getText()), descriptionField.getText())
                ),
                "Saque realizado",
                "O saque foi concluido com sucesso.",
                feedbackLabel,
                new TextField[]{amountField, descriptionField},
                userNameLabel, userEmailLabel, balanceValueLabel, incomeValueLabel, expenseValueLabel, movementCountValueLabel,
                accountNumberValueLabel, agencyValueLabel, statusValueLabel, accountOwnerValueLabel, accountEmailValueLabel,
                chart, pageLabel, previousPageButton, nextPageButton
        );
    }

    private void performTransfer(TextField accountField, TextField amountField, TextField descriptionField,
                                 Label userNameLabel, Label userEmailLabel, Label balanceValueLabel,
                                 Label incomeValueLabel, Label expenseValueLabel, Label movementCountValueLabel,
                                 Label accountNumberValueLabel, Label agencyValueLabel, Label statusValueLabel,
                                 Label accountOwnerValueLabel, Label accountEmailValueLabel, WebView chart,
                                 Label pageLabel, Button previousPageButton, Button nextPageButton, Label feedbackLabel) {
        runMoneyAction(
                () -> bankApiService.transfer(
                        sessionManager.getAccessToken(),
                        new TransferRequest(accountField.getText(), parseAmount(amountField.getText()), descriptionField.getText())
                ),
                "Transferencia realizada",
                "A transferencia foi concluida com sucesso.",
                feedbackLabel,
                new TextField[]{accountField, amountField, descriptionField},
                userNameLabel, userEmailLabel, balanceValueLabel, incomeValueLabel, expenseValueLabel, movementCountValueLabel,
                accountNumberValueLabel, agencyValueLabel, statusValueLabel, accountOwnerValueLabel, accountEmailValueLabel,
                chart, pageLabel, previousPageButton, nextPageButton
        );
    }

    private void runMoneyAction(TransactionAction action, String modalTitle, String successMessage, Label feedbackLabel, TextField[] fieldsToClear,
                                Label userNameLabel, Label userEmailLabel, Label balanceValueLabel, Label incomeValueLabel,
                                Label expenseValueLabel, Label movementCountValueLabel, Label accountNumberValueLabel,
                                Label agencyValueLabel, Label statusValueLabel, Label accountOwnerValueLabel,
                                Label accountEmailValueLabel, WebView chart, Label pageLabel,
                                Button previousPageButton, Button nextPageButton) {
        try {
            feedbackLabel.setText("Processando operacao...");

            UiExecutor.runAsync(
                    action::execute,
                    response -> {
                        clearFields(fieldsToClear);
                        feedbackLabel.setText(successMessage);
                        AppModal.showInfo(modalTitle, successMessage);
                        loadAll(
                                userNameLabel, userEmailLabel, balanceValueLabel, incomeValueLabel, expenseValueLabel, movementCountValueLabel,
                                accountNumberValueLabel, agencyValueLabel, statusValueLabel, accountOwnerValueLabel, accountEmailValueLabel,
                                chart, pageLabel, previousPageButton, nextPageButton, feedbackLabel
                        );
                    },
                    error -> showError(feedbackLabel, error, "Nao foi possivel concluir a operacao.")
            );
        } catch (NumberFormatException exception) {
            String message = "Informe um valor numerico valido.";
            feedbackLabel.setText(message);
            AppModal.showError("Valor invalido", message);
        }
    }

    private void showError(Label feedbackLabel, Throwable error, String fallbackMessage) {
        String message = error instanceof ApiException ? error.getMessage() : fallbackMessage;
        feedbackLabel.setText(message);
        AppModal.showError("Erro", message);
    }

    private BigDecimal parseAmount(String value) {
        return new BigDecimal(value.replace(",", ".").trim());
    }

    private boolean contains(String value, String search) {
        return value != null && value.toLowerCase().contains(search);
    }

    private boolean isIncome(String type) {
        return "DEPOSITO".equals(type) || "TRANSFERENCIA_ENTRADA".equals(type);
    }

    private boolean isExpense(String type) {
        return "SAQUE".equals(type) || "TRANSFERENCIA_SAIDA".equals(type);
    }

    private String blank(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private String formatType(String type) {
        return switch (type) {
            case "DEPOSITO" -> "Deposito";
            case "SAQUE" -> "Saque";
            case "TRANSFERENCIA_ENTRADA" -> "Transferencia entrada";
            case "TRANSFERENCIA_SAIDA" -> "Transferencia saida";
            default -> type;
        };
    }

    private String formatDate(String value) {
        try {
            return OffsetDateTime.parse(value).format(dateFormatter);
        } catch (Exception ignored) {
            return value;
        }
    }

    private void clearFields(TextField... fields) {
        for (TextField field : fields) {
            if (field != null) {
                field.clear();
            }
        }
    }

    @FunctionalInterface
    private interface TransactionAction {
        ApiResponse<TransactionResponse> execute();
    }
}

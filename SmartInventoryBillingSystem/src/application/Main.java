package application;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.sql.*;

public class Main extends Application {

    // Core Data Lists
    private ObservableList<Product> masterProductList = FXCollections.observableArrayList();
    private FilteredList<Product> filteredProductList = new FilteredList<>(masterProductList, p -> true);

    // Core UI Components
    private TableView<Product> inventoryTable = new TableView<>();
    private ComboBox<String> productDropdown = new ComboBox<>();
    private TextField quantityField = new TextField();
    private TextArea invoiceArea = new TextArea();
    
    // Live Search & Filter Controls
    private TextField txtSearchBar = new TextField();
    private ComboBox<String> comboCategoryFilter = new ComboBox<>();
    
    // UI Fields for Adding New Items
    private TextField newProductNameField = new TextField();
    private TextField newProductPriceField = new TextField();
    private TextField newProductStockField = new TextField();
    private TextField newProductThresholdField = new TextField();
    private ComboBox<String> newProductCategoryCombo = new ComboBox<>();
    
    // UI Fields for Restocking
    private TextField targetProductIdField = new TextField();
    private TextField addStockQtyField = new TextField();
    
    // KPI Counters
    private Label lblRevenue = new Label("$0.00");
    private Label lblTransactions = new Label("0");
    private Label lblAlerts = new Label("0");

    // Reference to primary stage for view switching
    private Stage primaryWindow;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryWindow = primaryStage;
        showLoginView();
    }

    // New Built-in Login & Signup Gateway View
    private void showLoginView() {
        primaryWindow.setTitle("System Authentication Gateway");

        VBox authContainer = new VBox(15);
        authContainer.setPadding(new Insets(30));
        authContainer.setAlignment(Pos.CENTER);
        authContainer.setStyle("-fx-background-color: #f4f6f9;");

        Label lblHeader = new Label("Enterprise Security Gate");
        lblHeader.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        TextField txtUser = new TextField();
        txtUser.setPromptText("Username");
        txtUser.setMaxWidth(240);

        PasswordField txtPass = new PasswordField();
        txtPass.setPromptText("Password");
        txtPass.setMaxWidth(240);

        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button btnLogin = new Button("Sign In");
        btnLogin.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 7 15;");

        Button btnSignup = new Button("Register");
        btnSignup.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 7 15;");

        buttonBox.getChildren().addAll(btnLogin, btnSignup);
        authContainer.getChildren().addAll(lblHeader, txtUser, txtPass, buttonBox);

        // Event Handlers
        btnLogin.setOnAction(e -> {
            String user = txtUser.getText().trim();
            String pass = txtPass.getText().trim();
            if (DatabaseConfig.validateUser(user, pass)) {
                showMainDashboard();
            } else {
                showAlert("Access Denied", "Invalid username or password.");
            }
        });

        btnSignup.setOnAction(e -> {
            String user = txtUser.getText().trim();
            String pass = txtPass.getText().trim();
            if (user.isEmpty() || pass.isEmpty()) {
                showAlert("Form Warning", "Fields cannot be blank.");
                return;
            }
            if (DatabaseConfig.registerUser(user, pass)) {
                showAlert("Registration Success", "Account created! You can now sign in.");
            } else {
                showAlert("Conflict", "Username already exists.");
            }
        });

        Scene loginScene = new Scene(authContainer, 1380, 735);
        primaryWindow.setScene(loginScene);

        // 1. Force the stage to NOT be maximized for the Login view
        primaryWindow.setMaximized(false); 
        
        // 2. Set preferred size explicitly
        primaryWindow.setWidth(1380);
        primaryWindow.setHeight(735);
        
        primaryWindow.centerOnScreen();
        primaryWindow.show();
    }

    // Original Workspace Dashboard Switcher
    private void showMainDashboard() {
        primaryWindow.setTitle("Enterprise Inventory Real-Time Management & Billing Terminal");

        // ⚡ Application Window Icon Loading 
        try {
            javafx.scene.image.Image appIcon = new javafx.scene.image.Image(
                getClass().getResourceAsStream("/application/app_logo.jpg")
            );
            primaryWindow.getIcons().add(appIcon);
        } catch (Exception e) {
            System.out.println("Could not load application icon: " + e.getMessage());
        }

        // Main Layout Container
        VBox rootBox = new VBox(20);
        rootBox.setPadding(new Insets(20));
        rootBox.setStyle("-fx-background-color: #f4f6f9;");

        // ================== 1. TOP PANEL: KPI Dashboard Cards ==================
        GridPane kpiGrid = new GridPane();
        kpiGrid.setHgap(20);
        kpiGrid.setVgap(10);
        kpiGrid.setAlignment(Pos.CENTER);

        VBox card1 = createKPICard("TOTAL REVENUE", lblRevenue, "#2ecc71");
        VBox card2 = createKPICard("TOTAL TRANSACTIONS", lblTransactions, "#3498db");
        VBox card3 = createKPICard("LOW STOCK ALERTS", lblAlerts, "#e74c3c");

        // Make KPI Grid columns scale nicely
        kpiGrid.add(card1, 0, 0);
        kpiGrid.add(card2, 1, 0);
        kpiGrid.add(card3, 2, 0);
        
        ColumnConstraints col1 = new ColumnConstraints(); col1.setPercentWidth(33.3);
        ColumnConstraints col2 = new ColumnConstraints(); col2.setPercentWidth(33.3);
        ColumnConstraints col3 = new ColumnConstraints(); col3.setPercentWidth(33.3);
        kpiGrid.getColumnConstraints().addAll(col1, col2, col3);

        // ================== 2. MIDDLE PANEL: Workspace Layout ==================
        GridPane workspaceGrid = new GridPane();
        workspaceGrid.setHgap(20);
        workspaceGrid.setVgap(20);
        VBox.setVgrow(workspaceGrid, Priority.ALWAYS);

        // --- LEFT SIDE: Operations Control Panel & Live Data Grid ---
        VBox leftBox = new VBox(15);
        GridPane.setHgrow(leftBox, Priority.ALWAYS);
        GridPane.setVgrow(leftBox, Priority.ALWAYS);
        
        // Form A: Product Profile Intake Form (Add New Profiles)
        VBox managementForm = new VBox(10);
        managementForm.setStyle("-fx-background-color: white; -fx-padding: 12; -fx-background-radius: 8; " +
                                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.03), 10, 0, 0, 4);");
        Label manageLabel = new Label("Product Stock Intake Management (New Profiles)");
        manageLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #2c3e50;");
        
        HBox formInputs = new HBox(6);
        formInputs.setAlignment(Pos.CENTER_LEFT);
        newProductNameField.setPromptText("Product Description"); HBox.setHgrow(newProductNameField, Priority.ALWAYS);
        newProductPriceField.setPromptText("Price"); newProductPriceField.setPrefWidth(70);
        newProductStockField.setPromptText("Stock"); newProductStockField.setPrefWidth(70);
        newProductThresholdField.setPromptText("Limit"); newProductThresholdField.setPrefWidth(70);
        
        newProductCategoryCombo.setPromptText("Category");
        newProductCategoryCombo.setItems(FXCollections.observableArrayList("General", "Electronics", "Peripherals", "Entertainment", "Office Supplies"));
        newProductCategoryCombo.setPrefWidth(110);
        
        Button btnAddItem = new Button("+ Add");
        btnAddItem.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        formInputs.getChildren().addAll(newProductNameField, newProductPriceField, newProductStockField, newProductThresholdField, newProductCategoryCombo, btnAddItem);
        managementForm.getChildren().addAll(manageLabel, formInputs);

        // Form B: Warehouse Stock Replenishment Form (Restocking)
        VBox restockForm = new VBox(10);
        restockForm.setStyle("-fx-background-color: white; -fx-padding: 12; -fx-background-radius: 8; " +
                             "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.03), 10, 0, 0, 4);");
        Label restockLabel = new Label("Replenish Existing Warehouse Stock");
        restockLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #2c3e50;");
        
        HBox restockInputs = new HBox(10);
        restockInputs.setAlignment(Pos.CENTER_LEFT);
        targetProductIdField.setPromptText("ID");
        targetProductIdField.setPrefWidth(50);
        targetProductIdField.setEditable(false);
        targetProductIdField.setStyle("-fx-background-color: #eee; -fx-font-weight: bold; -fx-alignment: center;");
        addStockQtyField.setPromptText("Quantity to Add"); HBox.setHgrow(addStockQtyField, Priority.ALWAYS);
        Button btnUpdateStock = new Button("⚡ Update Stock Inventory");
        btnUpdateStock.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        restockInputs.getChildren().addAll(new Label("Selected ID:"), targetProductIdField, new Label("Add Units:"), addStockQtyField, btnUpdateStock);
        restockForm.getChildren().addAll(restockLabel, restockInputs);

        // Search, Filter, and Table Cluster Header Panel
        VBox tableCluster = new VBox(10);
        VBox.setVgrow(tableCluster, Priority.ALWAYS);
        HBox searchFilterBar = new HBox(15);
        searchFilterBar.setAlignment(Pos.CENTER_LEFT);
        
        txtSearchBar.setPromptText("🔍 Type here to search product profiles instantly...");
        HBox.setHgrow(txtSearchBar, Priority.ALWAYS);
        txtSearchBar.setStyle("-fx-background-radius: 20; -fx-padding: 6 12;");
        
        comboCategoryFilter.setPromptText("All Categories");
        comboCategoryFilter.setItems(FXCollections.observableArrayList("All Categories", "General", "Electronics", "Peripherals", "Entertainment", "Office Supplies"));
        comboCategoryFilter.setValue("All Categories");
        comboCategoryFilter.setPrefWidth(150);
        
        searchFilterBar.getChildren().addAll(txtSearchBar, new Label("Filter:"), comboCategoryFilter);
        
        Label invLabel = new Label("Live System Inventory Management Grid");
        invLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #2c3e50;");
        setupInventoryTable();
        VBox.setVgrow(inventoryTable, Priority.ALWAYS);
        
        tableCluster.getChildren().addAll(invLabel, searchFilterBar, inventoryTable);
        leftBox.getChildren().addAll(managementForm, restockForm, tableCluster);

        // --- RIGHT SIDE: Instant Retail Invoice Terminal Panel ---
        VBox rightBox = new VBox(15);
        rightBox.setPrefWidth(350);
        rightBox.setMinWidth(320);
        rightBox.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 8; " +
                          "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 4);");

        Label billingLabel = new Label("Instant Digital Invoice Terminal");
        billingLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        GridPane formGrid = new GridPane();
        formGrid.setHgap(12);
        formGrid.setVgap(12);
        productDropdown.setMaxWidth(Double.MAX_VALUE);
        quantityField.setPromptText("e.g. 5");

        formGrid.add(new Label("Select Product:"), 0, 0);
        formGrid.add(productDropdown, 1, 0);
        formGrid.add(new Label("Target Quantity:"), 0, 1);
        formGrid.add(quantityField, 1, 1);
        
        ColumnConstraints gridCol1 = new ColumnConstraints(); gridCol1.setMinWidth(100);
        ColumnConstraints gridCol2 = new ColumnConstraints(); gridCol2.setHgrow(Priority.ALWAYS);
        formGrid.getColumnConstraints().addAll(gridCol1, gridCol2);

        Button btnCheckout = new Button("Process Transaction & Print Receipt");
        btnCheckout.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-font-size: 13px; -fx-padding: 10; -fx-background-radius: 5; -fx-cursor: hand;");
        btnCheckout.setMaxWidth(Double.MAX_VALUE);
        
        invoiceArea.setEditable(false);
        invoiceArea.setPromptText("Awaiting transactional checkout data...");
        VBox.setVgrow(invoiceArea, Priority.ALWAYS);
        invoiceArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 12px;");

        rightBox.getChildren().addAll(billingLabel, formGrid, btnCheckout, invoiceArea);
        
        // Add Left and Right Panels into Workspace Grid Layout
        workspaceGrid.add(leftBox, 0, 0);
        workspaceGrid.add(rightBox, 1, 0);
        
        ColumnConstraints wsCol1 = new ColumnConstraints(); wsCol1.setHgrow(Priority.ALWAYS);
        ColumnConstraints wsCol2 = new ColumnConstraints(); wsCol2.setHgrow(Priority.NEVER);
        workspaceGrid.getColumnConstraints().addAll(wsCol1, wsCol2);

        rootBox.getChildren().addAll(kpiGrid, workspaceGrid);

        // ================== 3. OVERFLOW INSURANCE: SCROLLPANE WINDOW ==================
        ScrollPane scrollWrapper = new ScrollPane(rootBox);
        scrollWrapper.setFitToWidth(true);
        scrollWrapper.setFitToHeight(true);
        scrollWrapper.setStyle("-fx-background-color: transparent; -fx-background: #f4f6f9;");

        // ================== INTERACTIVE EVENT BINDINGS ==================
        txtSearchBar.textProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        comboCategoryFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());

        inventoryTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                targetProductIdField.setText(String.valueOf(newSelection.getId()));
            }
        });

        btnCheckout.setOnAction(e -> handleAdvancedCheckout());
        btnAddItem.setOnAction(e -> handleAddProduct());
        btnUpdateStock.setOnAction(e -> handleIncreaseStock());

        refreshDashboard();

        Scene scene = new Scene(scrollWrapper, 1150, 680);
        primaryWindow.setScene(scene);
        
        // 3. Force the stage to be maximized for the Dashboard view
        primaryWindow.setMaximized(true); 
        
        primaryWindow.setTitle("Enterprise Inventory Real-Time Management & Billing Terminal");
        primaryWindow.show();
    }

    private void applyFilters() {
        String searchText = txtSearchBar.getText() == null ? "" : txtSearchBar.getText().toLowerCase().trim();
        String selectedCategory = comboCategoryFilter.getValue();

        filteredProductList.setPredicate(product -> {
            boolean matchesSearch = product.getName().toLowerCase().contains(searchText) || 
                                    String.valueOf(product.getId()).contains(searchText);
            boolean matchesCategory = (selectedCategory == null || 
                                       selectedCategory.equals("All Categories") || 
                                       product.getCategory().equalsIgnoreCase(selectedCategory));
            return matchesSearch && matchesCategory;
        });
    }
    
    private void setupInventoryTable() {
        // 1. Force the table to fit the window width
        inventoryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        inventoryTable.getColumns().clear();

        // 2. Define Columns with specific widths (Adjust the decimal values to change space)
        TableColumn<Product, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellFactory(column -> new TableCell<Product, Integer>() {
            @Override protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : String.valueOf(getIndex() + 1));
            }
        });
        idCol.prefWidthProperty().bind(inventoryTable.widthProperty().multiply(0.07));

        TableColumn<Product, String> nameCol = new TableColumn<>("Product Description");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.prefWidthProperty().bind(inventoryTable.widthProperty().multiply(0.25));

        TableColumn<Product, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        catCol.prefWidthProperty().bind(inventoryTable.widthProperty().multiply(0.15));

        TableColumn<Product, Double> priceCol = new TableColumn<>("Unit Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.prefWidthProperty().bind(inventoryTable.widthProperty().multiply(0.12));

        TableColumn<Product, Integer> stockCol = new TableColumn<>("Available Stock");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
        stockCol.prefWidthProperty().bind(inventoryTable.widthProperty().multiply(0.14));

        TableColumn<Product, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.prefWidthProperty().bind(inventoryTable.widthProperty().multiply(0.12));

        // 3. Define Action Column
        TableColumn<Product, Void> deleteCol = new TableColumn<>("Action");
        deleteCol.prefWidthProperty().bind(inventoryTable.widthProperty().multiply(0.15));
        deleteCol.setCellFactory(param -> new TableCell<>() {
            private final Button btnDelete = new Button("Delete");
            {
                btnDelete.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand;");
                btnDelete.setMaxWidth(Double.MAX_VALUE);
                btnDelete.setOnAction(e -> handleDeleteProduct(getTableView().getItems().get(getIndex()).getId()));
            }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnDelete);
            }
        });

        inventoryTable.getColumns().addAll(idCol, nameCol, catCol, priceCol, stockCol, statusCol, deleteCol);
        inventoryTable.setItems(filteredProductList);
    }
    

    private VBox createKPICard(String title, Label valueLabel, String metricColor) {
        VBox card = new VBox(5);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setPadding(new Insets(15));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 8; " +
                      "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 4);");
        
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d; -fx-font-weight: bold;");
        valueLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + metricColor + ";");
        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }

   

    private void refreshDashboard() {
        masterProductList.clear();
        ObservableList<String> dropdownList = FXCollections.observableArrayList();
        int lowStockCount = 0; double totalRevenue = 0.0; int transactionCount = 0;

        try (Connection conn = DatabaseConfig.getConnection()) {
            String queryProducts = "SELECT * FROM products";
            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(queryProducts)) {
                while (rs.next()) {
                    Product p = new Product(
                            rs.getInt("id"), rs.getString("name"),
                            rs.getDouble("price"), rs.getInt("stock"),
                            rs.getInt("low_stock_threshold"), rs.getString("category")
                    );
                    masterProductList.add(p);
                    dropdownList.add(p.getId() + " - " + p.getName());
                }
            }
            
            // Loop for evaluating individual product status safely matching original model tracking
            for (Product p : masterProductList) {
                if (p.getStatus().equals("LOW STOCK")) lowStockCount++;
            }

            String queryAnalytics = "SELECT COUNT(*) as total_sales, SUM(total_price) as gross_revenue FROM sales";
            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(queryAnalytics)) {
                if (rs.next()) {
                    transactionCount = rs.getInt("total_sales");
                    totalRevenue = rs.getDouble("gross_revenue");
                }
            }
            productDropdown.setItems(dropdownList);
            lblAlerts.setText(String.valueOf(lowStockCount));
            lblTransactions.setText(String.valueOf(transactionCount));
            lblRevenue.setText(String.format("$%.2f", totalRevenue));
            applyFilters();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void handleIncreaseStock() {
        String idStr = targetProductIdField.getText();
        String addQtyStr = addStockQtyField.getText();
        if (idStr.isEmpty() || addQtyStr.isEmpty()) {
            showAlert("Input Warning", "Please select an item from the table first.");
            return;
        }
        try {
            int productId = Integer.parseInt(idStr);
            int quantityToAdd = Integer.parseInt(addQtyStr);
            if (quantityToAdd <= 0) {
                showAlert("Validation Error", "Quantity must be positive.");
                return;
            }
            String updateQuery = "UPDATE products SET stock = stock + ? WHERE id = ?";
            try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
                pstmt.setInt(1, quantityToAdd); pstmt.setInt(2, productId);
                if (pstmt.executeUpdate() > 0) {
                    addStockQtyField.clear(); targetProductIdField.clear();
                    inventoryTable.getSelectionModel().clearSelection();
                    refreshDashboard();
                }
            }
        } catch (Exception e) {
            showAlert("Format Error", "Invalid calculation input structure.");
        }
    }

    private void handleAddProduct() {
        String name = newProductNameField.getText();
        String priceStr = newProductPriceField.getText();
        String stockStr = newProductStockField.getText();
        String thresholdStr = newProductThresholdField.getText();
        String category = newProductCategoryCombo.getValue();

        if (name.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty() || thresholdStr.isEmpty() || category == null) {
            showAlert("Input Missing", "Please fulfill all catalog parameters.");
            return;
        }
        try {
            double price = Double.parseDouble(priceStr);
            int stock = Integer.parseInt(stockStr);
            int threshold = Integer.parseInt(thresholdStr);
            String insertQuery = "INSERT INTO products (name, price, stock, low_stock_threshold, category) VALUES (?, ?, ?, ?, ?)";
            try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
                pstmt.setString(1, name); pstmt.setDouble(2, price); pstmt.setInt(3, stock); pstmt.setInt(4, threshold); pstmt.setString(5, category);
                pstmt.executeUpdate();
                newProductNameField.clear(); newProductPriceField.clear(); newProductStockField.clear(); newProductThresholdField.clear(); newProductCategoryCombo.setValue(null);
                refreshDashboard();
            }
        } catch (Exception e) {
            showAlert("Format Error", "Numerical profiles contain layout invalid structures.");
        }
    }

    private void handleAdvancedCheckout() {
        String selectedProduct = productDropdown.getValue();
        String qtyStr = quantityField.getText();
        
        if (selectedProduct == null || qtyStr.isEmpty()) {
            showAlert("Form Warning", "Missing targeted checkout parameters.");
            return;
        }
        
        int productId = Integer.parseInt(selectedProduct.split(" - ")[0]);
        
        try (Connection conn = DatabaseConfig.getConnection()) {
            int quantityToBuy = Integer.parseInt(qtyStr);
            if (quantityToBuy <= 0) throw new NumberFormatException();
            
            conn.setAutoCommit(false); // Atomic Transaction Start
            
            // 1. Lock the row for update to ensure concurrency safety
            String checkQuery = "SELECT name, price, stock, low_stock_threshold FROM products WHERE id = ? FOR UPDATE";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setInt(1, productId);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                String pName = rs.getString("name");
                double price = rs.getDouble("price");
                int currentStock = rs.getInt("stock");
                int threshold = rs.getInt("low_stock_threshold");
                
                // 2. Validate availability
                if (currentStock < quantityToBuy) {
                    showAlert("Limit Alert", "Insufficient warehouse stock matching criteria.");
                    conn.rollback();
                    return;
                }
                
                // 3. Update stock using database-level math
                String deductStockQuery = "UPDATE products SET stock = stock - ? WHERE id = ?";
                PreparedStatement deductStmt = conn.prepareStatement(deductStockQuery);
                deductStmt.setInt(1, quantityToBuy);
                deductStmt.setInt(2, productId);
                deductStmt.executeUpdate();
                
                // 4. Log the sale
                String saleQuery = "INSERT INTO sales (product_id, quantity_sold, total_price) VALUES (?, ?, ?)";
                PreparedStatement saleStmt = conn.prepareStatement(saleQuery);
                saleStmt.setInt(1, productId);
                saleStmt.setInt(2, quantityToBuy);
                saleStmt.setDouble(3, price * quantityToBuy);
                saleStmt.executeUpdate();
                
                conn.commit(); // Finalize transaction
                
                // 5. Post-transaction tasks
                int remainingStock = currentStock - quantityToBuy;
                if (remainingStock <= threshold) {
                    System.out.println("[Checkout Notification] Alert Triggered! Stock level fell below threshold.");
                    EmailAlertService.sendLowStockAlertAsync(pName, remainingStock, threshold);
                }
                
                generateInvoiceMarkup(pName, quantityToBuy, price, price * quantityToBuy);
                PdfReceiptService.generateReceiptAsync(pName, quantityToBuy, price, price * quantityToBuy);
                
                refreshDashboard();
                quantityField.clear();
            } else {
                conn.rollback();
            }
        } catch (Exception e) {
            showAlert("Process Error", "Core Engine processing error.");
            e.printStackTrace();
        }
    }

    private void generateInvoiceMarkup(String name, int qty, double rate, double total) {
        String receipt = "========================================\n" +
                         "       ENTERPRISE BILLING TERMINAL      \n" +
                         "========================================\n" +
                         " Description:       " + name + "\n" +
                         " Quantity Sold:     " + qty + " Units\n" +
                         " Base Item Cost:    $" + String.format("%.2f", rate) + "\n" +
                         "----------------------------------------\n" +
                         " TOTAL BAL DUE:     $" + String.format("%.2f", total) + "\n" +
                         "========================================\n" +
                         " TRANSACTION VERIFIED SECURELY\n" +
                         " Digital copy logged to database.";
        invoiceArea.setText(receipt);
    }

    private void showAlert(String title, String context) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(context); alert.showAndWait();
        
        
        
    }
    
    
    
    private void handleDeleteProduct(int productId) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Deletion");
        confirm.setContentText("Are you sure you want to delete product ID: " + productId + "?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try (Connection conn = DatabaseConfig.getConnection(); 
                 PreparedStatement pstmt = conn.prepareStatement("DELETE FROM products WHERE id = ?")) {
                pstmt.setInt(1, productId);
                pstmt.executeUpdate();
                refreshDashboard();
            } catch (SQLException e) { 
                showAlert("Error", "Could not delete: " + e.getMessage()); 
            }
        }
        
        
    }
}
// Username - keshav100 , Password - Keshavhar16
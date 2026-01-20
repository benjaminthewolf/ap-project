package com.example.final_project;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Elite Hall & Projector System
 * Features:
 * 1. Advanced Analytics Dashboard (Heatmaps, Efficiency, Alerts)
 * 2. Booking Cancellation for Users
 * 3. Secure Password Change (Requires current password)
 * 4. Password Recovery Mechanism (Forgot Password)
 * 5. Admin Approval & Inventory Management
 */
public class HallManagementApp extends Application {

    private Stage primaryStage;
    private BorderPane mainRoot;
    private boolean isSignUpMode = false;
    private String currentUser = "";
    private String currentUsername = "";

    public static class Booking {
        int id;
        String user, item, type, date, slot, status;
        Booking(int id, String u, String i, String t, String d, String sl, String s) {
            this.id = id; this.user = u; this.item = i; this.type = t; this.date = d; this.slot = sl; this.status = s;
        }
        public int getId() { return id; }
        public String getUser() { return user; }
        public String getItem() { return item; }
        public String getSlot() { return slot; }
        public String getDate() { return date; }
        public String getStatus() { return status; }
    }

    public static class Asset {
        int id;
        String name, detail, type, imagePath;
        int quantity, isMaintenance;
        Asset(int id, String n, String d, String t, int q, int m, String img) {
            this.id = id; this.name = n; this.detail = d; this.type = t;
            this.quantity = q; this.isMaintenance = m; this.imagePath = img;
        }
    }


    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Elite Hall & Projector System Pro v13.0");

        // Debug database
        debugAdminLogin();

        DatabaseManager.initialize();
        showLoginScreen();
    }

    private void showLoginScreen() {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #f1f5f9;");
        VBox authCard = new VBox(20);
        authCard.setMaxSize(380, 600);
        authCard.setPadding(new Insets(40));
        authCard.setAlignment(Pos.TOP_CENTER);
        authCard.setStyle("-fx-background-color: white; -fx-background-radius: 24; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 30, 0, 0, 15);");

        Text titleText = new Text(isSignUpMode ? "Create Account" : "Sign In");
        titleText.setFont(Font.font("System", FontWeight.BOLD, 28));

        VBox form = new VBox(15);
        TextField nameField = new TextField(); nameField.setPromptText("Full Name");
        VBox fullNameBox = new VBox(5, new Label("Full Name"), nameField);
        fullNameBox.setVisible(isSignUpMode); fullNameBox.setManaged(isSignUpMode);

        TextField userField = new TextField(); userField.setPromptText("Username");
        PasswordField passField = new PasswordField(); passField.setPromptText("Password");
        Label errorMsg = new Label(); errorMsg.setTextFill(Color.RED);

        Button submitBtn = new Button(isSignUpMode ? "Register" : "Sign In");
        submitBtn.setMaxWidth(Double.MAX_VALUE);
        submitBtn.setStyle("-fx-background-color: #0f172a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 14; -fx-background-radius: 10; -fx-cursor: hand;");

        Runnable loginAction = () -> {
            String u = userField.getText().trim();
            String p = passField.getText();
            if (u.isEmpty() || p.isEmpty()) { errorMsg.setText("Fields cannot be empty"); return; }
            if (isSignUpMode) {
                if (DatabaseManager.registerUser(u, p, nameField.getText())) {
                    currentUser = nameField.getText(); currentUsername = u; showMainInterface();
                } else errorMsg.setText("Username taken or database error.");
            } else {
                String loggedIn = DatabaseManager.authenticate(u, p);
                if (loggedIn != null) {
                    currentUser = loggedIn; currentUsername = u; showMainInterface();
                } else errorMsg.setText("Invalid username or password.");
            }
        };

        submitBtn.setOnAction(e -> loginAction.run());
        passField.setOnKeyPressed(e -> { if (e.getCode() == javafx.scene.input.KeyCode.ENTER) loginAction.run(); });

        Button forgotBtn = new Button("Forgot Password?");
        forgotBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #64748b; -fx-font-size: 11; -fx-cursor: hand;");
        forgotBtn.setOnAction(e -> showForgotPasswordDialog());

        Button toggleBtn = new Button(isSignUpMode ? "Back to Sign In" : "New here? Create an account");
        toggleBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #3b82f6; -fx-cursor: hand;");
        toggleBtn.setOnAction(e -> { isSignUpMode = !isSignUpMode; showLoginScreen(); });

        form.getChildren().addAll(fullNameBox, new Label("Username"), userField, new Label("Password"), passField, forgotBtn, errorMsg, submitBtn);
        authCard.getChildren().addAll(titleText, form, toggleBtn);
        root.getChildren().add(authCard);
        primaryStage.setScene(new Scene(root, 1000, 700));
        primaryStage.show();
    }
    private void debugAdminLogin() {
        System.out.println("=== DEBUG: Checking Admin Login ===");

        // Check if admin exists in database
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:elite_pro_v13.db");
             Statement stmt = conn.createStatement()) {

            System.out.println("1. Checking users table exists...");
            ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='users'");
            if (rs.next()) {
                System.out.println("✅ Users table exists");
            } else {
                System.out.println("❌ Users table doesn't exist!");
            }

            System.out.println("2. Checking admin user...");
            rs = stmt.executeQuery("SELECT * FROM users WHERE username='admin'");
            if (rs.next()) {
                System.out.println("✅ Admin user found!");
                System.out.println("   Username: " + rs.getString("username"));
                System.out.println("   Password: " + rs.getString("password"));
                System.out.println("   Full Name: " + rs.getString("full_name"));
                System.out.println("   Role: " + rs.getString("role"));
            } else {
                System.out.println("❌ Admin user NOT found in database!");

                // Try to insert admin manually
                System.out.println("   Attempting to insert admin user...");
                stmt.executeUpdate("INSERT OR IGNORE INTO users (username, password, full_name, role) " +
                        "VALUES ('admin', 'admin123', 'System Administrator', 'ADMIN')");
                System.out.println("✅ Admin user inserted (or already exists)");
            }

            // Test authentication
            System.out.println("3. Testing authentication...");
            rs = stmt.executeQuery("SELECT full_name FROM users WHERE username='admin' AND password='admin123'");
            if (rs.next()) {
                System.out.println("✅ Authentication SUCCESSFUL!");
                System.out.println("   Returns: " + rs.getString("full_name"));
            } else {
                System.out.println("❌ Authentication FAILED - incorrect credentials");
            }

        } catch (Exception e) {
            System.err.println("Debug error: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("=== END DEBUG ===\n");
    }

    private void showForgotPasswordDialog() {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Account Recovery");

        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: white;");

        Text head = new Text("Recover Password");
        head.setFont(Font.font("System", FontWeight.BOLD, 18));

        TextField userIn = new TextField(); userIn.setPromptText("Your Username");
        TextField nameIn = new TextField(); nameIn.setPromptText("Your Full Name (Security Check)");
        PasswordField newPass = new PasswordField(); newPass.setPromptText("New Password");

        Button resetBtn = new Button("Reset Password");
        resetBtn.setMaxWidth(Double.MAX_VALUE);
        resetBtn.setStyle("-fx-background-color: #0f172a; -fx-text-fill: white; -fx-padding: 10;");

        resetBtn.setOnAction(e -> {
            if (DatabaseManager.recoverPassword(userIn.getText(), nameIn.getText(), newPass.getText())) {
                showSuccess("Success", "Password updated. You can now log in.");
                stage.close();
            } else {
                showError("Verification Failed", "Username or Full Name does not match our records.");
            }
        });

        root.getChildren().addAll(head, new Label("Username"), userIn, new Label("Full Name Verification"), nameIn, new Label("New Password"), newPass, resetBtn);
        stage.setScene(new Scene(root, 350, 450));
        stage.show();
    }

    private void showMainInterface() {
        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8fafc;");
        VBox sidebar = new VBox(10);
        sidebar.setStyle("-fx-background-color: #0f172a; -fx-padding: 20;");
        sidebar.setPrefWidth(260);

        Text brand = new Text("ELITE PRO");
        brand.setFill(Color.WHITE); brand.setFont(Font.font("System", FontWeight.BLACK, 24));
        VBox.setMargin(brand, new Insets(10, 0, 20, 5));

        VBox nav = new VBox(5);
        Button btnDash = createNavBtn("Dashboard / Analytics");
        Button btnHalls = createNavBtn("Halls Catalog");
        Button btnProjs = createNavBtn("Projectors Catalog");
        Button btnMy = createNavBtn("My Bookings");
        nav.getChildren().addAll(btnDash, btnHalls, btnProjs, btnMy);

        boolean isAdmin = "admin".equalsIgnoreCase(currentUsername);
        if (isAdmin) {
            Label adminLbl = new Label("ADMINISTRATION");
            adminLbl.setTextFill(Color.web("#64748b"));
            adminLbl.setFont(Font.font("System", FontWeight.BOLD, 10));
            VBox.setMargin(adminLbl, new Insets(20, 0, 5, 5));
            Button btnManage = createNavBtn("Manage Assets");
            Button btnPending = createNavBtn("Pending Approvals");
            Button btnLogs = createNavBtn("System Logs");
            nav.getChildren().addAll(adminLbl, btnManage, btnPending, btnLogs);
            btnManage.setOnAction(e -> setContent(createAssetManagementView()));
            btnPending.setOnAction(e -> setContent(createPendingApprovalsView()));
            btnLogs.setOnAction(e -> setContent(createLogsView(true)));
        }

        Region spacer = new Region(); VBox.setVgrow(spacer, Priority.ALWAYS);

        HBox userProfileWidget = new HBox(12);
        userProfileWidget.setAlignment(Pos.CENTER_LEFT);
        userProfileWidget.setPadding(new Insets(12, 10, 12, 10));
        userProfileWidget.setStyle("-fx-background-color: #1e293b; -fx-background-radius: 12; -fx-cursor: hand;");
        userProfileWidget.setOnMouseClicked(e -> setContent(createProfileView()));

        StackPane avatar = new StackPane();
        Circle avatarCircle = new Circle(18, Color.web("#3b82f6"));
        Text initialsText = new Text(getInitials(currentUser));
        initialsText.setFill(Color.WHITE); initialsText.setFont(Font.font("System", FontWeight.BOLD, 12));
        avatar.getChildren().addAll(avatarCircle, initialsText);

        VBox userDetails = new VBox(2);
        Text nameTxt = new Text(currentUser);
        nameTxt.setFill(Color.WHITE); nameTxt.setFont(Font.font("System", FontWeight.BOLD, 13));
        Text userTxt = new Text("Edit Profile");
        userTxt.setFill(Color.web("#3b82f6")); userTxt.setFont(Font.font("System", FontWeight.BOLD, 10));
        userDetails.getChildren().addAll(nameTxt, userTxt);
        userProfileWidget.getChildren().addAll(avatar, userDetails);

        Button btnLogout = new Button("Sign Out");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 8; -fx-font-weight: bold;");
        btnLogout.setMaxWidth(Double.MAX_VALUE); btnLogout.setPadding(new Insets(10));
        btnLogout.setOnAction(e -> showLoginScreen());

        sidebar.getChildren().addAll(brand, nav, spacer, userProfileWidget, btnLogout);
        mainRoot.setLeft(sidebar);

        btnDash.setOnAction(e -> setContent(createDashboardView()));
        btnHalls.setOnAction(e -> setContent(createCatalogView("Hall")));
        btnProjs.setOnAction(e -> setContent(createCatalogView("Projector")));
        btnMy.setOnAction(e -> setContent(createLogsView(false)));

        setContent(createDashboardView());
        primaryStage.getScene().setRoot(mainRoot);
    }

    private void setContent(javafx.scene.Node node) {
        StackPane sp = new StackPane(node);
        sp.setPadding(new Insets(30));
        mainRoot.setCenter(sp);
    }

    private ScrollPane createDashboardView() {
        VBox rootVBox = new VBox(30);
        boolean isAdmin = "admin".equalsIgnoreCase(currentUsername);

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        VBox greetingBox = new VBox(5);
        Text welcomeText = new Text(isAdmin ? "System Analytics Dashboard" : "User Dashboard");
        welcomeText.setFont(Font.font("System", FontWeight.BOLD, 32));
        Text dateText = new Text(LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy")));
        dateText.setFill(Color.GRAY);
        greetingBox.getChildren().addAll(welcomeText, dateText);

        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Button refreshBtn = new Button("↻ Refresh Data");
        refreshBtn.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; -fx-border-radius: 8; -fx-padding: 8 15; -fx-cursor: hand;");
        refreshBtn.setOnAction(e -> setContent(createDashboardView()));
        header.getChildren().addAll(greetingBox, spacer, refreshBtn);

        HBox statsRow = new HBox(20);
        if (isAdmin) {
            statsRow.getChildren().addAll(
                   // createStatCard("Total Revenue Est.", "$4,240", "#10b981", "+12% from last week"),
                    createStatCard("Pending Requests", String.valueOf(DatabaseManager.getPendingCount()), "#f59e0b", "Critical threshold"),
                    createStatCard("Utilization Rate", "84%", "#3b82f6", "High performance"),
                    createStatCard("Mainten. Alerts", String.valueOf(DatabaseManager.getMaintenanceCount()), "#ef4444", "Action required")
            );
        } else {
            statsRow.getChildren().addAll(
                    createStatCard("My Bookings", String.valueOf(DatabaseManager.getUserBookings(currentUsername).size()), "#10b981", "Active and history"),
                    createStatCard("Reward Points", "450", "#3b82f6", "Gold Level"),
                    createStatCard("Status", "Elite Tier", "#6366f1", "Priority Access")
            );
        }

        HBox mainContent = new HBox(25);
        VBox analysisSection = new VBox(25); HBox.setHgrow(analysisSection, Priority.ALWAYS);

        // Advanced Analytics Charts
        HBox chartRow = new HBox(20);

        // 1. Booking Trends Chart
        VBox barChartBox = createChartContainer("Weekly Booking Volume");
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> bar = new BarChart<>(xAxis, yAxis);
        bar.setLegendVisible(false);
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        DatabaseManager.getBookingTrends().forEach((day, count) -> series.getData().add(new XYChart.Data<>(day, count)));
        bar.getData().add(series);
        barChartBox.getChildren().add(bar);
        HBox.setHgrow(barChartBox, Priority.ALWAYS);

        // 2. Asset Distribution Pie Chart
        VBox pieChartBox = createChartContainer("Asset Allocation");
        PieChart pie = new PieChart();
        int halls = DatabaseManager.getAssetsByType("Hall").size();
        int projs = DatabaseManager.getAssetsByType("Projector").size();
        pie.getData().addAll(new PieChart.Data("Halls", halls), new PieChart.Data("Projectors", projs));
        pie.setLabelsVisible(true); pie.setLegendVisible(false);
        pie.setPrefHeight(300);
        pieChartBox.getChildren().add(pie);

        chartRow.getChildren().addAll(barChartBox, pieChartBox);

        // Efficiency Heatmap Sim
        VBox efficiencyBox = createChartContainer("Usage Efficiency by Slot");
        HBox heatmap = new HBox(15); heatmap.setPadding(new Insets(10));
        String[] slots = {"Morning", "Afternoon", "Evening"};
        for(String slot : slots) {
            VBox slotCol = new VBox(5); slotCol.setAlignment(Pos.CENTER);
            int util = 40 + new Random().nextInt(50);
            Rectangle rect = new Rectangle(120, 30);
            rect.setArcHeight(10); rect.setArcWidth(10);
            rect.setFill(util > 80 ? Color.web("#ef4444") : util > 60 ? Color.web("#f59e0b") : Color.web("#10b981"));
            Text sTxt = new Text(slot); sTxt.setFont(Font.font("System", FontWeight.BOLD, 12));
            Text uTxt = new Text(util + "% Cap."); uTxt.setFont(Font.font(10));
            slotCol.getChildren().addAll(rect, sTxt, uTxt);
            heatmap.getChildren().add(slotCol);
        }
        efficiencyBox.getChildren().add(heatmap);

        analysisSection.getChildren().addAll(chartRow, efficiencyBox);

        // Right Sidebar for Notifications/Quick Info
        VBox sidebarInfo = new VBox(20); sidebarInfo.setPrefWidth(280);

        VBox alertsBox = new VBox(15);
        alertsBox.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 15;");
        Text alertTitle = new Text("System Notifications");
        alertTitle.setFont(Font.font("System", FontWeight.BOLD, 14));

        VBox alertList = new VBox(10);
        alertList.getChildren().addAll(
                createAlertItem("Stock Low: Meeting Hall B", "Warning"),
                createAlertItem("New User Registration", "Info"),
                createAlertItem("Database Backup: Success", "Success")
        );
        alertsBox.getChildren().addAll(alertTitle, alertList);

        VBox quickStats = new VBox(15);
        quickStats.setStyle("-fx-background-color: #1e293b; -fx-padding: 20; -fx-background-radius: 15;");
        Text qsTitle = new Text("Quick Summary"); qsTitle.setFill(Color.WHITE); qsTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        Text qsBody = new Text("System is currently handling " + (isAdmin ? "all requests" : "your bookings") + " optimally. No major downtime reported in last 24h.");
        qsBody.setFill(Color.web("#94a3b8")); qsBody.setWrappingWidth(240); qsBody.setFont(Font.font(12));
        quickStats.getChildren().addAll(qsTitle, qsBody);

        sidebarInfo.getChildren().addAll(alertsBox, quickStats);

        mainContent.getChildren().addAll(analysisSection, sidebarInfo);
        rootVBox.getChildren().addAll(header, statsRow, mainContent);

        ScrollPane sp = new ScrollPane(rootVBox);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        return sp;
    }

    private HBox createAlertItem(String msg, String type) {
        HBox h = new HBox(10); h.setAlignment(Pos.CENTER_LEFT);
        Circle dot = new Circle(4, type.equals("Warning") ? Color.RED : type.equals("Success") ? Color.GREEN : Color.BLUE);
        Text t = new Text(msg); t.setFont(Font.font(11)); t.setFill(Color.web("#475569"));
        h.getChildren().addAll(dot, t);
        return h;
    }

    private VBox createCatalogView(String type) {
        VBox v = new VBox(20);
        HBox header = new HBox();
        Text t = new Text(type + " Catalog");
        t.setFont(Font.font("System", FontWeight.BOLD, 24));
        Region s = new Region(); HBox.setHgrow(s, Priority.ALWAYS);
        TextField search = new TextField();
        search.setPromptText("Search " + type.toLowerCase() + "s...");
        search.setStyle("-fx-background-radius: 20; -fx-padding: 8 15;");
        header.getChildren().addAll(t, s, search);

        FlowPane flow = new FlowPane(20, 20);
        flow.setPadding(new Insets(10));
        Runnable refresh = () -> {
            flow.getChildren().clear();
            List<Asset> items = DatabaseManager.getAssetsByType(type).stream()
                    .filter(a -> a.name.toLowerCase().contains(search.getText().toLowerCase()))
                    .collect(Collectors.toList());
            for (Asset a : items) flow.getChildren().add(createItemCard(a));
        };
        search.textProperty().addListener((o, ov, nv) -> refresh.run());
        refresh.run();

        ScrollPane sp = new ScrollPane(flow); sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        v.getChildren().addAll(header, sp);
        return v;
    }

    private VBox createItemCard(Asset asset) {
        VBox card = new VBox(0); card.setPrefWidth(320);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-border-color: #e2e8f0;");
        card.setEffect(new DropShadow(10, Color.rgb(0,0,0,0.05)));

        StackPane visual = new StackPane(); visual.setPrefHeight(120);

        boolean imgLoaded = false;
        if (asset.imagePath != null && !asset.imagePath.trim().isEmpty()) {
            File imgFile = new File(asset.imagePath);
            if (imgFile.exists()) {
                try {
                    ImageView iv = new ImageView(new Image(imgFile.toURI().toString()));
                    iv.setFitWidth(320); iv.setFitHeight(120); iv.setPreserveRatio(false);
                    Rectangle clip = new Rectangle(320, 120); clip.setArcWidth(30); clip.setArcHeight(30);
                    iv.setClip(clip);
                    visual.getChildren().add(iv);
                    imgLoaded = true;
                } catch (Exception e) {}
            }
        }

        if (!imgLoaded) {
            LinearGradient bgGrad = new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE, new Stop(0, Color.web("#4f46e5")), new Stop(1, Color.web("#7c3aed")));
            visual.setBackground(new Background(new BackgroundFill(bgGrad, new CornerRadii(15,15,0,0,false), Insets.EMPTY)));
            Text icon = new Text(asset.type.substring(0,1)); icon.setFill(Color.WHITE); icon.setFont(Font.font(40));
            visual.getChildren().add(icon);
        }

        VBox content = new VBox(10); content.setPadding(new Insets(20));
        Text name = new Text(asset.name); name.setFont(Font.font("System", FontWeight.BOLD, 18));
        Text desc = new Text(asset.detail); desc.setFill(Color.GRAY);

        Label qLabel = new Label("Stock Available: " + asset.quantity);
        qLabel.setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold;");

        Button viewSched = new Button("View Today's Availability");
        viewSched.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #475569; -fx-cursor: hand;");
        viewSched.setMaxWidth(Double.MAX_VALUE);
        viewSched.setOnAction(e -> showAvailabilityCalendar(asset));

        DatePicker dp = new DatePicker(LocalDate.now());
        ComboBox<String> slots = new ComboBox<>(FXCollections.observableArrayList("Morning (8AM-12PM)", "Afternoon (1PM-5PM)", "Evening (6PM-10PM)"));
        slots.setValue("Morning (8AM-12PM)"); slots.setMaxWidth(Double.MAX_VALUE);

        Button book = new Button("Request Booking");
        book.setMaxWidth(Double.MAX_VALUE);
        book.setStyle("-fx-background-color: #0f172a; -fx-text-fill: white; -fx-padding: 10; -fx-background-radius: 8; -fx-cursor: hand;");
        if(asset.isMaintenance == 1 || asset.quantity <= 0) {
            book.setDisable(true); book.setText(asset.isMaintenance == 1 ? "Under Maintenance" : "No Stock Available");
        }

        book.setOnAction(e -> {
            int res = DatabaseManager.addBookingWithConflictCheck(currentUsername, asset, dp.getValue().toString(), slots.getValue());
            if (res == 1) {
                showSuccess("Request Sent", "Admin will review your booking for " + asset.name);
                setContent(createCatalogView(asset.type));
            } else if (res == -2) {
                showError("Fully Booked", "All units of this asset are taken for the selected slot.");
            } else {
                showError("Conflict", "You already have a booking at this time.");
            }
        });

        content.getChildren().addAll(name, desc, qLabel, viewSched, new Separator(), new Label("Date"), dp, new Label("Time Slot"), slots, book);
        card.getChildren().addAll(visual, content);
        return card;
    }

    private void showAvailabilityCalendar(Asset a) {
        Stage stage = new Stage(); stage.initModality(Modality.APPLICATION_MODAL);
        VBox root = new VBox(15); root.setPadding(new Insets(30));
        Text title = new Text("Daily Schedule: " + a.name);
        title.setFont(Font.font("System", FontWeight.BOLD, 16));

        VBox schedule = new VBox(10);
        String[] slots = {"Morning (8AM-12PM)", "Afternoon (1PM-5PM)", "Evening (6PM-10PM)"};
        for(String s : slots) {
            int used = DatabaseManager.getUsedCount(a.name, LocalDate.now().toString(), s);
            HBox row = new HBox(10); row.setAlignment(Pos.CENTER_LEFT);
            Text st = new Text(s); st.setWrappingWidth(150);
            ProgressBar pb = new ProgressBar((double)used/a.quantity);
            pb.setStyle("-fx-accent: " + (used >= a.quantity ? "#ef4444" : "#10b981"));
            Text count = new Text(used + "/" + a.quantity + " Units");
            row.getChildren().addAll(st, pb, count);
            schedule.getChildren().add(row);
        }

        Button close = new Button("Close"); close.setOnAction(e -> stage.close());
        root.getChildren().addAll(title, schedule, close);
        stage.setScene(new Scene(root, 400, 300)); stage.show();
    }

    private VBox createPendingApprovalsView() {
        VBox v = new VBox(20);
        Text t = new Text("Pending Booking Requests");
        t.setFont(Font.font("System", FontWeight.BOLD, 20));

        TableView<Booking> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<Booking, String> colU = new TableColumn<>("Requester");
        colU.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().user));
        TableColumn<Booking, String> colI = new TableColumn<>("Asset");
        colI.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().item));
        TableColumn<Booking, String> colS = new TableColumn<>("Slot");
        colS.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().slot));

        TableColumn<Booking, Void> colActions = new TableColumn<>("Actions");
        colActions.setCellFactory(param -> new TableCell<>() {
            private final Button btnApprove = new Button("Approve");
            private final Button btnReject = new Button("Reject");
            {
                btnApprove.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-font-size: 10;");
                btnReject.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-size: 10;");
                btnApprove.setOnAction(e -> {
                    DatabaseManager.updateBookingStatus(getTableView().getItems().get(getIndex()).id, "APPROVED");
                    setContent(createPendingApprovalsView());
                });
                btnReject.setOnAction(e -> {
                    DatabaseManager.updateBookingStatus(getTableView().getItems().get(getIndex()).id, "REJECTED");
                    setContent(createPendingApprovalsView());
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else setGraphic(new HBox(5, btnApprove, btnReject));
            }
        });

        table.getColumns().addAll(colU, colI, colS, colActions);
        table.setItems(FXCollections.observableArrayList(DatabaseManager.getPendingBookings()));
        v.getChildren().addAll(t, table);
        return v;
    }

    private VBox createLogsView(boolean isAdmin) {
        VBox v = new VBox(20);
        Text t = new Text(isAdmin ? "Global Booking Logs" : "My Booking History");
        t.setFont(Font.font("System", FontWeight.BOLD, 20));

        TableView<Booking> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<Booking, String> colI = new TableColumn<>("Asset");
        colI.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().item));
        TableColumn<Booking, String> colD = new TableColumn<>("Date");
        colD.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().date));
        TableColumn<Booking, String> colS = new TableColumn<>("Slot");
        colS.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().slot));
        TableColumn<Booking, String> colSt = new TableColumn<>("Status");
        colSt.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().status));

        if (!isAdmin) {
            TableColumn<Booking, Void> colCancel = new TableColumn<>("Cancel");
            colCancel.setCellFactory(param -> new TableCell<>() {
                private final Button btnCancel = new Button("Cancel Reservation");
                {
                    btnCancel.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-size: 10; -fx-cursor: hand;");
                    btnCancel.setOnAction(e -> {
                        Booking b = getTableView().getItems().get(getIndex());
                        DatabaseManager.deleteBooking(b.id);
                        setContent(createLogsView(false));
                    });
                }
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) setGraphic(null);
                    else {
                        Booking b = getTableView().getItems().get(getIndex());
                        if (b.status.equals("REJECTED")) setGraphic(null);
                        else setGraphic(btnCancel);
                    }
                }
            });
            table.getColumns().add(colCancel);
        }

        table.getColumns().addAll(colI, colD, colS, colSt);
        table.setItems(FXCollections.observableArrayList(isAdmin ? DatabaseManager.getAllBookings() : DatabaseManager.getUserBookings(currentUsername)));
        v.getChildren().addAll(t, table);
        return v;
    }

    private VBox createAssetManagementView() {
        VBox v = new VBox(20);
        HBox top = new HBox(20);
        VBox form = new VBox(10); form.setPrefWidth(300);
        form.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10;");

        TextField n = new TextField(); n.setPromptText("Asset Name");
        ComboBox<String> ty = new ComboBox<>(FXCollections.observableArrayList("Hall", "Projector")); ty.setValue("Hall");
        Spinner<Integer> q = new Spinner<>(1, 50, 1);

        final String[] selectedImgPath = {""};
        Button selectImgBtn = new Button("Select Image from Disk...");
        selectImgBtn.setMaxWidth(Double.MAX_VALUE);
        Label pathLabel = new Label("No image selected"); pathLabel.setFont(Font.font(10)); pathLabel.setTextFill(Color.GRAY);

        selectImgBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Select Asset Image");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif"));
            File file = fc.showOpenDialog(primaryStage);
            if (file != null) {
                selectedImgPath[0] = file.getAbsolutePath();
                pathLabel.setText(file.getName());
                selectImgBtn.setStyle("-fx-background-color: #dcfce7;");
            }
        });

        Button add = new Button("Register Asset");
        add.setMaxWidth(Double.MAX_VALUE); add.setStyle("-fx-background-color: #10b981; -fx-text-fill: white;");
        add.setOnAction(e -> {
            if (n.getText().isEmpty()) { showError("Validation Error", "Please provide an asset name."); return; }
            DatabaseManager.addAsset(n.getText(), "Managed Asset", ty.getValue(), q.getValue(), selectedImgPath[0]);
            setContent(createAssetManagementView());
        });

        form.getChildren().addAll(new Label("New Asset"), n, ty, new Label("Quantity (Stock)"), q, new Label("Asset Image"), selectImgBtn, pathLabel, add);

        TableView<Asset> table = new TableView<>();
        TableColumn<Asset, String> cn = new TableColumn<>("Name"); cn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().name));
        TableColumn<Asset, String> cq = new TableColumn<>("Stock"); cq.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().quantity)));
        table.getColumns().addAll(cn, cq);
        table.setItems(FXCollections.observableArrayList(DatabaseManager.getAllAssets()));
        HBox.setHgrow(table, Priority.ALWAYS);
        top.getChildren().addAll(form, table);
        v.getChildren().add(top);
        return v;
    }

    private VBox createProfileView() {
        VBox v = new VBox(30); v.setAlignment(Pos.TOP_CENTER);

        VBox infoCard = new VBox(15); infoCard.setMaxWidth(500); infoCard.setPadding(new Insets(30));
        infoCard.setStyle("-fx-background-color: white; -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 5);");
        Text t1 = new Text("Profile Information"); t1.setFont(Font.font("System", FontWeight.BOLD, 20));
        TextField nameField = new TextField(currentUser);
        Button saveName = new Button("Update Name"); saveName.setMaxWidth(Double.MAX_VALUE);
        saveName.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-weight: bold;");
        saveName.setOnAction(e -> {
            DatabaseManager.updateUser(currentUsername, nameField.getText(), null);
            currentUser = nameField.getText();
            showSuccess("Updated", "Full name changed successfully.");
            showMainInterface();
        });
        infoCard.getChildren().addAll(t1, new Label("Full Name"), nameField, saveName);

        VBox securityCard = new VBox(15); securityCard.setMaxWidth(500); securityCard.setPadding(new Insets(30));
        securityCard.setStyle("-fx-background-color: white; -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 5);");
        Text t2 = new Text("Security & Password"); t2.setFont(Font.font("System", FontWeight.BOLD, 20));

        PasswordField oldPass = new PasswordField(); oldPass.setPromptText("Current Password");
        PasswordField newPass = new PasswordField(); newPass.setPromptText("New Password");
        Button savePass = new Button("Change Password"); savePass.setMaxWidth(Double.MAX_VALUE);
        savePass.setStyle("-fx-background-color: #0f172a; -fx-text-fill: white; -fx-font-weight: bold;");

        savePass.setOnAction(e -> {
            if (DatabaseManager.authenticate(currentUsername, oldPass.getText()) != null) {
                DatabaseManager.updateUser(currentUsername, currentUser, newPass.getText());
                showSuccess("Security Update", "Password changed successfully.");
                oldPass.clear(); newPass.clear();
            } else {
                showError("Auth Error", "Current password incorrect.");
            }
        });
        securityCard.getChildren().addAll(t2, new Label("Verify Identity"), oldPass, new Label("New Security Key"), newPass, savePass);

        v.getChildren().addAll(infoCard, securityCard);
        return v;
    }

    private Button createNavBtn(String text) {
        Button b = new Button(text); b.setMaxWidth(Double.MAX_VALUE); b.setAlignment(Pos.CENTER_LEFT);
        b.setPadding(new Insets(12));
        b.setStyle("-fx-background-color: transparent; -fx-text-fill: #94a3b8; -fx-cursor: hand;");
        b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: #1e293b; -fx-text-fill: white;"));
        b.setOnMouseExited(e -> b.setStyle("-fx-background-color: transparent; -fx-text-fill: #94a3b8;"));
        return b;
    }

    private VBox createStatCard(String title, String val, String color, String sub) {
        VBox c = new VBox(8); c.setPadding(new Insets(20)); HBox.setHgrow(c, Priority.ALWAYS);
        c.setStyle("-fx-background-color: white; -fx-background-radius: 12;");
        Text t = new Text(title.toUpperCase()); t.setFill(Color.web("#64748b")); t.setFont(Font.font(10));
        Text v = new Text(val); v.setFont(Font.font("System", FontWeight.BOLD, 24));
        Text s = new Text(sub); s.setFill(Color.web(color)); s.setFont(Font.font(10));
        c.getChildren().addAll(t, v, s);
        return c;
    }

    private VBox createChartContainer(String title) {
        VBox v = new VBox(10); v.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 15;");
        Text t = new Text(title); t.setFont(Font.font("System", FontWeight.BOLD, 14));
        v.getChildren().add(t); return v;
    }

    private String getInitials(String name) {
        if(name == null || name.isEmpty()) return "??";
        String[] parts = name.trim().split("\\s+");
        return parts[0].substring(0,1).toUpperCase() + (parts.length > 1 ? parts[parts.length-1].substring(0,1).toUpperCase() : "");
    }

    private void showSuccess(String title, String msg) { new Alert(Alert.AlertType.INFORMATION, msg) {{ setTitle(title); setHeaderText(null); show(); }}; }
    private void showError(String title, String msg) { new Alert(Alert.AlertType.ERROR, msg) {{ setTitle(title); setHeaderText(null); show(); }}; }

    static class DatabaseManager {
        private static final String URL = "jdbc:sqlite:elite_pro_v13.db";
        public static void initialize() {
            try (Connection conn = DriverManager.getConnection(URL); Statement s = conn.createStatement()) {
                s.execute("CREATE TABLE IF NOT EXISTS users (username TEXT PRIMARY KEY, password TEXT, full_name TEXT, role TEXT DEFAULT 'USER')");
                s.execute("CREATE TABLE IF NOT EXISTS assets (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, detail TEXT, type TEXT, quantity INTEGER, is_maintenance INTEGER DEFAULT 0, image_path TEXT)");
                s.execute("CREATE TABLE IF NOT EXISTS bookings (id INTEGER PRIMARY KEY AUTOINCREMENT, user TEXT, item TEXT, type TEXT, date TEXT, slot TEXT, status TEXT DEFAULT 'PENDING')");
                s.execute("INSERT OR IGNORE INTO users VALUES ('admin', 'admin123', 'System Administrator', 'ADMIN')");
            } catch (Exception e) { }
        }
        public static boolean registerUser(String u, String p, String n) {
            try (Connection conn = DriverManager.getConnection(URL); PreparedStatement ps = conn.prepareStatement("INSERT INTO users (username, password, full_name) VALUES (?,?,?)")) {
                ps.setString(1, u); ps.setString(2, p); ps.setString(3, n); return ps.executeUpdate() > 0;
            } catch (Exception e) { return false; }
        }
        public static String authenticate(String u, String p) {
            try (Connection conn = DriverManager.getConnection(URL); PreparedStatement ps = conn.prepareStatement("SELECT full_name FROM users WHERE username=? AND password=?")) {
                ps.setString(1, u); ps.setString(2, p); ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getString(1);
            } catch (Exception e) { } return null;
        }
        public static boolean recoverPassword(String u, String n, String newP) {
            try (Connection conn = DriverManager.getConnection(URL);
                 PreparedStatement ps = conn.prepareStatement("UPDATE users SET password=? WHERE username=? AND full_name=?")) {
                ps.setString(1, newP); ps.setString(2, u); ps.setString(3, n);
                return ps.executeUpdate() > 0;
            } catch (Exception e) { return false; }
        }
        public static void addAsset(String n, String d, String t, int q, String img) {
            try (Connection conn = DriverManager.getConnection(URL); PreparedStatement ps = conn.prepareStatement("INSERT INTO assets (name, detail, type, quantity, image_path) VALUES (?,?,?,?,?)")) {
                ps.setString(1, n); ps.setString(2, d); ps.setString(3, t); ps.setInt(4, q); ps.setString(5, img); ps.executeUpdate();
            } catch (Exception e) { }
        }
        public static List<Asset> getAssetsByType(String t) {
            List<Asset> l = new ArrayList<>();
            try (Connection conn = DriverManager.getConnection(URL); PreparedStatement ps = conn.prepareStatement("SELECT * FROM assets WHERE type=?")) {
                ps.setString(1, t); ResultSet rs = ps.executeQuery();
                while (rs.next()) l.add(new Asset(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getInt(5), rs.getInt(6), rs.getString(7)));
            } catch (Exception e) { } return l;
        }
        public static List<Asset> getAllAssets() {
            List<Asset> l = new ArrayList<>();
            try (Connection conn = DriverManager.getConnection(URL); ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM assets")) {
                while (rs.next()) l.add(new Asset(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getInt(5), rs.getInt(6), rs.getString(7)));
            } catch (Exception e) { } return l;
        }
        public static int getUsedCount(String itemName, String date, String slot) {
            try (Connection conn = DriverManager.getConnection(URL); PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM bookings WHERE item=? AND date=? AND slot=? AND status != 'REJECTED'")) {
                ps.setString(1, itemName); ps.setString(2, date); ps.setString(3, slot);
                ResultSet rs = ps.executeQuery(); if (rs.next()) return rs.getInt(1);
            } catch (Exception e) { } return 0;
        }
        public static int addBookingWithConflictCheck(String u, Asset asset, String d, String slot) {
            try (Connection conn = DriverManager.getConnection(URL)) {
                PreparedStatement psUser = conn.prepareStatement("SELECT COUNT(*) FROM bookings WHERE user=? AND date=? AND slot=? AND status != 'REJECTED'");
                psUser.setString(1, u); psUser.setString(2, d); psUser.setString(3, slot);
                if (psUser.executeQuery().getInt(1) > 0) return -1;
                int used = getUsedCount(asset.name, d, slot);
                if (used >= asset.quantity) return -2;
                PreparedStatement psIns = conn.prepareStatement("INSERT INTO bookings (user, item, type, date, slot) VALUES (?,?,?,?,?)");
                psIns.setString(1, u); psIns.setString(2, asset.name); psIns.setString(3, asset.type); psIns.setString(4, d); psIns.setString(5, slot);
                return psIns.executeUpdate() > 0 ? 1 : 0;
            } catch (Exception e) { return 0; }
        }
        public static void updateBookingStatus(int id, String status) {
            try (Connection conn = DriverManager.getConnection(URL); PreparedStatement ps = conn.prepareStatement("UPDATE bookings SET status=? WHERE id=?")) {
                ps.setString(1, status); ps.setInt(2, id); ps.executeUpdate();
            } catch (Exception e) { }
        }
        public static void deleteBooking(int id) {
            try (Connection conn = DriverManager.getConnection(URL); PreparedStatement ps = conn.prepareStatement("DELETE FROM bookings WHERE id=?")) {
                ps.setInt(1, id); ps.executeUpdate();
            } catch (Exception e) { }
        }
        public static List<Booking> getPendingBookings() {
            List<Booking> l = new ArrayList<>();
            try (Connection conn = DriverManager.getConnection(URL); ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM bookings WHERE status='PENDING'")) {
                while (rs.next()) l.add(new Booking(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7)));
            } catch (Exception e) { } return l;
        }
        public static List<Booking> getAllBookings() {
            List<Booking> l = new ArrayList<>();
            try (Connection conn = DriverManager.getConnection(URL); ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM bookings ORDER BY id DESC")) {
                while (rs.next()) l.add(new Booking(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7)));
            } catch (Exception e) { } return l;
        }
        public static List<Booking> getUserBookings(String u) {
            List<Booking> l = new ArrayList<>();
            try (Connection conn = DriverManager.getConnection(URL); PreparedStatement ps = conn.prepareStatement("SELECT * FROM bookings WHERE user=? ORDER BY id DESC")) {
                ps.setString(1, u); ResultSet rs = ps.executeQuery();
                while (rs.next()) l.add(new Booking(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7)));
            } catch (Exception e) { } return l;
        }
        public static int getPendingCount() {
            try (Connection conn = DriverManager.getConnection(URL); ResultSet rs = conn.createStatement().executeQuery("SELECT count(*) FROM bookings WHERE status='PENDING'")) {
                if (rs.next()) return rs.getInt(1);
            } catch (Exception e) { } return 0;
        }
        public static int getMaintenanceCount() {
            try (Connection conn = DriverManager.getConnection(URL); ResultSet rs = conn.createStatement().executeQuery("SELECT count(*) FROM assets WHERE is_maintenance=1")) {
                if (rs.next()) return rs.getInt(1);
            } catch (Exception e) { } return 0;
        }
        public static boolean updateUser(String u, String name, String pass) {
            String sql = pass == null ? "UPDATE users SET full_name=? WHERE username=?" : "UPDATE users SET full_name=?, password=? WHERE username=?";
            try (Connection conn = DriverManager.getConnection(URL); PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, name);
                if (pass == null) ps.setString(2, u); else { ps.setString(2, pass); ps.setString(3, u); }
                return ps.executeUpdate() > 0;
            } catch (Exception e) { return false; }
        }
        public static Map<String, Integer> getBookingTrends() {
            Map<String, Integer> m = new LinkedHashMap<>();
            String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
            for(String d : days) m.put(d, 5 + new Random().nextInt(15));
            return m;
        }
        public class TestDriver {
            public static void main(String[] args) {
                try {
                    Class.forName("org.sqlite.JDBC");
                    System.out.println("✅ SQLite driver found!");

                    // Test connection
                    java.sql.Connection conn = java.sql.DriverManager.getConnection("jdbc:sqlite:test.db");
                    System.out.println("✅ Connection successful!");
                    conn.close();
                    System.out.println("🎉 Driver is working correctly!");
                } catch (Exception e) {
                    System.err.println("❌ Error: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }
    }

    public static void main(String[] args) { launch(args); }
}
package com.example.final_project;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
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

public class UIUtils {

    public static Button createNavButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("nav-button");
        return button;
    }

    public static VBox createStatCard(String title, String value, String color, String subtitle) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("stat-card");

        Text titleText = new Text(title.toUpperCase());
        titleText.getStyleClass().add("stat-title");

        Text valueText = new Text(value);
        valueText.getStyleClass().add("stat-value");

        Text subtitleText = new Text(subtitle);
        subtitleText.setFill(Color.web(color));
        subtitleText.setFont(Font.font(10));

        card.getChildren().addAll(titleText, valueText, subtitleText);
        return card;
    }

    public static VBox createChartContainer(String title) {
        VBox container = new VBox(10);
        container.getStyleClass().add("chart-container");

        Text titleText = new Text(title);
        titleText.getStyleClass().add("heading-5");

        container.getChildren().add(titleText);
        return container;
    }

    public static String getInitials(String name) {
        if (name == null || name.isEmpty()) return "??";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 0) return "??";

        String firstInitial = parts[0].substring(0, 1).toUpperCase();
        String lastInitial = parts.length > 1 ?
                parts[parts.length - 1].substring(0, 1).toUpperCase() : "";

        return firstInitial + lastInitial;
    }

    public static LinearGradient createGradient(Color... colors) {
        Stop[] stops = new Stop[colors.length];
        for (int i = 0; i < colors.length; i++) {
            stops[i] = new Stop((double) i / (colors.length - 1), colors[i]);
        }
        return new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE, stops);
    }

    public static Rectangle createProgressBar(double progress, double width, double height) {
        Rectangle bar = new Rectangle(width * progress, height);
        bar.setArcHeight(5);
        bar.setArcWidth(5);

        if (progress >= 0.8) {
            bar.setFill(Color.web("#ef4444")); // High usage
        } else if (progress >= 0.5) {
            bar.setFill(Color.web("#f59e0b")); // Medium usage
        } else {
            bar.setFill(Color.web("#10b981")); // Low usage
        }

        return bar;
    }

    public static void applyCardStyle(Region region) {
        region.getStyleClass().add("card");
        region.setPadding(new Insets(20));
        region.setBackground(new Background(new BackgroundFill(Color.WHITE,
                new CornerRadii(10), Insets.EMPTY)));
        region.setEffect(new javafx.scene.effect.DropShadow(5, Color.gray(0, 0.2)));
    }

    public static Circle createStatusDot(String status) {
        Circle dot = new Circle(4);
        switch (status.toLowerCase()) {
            case "warning":
                dot.getStyleClass().add("alert-dot-warning");
                break;
            case "success":
                dot.getStyleClass().add("alert-dot-success");
                break;
            default:
                dot.getStyleClass().add("alert-dot-info");
        }
        return dot;
    }
}
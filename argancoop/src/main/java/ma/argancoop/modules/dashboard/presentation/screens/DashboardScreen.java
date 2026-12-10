package ma.argancoop.modules.dashboard.presentation.screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import ma.argancoop.modules.dashboard.presentation.components.StatCardComponent;
import org.springframework.stereotype.Component;

@Component
public class DashboardScreen extends VBox {

    public DashboardScreen() {
        init();
    }

    private void init() {
        getStyleClass().add("page-view");
        setSpacing(15);

        Label header = new Label("Tableau de Bord");
        header.getStyleClass().add("page-view-title");

        HBox statsRow = new HBox(15);
        statsRow.setAlignment(Pos.CENTER_LEFT);

        StatCardComponent prodCard = new StatCardComponent();
        prodCard.getStyleClass().addAll("stat-card", "gradient-primary");
        prodCard.setPrefWidth(200);

        StatCardComponent stockCard = new StatCardComponent();
        stockCard.getStyleClass().addAll("stat-card", "gradient-info");
        stockCard.setPrefWidth(200);

        StatCardComponent clientCard = new StatCardComponent();
        clientCard.getStyleClass().addAll("stat-card", "gradient-secondary");
        clientCard.setPrefWidth(200);

        StatCardComponent revenueCard = new StatCardComponent();
        revenueCard.getStyleClass().addAll("stat-card", "gradient-warning");
        revenueCard.setPrefWidth(200);

        statsRow.getChildren().addAll(prodCard, stockCard, clientCard, revenueCard);

        Label chartLabel = new Label("Vue d'ensemble des ventes");
        chartLabel.getStyleClass().add("label-section");

        NumberAxis xAxis = new NumberAxis();
        NumberAxis yAxis = new NumberAxis();
        LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setPrefHeight(300);
        chart.getStyleClass().add("chart-area");
        chart.setAnimated(false);
        chart.setLegendVisible(false);
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        chart.getData().add(series);

        VBox chartWrapper = new VBox(chartLabel, chart);
        chartWrapper.setSpacing(8);
        chartWrapper.getStyleClass().add("card");
        VBox.setVgrow(chartWrapper, Priority.ALWAYS);

        getChildren().addAll(header, statsRow, chartWrapper);
        setPadding(new Insets(20));
    }
}

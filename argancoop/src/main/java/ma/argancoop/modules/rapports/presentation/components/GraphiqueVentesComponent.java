package ma.argancoop.modules.rapports.presentation.components;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class GraphiqueVentesComponent extends VBox {

    private final CategoryAxis xAxis = new CategoryAxis();
    private final NumberAxis yAxis = new NumberAxis();
    private final BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);

    public GraphiqueVentesComponent() {
        getStyleClass().add("graphique-ventes");
        setSpacing(10);
        setPadding(new Insets(15));

        Label title = new Label("Graphique des Ventes");
        title.getStyleClass().add("section-title");

        xAxis.setLabel("P\u00E9riode");
        yAxis.setLabel("Montant (MAD)");
        barChart.setPrefHeight(400);
        barChart.getStyleClass().add("chart");
        barChart.setAnimated(false);

        getChildren().addAll(title, barChart);
    }

    @SafeVarargs
    public final void setData(XYChart.Series<String, Number>... series) {
        barChart.getData().clear();
        barChart.getData().addAll(series);
    }

    public XYChart.Series<String, Number> createSeries(String name) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName(name);
        return series;
    }

    public BarChart<String, Number> getChart() {
        return barChart;
    }
}

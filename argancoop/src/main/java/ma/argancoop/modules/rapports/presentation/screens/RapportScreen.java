package ma.argancoop.modules.rapports.presentation.screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import ma.argancoop.modules.rapports.presentation.components.FiltresRapportComponent;
import ma.argancoop.modules.rapports.presentation.components.GraphiqueVentesComponent;
import ma.argancoop.modules.rapports.presentation.components.TableauRapportComponent;
import org.springframework.stereotype.Component;

@Component
public class RapportScreen extends VBox {

    private final FiltresRapportComponent filtres;
    private final TableauRapportComponent tableau;
    private final GraphiqueVentesComponent graphique;

    public RapportScreen(FiltresRapportComponent filtres,
                         TableauRapportComponent tableau,
                         GraphiqueVentesComponent graphique) {
        this.filtres = filtres;
        this.tableau = tableau;
        this.graphique = graphique;
        init();
    }

    private void init() {
        getStyleClass().add("page-view");
        setSpacing(15);

        Label header = new Label("Rapports");
        header.getStyleClass().add("page-view-title");

        HBox controls = new HBox(10);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.getStyleClass().add("filter-bar");

        ComboBox<String> typeSelector = new ComboBox<>();
        typeSelector.getItems().addAll("Ventes", "Production", "Stock", "Financier");
        typeSelector.setValue("Ventes");
        typeSelector.setPrefWidth(180);

        DatePicker fromDate = new DatePicker();
        fromDate.setPromptText("Date d\u00E9but");
        DatePicker toDate = new DatePicker();
        toDate.setPromptText("Date fin");

        Button generateBtn = new Button("G\u00E9n\u00E9rer");
        generateBtn.getStyleClass().addAll("action-button", "primary");
        Button exportBtn = new Button("Exporter PDF");
        exportBtn.getStyleClass().addAll("action-button", "export");

        controls.getChildren().addAll(typeSelector, fromDate, toDate, generateBtn, exportBtn);

        VBox.setVgrow(tableau, Priority.ALWAYS);

        HBox statusBar = new HBox();
        statusBar.getStyleClass().add("status-bar");
        Label statusLabel = new Label("G\u00E9n\u00E9ration de rapports");
        statusLabel.getStyleClass().add("status-label");
        statusBar.getChildren().add(statusLabel);

        getChildren().addAll(header, controls, filtres, graphique, tableau, statusBar);
        setPadding(new Insets(20));
    }
}

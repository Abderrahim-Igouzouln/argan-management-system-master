package ma.argancoop.modules.rapports.presentation.components;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class TableauRapportComponent extends VBox {

    private final TableView<RapportRow> tableView = new TableView<>();
    private final ObservableList<RapportRow> rows = FXCollections.observableArrayList();
    private final Button exportPdfBtn = new Button("Exporter PDF");
    private final Button exportExcelBtn = new Button("Exporter Excel");

    public TableauRapportComponent() {
        getStyleClass().add("tableau-rapport");
        setSpacing(10);
        setPadding(new Insets(15));

        Label title = new Label("Rapport");
        title.getStyleClass().add("section-title");

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_RIGHT);
        exportPdfBtn.getStyleClass().add("btn-secondary");
        exportExcelBtn.getStyleClass().add("btn-secondary");
        toolbar.getChildren().addAll(exportPdfBtn, exportExcelBtn);

        TableColumn<RapportRow, String> colonne1 = new TableColumn<>("Colonne 1");
        colonne1.setCellValueFactory(new PropertyValueFactory<>("col1"));
        colonne1.setPrefWidth(150);

        TableColumn<RapportRow, String> colonne2 = new TableColumn<>("Colonne 2");
        colonne2.setCellValueFactory(new PropertyValueFactory<>("col2"));
        colonne2.setPrefWidth(150);

        TableColumn<RapportRow, String> colonne3 = new TableColumn<>("Colonne 3");
        colonne3.setCellValueFactory(new PropertyValueFactory<>("col3"));
        colonne3.setPrefWidth(150);

        TableColumn<RapportRow, String> colonne4 = new TableColumn<>("Colonne 4");
        colonne4.setCellValueFactory(new PropertyValueFactory<>("col4"));
        colonne4.setPrefWidth(150);

        tableView.getColumns().addAll(colonne1, colonne2, colonne3, colonne4);
        tableView.setItems(rows);
        tableView.getStyleClass().add("data-table");

        getChildren().addAll(title, toolbar, tableView);
    }

    public void setColumns(String... columnNames) {
        tableView.getColumns().clear();
        int idx = 1;
        for (String name : columnNames) {
            TableColumn<RapportRow, String> col = new TableColumn<>(name);
            final int index = idx;
            col.setCellValueFactory(data -> {
                String val = switch (index) {
                    case 1 -> data.getValue().getCol1();
                    case 2 -> data.getValue().getCol2();
                    case 3 -> data.getValue().getCol3();
                    case 4 -> data.getValue().getCol4();
                    default -> "";
                };
                return new javafx.beans.property.SimpleStringProperty(val);
            });
            col.setPrefWidth(150);
            tableView.getColumns().add(col);
            idx++;
        }
    }

    public void setRows(ObservableList<RapportRow> rows) {
        this.rows.setAll(rows);
    }

    public Button getExportPdfBtn() { return exportPdfBtn; }
    public Button getExportExcelBtn() { return exportExcelBtn; }

    public static class RapportRow {
        private final String col1;
        private final String col2;
        private final String col3;
        private final String col4;

        public RapportRow(String col1, String col2, String col3, String col4) {
            this.col1 = col1;
            this.col2 = col2;
            this.col3 = col3;
            this.col4 = col4;
        }

        public String getCol1() { return col1; }
        public String getCol2() { return col2; }
        public String getCol3() { return col3; }
        public String getCol4() { return col4; }
    }
}

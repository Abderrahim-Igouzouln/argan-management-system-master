package ma.argancoop.modules.employes.presentation.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class FichePaieComponent extends VBox {

    private final Label employeLabel = new Label();
    private final Label periodeLabel = new Label();
    private final Label salaireBaseLabel = new Label();
    private final Label primesLabel = new Label();
    private final Label deductionsLabel = new Label();
    private final Label netAPayerLabel = new Label();
    private final Button exporterBtn = new Button("Exporter PDF");

    public FichePaieComponent() {
        getStyleClass().add("fiche-paie");
        setSpacing(12);
        setPadding(new Insets(20));

        Label title = new Label("Fiche de Paie");
        title.getStyleClass().add("section-title");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        grid.add(new Label("Employ\u00E9:"), 0, 0);
        grid.add(employeLabel, 1, 0);
        grid.add(new Label("P\u00E9riode:"), 0, 1);
        grid.add(periodeLabel, 1, 1);
        grid.add(new Label("Salaire de Base:"), 0, 2);
        grid.add(salaireBaseLabel, 1, 2);
        grid.add(new Label("Primes:"), 0, 3);
        grid.add(primesLabel, 1, 3);
        grid.add(new Label("D\u00E9ductions:"), 0, 4);
        grid.add(deductionsLabel, 1, 4);
        grid.add(new Label("Net \u00E0 Payer:"), 0, 5);
        grid.add(netAPayerLabel, 1, 5);

        grid.getStyleClass().add("paie-grid");
        employeLabel.getStyleClass().add("paie-value");
        periodeLabel.getStyleClass().add("paie-value");
        salaireBaseLabel.getStyleClass().add("paie-value");
        primesLabel.getStyleClass().add("paie-value");
        deductionsLabel.getStyleClass().add("paie-value");
        netAPayerLabel.getStyleClass().addAll("paie-value", "net-a-payer");

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        exporterBtn.getStyleClass().add("btn-primary");
        actions.getChildren().add(exporterBtn);

        getChildren().addAll(title, grid, actions);
    }

    public void setEmploye(String nom) { employeLabel.setText(nom); }
    public void setPeriode(String periode) { periodeLabel.setText(periode); }
    public void setSalaireBase(String montant) { salaireBaseLabel.setText(montant); }
    public void setPrimes(String montant) { primesLabel.setText(montant); }
    public void setDeductions(String montant) { deductionsLabel.setText(montant); }
    public void setNetAPayer(String montant) { netAPayerLabel.setText(montant); }

    public Button getExporterBtn() { return exporterBtn; }
}

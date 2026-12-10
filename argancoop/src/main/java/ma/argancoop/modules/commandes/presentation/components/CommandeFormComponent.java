package ma.argancoop.modules.commandes.presentation.components;

import jakarta.annotation.PostConstruct;
import javafx.scene.control.*;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@Getter
public class CommandeFormComponent extends VBox {

    private final ComboBox<String> clientCombo = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker(LocalDate.now());
    private final TextField remiseField = new TextField("0");
    private final TextField fraisLivraisonField = new TextField("0");
    private final TextArea notesArea = new TextArea();

    @PostConstruct
    public void init() {
        getStyleClass().add("commande-form");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.getColumnConstraints().addAll(new ColumnConstraints(150), new ColumnConstraints(250));

        grid.add(new Label("Client:"), 0, 0);
        grid.add(clientCombo, 1, 0);
        clientCombo.setPromptText("S\u00E9lectionner un client");

        grid.add(new Label("Date commande:"), 0, 1);
        grid.add(datePicker, 1, 1);

        grid.add(new Label("Remise (%):"), 0, 2);
        grid.add(remiseField, 1, 2);

        grid.add(new Label("Frais livraison:"), 0, 3);
        grid.add(fraisLivraisonField, 1, 3);

        grid.add(new Label("Notes:"), 0, 4);
        grid.add(notesArea, 1, 4);
        notesArea.setPrefRowCount(3);

        getChildren().add(grid);
    }

    public BigDecimal getRemise() {
        try { return new BigDecimal(remiseField.getText()); }
        catch (NumberFormatException e) { return BigDecimal.ZERO; }
    }

    public BigDecimal getFraisLivraison() {
        try { return new BigDecimal(fraisLivraisonField.getText()); }
        catch (NumberFormatException e) { return BigDecimal.ZERO; }
    }

    public void reset() {
        clientCombo.getSelectionModel().clearSelection();
        datePicker.setValue(LocalDate.now());
        remiseField.setText("0");
        fraisLivraisonField.setText("0");
        notesArea.clear();
    }
}

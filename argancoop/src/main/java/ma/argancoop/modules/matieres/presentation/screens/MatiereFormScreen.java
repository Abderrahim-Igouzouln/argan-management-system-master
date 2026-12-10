package ma.argancoop.modules.matieres.presentation.screens;

import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class MatiereFormScreen extends VBox {

    public MatiereFormScreen() {
        init();
    }

    private void init() {
        getStyleClass().add("page-view");
        setSpacing(15);

        Label header = new Label("Nouvelle Mati\u00E8re Premi\u00E8re");
        header.getStyleClass().add("page-view-title");

        GridPane form = new GridPane();
        form.getStyleClass().add("form-grid");
        form.setHgap(15);
        form.setVgap(10);
        form.setMaxWidth(600);

        ColumnConstraints col1 = new ColumnConstraints(150);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHgrow(javafx.scene.layout.Priority.ALWAYS);
        form.getColumnConstraints().addAll(col1, col2);

        int row = 0;
        form.add(createLabel("Nom"), 0, row);
        form.add(new TextField(), 1, row++);
        form.add(createLabel("Unit\u00E9"), 0, row);
        form.add(new TextField(), 1, row++);
        form.add(createLabel("Stock actuel"), 0, row);
        form.add(new TextField(), 1, row++);
        form.add(createLabel("Seuil d'alerte"), 0, row);
        form.add(new TextField(), 1, row++);

        HBox actions = new HBox(10);
        actions.setPadding(new Insets(15, 0, 0, 0));
        Button saveBtn = new Button("Enregistrer");
        saveBtn.getStyleClass().addAll("action-button", "primary");
        Button cancelBtn = new Button("Annuler");
        cancelBtn.getStyleClass().addAll("action-button", "outline");
        actions.getChildren().addAll(saveBtn, cancelBtn);

        GridPane.setColumnSpan(actions, 2);
        GridPane.setHalignment(actions, HPos.RIGHT);
        form.add(actions, 0, row++);

        getChildren().addAll(header, form);
        setPadding(new Insets(20));
    }

    private Label createLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("form-label");
        return l;
    }
}

package ma.argancoop.modules.parametres.presentation.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.springframework.stereotype.Component;

@Component
public class DatabaseBackupComponent extends VBox {

    private final Button backupButton = new Button("\uD83D\uDCBE  Sauvegarder");
    private final Button restoreButton = new Button("\uD83D\uDDC4\uFE0F  Restaurer");
    private final ProgressBar progressBar = new ProgressBar(0);
    private final Label statusLabel = new Label("Aucune sauvegarde en cours");
    private final Label lastBackupLabel = new Label("Derni\u00E8re sauvegarde: Jamais");

    public DatabaseBackupComponent() {
        getStyleClass().add("database-backup");
        setSpacing(15);
        setPadding(new Insets(20));

        Label title = new Label("Sauvegarde de la Base de Donn\u00E9es");
        title.getStyleClass().add("section-title");

        Text description = new Text("Cr\u00E9ez une sauvegarde compl\u00E8te de toutes les donn\u00E9es de l'application.");
        description.setWrappingWidth(400);
        description.getStyleClass().add("backup-description");

        lastBackupLabel.getStyleClass().add("backup-info");

        HBox actions = new HBox(15);
        actions.setAlignment(Pos.CENTER_LEFT);
        backupButton.getStyleClass().add("btn-primary");
        restoreButton.getStyleClass().add("btn-secondary");
        actions.getChildren().addAll(backupButton, restoreButton);

        progressBar.setPrefWidth(400);
        progressBar.setVisible(false);

        statusLabel.getStyleClass().add("backup-status");

        getChildren().addAll(title, description, lastBackupLabel, actions, progressBar, statusLabel);
    }

    public void setProgress(double progress) {
        progressBar.setVisible(progress > 0 && progress < 1);
        progressBar.setProgress(progress);
    }

    public void setStatus(String status) {
        statusLabel.setText(status);
    }

    public void setLastBackup(String date) {
        lastBackupLabel.setText("Derni\u00E8re sauvegarde: " + date);
    }

    public Button getBackupButton() { return backupButton; }
    public Button getRestoreButton() { return restoreButton; }
}

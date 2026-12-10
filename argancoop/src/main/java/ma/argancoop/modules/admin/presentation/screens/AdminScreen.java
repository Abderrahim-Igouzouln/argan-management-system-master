package ma.argancoop.modules.admin.presentation.screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import ma.argancoop.modules.admin.presentation.components.AuditLogTableComponent;
import ma.argancoop.modules.admin.presentation.components.UserManagementTableComponent;
import org.springframework.stereotype.Component;

@Component
public class AdminScreen extends VBox {

    private final UserManagementTableComponent userTable;
    private final AuditLogTableComponent auditLog;

    public AdminScreen(UserManagementTableComponent userTable, AuditLogTableComponent auditLog) {
        this.userTable = userTable;
        this.auditLog = auditLog;
        init();
    }

    private void init() {
        getStyleClass().add("page-view");

        Label header = new Label("Panneau d'Administration");
        header.getStyleClass().add("page-view-title");

        Text desc = new Text("G\u00E9rez les utilisateurs et consultez les journaux d'activit\u00E9.");
        desc.getStyleClass().add("label-subtitle");

        Separator sep = new Separator();

        Label userSectionLabel = new Label("Gestion des Utilisateurs");
        userSectionLabel.getStyleClass().add("label-section");

        VBox.setVgrow(userTable, Priority.ALWAYS);

        Separator sep2 = new Separator();

        Label auditLabel = new Label("Journal d'Audit");
        auditLabel.getStyleClass().add("label-section");

        VBox.setVgrow(auditLog, Priority.ALWAYS);

        getChildren().addAll(header, desc, sep, userSectionLabel, userTable, sep2, auditLabel, auditLog);
        setSpacing(12);
        setPadding(new Insets(20));
    }
}

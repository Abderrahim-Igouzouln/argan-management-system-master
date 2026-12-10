package ma.argancoop.modules.admin.presentation.viewmodels;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import ma.argancoop.modules.admin.domain.entities.AuditLog;
import ma.argancoop.modules.admin.domain.usecases.GetAuditLogsUseCase;
import ma.argancoop.modules.admin.domain.usecases.ManageUsersUseCase;

public class AdminViewModel {

    private final ManageUsersUseCase manageUsersUseCase;
    private final GetAuditLogsUseCase getAuditLogsUseCase;
    private final ObservableList<String> users = FXCollections.observableArrayList();
    private final ObservableList<AuditLog> auditLogs = FXCollections.observableArrayList();

    public AdminViewModel(ManageUsersUseCase manageUsersUseCase, GetAuditLogsUseCase getAuditLogsUseCase) {
        this.manageUsersUseCase = manageUsersUseCase;
        this.getAuditLogsUseCase = getAuditLogsUseCase;
    }

    public void loadUsers() {
        @SuppressWarnings("unchecked")
        var result = (java.util.List<String>) manageUsersUseCase.execute(null);
        if (result != null) users.setAll(result);
    }

    public void loadAuditLogs() {
        auditLogs.setAll(getAuditLogsUseCase.execute());
    }

    public ObservableList<String> usersProperty() {
        return users;
    }

    public ObservableList<AuditLog> auditLogsProperty() {
        return auditLogs;
    }
}

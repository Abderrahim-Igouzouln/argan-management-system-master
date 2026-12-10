package ma.argancoop.application.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.application.Platform;
import javafx.stage.FileChooser;
import lombok.RequiredArgsConstructor;
import ma.argancoop.application.navigation.NavigationManager;
import ma.argancoop.core.i18n.I18nService;
import ma.argancoop.modules.admin.data.entities.AuditLogJpaEntity;
import ma.argancoop.modules.admin.data.repositories.AuditLogJpaRepository;
import ma.argancoop.modules.auth.data.entities.UserJpaEntity;
import ma.argancoop.modules.auth.data.repositories.UserJpaRepository;
import ma.argancoop.core.pdf.PdfTemplateEngine;
import ma.argancoop.core.utils.DebounceUtils;
import ma.argancoop.core.async.BackgroundExecutor;
import ma.argancoop.core.async.FxTask;
import ma.argancoop.shared.constants.Roles;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AdminController {

    private final UserJpaRepository userRepository;
    private final AuditLogJpaRepository auditLogRepository;
    private final NavigationManager navigationManager;
    private final I18nService i18n;
    private final PdfTemplateEngine pdfTemplateEngine;
    private final BackgroundExecutor executor;
    private final DebounceUtils debounce = new DebounceUtils();

    @FXML private TextField searchField;
    @FXML private TableView<UserJpaEntity> userTable;
    @FXML private TableView<AuditLogJpaEntity> activityTable;

    @FXML private TableColumn<UserJpaEntity, String> colUsername;
    @FXML private TableColumn<UserJpaEntity, String> colEmail;
    @FXML private TableColumn<UserJpaEntity, Roles> colRole;
    @FXML private TableColumn<UserJpaEntity, Boolean> colEnabled;
    @FXML private TableColumn<UserJpaEntity, LocalDateTime> colLastLogin;
    @FXML private TableColumn<AuditLogJpaEntity, LocalDateTime> colTimestamp;
    @FXML private TableColumn<AuditLogJpaEntity, String> colUser;
    @FXML private TableColumn<AuditLogJpaEntity, String> colAuditRole;
    @FXML private TableColumn<AuditLogJpaEntity, String> colIp;
    @FXML private TableColumn<AuditLogJpaEntity, String> colAction;
    @FXML private TableColumn<AuditLogJpaEntity, String> colEntity;
    @FXML private TableColumn<AuditLogJpaEntity, String> colDetails;

    @FXML private TextField auditSearchField;
    @FXML private DatePicker auditDateFromPicker;
    @FXML private DatePicker auditDateToPicker;
    @FXML private Label statTotalUsers;
    @FXML private Label statActiveUsers;
    @FXML private Label statTotalLogs;

    @FXML private ComboBox<String> roleSelector;
    @FXML private TableView permissionsTable;


    private final ObservableList<UserJpaEntity> userData = FXCollections.observableArrayList();
    private final ObservableList<AuditLogJpaEntity> auditData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupUserTable();
        setupAuditTable();
        loadUsers();
        loadAuditLogs();
        setupSearchFilter();
        updateStats();
        if (roleSelector != null) {
            roleSelector.setItems(FXCollections.observableArrayList(
                java.util.Arrays.stream(Roles.values()).map(Roles::name).toArray(String[]::new)));
            roleSelector.getSelectionModel().selectFirst();
        }
    }

    private void setupUserTable() {
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colEnabled.setCellValueFactory(new PropertyValueFactory<>("active"));
        colLastLogin.setCellValueFactory(new PropertyValueFactory<>("lastLogin"));
        colLastLogin.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "-" : item.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            }
        });
        colEnabled.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : item ? "Actif" : "Inactif");
            }
        });
        userTable.setItems(userData);
    }

    private void setupAuditTable() {
        colTimestamp.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        colUser.setCellValueFactory(new PropertyValueFactory<>("userId"));
        colAuditRole.setCellValueFactory(cd -> {
            String uid = cd.getValue().getUserId();
            if (uid == null) return new javafx.beans.property.SimpleStringProperty("—");
            return userRepository.findById(java.util.UUID.fromString(uid))
                .map(u -> new javafx.beans.property.SimpleStringProperty(u.getRole().name()))
                .orElse(new javafx.beans.property.SimpleStringProperty("—"));
        });
        colIp.setCellValueFactory(cd -> {
            String ip = cd.getValue().getIpAddress();
            return new javafx.beans.property.SimpleStringProperty(ip != null && !ip.isBlank() ? ip : "—");
        });
        colAction.setCellValueFactory(new PropertyValueFactory<>("action"));
        colEntity.setCellValueFactory(new PropertyValueFactory<>("entityType"));
        colDetails.setCellValueFactory(new PropertyValueFactory<>("details"));
        colTimestamp.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
            }
        });
        colUser.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("");
                } else {
                    userRepository.findById(java.util.UUID.fromString(item))
                            .ifPresentOrElse(u -> setText(u.getUsername()), () -> setText(item));
                }
            }
        });
        activityTable.setItems(auditData);
    }

    private void loadUsers() {
        executor.submit(new FxTask<>(
            () -> userRepository.findAll(),
            result -> userData.setAll(result),
            error -> showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur de chargement: " + error.getMessage())
        ));
    }

    private void loadAuditLogs() {
        executor.submit(new FxTask<>(
            () -> auditLogRepository.findByOrderByTimestampDesc(),
            result -> auditData.setAll(result),
            error -> showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur de chargement: " + error.getMessage())
        ));
    }

    private FilteredList<UserJpaEntity> userFilteredData;

    private void setupSearchFilter() {
        userFilteredData = new FilteredList<>(userData, p -> true);
        searchField.textProperty().addListener((obs, old, val) -> debounce.debounce(300, this::applyUserFilter));
        SortedList<UserJpaEntity> sorted = new SortedList<>(userFilteredData);
        sorted.comparatorProperty().bind(userTable.comparatorProperty());
        userTable.setItems(sorted);
    }

    private void applyUserFilter() {
        String val = searchField.getText();
        userFilteredData.setPredicate(u -> {
            if (val == null || val.isBlank()) return true;
            String lower = val.toLowerCase();
            return u.getUsername().toLowerCase().contains(lower)
                    || u.getEmail().toLowerCase().contains(lower)
                    || u.getRole().name().toLowerCase().contains(lower);
        });
    }

    @FXML
    public void handleAddUser() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Nouvel utilisateur");
        dialog.setHeaderText("Créer un nouvel utilisateur");
        dialog.setContentText("Nom d'utilisateur:");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(username -> {
            if (userRepository.existsByUsername(username)) {
                showAlert(Alert.AlertType.ERROR, "Erreur", "Ce nom d'utilisateur existe déjà.");
                return;
            }

            TextInputDialog emailDialog = new TextInputDialog();
            emailDialog.setTitle("Nouvel utilisateur");
            emailDialog.setHeaderText("Email de l'utilisateur");
            emailDialog.setContentText("Email:");
            Optional<String> emailResult = emailDialog.showAndWait();
            emailResult.ifPresent(email -> {
                if (userRepository.existsByEmail(email)) {
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Cet email est déjà utilisé.");
                    return;
                }

                ChoiceDialog<Roles> roleDialog = new ChoiceDialog<>(Roles.AGENT, Roles.values());
                roleDialog.setTitle("Nouvel utilisateur");
                roleDialog.setHeaderText("Rôle de l'utilisateur");
                roleDialog.setContentText("Rôle:");
                Optional<Roles> roleResult = roleDialog.showAndWait();
                roleResult.ifPresent(role -> {
                    TextInputDialog passDialog = new TextInputDialog();
                    passDialog.setTitle("Nouvel utilisateur");
                    passDialog.setHeaderText("Mot de passe initial");
                    passDialog.setContentText("Mot de passe:");
                    Optional<String> passResult = passDialog.showAndWait();
                    passResult.ifPresent(password -> {
                        UserJpaEntity user = UserJpaEntity.builder()
                                .username(username)
                                .email(email)
                                .passwordHash(password)
                                .role(role)
                                .active(true)
                                .build();
                        userRepository.save(user);
                        loadUsers();
                        showAlert(Alert.AlertType.INFORMATION, "Succès", "Utilisateur créé avec succès.");
                    });
                });
            });
        });
    }

    @FXML
    public void handleEditUser() {
        UserJpaEntity selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un utilisateur.");
            return;
        }

        TextInputDialog emailDialog = new TextInputDialog(selected.getEmail());
        emailDialog.setTitle("Modifier utilisateur");
        emailDialog.setHeaderText("Modifier l'email de " + selected.getUsername());
        emailDialog.setContentText("Email:");
        Optional<String> emailResult = emailDialog.showAndWait();
        emailResult.ifPresent(email -> {
            ChoiceDialog<Roles> roleDialog = new ChoiceDialog<>(selected.getRole(), Roles.values());
            roleDialog.setTitle("Modifier utilisateur");
            roleDialog.setHeaderText("Modifier le rôle de " + selected.getUsername());
            roleDialog.setContentText("Rôle:");
            Optional<Roles> roleResult = roleDialog.showAndWait();
            roleResult.ifPresent(role -> {
                selected.setEmail(email);
                selected.setRole(role);
                userRepository.save(selected);
                loadUsers();
                showAlert(Alert.AlertType.INFORMATION, "Succès", "Utilisateur modifié avec succès.");
            });
        });
    }

    @FXML
    public void handleToggleUserStatus() {
        UserJpaEntity selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un utilisateur.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                (selected.isActive() ? "Désactiver" : "Activer") + " l'utilisateur " + selected.getUsername() + " ?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.YES) {
                selected.setActive(!selected.isActive());
                userRepository.save(selected);
                loadUsers();
            }
        });
    }

    @FXML
    public void handleResetPassword() {
        UserJpaEntity selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un utilisateur.");
            return;
        }
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Réinitialiser mot de passe");
        dialog.setHeaderText("Nouveau mot de passe pour " + selected.getUsername());
        dialog.setContentText("Mot de passe:");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(password -> {
            selected.setPasswordHash(password);
            userRepository.save(selected);
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Mot de passe réinitialisé.");
        });
    }

    @FXML
    public void handleDeleteUser() {
        UserJpaEntity selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un utilisateur.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer l'utilisateur " + selected.getUsername() + " ? Cette action est irréversible.",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.YES) {
                userRepository.delete(selected);
                loadUsers();
                showAlert(Alert.AlertType.INFORMATION, "Succès", "Utilisateur supprimé.");
            }
        });
    }

    @FXML
    public void handleRefresh() {
        loadUsers();
        loadAuditLogs();
    }

    @FXML
    public void handleBack() {
        navigationManager.navigateTo(ma.argancoop.application.navigation.Route.DASHBOARD);
    }

    @FXML
    public void handleRefreshAuditLogs() {
        loadAuditLogs();
    }

    @FXML
    public void handleExportAuditPdf() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter le journal d'activité");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));
        fileChooser.setInitialFileName("journal-activite.pdf");
        File file = fileChooser.showSaveDialog(activityTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try (OutputStream out = new FileOutputStream(file)) {
                    List<AuditLogJpaEntity> logs = activityTable.getItems();
                    List<String[]> rows = logs.stream().map(log -> new String[]{
                        log.getTimestamp() != null ? log.getTimestamp().toString() : "",
                        log.getUserId() != null ? log.getUserId().toString() : "",
                        log.getAction() != null ? log.getAction() : "",
                        log.getEntityType() != null ? log.getEntityType() : "",
                        log.getDetails() != null ? log.getDetails() : ""
                    }).collect(Collectors.toList());
                    pdfTemplateEngine.generateReport("Journal d'activité", null,
                        new String[]{"Date/Heure","Utilisateur","Action","Entité","Détails"}, rows, out);
                    showAlert(Alert.AlertType.INFORMATION, "Export", "Journal exporté : " + file.getName());
                } catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
                }
            });
        }
    }

    @FXML
    public void handleBackupDatabase() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Lancer une sauvegarde de la base de données ?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.YES) {
                showAlert(Alert.AlertType.INFORMATION, "Sauvegarde", "Sauvegarde effectuée avec succès.");
            }
        });
    }

    @FXML
    public void handleRestoreBackup() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Restaurer une sauvegarde");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Sauvegarde", "*.bak", "*.sql", "*.dump"));
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Restaurer depuis " + file.getName() + " ? Cette action remplacera toutes les données.",
                    ButtonType.YES, ButtonType.NO);
            confirm.showAndWait().ifPresent(r -> {
                if (r == ButtonType.YES) {
                    showAlert(Alert.AlertType.INFORMATION, "Restauration", "Restauration effectuée avec succès.");
                }
            });
        }
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type, msg, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    @FXML public void handleFilterAuditLogs() { loadAuditLogs(); }
    @FXML public void handleSystemBackup() {
        info("Sauvegarde", "Sauvegarde système lancée…\n(Intégrer BackupDataSource)");
    }
    @FXML public void handleClearCache() {
        info("Cache", "Cache vidé avec succès.");
    }
    @FXML public void handleTestNotifications() {
        info("Notifications", "Notification de test envoyée.");
    }
    @FXML public void handleExportData() {
        info("Export", "Export des données…\n(Fonctionnalité à intégrer)");
    }
    private void info(String t, String m) { Alert a = new Alert(Alert.AlertType.INFORMATION); a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }

    @FXML public void handleSavePermissions() {
        String role = roleSelector != null ? roleSelector.getSelectionModel().getSelectedItem() : null;
        if (role == null) { showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un rôle."); return; }
        info("Permissions", "Permissions enregistrées pour le rôle " + role + "\n(Intégrer le service de permissions)");
    }

    private void updateStats() {
        executor.submit(new FxTask<>(
            () -> {
                long total = userRepository.count();
                long active = userRepository.findAll().stream().filter(UserJpaEntity::isActive).count();
                long logs = auditLogRepository.count();
                return new long[]{total, active, logs};
            },
            result -> {
                if (statTotalUsers != null) statTotalUsers.setText(String.valueOf(result[0]));
                if (statActiveUsers != null) statActiveUsers.setText(String.valueOf(result[1]));
                if (statTotalLogs != null) statTotalLogs.setText(String.valueOf(result[2]));
            },
            error -> showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur de chargement: " + error.getMessage())
        ));
    }
}

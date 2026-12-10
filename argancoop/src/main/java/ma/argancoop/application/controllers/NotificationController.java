package ma.argancoop.application.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import lombok.RequiredArgsConstructor;
import ma.argancoop.application.navigation.NavigationManager;
import ma.argancoop.application.session.UserSession;
import ma.argancoop.core.i18n.I18nService;
import ma.argancoop.modules.notifications.data.entities.NotificationJpaEntity;
import ma.argancoop.modules.notifications.data.repositories.NotificationJpaRepository;
import ma.argancoop.core.async.BackgroundExecutor;
import ma.argancoop.core.async.FxTask;
import ma.argancoop.core.utils.DebounceUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationJpaRepository notificationRepository;
    private final UserSession userSession;
    private final NavigationManager navigationManager;
    private final I18nService i18n;
    private final BackgroundExecutor executor;
    private final DebounceUtils debounce = new DebounceUtils();

    @FXML private TextField searchField;
    @FXML private TableView<NotificationJpaEntity> notificationTable;
    @FXML private TableColumn<NotificationJpaEntity, String> colType;
    @FXML private TableColumn<NotificationJpaEntity, String> colTitre;
    @FXML private TableColumn<NotificationJpaEntity, String> colMessage;
    @FXML private TableColumn<NotificationJpaEntity, LocalDateTime> colDate;
    @FXML private TableColumn<NotificationJpaEntity, Boolean> colLue;
    @FXML private Label unreadBadge;
    @FXML private Label statusLabel;

    private final ObservableList<NotificationJpaEntity> notificationData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTable();
        loadNotifications();
        setupSearchFilter();
    }

    private void setupTable() {
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colMessage.setCellValueFactory(new PropertyValueFactory<>("message"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        colLue.setCellValueFactory(new PropertyValueFactory<>("lue"));

        colDate.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            }
        });
        colLue.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("");
                } else {
                    setText(item ? "Oui" : "Non");
                    if (!item) {
                        setStyle("-fx-font-weight: bold;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });
        colType.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("");
                } else {
                    setText(switch (item) {
                        case "STOCK_LOW" -> "Stock";
                        case "ORDER" -> "Commande";
                        case "BACKUP" -> "Sauvegarde";
                        case "SYSTEM" -> "Système";
                        default -> item;
                    });
                }
            }
        });

        notificationTable.setItems(notificationData);
    }

    private void loadNotifications() {
        executor.submit(new FxTask<>(
            () -> {
                if (userSession.isLoggedIn() && userSession.getUserId() != null) {
                    return notificationRepository.findByDestinataireIdOrderByCreatedAtDesc(userSession.getUserId());
                }
                return notificationRepository.findByLueFalse();
            },
            result -> notificationData.setAll(result),
            error -> System.err.println("Error loading notifications: " + error.getMessage())
        ));
    }

    private FilteredList<NotificationJpaEntity> notificationFilteredData;

    private void setupSearchFilter() {
        notificationFilteredData = new FilteredList<>(notificationData, p -> true);
        searchField.textProperty().addListener((obs, old, val) -> debounce.debounce(300, this::applyNotificationFilter));
        SortedList<NotificationJpaEntity> sorted = new SortedList<>(notificationFilteredData);
        sorted.comparatorProperty().bind(notificationTable.comparatorProperty());
        notificationTable.setItems(sorted);
    }

    private void applyNotificationFilter() {
        String val = searchField.getText();
        notificationFilteredData.setPredicate(n -> {
            if (val == null || val.isBlank()) return true;
            String lower = val.toLowerCase();
            return n.getTitre().toLowerCase().contains(lower)
                    || n.getMessage().toLowerCase().contains(lower)
                    || n.getType().toLowerCase().contains(lower);
        });
    }

    @FXML
    public void handleMarkAsRead() {
        NotificationJpaEntity selected = notificationTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner une notification.");
            return;
        }
        selected.setLue(true);
        notificationRepository.save(selected);
        loadNotifications();
    }

    @FXML
    public void handleMarkAllRead() {
        List<NotificationJpaEntity> unread = notificationData.stream()
                .filter(n -> !n.isLue())
                .toList();
        unread.forEach(n -> n.setLue(true));
        notificationRepository.saveAll(unread);
        loadNotifications();
        showAlert(Alert.AlertType.INFORMATION, "Succès", "Toutes les notifications marquées comme lues.");
    }

    @FXML
    public void handleDeleteNotification() {
        NotificationJpaEntity selected = notificationTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner une notification.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer cette notification ?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.YES) {
                notificationRepository.delete(selected);
                loadNotifications();
            }
        });
    }

    @FXML
    public void handleClearAll() {
        if (notificationData.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "Information", "Aucune notification à supprimer.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer toutes les notifications ?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.YES) {
                notificationRepository.deleteAll(notificationData);
                loadNotifications();
                showAlert(Alert.AlertType.INFORMATION, "Succès", "Toutes les notifications ont été supprimées.");
            }
        });
    }

    @FXML
    public void handleRefresh() {
        loadNotifications();
        showAlert(Alert.AlertType.INFORMATION, "Actualisation", "Notifications actualisées.");
    }

    public int getUnreadCount() {
        return (int) notificationData.stream().filter(n -> !n.isLue()).count();
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type, msg, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}

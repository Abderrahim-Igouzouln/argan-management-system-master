package ma.argancoop.modules.clients.presentation.viewmodels;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import ma.argancoop.modules.clients.domain.entities.Client;

/**
 * ViewModel for client screens.
 */
public class ClientViewModel {

    private final ObservableList<Client> clients = FXCollections.observableArrayList();

    public ObservableList<Client> clientsProperty() {
        return clients;
    }
}

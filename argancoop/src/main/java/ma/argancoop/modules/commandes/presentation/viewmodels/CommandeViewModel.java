package ma.argancoop.modules.commandes.presentation.viewmodels;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import lombok.Getter;
import ma.argancoop.modules.commandes.domain.entities.Commande;
import ma.argancoop.modules.commandes.domain.repositories.CommandeRepository;

import java.util.Comparator;

@Getter
public class CommandeViewModel {

    private final ObservableList<Commande> commandes = FXCollections.observableArrayList();
    private final FilteredList<Commande> filteredCommandes = new FilteredList<>(commandes);
    private final SimpleStringProperty searchQuery = new SimpleStringProperty("");
    private final SimpleStringProperty statusFilter = new SimpleStringProperty("");
    private final SimpleObjectProperty<Commande> selectedCommande = new SimpleObjectProperty<>();

    private final CommandeRepository commandeRepository;

    public CommandeViewModel(CommandeRepository commandeRepository) {
        this.commandeRepository = commandeRepository;
        searchQuery.addListener((obs, old, val) -> filter());
        statusFilter.addListener((obs, old, val) -> filter());
    }

    public void loadCommandes() {
        commandes.setAll(commandeRepository.findAll());
        commandes.sort(Comparator.comparing(Commande::getDateCommande).reversed());
    }

    private void filter() {
        String query = searchQuery.get().toLowerCase();
        String status = statusFilter.get();

        filteredCommandes.setPredicate(commande -> {
            boolean matchesQuery = query.isEmpty()
                    || commande.getNumero().toLowerCase().contains(query)
                    || (commande.getClientId() != null && commande.getClientId().toString().contains(query));
            boolean matchesStatus = status.isEmpty() || commande.getStatut().name().equals(status);
            return matchesQuery && matchesStatus;
        });
    }

    public Commande getSelectedCommande() {
        return selectedCommande.get();
    }
}

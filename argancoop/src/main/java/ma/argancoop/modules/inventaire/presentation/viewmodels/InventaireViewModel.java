package ma.argancoop.modules.inventaire.presentation.viewmodels;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import lombok.Getter;
import ma.argancoop.modules.inventaire.domain.entities.Inventaire;
import ma.argancoop.modules.inventaire.domain.entities.StatutInventaire;
import ma.argancoop.modules.inventaire.domain.repositories.InventaireRepository;
import ma.argancoop.modules.inventaire.domain.usecases.LancerInventaireUseCase;
import ma.argancoop.modules.inventaire.domain.usecases.ValiderInventaireUseCase;

import java.util.Comparator;
import java.util.UUID;

@Getter
public class InventaireViewModel {

    private final ObservableList<Inventaire> inventaires = FXCollections.observableArrayList();
    private final FilteredList<Inventaire> filteredInventaires = new FilteredList<>(inventaires);
    private final SimpleStringProperty searchQuery = new SimpleStringProperty("");
    private final SimpleStringProperty statusFilter = new SimpleStringProperty("");
    private final SimpleObjectProperty<Inventaire> selectedInventaire = new SimpleObjectProperty<>();
    private final SimpleBooleanProperty lignePanelVisible = new SimpleBooleanProperty(false);
    private final SimpleStringProperty detailTitle = new SimpleStringProperty("");

    private final InventaireRepository inventaireRepository;
    private final LancerInventaireUseCase lancerInventaireUseCase;
    private final ValiderInventaireUseCase validerInventaireUseCase;

    public InventaireViewModel(InventaireRepository inventaireRepository,
                                LancerInventaireUseCase lancerInventaireUseCase,
                                ValiderInventaireUseCase validerInventaireUseCase) {
        this.inventaireRepository = inventaireRepository;
        this.lancerInventaireUseCase = lancerInventaireUseCase;
        this.validerInventaireUseCase = validerInventaireUseCase;
        searchQuery.addListener((obs, old, val) -> filter());
        statusFilter.addListener((obs, old, val) -> filter());
    }

    public void loadInventaires() {
        inventaires.setAll(inventaireRepository.findAll());
        inventaires.sort(Comparator.comparing(Inventaire::getDateDebut).reversed());
    }

    public Inventaire lancerInventaire(String notes, UUID creePar) {
        LancerInventaireUseCase.Input input = new LancerInventaireUseCase.Input(notes, creePar);
        Inventaire inv = lancerInventaireUseCase.execute(input);
        loadInventaires();
        return inv;
    }

    public ValiderInventaireUseCase.Result validerInventaire(UUID inventaireId, boolean autoRemplir, String notes) {
        ValiderInventaireUseCase.Input input = new ValiderInventaireUseCase.Input(inventaireId, autoRemplir, notes);
        ValiderInventaireUseCase.Result result = validerInventaireUseCase.execute(input);
        loadInventaires();
        return result;
    }

    public void selectInventaire(Inventaire inv) {
        selectedInventaire.set(inv);
        if (inv != null) {
            lignePanelVisible.set(true);
            detailTitle.set("Détail — " + (inv.getDateDebut() != null ? inv.getDateDebut().toString() : ""));
        } else {
            lignePanelVisible.set(false);
            detailTitle.set("");
        }
    }

    public boolean isLancerPossible() {
        return true;
    }

    public boolean isTerminerPossible() {
        Inventaire sel = selectedInventaire.get();
        return sel != null && sel.isTerminable();
    }

    public boolean isValiderPossible() {
        Inventaire sel = selectedInventaire.get();
        return sel != null && sel.isValidable();
    }

    private void filter() {
        String query = searchQuery.get().toLowerCase();
        String status = statusFilter.get();

        filteredInventaires.setPredicate(inv -> {
            boolean matchesQuery = query.isEmpty()
                    || (inv.getNotes() != null && inv.getNotes().toLowerCase().contains(query))
                    || (inv.getStatut() != null && inv.getStatut().name().toLowerCase().contains(query));
            boolean matchesStatus = status.isEmpty() || inv.getStatut().name().equals(status);
            return matchesQuery && matchesStatus;
        });
    }

    public Inventaire getSelectedInventaire() {
        return selectedInventaire.get();
    }
}

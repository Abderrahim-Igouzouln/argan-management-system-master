package ma.argancoop.modules.fournisseurs.presentation.viewmodels;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import ma.argancoop.modules.fournisseurs.domain.entities.Fournisseur;

/**
 * ViewModel for supplier screens.
 */
public class FournisseurViewModel {

    private final ObservableList<Fournisseur> fournisseurs = FXCollections.observableArrayList();

    public ObservableList<Fournisseur> fournisseursProperty() {
        return fournisseurs;
    }
}
